package com.blacklight.xmachine.container;

import com.blacklight.xmachine.instance.XProgramInstance;

public class ProgramInstanceContainer {

	private final IProgramInstanceContainer provider;

	public static final ProgramInstanceContainer SINGLETON = new ProgramInstanceContainer();

	private ProgramInstanceContainer() {
		provider = RedisContainerRegistry.getInstance().get(RedisProgramInstanceContainer.class);
	}

	public void addInstance(XProgramInstance instance) {
		provider.addInstance(instance);
	}

	public XProgramInstance getProgramInstance(long instanceIndex) {
		return provider.getProgramInstance(instanceIndex);
	}
}