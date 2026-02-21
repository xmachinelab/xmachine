package com.blacklight.xmachine.container;

import com.google.gson.Gson;

public abstract class AbstractRedisContainer {
    private Gson gson;

    public Gson getGson() {
        return gson;
    }

}
