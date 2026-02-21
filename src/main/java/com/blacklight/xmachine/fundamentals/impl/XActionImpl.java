// XActionImpl.java
package com.blacklight.xmachine.fundamentals.impl;

import com.blacklight.xmachine.fundamentals.XAction;

import java.util.Map;

public abstract class XActionImpl extends XAbstractMember implements XAction {

	public XActionImpl() {
		super(XAction.ACTION_MEMBER_LETTER);
	}

	private String actionName;

	public void setActionName(String actionName) {
		this.actionName = actionName;
	}

	public String getActionName() {
		return actionName;
	}

	@Override
	public abstract int operation(Map<String, Object> context);

	@Override
	public String toString() {
		return "XActionImpl [actionName=" + actionName + "]";
	}
}