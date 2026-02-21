package com.blacklight.xmachine.redis;

import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;

public class RedisManager {
    private static RedisManager instance;
    private final RedisClient redisClient;
    private final StatefulRedisConnection<String, String> connection;

    private RedisManager(String uri) {
        // Lettuce uses a single connection for most sync operations
        if (uri == null || uri.isEmpty()) {
            int localPort = 6379;
            LocalRedisServer.start(localPort);
            uri = "redis://localhost:" + localPort;
        }
        this.redisClient = RedisClient.create(uri);
        this.connection = redisClient.connect();
    }

    public static void initialize(String uri) {
        if (instance == null) {
            synchronized (RedisManager.class) {
                instance = new RedisManager(uri);
            }
        }
    }

    public static RedisManager getInstance() {
        if (instance == null) {
            initialize(null);
        }
        return instance;
    }

    public RedisCommands<String, String> getCommands() {
        return connection.sync();
    }

    public void shutdown() {
        connection.close();
        redisClient.shutdown();
    }
}