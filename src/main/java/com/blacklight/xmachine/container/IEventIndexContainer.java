package com.blacklight.xmachine.container;

import java.util.List;
import java.util.Set;

public interface IEventIndexContainer {
    void addEventForEventName(String eventName, Long eventIndex);
    void addTransitionForEvent(long eventIndex, long transitionIndex);
    void addProgramForEvent(String eventName, long programIndex);
    void addProgramForEventIndex(Long eventIndex, long programIndex);

    List<Long> getEventList(String eventName);
    List<Long> getTransitionList(long eventIndex);
    Set<Long> getProgramList(String eventName);
    Set<Long> getProgramList(Long eventIndex);
}