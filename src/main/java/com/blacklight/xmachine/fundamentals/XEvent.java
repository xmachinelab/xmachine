package com.blacklight.xmachine.fundamentals;

public interface XEvent  extends XMember {

	char EVENT_MEMBER_LETTER = 'E';

	public String getEventName();

	String getDescription();

}
