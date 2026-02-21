package com.blacklight.xmachine.container;

import com.blacklight.xmachine.redis.RedisManager;
import com.google.gson.reflect.TypeToken;
import java.util.*;

@RedisContainer
public class RedisEventIndexContainer extends AbstractRedisContainer implements IEventIndexContainer {
    private static final String H_NAMES = "wf:ev:names";
    private static final String H_TRANS = "wf:ev:trans";
    private static final String H_PROGS_NAME = "wf:ev:progs:name";
    private static final String H_PROGS_ID = "wf:ev:progs:id";

    @Override
    public void addEventForEventName(String eventName, Long eventIndex) {
        List<Long> list = getEventList(eventName);
        if (list == null) {
            list = new ArrayList<>();
            if (!eventName.equals("*")) list.add(-1L); // Mapping XANYEvent
        }
        if (!list.contains(eventIndex)) list.add(eventIndex);
        save(H_NAMES, eventName, list);
    }

    @Override
    public void addTransitionForEvent(long eventIndex, long transitionIndex) {
        List<Long> list = getTransitionList(eventIndex);
        if (list == null) list = new ArrayList<>();
        if (!list.contains(transitionIndex)) list.add(transitionIndex);
        save(H_TRANS, String.valueOf(eventIndex), list);
    }

    @Override
    public void addProgramForEvent(String eventName, long programIndex) {
        Set<Long> set = getProgramList(eventName);
        set.add(programIndex);
        save(H_PROGS_NAME, eventName, set);
    }

    @Override
    public void addProgramForEventIndex(Long eventIndex, long programIndex) {
        Set<Long> set = getProgramList(eventIndex);
        set.add(programIndex);
        save(H_PROGS_ID, String.valueOf(eventIndex), set);
    }

    @Override
    public List<Long> getEventList(String eventName) {
        String data = RedisManager.getInstance().getCommands().hget(H_NAMES, eventName);
        return data == null ? null : getGson().fromJson(data, new TypeToken<List<Long>>(){}.getType());
    }

    @Override
    public List<Long> getTransitionList(long eventIndex) {
        String data = RedisManager.getInstance().getCommands().hget(H_TRANS, String.valueOf(eventIndex));
        return data == null ? null : getGson().fromJson(data, new TypeToken<List<Long>>(){}.getType());
    }

    @Override
    public Set<Long> getProgramList(String eventName) {
        String data = RedisManager.getInstance().getCommands().hget(H_PROGS_NAME, eventName);
        return data == null ? new LinkedHashSet<>() : getGson().fromJson(data, new TypeToken<Set<Long>>(){}.getType());
    }

    @Override
    public Set<Long> getProgramList(Long eventIndex) {
        String data = RedisManager.getInstance().getCommands().hget(H_PROGS_ID, String.valueOf(eventIndex));
        return data == null ? new LinkedHashSet<>() : getGson().fromJson(data, new TypeToken<Set<Long>>(){}.getType());
    }

    private void save(String key, String field, Object val) {
        RedisManager.getInstance().getCommands().hset(key, field, getGson().toJson(val));
    }
}