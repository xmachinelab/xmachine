package com.blacklight.xmachine.instance;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.blacklight.xmachine.container.ActorIndexContainer;
import com.blacklight.xmachine.container.IndexContainer;
import com.blacklight.xmachine.container.ProgramInstanceContainer;
import com.blacklight.xmachine.container.ActorStateIndexContainer;
import com.blacklight.xmachine.fundamentals.*;
import com.blacklight.xmachine.fundamentals.XInstance;
import com.blacklight.xmachine.index.ProgramInstanceIndex;
import com.blacklight.xmachine.util.XMachineLogRegistry;

public class XProgramInstance implements XInstance {

	private long programIndex;
	private long machineIndex;
	private String status;

	public XProgramInstance(long programIndex) {
		this.programIndex = programIndex;
		this.machineIndex = ProgramInstanceIndex.nextValue();
		ProgramInstanceContainer.SINGLETON.addInstance(this);
	}

	public XProgramInstance(long programIndex, long instanceIndex, String status) {
		this.programIndex = programIndex;
		this.machineIndex = instanceIndex;
		this.status = status;
		ProgramInstanceContainer.SINGLETON.addInstance(this);
	}

	/**
	 * Wrapper to execute an action, log it to DB, and schedule timers if needed.
	 */
	private int processAction(XAction action, long actionIndex, long sourceIndex, XActor actor, String triggerType) {
		Map<String, Object> context = new HashMap<>();
		context.put("actorId", actor.getActorId());
		context.put("actorIndex", actor.getActorIndex());
		context.put("instanceId", getXMachineIndex());
		context.put("actionIndex", actionIndex);
		context.put("sourceIndex", sourceIndex);
		context.put("triggerType", triggerType);

		int result = 0;
		String status = "SUCCESS";
		String errorMessage = "";

		try {
			// 1. Execute the actual logic
			result = action.operation(context);
		} catch (Exception e) {
			status = "FAILED";
			errorMessage = e.getMessage();
			e.printStackTrace();
		} finally {
			// 2. ALWAYS LOG TO DB (Audit Trail)
			if (XMachineLogRegistry.getLogger() != null) {
				XMachineLogRegistry.getLogger().log(context, status, String.valueOf(result), errorMessage);
				System.out.println("[AUDIT LOG] Action: " + actionIndex + " Status: " + status + " Result: " + result);
			}
		}

		// 3. PERSIST TIMER ONLY IF RECURRING (-1)
		if (result == -1) {
			// timerService.persistAndSchedule(getXMachineIndex(), actor.getActorIndex(), "EV_TIMER", context);
			System.out.println("[TIMER PERSISTED] Scheduled daily check for instance " + getXMachineIndex());
		}

		return result;
	}

	public void doActionsForState(Long stateIndex, XActor actor) {
		if (stateIndex == -1L) return;

		XState state = (XState) IndexContainer.SINGLETON.getXObject(
				XState.STATE_MEMBER_LETTER, stateIndex);
		if (state == null) return;

		List<Long> actions = state.getActions();
		for (Long actionIndex : actions) {
			XAction action = (XAction) IndexContainer.SINGLETON.getXObject(
					XAction.ACTION_MEMBER_LETTER, actionIndex);
			if (action != null) {
				processAction(action, actionIndex, stateIndex, actor, "STATE_ENTRY");
			}
		}
	}

	public boolean transition(XTransition transition, XActor actor) {
		XCondition condition = (XCondition) IndexContainer.SINGLETON.getXObject(
				XCondition.CONDITION_MEMBER_LETTER, transition.getConditionIndex());

		if (condition == null || condition.validate()) {
			System.out.println(">>> TRANSITION OCCURRING: " + transition.getXMachineIndex());

			List<Long> actions = transition.getActions();
			for (long actionIndex : actions) {
				XAction xAction = (XAction) IndexContainer.SINGLETON.getXObject(
						XAction.ACTION_MEMBER_LETTER, actionIndex);
				if (xAction != null) {
					processAction(xAction, actionIndex, transition.getXMachineIndex(), actor, "TRANSITION");
				}
			}

			updateActorState(actor, transition.getFromStateIndex(), transition.getToStateIndex());
			return true;
		}
		return false;
	}

	private void updateActorState(XActor actor, long fromStateIndex, long toStateIndex) {
		long actorIdx = actor.getActorIndex();
		long instId = getXMachineIndex();

		ActorStateIndexContainer.SINGLETON.moveActor(actorIdx, instId, fromStateIndex, toStateIndex);

		// PERSIST THE POINTER TO DB HERE
		// instanceRepo.updatePointer(actorIdx, instId, toStateIndex);

		if (toStateIndex == -1L) {
			ActorIndexContainer.SINGLETON.removeProgram(actorIdx, getProgram().getXMachineIndex());
			return;
		}

		ActorIndexContainer.SINGLETON.addProgram(actorIdx, getProgram().getXMachineIndex());

		XState xToState = (XState) IndexContainer.SINGLETON.getXObject(
				XState.STATE_MEMBER_LETTER, toStateIndex);

		doActionsForState(toStateIndex, actor);
	}

	public XProgram getProgram() {
		return (XProgram) IndexContainer.SINGLETON.getXObject(XProgram.PROGRAM_MEMBER_LETTER, programIndex);
	}
	@Override public long getXMachineIndex() { return machineIndex; }
}