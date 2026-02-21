// XANYEvent.java
package com.blacklight.xmachine.fundamentals.impl;

public class XANYEvent extends XEventImpl {

	public static XANYEvent SINGLETON = new XANYEvent();

	private XANYEvent() {
		super("*", "ANY");
	}

	@Override
	public String toString() {
		return "XANYEvent [eventName=" + getEventName() + "]";
	}
}