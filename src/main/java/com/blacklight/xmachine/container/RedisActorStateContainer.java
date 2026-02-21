package com.blacklight.xmachine.container;

import com.blacklight.xmachine.redis.RedisManager;
import io.lettuce.core.api.sync.RedisCommands;

@RedisContainer
public class RedisActorStateContainer extends AbstractRedisContainer implements IActorStateContainer {

    // Key mapping: wf:actor:state:{instanceId} -> Hash(actorIndex -> stateIndex)
    private String getActorStateHashKey(long instanceId) {
        return "wf:inst:" + instanceId + ":actor_states";
    }

    // Key mapping: wf:state:{stateId}:actors -> Set of "instanceId:actorIndex"
    private String getStateToActorsSetKey(long stateId) {
        return "wf:state:" + stateId + ":actors";
    }

    @Override
    public void moveActor(long actorIndex, long instanceId, long fromState, long toState) {
        RedisCommands<String, String> commands = RedisManager.getInstance().getCommands();
        String memberValue = instanceId + ":" + actorIndex;

        // 1. Remove from old state set if applicable
        if (fromState != -1L) {
            commands.srem(getStateToActorsSetKey(fromState), memberValue);
        }

        // 2. Add to new state set
        commands.sadd(getStateToActorsSetKey(toState), memberValue);

        // 3. Update the actor's current state in the instance hash
        commands.hset(getActorStateHashKey(instanceId), String.valueOf(actorIndex), String.valueOf(toState));
    }

    @Override
    public Long getActorCurrentState(long actorIndex, long instanceId) {
        String state = RedisManager.getInstance().getCommands()
                .hget(getActorStateHashKey(instanceId), String.valueOf(actorIndex));
        return (state != null) ? Long.parseLong(state) : null;
    }

    @Override
    public boolean isActorInState(long stateIndex, long actorIndex, long instanceId) {
        if (stateIndex == -1L) return true;
        Long current = getActorCurrentState(actorIndex, instanceId);
        return current != null && current == stateIndex;
    }

    @Override
    public void cleanInstance(long instanceId) {
        RedisCommands<String, String> commands = RedisManager.getInstance().getCommands();
        String hashKey = getActorStateHashKey(instanceId);

        // Find all states this instance's actors are in to clean up the Reverse Sets
        // This prevents "orphaned" members in the state sets
        commands.hgetall(hashKey).forEach((actorIdx, stateIdx) -> {
            commands.srem(getStateToActorsSetKey(Long.parseLong(stateIdx)), instanceId + ":" + actorIdx);
        });

        // Delete the instance hash
        commands.del(hashKey);
    }
}