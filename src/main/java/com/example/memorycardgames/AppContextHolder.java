package com.example.memorycardgames;

public class AppContextHolder {

    private static AppContext ctx;

    public static void set(AppContext context) {
        ctx = context;
    }

    public static AppContext get() {
        if (ctx == null) {
            throw new IllegalStateException("AppContextHolder chưa được khởi tạo. Hãy gọi AppContextHolder.set(...) trong Main.init()");
        }
        return ctx;
    }
}
