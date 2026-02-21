package com.blacklight.xmachine.container;

import com.blacklight.xmachine.fundamentals.XObject;
import com.blacklight.xmachine.redis.RedisManager;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@RedisContainer
public class RedisIndexContainer extends AbstractRedisContainer implements IIndexContainer {

    @Override
    public void addIndex(String redisKey, char memberLetter, XObject val) {
        String json = getGson().toJson(val, XObject.class);
        String field = getField(memberLetter, val.getXMachineIndex());

        // Focused logging for the specific large ID
        if (val.getXMachineIndex() == 10000001000000L) {
            Logger.getAnonymousLogger().info("Adding to Redis: " + redisKey + " -> " + field + " = " + json);
        }

        RedisManager.getInstance().getCommands().hset(redisKey, field, json);
    }

    @Override
    public void addBatch(String redisKey, char memberLetter, Map<Long, XObject> objectMap) {
        if (objectMap == null || objectMap.isEmpty()) return;

        Map<String, String> batch = new HashMap<>();
        objectMap.forEach((id, val) -> {
            batch.put(getField(memberLetter, id), getGson().toJson(val, XObject.class));
        });

        // High-performance bulk insert
        RedisManager.getInstance().getCommands().hset(redisKey, batch);
    }

    @Override
    public XObject getXObject(String redisKey, char memberLetter, long id) {
        String field = getField(memberLetter, id);
        String json = RedisManager.getInstance().getCommands().hget(redisKey, field);

        if (json == null) return null;

        // Gson's polymorphic factory handles the dynamic type inside the JSON string
        return getGson().fromJson(json, XObject.class);
    }

    private String getField(char memberLetter, long id) {
        return memberLetter + ":" + id;
    }
}