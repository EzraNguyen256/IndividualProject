package com.example.memorycardgames;

public enum BackgroundMusic {
    TRACK1("/sounds/bg1.mp3"),
    TRACK2("/sounds/bg2.mp3"),
    TRACK3("/sounds/bg3.mp3");

    private final String path;

    BackgroundMusic(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }

    /** Trả về track kế tiếp, quay về đầu nếu đến cuối danh sách */
    public BackgroundMusic next() {
        BackgroundMusic[] vals = BackgroundMusic.values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
