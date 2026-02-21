package com.blacklight.xmachine.util;

import java.util.Map;

public interface XMachineLogger {
    void log(Map<String, Object> context, String status, String resultData, String error);
    
    void scheduleTimer(long instanceId, long actorIndex, String eventName, 
                       long delayMs, Map<String, Object> context);
}

