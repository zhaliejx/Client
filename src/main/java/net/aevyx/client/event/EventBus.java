package net.aevyx.client.event;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Lightweight, thread-safe EventBus.
 * Modules register listeners here; mixins post events.
 * Listeners are stored by event class to enable O(1) dispatch.
 */
public class EventBus {

    private final Map<Class<?>, List<Consumer<Object>>> listeners = new ConcurrentHashMap<>();

    /** Register a typed listener for an event class. */
    @SuppressWarnings("unchecked")
    public <T> void subscribe(Class<T> eventClass, Consumer<T> listener) {
        listeners
            .computeIfAbsent(eventClass, k -> new ArrayList<>())
            .add((Consumer<Object>) listener);
    }

    /** Dispatch an event to all registered listeners. */
    public void post(Object event) {
        List<Consumer<Object>> handlers = listeners.get(event.getClass());
        if (handlers == null) return;
        for (Consumer<Object> handler : handlers) {
            try {
                handler.accept(event);
            } catch (Exception e) {
                net.aevyx.client.AevyxClient.LOGGER
                    .error("[EventBus] Handler threw for event {}: {}", event.getClass().getSimpleName(), e.getMessage());
            }
        }
    }

    /** Remove all listeners for a specific class (used on module disable). */
    public void unsubscribeAll(Class<?> eventClass) {
        listeners.remove(eventClass);
    }

    /** Clear all listeners (e.g. on world unload). */
    public void clear() { listeners.clear(); }
}
