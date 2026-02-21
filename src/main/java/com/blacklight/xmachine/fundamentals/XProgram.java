package com.blacklight.xmachine.fundamentals;

import java.util.List;

public interface XProgram extends XObject {

	final static char PROGRAM_MEMBER_LETTER = 'P';

	long getStartStateIndex();
	void add(XMember member);
	List<Long> getMembers(char meLmberLetter);
	long getProgramBase();
	long getXMachineIndex();

	String getProgramName();

	long getParentId();
}
