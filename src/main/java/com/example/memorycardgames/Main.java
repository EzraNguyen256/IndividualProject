package com.example.memorycardgames;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.Random;

public class Main extends Application {
    private AppContext ctx;
    private StageManager stageManager;

    @Override
    public void init() {
        // 1) Lấy hoặc tạo AppContext (singleton)
        ctx = AppContext.getInstance();

        // 2) Khởi tạo config, sound manager, event bus
        GameConfig config = GameConfig.getInstance();
        config.loadPreferences(); // nếu có persist

        SoundManager sm = new SoundManager(config);
        EventBus eb = new EventBus();

        // 3) Đăng ký service vào context
        ctx.register(GameConfig.class, config);
        ctx.register(SoundManager.class, sm);
        ctx.register(EventBus.class, eb);

        // 4) Lưu context tĩnh để các view khác truy cập
        AppContextHolder.set(ctx);

        // 5) Tạo StageManager (không init stage ở đây)
        stageManager = new StageManager(ctx);
    }

    @Override
    public void start(Stage primaryStage) {
        // 1) Init StageManager với primaryStage (đăng ký event handlers)
        stageManager.init(primaryStage);

        // 2) Hiển thị SplashScreen
        SplashScreen splash = new SplashScreen(ctx, primaryStage);
        primaryStage.setScene(splash.getScene());
        primaryStage.show();

        // 3) Preload tài nguyên (async). Sau khi hoàn tất: chọn ngẫu nhiên 1 track, thiết lập và phát
        splash.preloadResources()
                .thenRun(() -> Platform.runLater(() -> {
                    try {
                        GameConfig config = ctx.get(GameConfig.class);
                        SoundManager sm = ctx.get(SoundManager.class);

                        // Chọn ngẫu nhiên 1 trong các BackgroundMusic
                        BackgroundMusic[] arr = BackgroundMusic.values();
                        BackgroundMusic chosen = arr[new Random().nextInt(arr.length)];
                        sm.setBackground(chosen);

                        // Áp dụng config (volume / musicOn) để bind và đảm bảo trạng thái đúng
                        sm.applyConfig(config);

                        // Phát nếu bật nhạc
                        if (config.isMusicOn()) {
                            sm.playBackground();
                        }

                        // Chuyển sang Main Menu
                        stageManager.showMainMenu();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        // Nếu gặp lỗi, vẫn cố show main menu để không block UI
                        stageManager.showMainMenu();
                    }
                }));
    }

    @Override
    public void stop() {
        // Dừng nhạc nền & lưu cấu hình
        try {
            if (ctx != null) {
                SoundManager sm = ctx.get(SoundManager.class);
                if (sm != null) sm.stopBackground();

                GameConfig cfg = ctx.get(GameConfig.class);
                if (cfg != null) cfg.savePreferences();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
