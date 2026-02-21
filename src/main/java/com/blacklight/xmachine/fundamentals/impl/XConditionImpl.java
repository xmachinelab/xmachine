// XConditionImpl.java
package com.blacklight.xmachine.fundamentals.impl;

import com.blacklight.xmachine.fundamentals.XCondition;

public class XConditionImpl extends XAbstractMember implements XCondition {

	String expression = "21/3==7";

	public XConditionImpl() {
		super(XCondition.CONDITION_MEMBER_LETTER);
	}

	public boolean validate() {
		return true;
	}

	@Override
	public String toString() {
		return "XConditionImpl [expression=" + expression + "]";
	}
}