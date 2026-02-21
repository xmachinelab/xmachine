package com.blacklight.xmachine.container;

import com.blacklight.xmachine.fundamentals.XObject;
import com.blacklight.xmachine.fundamentals.adapter.XANYEventAdapter;
import com.blacklight.xmachine.fundamentals.impl.*;
import com.blacklight.xmachine.delegator.TypeDelegator;
import com.blacklight.xmachine.instance.XProgramInstance;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.typeadapters.RuntimeTypeAdapterFactory;
import org.reflections.Reflections;

import java.lang.reflect.Field;
import java.util.*;

public class RedisContainerRegistry {

    private static RedisContainerRegistry instance;
    private final Map<Class<?>, Object> cache = new HashMap<>();

    private final List<Class<?>> additionalTypes = new ArrayList<>();

    public static RedisContainerRegistry getInstance() {
        // Double-checked locking to ensure thread safety and lazy loading
        if (instance == null) {
            synchronized (RedisContainerRegistry.class) {
                if (instance == null) {
                    instance = TypeDelegator.getDelegateInstance(RedisContainerRegistry.class);
                    instance.setup("com.blacklight.xmachine.container"); // Scan this package for @Repository classes
                }
            }
        }
        return instance;
    }

    /**
     * Scans and initializes all repositories immediately.
     */
    public void setup(String packageName) {
        Reflections reflections = new Reflections(packageName);
        // 1. Find only classes annotated with @Repository
        Set<Class<?>> containerClasses = reflections.getTypesAnnotatedWith(RedisContainer.class);

        for (Class<?> clazz : containerClasses) {
            try {
                // 2. Instantiate using the default constructor
                Object containerInstance = clazz.getDeclaredConstructor().newInstance();

                // 3. Inject Jdbi into the private field in AbstractRepository
                Field field = AbstractRedisContainer.class.getDeclaredField("gson");
                field.setAccessible(true);
                field.set(containerInstance, getGson());

                cache.put(clazz, containerInstance);
                System.out.println("Registry: Initialized and Injected " + clazz.getSimpleName());
            } catch (Exception e) {
                throw new RuntimeException("Registry Critical Failure: Could not initialize " + clazz.getName(), e);
            }
        }
    }

    private Gson getGson() {
        RuntimeTypeAdapterFactory<XObject> typeFactory = RuntimeTypeAdapterFactory
                .of(XObject.class, "type") // "type" will be a field in your Redis JSON
                .registerSubtype(XStateImpl.class, "State")
                .registerSubtype(XStartState.class, "StartState")
                .registerSubtype(XFinalState.class, "FinalState")
                .registerSubtype(XEventImpl.class, "Event")
                .registerSubtype(XANYEvent.class, "AnyEvent")
                .registerSubtype(XTransitionImpl.class, "Transition")
                .registerSubtype(XProgramImpl.class, "Program")
                .registerSubtype(XProgramInstance.class, "Instance")
                .registerSubtype(XActionImpl.class, "Action");

        getAdditionalTypes().forEach(clazz -> typeFactory.registerSubtype(clazz, clazz.getSimpleName()));

        // 2. Build Gson with the factory and transient support
        return new GsonBuilder()
                .registerTypeAdapterFactory(typeFactory)
                .registerTypeAdapter(XANYEvent.class, new XANYEventAdapter())
                .excludeFieldsWithModifiers(java.lang.reflect.Modifier.TRANSIENT)
                .create();
    }


    public List<Class<? extends XObject>> getAdditionalTypes() {
        return List.of();
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Class<T> type) {
        T repo = (T) cache.get(type);
        if (repo == null) {
            throw new RuntimeException("Repository not found: " + type.getSimpleName() +
                    ". Ensure it is annotated with @Repository and included in the scan package.");
        }
        return repo;
    }
}