package com.blacklight.xmachine.instance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.blacklight.xmachine.fundamentals.XProgram;

public class XEventInstance {

	String eventName;
	
	String actorId;
	
	List<Long> programList;

	private Map<String, Object> params;
	private Long instanceId;

	public XEventInstance() {
		programList = new ArrayList<Long>();
	}

	public XEventInstance(String eventName, String actorId, Long programInstanceId, Map<String, Object> params) {
		this();
		this.instanceId = programInstanceId;
		setEventName(eventName);
		setActorId(actorId);
		setParams(params);
	}


	public void setActorId(String actorId) {
		this.actorId = actorId;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public Map<String, Object> getParams() {
		return params;
	}

	public void setParams(Map<String, Object> params) {
		if(params == null) {
			params = Map.of();
		}
		this.params = params;
	}


	public String getEventName() {
		return eventName;
	}

	public String getActorId() {
		return actorId;
	}

	public Long getInstanceId() {
		return instanceId;
	}

	public void addProgram(XProgram program) {
		programList.add(program.getXMachineIndex());
	}
	
	public List<Long> getProgramList() {
		return programList;
	}

	public boolean isProgramExecuted(long programIndex) {
		return programList.contains(programIndex);
	}
	
}
