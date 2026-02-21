package com.blacklight.xmachine.container;

import com.blacklight.xmachine.instance.XActor;
import java.util.Set;

public class ActorIndexContainer {

	private IActorIndexContainer provider;
	public static final ActorIndexContainer SINGLETON = new ActorIndexContainer();

	private ActorIndexContainer() {
		provider = RedisContainerRegistry.getInstance().get(RedisActorIndexContainer.class);
	}

	public void addActor(String actorId, XActor actor) {
		provider.addActor(actorId, actor);
	}

	public void addProgram(long actorIndex, long programIndex) {
		provider.addProgram(actorIndex, programIndex);
	}

	public Set<Long> getPrograms(long actorIndex) {
		return provider.getPrograms(actorIndex);
	}

	public XActor getActor(long actorIndex) {
		return provider.getActor(actorIndex);
	}

	public XActor getActor(String actorId) {
		Long index = provider.getActorIndex(actorId);
		if (index == null) {
			XActor actor = new XActor(actorId);
			addActor(actorId, actor);
			return actor;
		}
		return getActor(index);
	}

	public boolean isActorInProgram(long actorIndex, long programIndex) {
		Set<Long> programs = getPrograms(actorIndex);
		return programs != null && programs.contains(programIndex);
	}

	public void removeProgram(Long actorIndex, long programIndex) {
		provider.removeProgram(actorIndex, programIndex);
	}
}