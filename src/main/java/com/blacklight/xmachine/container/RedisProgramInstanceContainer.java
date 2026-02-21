package com.blacklight.xmachine.container;

import com.blacklight.xmachine.instance.XProgramInstance;
import com.blacklight.xmachine.redis.RedisManager;

@RedisContainer
public class RedisProgramInstanceContainer extends AbstractRedisContainer implements IProgramInstanceContainer {

    private static final String REDIS_HASH_KEY = "wf:registry:instances";

    @Override
    public void addInstance(XProgramInstance instance) {
        // Convert the object to JSON and store it in the Redis Hash
        String json = getGson().toJson(instance);
        RedisManager.getInstance().getCommands().hset(
            REDIS_HASH_KEY, 
            String.valueOf(instance.getXMachineIndex()), 
            json
        );
    }

    @Override
    public XProgramInstance getProgramInstance(long instanceIndex) {
        // Retrieve JSON from Redis and convert back to Object
        String json = RedisManager.getInstance().getCommands().hget(
            REDIS_HASH_KEY, 
            String.valueOf(instanceIndex)
        );
        
        if (json == null) return null;
        return getGson().fromJson(json, XProgramInstance.class);
    }
}