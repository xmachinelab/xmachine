package com.blacklight.xmachine.container;

import com.blacklight.xmachine.fundamentals.*;
import java.util.*;

public class EventIndexContainer {

	private final IEventIndexContainer provider;
	public static final EventIndexContainer SINGLETON = new EventIndexContainer();

	private EventIndexContainer() {
		provider = RedisContainerRegistry.getInstance().get(RedisEventIndexContainer.class);
	}

	public void addEventForEventName(String eventName, Long eventIndex) {
		provider.addEventForEventName(eventName, eventIndex);
	}

	public void addTransitionForEvent(long eventIndex, long transitionIndex) {
		provider.addTransitionForEvent(eventIndex, transitionIndex);

		// Ported logic: Using the new simplified getXObject without IndexEnum
		XTransition transition = (XTransition) IndexContainer.SINGLETON.getXObject(XTransition.TRANSITION_MEMBER_LETTER, transitionIndex);
		if (transition != null) {
			provider.addProgramForEventIndex(eventIndex, transition.getProgramIndex());
		}
	}

	public List<Long> getEventList(String eventName) { return provider.getEventList(eventName); }
	public List<Long> getTransitionList(long eventIndex) { return provider.getTransitionList(eventIndex); }
	public Set<Long> getProgramList(String eventName) { return provider.getProgramList(eventName); }
	public Set<Long> getProgramList(Long eventIdx) { return provider.getProgramList(eventIdx); }

	/**
	 * Updated: Uses simplified IndexContainer API and ensures type safety.
	 */
	public List<XTransition> getEventTransitionListForProgram(String eventName, long programIndex) {
		// Logic: Find transitions belonging to this program that match the event name
		XProgram program = (XProgram) IndexContainer.SINGLETON.getXObject('P', programIndex);
		if (program == null) return Collections.emptyList();

		List<Long> transitions = program.getMembers('T');
		List<XTransition> returnList = new ArrayList<>();

		for (Long transIndex : transitions) {
			XTransition trans = (XTransition) IndexContainer.SINGLETON.getXObject('T', transIndex);
			if (trans == null) continue;

			XEvent event = (XEvent) IndexContainer.SINGLETON.getXObject('E', trans.getEventIndex());

			// Match event by name or check for the "Wildcard" event (-1)
			if (event != null && (event.getEventName().equals(eventName) || event.getXMachineIndex() == -1L)) {
				returnList.add(trans);
			}
		}
		return returnList;
	}

	/**
	 * Updated: Optimized to use direct Transition lookups.
	 */
	public List<XTransition> getEventTransitionListForProgram(Long eventIndex, long programIndex) {
		XProgram program = (XProgram) IndexContainer.SINGLETON.getXObject('P', programIndex);
		if (program == null) return Collections.emptyList();

		List<Long> transitions = program.getMembers('T');
		List<XTransition> returnList = new ArrayList<>();

		for (Long transIndex : transitions) {
			XTransition trans = (XTransition) IndexContainer.SINGLETON.getXObject('T', transIndex);

			// Compare indices: specific event or wildcard
			if (trans != null && (trans.getEventIndex() == eventIndex || trans.getEventIndex() == -1L)) {
				returnList.add(trans);
			}
		}
		return returnList;
	}

	public void addProgramEvent(long programIndex, long eventIndex) {
		provider.addProgramForEventIndex(eventIndex, programIndex);
	}

	public void addProgramForEvent(String eventName, long programIndex) {
		provider.addProgramForEvent(eventName, programIndex);
	}
}