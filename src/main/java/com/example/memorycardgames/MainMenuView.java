package com.example.memorycardgames;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.util.Duration;

import java.net.URL;

public class MainMenuView {
    private final Stage stage;
    private final AppContext ctx;
    private final SoundManager sm;
    private final EventBus eb;

    private Scene scene;
    private MediaPlayer bgPlayer;


    public MainMenuView(Stage stage, AppContext ctx) {
        this.stage = stage;
        this.ctx   = ctx;
        this.sm    = ctx.get(SoundManager.class);
        this.eb    = ctx.get(EventBus.class);
        createScene();
    }

    private void createScene() {
        // Root container stacking background, overlay, and UI
        StackPane root = new StackPane();
        root.setPrefSize(800, 600);

        // 1) Background video
        URL videoUrl = getClass().getResource("/videos/bg.mp4");
        if (videoUrl != null) {
            Media media = new Media(videoUrl.toExternalForm());
            bgPlayer = new MediaPlayer(media);
            bgPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            bgPlayer.setMute(true);
            bgPlayer.play();

            MediaView mediaView = new MediaView(bgPlayer);
            // Make video fill pane
            mediaView.setPreserveRatio(false);
            mediaView.fitWidthProperty().bind(root.widthProperty());
            mediaView.fitHeightProperty().bind(root.heightProperty());

            root.getChildren().add(mediaView);
        } else {
            // Fallback solid gradient
            Rectangle fallback = new Rectangle(800, 600,
                    new javafx.scene.paint.LinearGradient(
                            0, 0, 0, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                            new javafx.scene.paint.Stop(0, Color.DARKSLATEBLUE),
                            new javafx.scene.paint.Stop(1, Color.BLACK)
                    )
            );
            root.getChildren().add(fallback);
            System.err.println("WARNING: /videos/bg.mp4 not found — using gradient background");
        }

        // 2) Semi-transparent overlay for contrast
        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());
        overlay.setFill(new javafx.scene.paint.LinearGradient(
                0, 0, 0, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.rgb(0, 0, 0, 0.2)),
                new javafx.scene.paint.Stop(1, Color.rgb(0, 0, 0, 0.7))
        ));
        root.getChildren().add(overlay);

        // 3) Title label
        Label title = new Label("🎮 Memory Card Game");
        title.getStyleClass().add("menu-title");
        title.setEffect(new DropShadow(20, Color.BLACK));

        // 4) Buttons
        Button playBtn     = makeButton("▶ Play",     () -> eb.publish(new Events.GameStart()));
        Button settingsBtn = makeButton("⚙ Settings", () -> eb.publish(new Events.ShowSettings()));
        Button exitBtn     = makeButton("❌ Exit",     () -> eb.publish(new Events.ShowExit()));

        // 5) VBox chứa title + buttons
        VBox menuBox = new VBox(20, title, playBtn, settingsBtn, exitBtn);
        menuBox.setAlignment(Pos.CENTER);
        root.getChildren().add(menuBox);

        // 6) Scene & CSS
        scene = new Scene(root);
        URL cssUrl = getClass().getResource("/styles/main.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        // 7) Fade-in effect
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    private Button makeButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("menu-button");

        btn.setOnAction(e -> {
            sm.play(SoundManager.SoundEffect.CLICK);
            action.run();
        });

        // Hover scale animation
        ScaleTransition stEnter = new ScaleTransition(Duration.millis(200), btn);
        stEnter.setToX(1.1);
        stEnter.setToY(1.1);

        ScaleTransition stExit = new ScaleTransition(Duration.millis(200), btn);
        stExit.setToX(1.0);
        stExit.setToY(1.0);

        btn.setOnMouseEntered(e -> stEnter.playFromStart());
        btn.setOnMouseExited(e  -> stExit.playFromStart());

        return btn;
    }

    public void show() {
        stage.setTitle("Main Menu");
        stage.setScene(scene);

        if (!stage.isShowing()) {
            stage.show();
        }

    }

    public void close() {
        if (bgPlayer != null) {
            bgPlayer.stop();
            bgPlayer.dispose();
        }
    }
}
