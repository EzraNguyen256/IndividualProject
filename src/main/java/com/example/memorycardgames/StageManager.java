package com.example.memorycardgames;

import javafx.application.Platform;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class StageManager {
    private final AppContext ctx;
    private final EventBus eb;
    private Stage primaryStage;

    public StageManager(AppContext ctx) {
        this.ctx = ctx;
        this.eb = ctx.get(EventBus.class);
    }

    public void init(Stage primaryStage) {
        this.primaryStage = primaryStage;

        eb.subscribe(Events.GameStart.class,    e -> Platform.runLater(this::showPlay));
        eb.subscribe(Events.ShowSettings.class, e -> Platform.runLater(this::showSettings));
        eb.subscribe(Events.ShowExit.class,     e -> Platform.runLater(this::showExit));
    }

    public void showSplash() {
        SplashScreen splash = new SplashScreen(ctx, primaryStage);
        primaryStage.setScene(splash.getScene());
        primaryStage.show();

        splash.preloadResources()
                .thenRun(() -> Platform.runLater(this::showMainMenu));
    }

    public void showMainMenu() {
        // primaryStage vẫn được dùng ở đây, không xài initModality
        new MainMenuView(primaryStage, ctx).show();
    }

    public void showPlay() {
        new PlayView(primaryStage, this, ctx.get(SoundManager.class)).show();
    }

    public void showSettings() {
        // Tạo một Stage mới cho cửa sổ Settings
        Stage dialog = new Stage();
        dialog.initOwner(primaryStage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Settings");

        // Giả sử SettingView có constructor (Stage, SoundManager)
        new SettingView(dialog, ctx.get(SoundManager.class)).show();
    }

    public void showExit() {
        // Dùng non-blocking popup (Alert) với owner là primaryStage
        ExitView.showNonBlocking(primaryStage);
    }
}
