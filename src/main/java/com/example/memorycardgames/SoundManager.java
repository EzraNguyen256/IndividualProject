package com.example.memorycardgames;

import javafx.beans.binding.Bindings;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

public class SoundManager {

    private final Map<SoundEffect, AudioClip> clips = new EnumMap<>(SoundEffect.class);
    private final Map<BackgroundMusic, MediaPlayer> bgPlayers = new EnumMap<>(BackgroundMusic.class);
    private BackgroundMusic currentBg;
    private GameConfig config;

    public SoundManager(GameConfig config) {
        this.config = config;

        // Load sound effects
        for (SoundEffect ef : SoundEffect.values()) {
            AudioClip ac = createClip(ef.getPath());
            if (ac != null) clips.put(ef, ac);
        }

        // Load background music (không play ngay)
        for (BackgroundMusic bg : BackgroundMusic.values()) {
            MediaPlayer mp = createBackgroundPlayer(bg.getPath());
            if (mp != null) {
                mp.setCycleCount(MediaPlayer.INDEFINITE);
                bgPlayers.put(bg, mp);
            }
        }

        // Chọn ngẫu nhiên 1 track
        BackgroundMusic[] allBg = BackgroundMusic.values();
        currentBg = allBg[new Random().nextInt(allBg.length)];

        // Chỉ play track hiện tại nếu music bật
        if (config.isMusicOn()) playBackground();

        // Apply volume binding cho track hiện tại
        applyConfig(config);
    }

    private MediaPlayer createBackgroundPlayer(String path) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) throw new IllegalArgumentException("Không tìm thấy: " + path);
            return new MediaPlayer(new Media(url.toExternalForm()));
        } catch (Exception e) {
            System.err.println("Lỗi load background: " + e.getMessage());
            return null;
        }
    }

    private AudioClip createClip(String path) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) throw new IllegalArgumentException("Không tìm thấy: " + path);
            return new AudioClip(url.toExternalForm());
        } catch (Exception e) {
            System.err.println("Lỗi load clip: " + e.getMessage());
            return null;
        }
    }

    public void play(SoundEffect se) {
        AudioClip ac = clips.get(se);
        if (ac != null) {
            ac.stop();
            ac.setVolume(config.getVolume());
            ac.play();
        }
    }

    public void playBackground() {
        MediaPlayer mp = bgPlayers.get(currentBg);
        if (mp != null) mp.play();
    }

    public void stopBackground() {
        MediaPlayer mp = bgPlayers.get(currentBg);
        if (mp != null) mp.stop();
    }

    public void nextBackground() {
        MediaPlayer old = bgPlayers.get(currentBg);
        if (old != null) old.pause();

        currentBg = currentBg.next();
        MediaPlayer next = bgPlayers.get(currentBg);
        if (next != null) next.play();
    }

    public void setBackground(BackgroundMusic bg) {
        MediaPlayer old = bgPlayers.get(currentBg);
        if (old != null) old.pause();

        currentBg = bg;
        MediaPlayer now = bgPlayers.get(currentBg);
        if (now != null) now.play();
    }

    public void applyConfig(GameConfig config) {
        this.config = config;

        MediaPlayer mp = bgPlayers.get(currentBg);
        if (mp != null) {
            mp.volumeProperty().unbind();
            mp.volumeProperty().bind(
                    Bindings.when(config.musicOnProperty())
                            .then(config.volumeProperty())
                            .otherwise(0.0)
            );

            if (config.isMusicOn()) mp.play();
            else mp.pause();
        }
    }

    public enum SoundEffect {
        CLICK("/sounds/click.mp3"),
        WIN("/sounds/win.mp3"),
        LOSE("/sounds/lose.mp3");

        private final String path;
        SoundEffect(String p) { path = p; }
        public String getPath() { return path; }
    }
}
