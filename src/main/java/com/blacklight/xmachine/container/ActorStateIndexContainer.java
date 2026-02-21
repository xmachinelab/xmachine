package com.blacklight.xmachine.container;

public class ActorStateIndexContainer {

	private final IActorStateContainer provider;
	public static final ActorStateIndexContainer SINGLETON = new ActorStateIndexContainer();

	private ActorStateIndexContainer() {
		provider = RedisContainerRegistry.getInstance().get(RedisActorStateContainer.class);
	}

	public void moveActor(long actorIndex, long instanceId, long fromState, long toState) {
		provider.moveActor(actorIndex, instanceId, fromState, toState);
	}

	public Long getActorCurrentState(long actorIndex, long instanceId) {
		return provider.getActorCurrentState(actorIndex, instanceId);
	}

	public boolean isActorInState(long stateIndex, long actorIndex, long instanceId) {
		return provider.isActorInState(stateIndex, actorIndex, instanceId);
	}

	public void cleanInstance(long instanceId) {
		provider.cleanInstance(instanceId);
	}
}