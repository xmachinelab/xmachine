package com.blacklight.xmachine.container;

import com.blacklight.xmachine.instance.XProgramInstance;

public interface IProgramInstanceContainer {
    void addInstance(XProgramInstance instance);
    XProgramInstance getProgramInstance(long instanceIndex);
}