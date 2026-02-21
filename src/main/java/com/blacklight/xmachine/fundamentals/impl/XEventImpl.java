package com.blacklight.xmachine.fundamentals.impl;  import com.blacklight.xmachine.fundamentals.XEvent;
public class XEventImpl extends XAbstractMember implements XEvent {
	private String eventName;
	private String description;

	public XEventImpl(String eventName, String description) {
		super(XEvent.EVENT_MEMBER_LETTER);
		this.eventName = eventName;
		this.description = description;
	}

	public String getEventName() {
		return eventName;
	}

	@Override
	public String getDescription() {
		return description;
	}

	@Override
	public String toString() {
		return "XEventImpl [eventName=" + eventName + "]";
	}
}