package com.blacklight.xmachine.container;

import com.blacklight.xmachine.fundamentals.XObject;

import java.util.Map;

public interface IIndexContainer {
    void addIndex(String redisKey, char memberLetter, XObject val);

    void addBatch(String redisKey, char memberLetter, Map<Long, XObject> objectMap);

    XObject getXObject(String redisKey, char memberLetter, long id);
}