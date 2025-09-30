package com.example.memorycardgames;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Simple EventBus để subscribe/publish event
 */
public class EventBus {
    // Thread-safe map & list
    private final Map<Class<?>, List<Consumer<?>>> listeners = new ConcurrentHashMap<>();

    /** Đăng ký listener cho event type */
    public <T> void subscribe(Class<T> type, Consumer<T> listener) {
        listeners.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>()).add(listener);
    }

    /** Hủy đăng ký listener (optional) */
    public <T> void unsubscribe(Class<T> type, Consumer<T> listener) {
        List<Consumer<?>> list = listeners.get(type);
        if (list != null) {
            list.remove(listener);
        }
    }

    /** Gửi event tới tất cả listener */
    @SuppressWarnings("unchecked")
    public <T> void publish(T event) {
        List<Consumer<?>> list = listeners.get(event.getClass());
        if (list != null && !list.isEmpty()) {
            for (Consumer<?> c : list) {
                try {
                    ((Consumer<T>) c).accept(event);
                } catch (Exception ex) {
                    System.err.println("Error handling event: " + ex.getMessage());
                }
            }
        } else {
            // Optional: log nếu không có listener
            // System.out.println("No listener for event: " + event.getClass().getSimpleName());
        }
    }
}
