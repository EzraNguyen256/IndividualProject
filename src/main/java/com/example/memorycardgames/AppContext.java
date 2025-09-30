package com.example.memorycardgames;

import java.util.HashMap;
import java.util.Map;

public class AppContext {

    private static AppContext instance; // singleton

    private final Map<Class<?>, Object> services = new HashMap<>();

    private AppContext() {
        // private constructor
    }

    public static AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    /** Đăng ký service vào context */
    public <T> void register(Class<T> clazz, T service) {
        services.put(clazz, service);
    }

    /** Lấy service từ context */
    @SuppressWarnings("unchecked")
    public <T> T get(Class<T> clazz) {
        return (T) services.get(clazz);
    }
}
