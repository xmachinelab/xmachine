package com.blacklight.xmachine.container;

import com.blacklight.xmachine.instance.XActor;
import java.util.Set;

public interface IActorIndexContainer {
    void addActor(String actorId, XActor actor);
    void addProgram(long actorIndex, long programIndex);
    void removeProgram(long actorIndex, long programIndex);
    Set<Long> getPrograms(long actorIndex);
    XActor getActor(long actorIndex);
    Long getActorIndex(String actorId);
}