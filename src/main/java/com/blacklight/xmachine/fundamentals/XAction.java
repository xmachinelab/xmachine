package com.blacklight.xmachine.fundamentals;

import java.util.Map;

public interface XAction extends XMember {

	final static char ACTION_MEMBER_LETTER = 'A';

	public void setActionName(String actionName);
	public String getActionName();
	public int operation(Map<String, Object> context);
}
