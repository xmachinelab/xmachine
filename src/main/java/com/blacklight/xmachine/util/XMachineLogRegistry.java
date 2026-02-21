package com.blacklight.xmachine.util;

public class XMachineLogRegistry {
    private static XMachineLogger logger;

    public static void setLogger(XMachineLogger loggerImpl) {
        logger = loggerImpl;
    }

    public static XMachineLogger getLogger() {
        return logger;
    }
}