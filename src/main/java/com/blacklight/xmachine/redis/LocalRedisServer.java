package com.blacklight.xmachine.redis;

import redis.embedded.RedisServer;
import java.io.IOException;

public class LocalRedisServer {
    private static RedisServer redisServer;

    public static void start(int port) {
        try {
            redisServer = new RedisServer(port);
            redisServer.start();
            System.out.println("Embedded Redis started on port: " + port);
        } catch (Exception e) {
            System.err.println("Could not start embedded Redis: " + e.getMessage());
        }
    }

    public static void stop() throws IOException {
        if (redisServer != null) {
            redisServer.stop();
        }
    }
}