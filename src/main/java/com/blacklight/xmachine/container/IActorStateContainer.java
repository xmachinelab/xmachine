package com.blacklight.xmachine.container;

import java.util.Set;

public interface IActorStateContainer {
    void moveActor(long actorIndex, long instanceId, long fromState, long toState);
    Long getActorCurrentState(long actorIndex, long instanceId);
    boolean isActorInState(long stateIndex, long actorIndex, long instanceId);
    void cleanInstance(long instanceId);
}