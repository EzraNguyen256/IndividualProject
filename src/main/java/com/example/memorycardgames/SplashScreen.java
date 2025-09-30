package com.example.memorycardgames;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.concurrent.CompletableFuture;

public class SplashScreen {
    private final Scene scene;
    private final AppContext ctx;
    private final Stage stage;

    public SplashScreen(AppContext ctx, Stage stage) {
        this.ctx = ctx;
        this.stage = stage;

        ProgressBar bar = new ProgressBar();
        bar.setPrefWidth(300);

        VBox root = new VBox(20, new Label("Loading resources..."), bar);
        root.setAlignment(Pos.CENTER);

        scene = new Scene(root, 800, 600);
    }

    public Scene getScene() {
        return scene;
    }

    /** Giả lập preload resources để show progress, trả về CompletableFuture */
    public CompletableFuture<Void> preloadResources() {
        return CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(1000); // giả lập delay load tài nguyên
            } catch (InterruptedException ignored) {}
        });
    }
}
