package com.blacklight.xmachine.delegator;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TypeDelegator {
    // Maps a Base Class to a specific Implementation/Subclass
    private static final Map<Class<?>, Class<?>> delegates = new ConcurrentHashMap<>();

    /**
     * The App calls this at startup to register a custom version of a library class.
     */
    public static <T> void register(Class<T> baseClass, Class<? extends T> delegateClass) {
        delegates.put(baseClass, delegateClass);
    }

    /**
     * Returns an instance of either the delegate (if registered) or the base class.
     */
    @SuppressWarnings("unchecked")
    public static <T> T getDelegateInstance(Class<T> baseClass) {
        Class<?> targetClass = delegates.getOrDefault(baseClass, baseClass);
        try {
            // Find the constructor and create the instance
            return (T) targetClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("TypeDelegator failed to instantiate: " + targetClass.getName(), e);
        }
    }
}