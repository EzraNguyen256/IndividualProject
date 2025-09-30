package com.example.memorycardgames;

import javafx.beans.property.*;
import javafx.scene.paint.Color;

import java.util.prefs.Preferences;

public class GameConfig {
    private static final GameConfig INSTANCE = new GameConfig();
    public static GameConfig getInstance() { return INSTANCE; }

    // Properties để binding / listen
    private final IntegerProperty rows = new SimpleIntegerProperty(4);
    private final IntegerProperty cols = new SimpleIntegerProperty(4);
    private final ObjectProperty<Color> boardColor = new SimpleObjectProperty<>(Color.LIGHTGRAY);
    private final DoubleProperty volume = new SimpleDoubleProperty(0.5);
    private final BooleanProperty musicOn = new SimpleBooleanProperty(true);
    private final StringProperty difficulty = new SimpleStringProperty("Medium");

    private final Preferences prefs = Preferences.userNodeForPackage(GameConfig.class);

    private GameConfig() {}

    // --- getters / setters / properties ---
    public int getRows() { return rows.get(); }
    public void setRows(int r) { rows.set(r); }
    public IntegerProperty rowsProperty(){ return rows; }

    public int getCols() { return cols.get(); }
    public void setCols(int c) { cols.set(c); }
    public IntegerProperty colsProperty(){ return cols; }

    public Color getBoardColor() { return boardColor.get(); }
    public void setBoardColor(Color c) { boardColor.set(c); }
    public ObjectProperty<Color> boardColorProperty(){ return boardColor; }

    public double getVolume(){ return volume.get(); }
    public void setVolume(double v){ volume.set(v); }
    public DoubleProperty volumeProperty(){ return volume; }

    public boolean isMusicOn(){ return musicOn.get(); }
    public void setMusicOn(boolean on){ musicOn.set(on); }
    public BooleanProperty musicOnProperty(){ return musicOn; }

    public String getDifficulty(){ return difficulty.get(); }
    public void setDifficulty(String diff){
        if (diff == null) return;
        difficulty.set(diff);
        applyDifficulty(diff);
    }
    public StringProperty difficultyProperty(){ return difficulty; }

    // Map difficulty -> rows/cols
    private void applyDifficulty(String diff) {
        String d = diff.trim().toLowerCase();
        switch (d) {
            case "easy":
                setRows(2);
                setCols(2);
                break;
            case "medium":
                setRows(4);
                setCols(4);
                break;
            case "hard":
                setRows(6);
                setCols(6);
                break;
            default:
                // fallback
                setRows(4);
                setCols(4);
                break;
        }
    }

    // Preferences IO
    public void loadPreferences() {
        // load difficulty first (so rows/cols can be derived)
        String diff = prefs.get("difficulty", getDifficulty());
        setDifficulty(diff);

        // then load numeric overrides if exist
        setRows(prefs.getInt("rows", getRows()));
        setCols(prefs.getInt("cols", getCols()));
        setMusicOn(prefs.getBoolean("musicOn", isMusicOn()));
        setVolume(prefs.getDouble("volume", getVolume()));

        String hex = prefs.get("boardColor", null);
        if (hex != null) {
            try { setBoardColor(Color.web(hex)); } catch (Exception ignored) {}
        }
    }

    public void savePreferences() {
        prefs.put("difficulty", getDifficulty());
        prefs.putInt("rows", getRows());
        prefs.putInt("cols", getCols());
        prefs.putBoolean("musicOn", isMusicOn());
        prefs.putDouble("volume", getVolume());
        prefs.put("boardColor", toHex(getBoardColor()));
    }

    private String toHex(Color c) {
        return String.format("#%02X%02X%02X",
                (int) (c.getRed()   * 255),
                (int) (c.getGreen() * 255),
                (int) (c.getBlue()  * 255)
        );
    }
}
