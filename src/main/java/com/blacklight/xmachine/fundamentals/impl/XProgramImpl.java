package com.blacklight.xmachine.fundamentals.impl;

import java.util.*;

import com.blacklight.xmachine.container.EventIndexContainer;
import com.blacklight.xmachine.container.IndexContainer;
import com.blacklight.xmachine.fundamentals.*;

/**
 * Optimized implementation of XProgram using a Type-Keyed Map
 * to reduce memory footprint and simplify member management.
 */
public class XProgramImpl implements XProgram {

	private Long parentId;
	private String programName;
	private long startStateIndex;
	private long xMachineIndex;
	private long programBase = 1000000;

	// Key: Member Letter (S, T, A, E, C), Value: List of XMachine Indices
	private final Map<Character, List<Long>> memberMap = new HashMap<>();

	// Flat list of all member indices for sequence integrity
	private final List<Long> allMembers = new LinkedList<>();

	public XProgramImpl() {
		super();
		// Initialize mandatory global event
		add(XANYEvent.SINGLETON);
	}

	public XProgramImpl(Long xMachineIndex, Long parentId, String programName) {
		this();
		this.xMachineIndex = xMachineIndex;
		this.parentId = parentId;
		this.programName = programName;

		// Register with Index Containers for Polymorphic Lookups
		IndexContainer.SINGLETON.addIndex(XProgram.PROGRAM_MEMBER_LETTER, this);
	}

	@Override
	public void add(XMember member) {
		if (member == null) return;

		long xIndex = member.getXMachineIndex();
		char type = member.getMemberLetter();

		// Normalize member hierarchy metadata
		member.setProgramMemberIndex(xIndex - getXMachineIndex());
		member.setXMachineIndex(xIndex);
		member.setProgramIndex(getXMachineIndex());

		// Perform specialized registration based on member type
		registerInternalTypeLogic(type, member);

		// Add to optimized map structure
		memberMap.computeIfAbsent(type, k -> new LinkedList<>()).add(xIndex);
		allMembers.add(xIndex);
	}

	private void registerInternalTypeLogic(char type, XMember member) {
		long xIndex = member.getXMachineIndex();

		switch (type) {
			case XState.STATE_MEMBER_LETTER:
				if (((XState) member).isStart()) {
					this.startStateIndex = xIndex;
				}
				break;

			case XEvent.EVENT_MEMBER_LETTER:
				XEvent event = (XEvent) member;
				EventIndexContainer.SINGLETON.addEventForEventName(event.getEventName(), xIndex);
				EventIndexContainer.SINGLETON.addProgramEvent(getXMachineIndex(), xIndex);
				EventIndexContainer.SINGLETON.addProgramForEvent(event.getEventName(), getXMachineIndex());
			break;

			default:
				//Actions, Transitions and Conditions currently rely on the primary IndexContainer
				break;
		}
	}

	@Override
	public List<Long> getMembers(char memberLetter) {
		// Return existing list or an empty unmodifiable list to prevent NullPointerExceptions
		return memberMap.getOrDefault(memberLetter, Collections.emptyList());
	}

	public String generateDotGraph() {
		StringBuilder dotBuilder = new StringBuilder();
		dotBuilder.append("digraph G {\n");
		dotBuilder.append("  label=\"").append(programName).append("\";\n");
		dotBuilder.append("  labelloc=\"t\";\n");
		dotBuilder.append("  fontsize=10;\n");

		// Render States
		for (Long stateIndex : getMembers(XState.STATE_MEMBER_LETTER)) {
			XState state = (XState) IndexContainer.SINGLETON.getXObject(XState.STATE_MEMBER_LETTER, stateIndex);
			if (state != null) {
				dotBuilder.append("  ").append(stateIndex).append(" [label=\"").append(state.getStateName()).append("\", fontsize=10];\n");
			}
		}

		// Render Transitions

		for (Long transitionIndex : getMembers(XTransition.TRANSITION_MEMBER_LETTER)) {
			XTransition transition = (XTransition) IndexContainer.SINGLETON.getXObject(XTransition.TRANSITION_MEMBER_LETTER, transitionIndex);
			if (transition != null) {
				dotBuilder.append("  ").append(transition.getFromStateIndex()).append(" -> ").append(transition.getToStateIndex()).append(";\n");
			}
		}

		dotBuilder.append("}\n");
		return dotBuilder.toString();
	}

	@Override
	public long getXMachineIndex() { return xMachineIndex; }

	@Override
	public String getProgramName() { return programName; }

	@Override
	public long getParentId() { return parentId; }

	@Override
	public long getProgramBase() { return programBase; }

	@Override
	public long getStartStateIndex() { return startStateIndex; }

	@Override
	public String toString() {
		return String.format("XProgramImpl [Name=%s, ID=%d, StartState=%d, MemberTypes=%s]",
				programName, xMachineIndex, startStateIndex, memberMap.keySet());
	}
}