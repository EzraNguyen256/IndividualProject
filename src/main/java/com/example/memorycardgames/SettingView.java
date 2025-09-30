package com.example.memorycardgames;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;

public class SettingView {
    private final Stage dialog;
    private final SoundManager sm;
    private final GameConfig config = GameConfig.getInstance();
    private Scene scene;
    private MediaPlayer bgPlayer;

    public SettingView(Stage owner, SoundManager sm) {
        this.sm = sm;

        // 1) Khởi tạo Stage modal
        dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Settings");

        createScene();
    }

    private void createScene() {
        // 2) Root StackPane để xếp layer
        StackPane root = new StackPane();
        root.setPrefSize(800, 600);

        // 3) Video background (mp4) hoặc fallback gradient
        URL vidUrl = getClass().getResource("/videos/bg.mp4");
        if (vidUrl != null) {
            bgPlayer = new MediaPlayer(new Media(vidUrl.toExternalForm()));
            bgPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            bgPlayer.setMute(true);
            bgPlayer.play();

            MediaView mediaView = new MediaView(bgPlayer);
            mediaView.setPreserveRatio(false);
            mediaView.fitWidthProperty().bind(root.widthProperty());
            mediaView.fitHeightProperty().bind(root.heightProperty());
            root.getChildren().add(mediaView);

        } else {
            Rectangle gradientBg = new Rectangle(800, 600,
                    new LinearGradient(
                            0, 0, 0, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                            new Stop(0, Color.DARKSLATEBLUE),
                            new Stop(1, Color.BLACK)
                    )
            );
            root.getChildren().add(gradientBg);
            System.err.println("WARNING: /videos/bg.mp4 not found, using gradient.");
        }

        // 4) Overlay tối để chữ + control nổi bật
        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());
        overlay.setFill(new LinearGradient(
                0, 0, 0, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(0, 0, 0, 0.2)),
                new Stop(1, Color.rgb(0, 0, 0, 0.7))
        ));
        root.getChildren().add(overlay);

        // 5) Title
        Label title = new Label("⚙ Settings");
        title.getStyleClass().add("menu-title");
        title.setEffect(new DropShadow(15, Color.BLACK));

        // 6) Difficulty ComboBox
        ComboBox<String> diff = new ComboBox<>();
        diff.getItems().addAll("Easy", "Medium", "Hard");
        diff.setValue(config.getDifficulty());
        diff.setOnAction(e -> config.setDifficulty(diff.getValue()));

        // 7) Board color picker
        ColorPicker picker = new ColorPicker(config.getBoardColor());
        picker.setTooltip(new Tooltip("Chọn màu nền bàn chơi"));
        picker.setOnAction(e -> config.setBoardColor(picker.getValue()));

        // 8) Music on/off
        CheckBox music = new CheckBox("Music On");
        music.setSelected(config.isMusicOn());
        music.setOnAction(e -> {
            config.setMusicOn(music.isSelected());
            sm.applyConfig(config);
        });

        // 9) Volume slider + label
        Slider vol = new Slider(0, 1, config.getVolume());
        vol.setShowTickMarks(true);
        vol.setShowTickLabels(true);
        vol.setMajorTickUnit(0.25);
        Label volLabel = new Label(String.format("%.0f%%", vol.getValue() * 100));
        vol.valueProperty().addListener((obs, oldV, newV) -> {
            config.setVolume(newV.doubleValue());
            volLabel.setText(String.format("%.0f%%", newV.doubleValue() * 100));
            sm.applyConfig(config);
        });
        HBox volBox = new HBox(10, vol, volLabel);
        volBox.setAlignment(Pos.CENTER_LEFT);

        // 10) Xếp GridPane
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);
        grid.addRow(0, new Label("Difficulty:"), diff);
        grid.addRow(1, new Label("Board Color:"), picker);
        grid.addRow(2, new Label("Music:"), music);
        grid.addRow(3, new Label("Volume:"), volBox);
        grid.setAlignment(Pos.CENTER);
        grid.getStyleClass().add("settings-grid");

        // 11) Back button
        Button back = new Button("⬅ Back");
        back.getStyleClass().add("menu-button");
        back.setOnAction(e -> {
            sm.play(SoundManager.SoundEffect.CLICK);
            dialog.close();                    // đóng dialog
            if (bgPlayer != null) {
                bgPlayer.stop();
                bgPlayer.dispose();
            }
        });
        // hover scale
        ScaleTransition stEnter = new ScaleTransition(Duration.millis(200), back);
        stEnter.setToX(1.1); stEnter.setToY(1.1);
        ScaleTransition stExit = new ScaleTransition(Duration.millis(200), back);
        stExit.setToX(1); stExit.setToY(1);
        back.setOnMouseEntered(e -> stEnter.playFromStart());
        back.setOnMouseExited(e  -> stExit.playFromStart());

        // 12) Chồng VBox lên trên cùng
        VBox container = new VBox(20, title, grid, back);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(20));
        root.getChildren().add(container);

        // 13) Scene + CSS
        scene = new Scene(root);
        URL cssUrl = getClass().getResource("/styles/main.css");
        if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());

        // 14) Fade-in khi mở
        FadeTransition fadeIn = new FadeTransition(Duration.millis(600), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    public void show() {
        dialog.setScene(scene);
        dialog.showAndWait();    // modal, block until close()
    }
}
