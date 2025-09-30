package com.example.memorycardgames.config;

public class StringManager {
    public enum Tag {
        BACK, THEME, DIFFICULTY, SOUND, VOLUME
    }

    /**
     * Chuyển Tag thành chuỗi key để ghi file, ví dụ:
     * Tag.BACK     → "back"
     * Tag.THEME    → "theme"
     */
    public static String getTag(Tag tag) {
        return tag.name().toLowerCase();
    }
}
