package com.blacklight.xmachine.container;

import com.blacklight.xmachine.instance.XActor;
import com.blacklight.xmachine.redis.RedisManager;
import java.util.Set;
import java.util.stream.Collectors;

@RedisContainer
public class RedisActorIndexContainer extends AbstractRedisContainer implements IActorIndexContainer {
    private static final String H_ACTOR_ID_TO_INDEX = "wf:actor:id_to_idx";
    private static final String H_ACTOR_INDEX_TO_OBJ = "wf:actor:idx_to_obj";
    private static final String S_ACTOR_PROGRAMS_PREFIX = "wf:actor:progs:"; // wf:actor:progs:{actorIdx}

    @Override
    public void addActor(String actorId, XActor actor) {
        var commands = RedisManager.getInstance().getCommands();
        String actorIdxStr = String.valueOf(actor.getActorIndex());
        
        // 1. Map String ID to Long Index
        commands.hset(H_ACTOR_ID_TO_INDEX, actorId, actorIdxStr);
        
        // 2. Store serialized XActor object
        commands.hset(H_ACTOR_INDEX_TO_OBJ, actorIdxStr, getGson().toJson(actor));
    }

    @Override
    public void addProgram(long actorIndex, long programIndex) {
        // Use a Redis SET for O(1) addition and automatic uniqueness
        RedisManager.getInstance().getCommands().sadd(
            S_ACTOR_PROGRAMS_PREFIX + actorIndex, 
            String.valueOf(programIndex)
        );
    }

    @Override
    public void removeProgram(long actorIndex, long programIndex) {
        RedisManager.getInstance().getCommands().srem(
            S_ACTOR_PROGRAMS_PREFIX + actorIndex, 
            String.valueOf(programIndex)
        );
    }
    @Override
    public Set<Long> getPrograms(long actorIndex) {
        return RedisManager.getInstance().getCommands()
                .smembers(S_ACTOR_PROGRAMS_PREFIX + actorIndex)
                .stream()
                .map(Long::valueOf)
                .collect(Collectors.toSet());
    }
    @Override
    public XActor getActor(long actorIndex) {
        String json = RedisManager.getInstance().getCommands()
                .hget(H_ACTOR_INDEX_TO_OBJ, String.valueOf(actorIndex));
        return json == null ? null : getGson().fromJson(json, XActor.class);
    }
    @Override
    public Long getActorIndex(String actorId) {
        String idx = RedisManager.getInstance().getCommands().hget(H_ACTOR_ID_TO_INDEX, actorId);
        return idx == null ? null : Long.valueOf(idx);
    }
}