package com.blacklight.xmachine.fundamentals.adapter;

import com.blacklight.xmachine.fundamentals.impl.XANYEvent;
import com.google.gson.*;
import java.lang.reflect.Type;

public class XANYEventAdapter implements JsonSerializer<XANYEvent>, JsonDeserializer<XANYEvent> {
    @Override
    public JsonElement serialize(XANYEvent src, Type typeOfSrc, JsonSerializationContext context) {
        // Just store a marker string
        return new JsonPrimitive("ANY_EVENT_SINGLETON");
    }

    @Override
    public XANYEvent deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        // Always return the actual Singleton instance
        return XANYEvent.SINGLETON;
    }
}