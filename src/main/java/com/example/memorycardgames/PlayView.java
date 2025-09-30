package com.example.memorycardgames;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.util.*;

import static java.awt.image.ImageObserver.HEIGHT;
import static java.awt.image.ImageObserver.WIDTH;
import static javafx.util.Duration.ZERO;
import static javafx.util.Duration.millis;

public class PlayView {
    private final Stage stage;
    private final StageManager stageManager;
    private final SoundManager sm;
    private final GameConfig config = GameConfig.getInstance();

    // game state
    private int moves, matches, totalPairs;
    private StackPane firstCard, secondCard;
    private boolean lock;

    // UI
    private Label movesLabel;
    private GridPane board;
    private StackPane root;
    private Scene scene;

    // background video
    private MediaPlayer bgPlayer;

    // timings
    private static final Duration REVEAL_DELAY = millis(700);

    // icons
    private static final List<String> ICON_POOL = Arrays.asList(
            "🐶","🐱","🐵","🦊","🐸","🦁","🐼","🐯",
            "🐷","🐹","🦄","🐨","🐰","🐻","🐔","🐧",
            "🐤","🦉","🐢","🐙","🦋","🐝","🐞",
            "🍎","🍊","🍓","🍉","🍍","🍒","🥝","🍇"
    );

    public PlayView(Stage stage, StageManager stageManager, SoundManager sm) {
        this.stage        = stage;
        this.stageManager = stageManager;
        this.sm           = sm;

        createScene();

        // Khi rows/cols/difficulty thay đổi => reset
        config.rowsProperty().addListener((o,a,b) -> Platform.runLater(this::resetBoard));
        config.colsProperty().addListener((o,a,b) -> Platform.runLater(this::resetBoard));
        config.difficultyProperty().addListener((o,a,b) -> Platform.runLater(this::resetBoard));
    }



    private void createScene() {
        root = new StackPane();
        root.setPrefSize(800, 600);

        // 1) Video background
        URL vid = getClass().getResource("/videos/play-bg.mp4");
        if (vid != null) {
            bgPlayer = new MediaPlayer(new Media(vid.toExternalForm()));
            bgPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            bgPlayer.setMute(true);
            bgPlayer.play();
            MediaView mv = new MediaView(bgPlayer);
            mv.setPreserveRatio(false);
            mv.fitWidthProperty().bind(root.widthProperty());
            mv.fitHeightProperty().bind(root.heightProperty());
            root.getChildren().add(mv);
        }

        // 2) Overlay
        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());
        overlay.setFill(new LinearGradient(
                0,0,0,1,true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(0,0,0,0.2)),
                new Stop(1, Color.rgb(0,0,0,0.7))
        ));
        root.getChildren().add(overlay);

        Media media = new Media(getClass()
                .getResource("/videos/bg.mp4")
                .toExternalForm());
        MediaPlayer player = new MediaPlayer(media);
        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.setAutoPlay(true);

// 2) Tạo MediaView và cache nếu cần
        MediaView mv = new MediaView(player);
        mv.setFitWidth(WIDTH);
        mv.setFitHeight(HEIGHT);
        mv.setPreserveRatio(false);
        mv.setSmooth(true);
        mv.setCache(true);

        // 3) Content
        BorderPane content = new BorderPane();
        content.setPadding(new Insets(10));
        content.getStyleClass().add("play-root");

        // Top
        // 1) Tạo Text neon
        Text neonName = new Text("Đạt");
        neonName.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 42));
// Fill bằng radial gradient từ hồng sang cam
        neonName.setFill(new RadialGradient(
                0, 0,
                0.5, 0.5,
                0.5, true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ff5f6d")),
                new Stop(1, Color.web("#ffc371"))
        ));
// Stroke ngoài màu xanh neon
        neonName.setStroke(Color.web("#00ffe1"));
        neonName.setStrokeWidth(2);

// 2) Xây dựng hiệu ứng glow + drop shadow
        DropShadow ds1 = new DropShadow(20, Color.web("#00ffe1", 0.8));
        DropShadow ds2 = new DropShadow(40, Color.web("#00a8ff", 0.6));
        ds1.setInput(ds2);

        Glow glow = new Glow(0.4);

// Blend để cộng hưởng glow + shadow
        Blend blend = new Blend(
                BlendMode.ADD,
                glow,
                ds1
        );
        neonName.setEffect(blend);

// 3) Animation nhịp nhàng
        Timeline pulse = new Timeline(
                new KeyFrame(ZERO,
                        new KeyValue(glow.levelProperty(), 0.4),
                        new KeyValue(ds1.radiusProperty(), 20)
                ),
                new KeyFrame(Duration.seconds(1.2),
                        new KeyValue(glow.levelProperty(), 0.8),
                        new KeyValue(ds1.radiusProperty(), 30)
                )
        );
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

// 4) Đặt vào topBox
        VBox topBox = new VBox(neonName);
        topBox.setAlignment(Pos.CENTER);
        topBox.setPadding(new Insets(20, 0, 10, 0));
        content.setTop(topBox);

        // Center
        movesLabel = new Label("Moves: 0");
        movesLabel.getStyleClass().add("moves-label");

        // Trong phương thức createScene() của PlayView, thay đoạn khởi tạo board bằng:

        board = new GridPane();
        board.setHgap(0);               // Khoảng cách ngang giữa các ô là 4px
        board.setVgap(0);               // Khoảng cách dọc giữa các ô là 4px
        board.setAlignment(Pos.CENTER);
        board.getStyleClass().add("board-pane");

        // resetBoard(), v.v.

        board.setBackground(Background.EMPTY);


        resetBoard();

        VBox center = new VBox(15, movesLabel, board);
        center.setAlignment(Pos.CENTER);
        content.setCenter(center);

        // Bottom
        Button back = new Button("⬅ Back");
        back.getStyleClass().add("menu-button");
        back.setOnAction(e -> {
            sm.play(SoundManager.SoundEffect.CLICK);
            if (bgPlayer != null) bgPlayer.stop();
            stageManager.showMainMenu();
        });
        ScaleTransition sIn  = new ScaleTransition(millis(200), back);
        ScaleTransition sOut = new ScaleTransition(millis(200), back);
        sIn.setToX(1.1); sIn.setToY(1.1);
        sOut.setToX(1);   sOut.setToY(1);
        back.setOnMouseEntered(ev -> sIn.playFromStart());
        back.setOnMouseExited(ev  -> sOut.playFromStart());

        VBox bot = new VBox(back);
        bot.setAlignment(Pos.CENTER);
        bot.setPadding(new Insets(10,0,20,0));
        content.setBottom(bot);

        root.getChildren().add(content);

        scene = new Scene(root);
        URL css = getClass().getResource("/styles/main.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());

        // Fade-in màn chơi
        FadeTransition fade = new FadeTransition(millis(600), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void resetBoard() {
        int rows = config.getRows(), cols = config.getCols();
        if ((rows * cols) % 2 != 0) {
            if (cols > 1) cols--; else rows++;
        }
        totalPairs = (rows * cols) / 2;
        totalPairs = (rows * cols) / 2;

        moves = matches = 0;
        firstCard = secondCard = null;
        lock = false;
        movesLabel.setText("Moves: 0");

        board.getChildren().clear();
        board.getColumnConstraints().clear();
        board.getRowConstraints().clear();

        board.setHgap(12);
        board.setVgap(12);
        board.setPadding(Insets.EMPTY);

        // 2) Tạo ColumnConstraints cố định width = 70px
        for (int c = 0; c < cols; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPrefWidth(70);
            cc.setHalignment(HPos.CENTER);
            board.getColumnConstraints().add(cc);
        }
        // 3) Tạo RowConstraints cố định height = 70px
        for (int r = 0; r < rows; r++) {
            RowConstraints rc = new RowConstraints();
            rc.setPrefHeight(70);
            rc.setValignment(VPos.CENTER);
            board.getRowConstraints().add(rc);
        }
        // Prepare icons và shuffle
        List<String> icons = new ArrayList<>();
        for (int i = 0; i < totalPairs; i++) {
            icons.add(ICON_POOL.get(i));
            icons.add(ICON_POOL.get(i));
        }
        Collections.shuffle(icons);
        Iterator<String> it = icons.iterator();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                String icon = it.next();

                StackPane card = new StackPane();
                card.getStyleClass().add("card-container");
                // Fix luôn kích thước StackPane cho khớp với cell
                card.setPrefSize(70, 70);

                Rectangle border = new Rectangle(70, 70);
                border.setFill(Color.TRANSPARENT);
                border.setStroke(Color.WHITE);
                border.setStrokeWidth(4);
                border.setArcWidth(20);
                border.setArcHeight(20);

                Rectangle faceBg = new Rectangle(62, 62);
                faceBg.getStyleClass().add("card-face-bg");
                faceBg.setArcWidth(16);
                faceBg.setArcHeight(16);

                Label lbl = new Label("?");
                lbl.getStyleClass().add("card-label");

                card.getChildren().addAll(border, faceBg, lbl);
                card.setUserData(icon);
                card.setOnMouseClicked(e -> handleCard(card, faceBg, lbl));

                board.add(card, c, r);
            }
        }
    }

    private void animateCardFlip(StackPane card,
                                 Rectangle faceBg,
                                 Label lbl,
                                 boolean reveal) {
        RotateTransition rt1 = new RotateTransition(Duration.millis(150), card);
        rt1.setAxis(Rotate.Y_AXIS);
        rt1.setFromAngle(0);
        rt1.setToAngle(90);

        RotateTransition rt2 = new RotateTransition(Duration.millis(150), card);
        rt2.setAxis(Rotate.Y_AXIS);
        rt2.setFromAngle(-90);
        rt2.setToAngle(0);

        rt1.setOnFinished(e -> {
            if (reveal) {
                lbl.setText((String) card.getUserData());
                faceBg.getStyleClass().add("card-revealed-bg");
            } else {
                lbl.setText("?");
                faceBg.getStyleClass().remove("card-revealed-bg");
            }
            rt2.play();
        });
        rt1.play();
    }

    private void handleCard(StackPane card, Rectangle faceBg, Label lbl) {
        if (lock || card == firstCard) return;
        sm.play(SoundManager.SoundEffect.CLICK);

        // 1) lật thẻ để reveal icon
        animateCardFlip(card, faceBg, lbl, true);

        if (firstCard == null) {
            firstCard = card;
            return;
        }

        secondCard = card;
        movesLabel.setText("Moves: " + (++moves));
        lock = true;

        secondCard = card;
        movesLabel.setText("Moves: " + (++moves));
        lock = true;

        if (Objects.equals(firstCard.getUserData(), secondCard.getUserData())) {
            PauseTransition pause = new PauseTransition(REVEAL_DELAY);
            pause.setOnFinished(ev -> {
                fadeOutAndRemove(firstCard);
                fadeOutAndRemove(secondCard);
                matches++;
                firstCard = secondCard = null;
                lock = false;
                if (matches == totalPairs) showWin();
            });
            pause.play();
        } else {
            PauseTransition pause = new PauseTransition(REVEAL_DELAY);
            pause.setOnFinished(ev -> {
                animateCardFlip(firstCard,
                        (Rectangle) firstCard.getChildren().get(1),
                        (Label) firstCard.getChildren().get(2),
                        false);
                animateCardFlip(secondCard,
                        (Rectangle) secondCard.getChildren().get(1),
                        (Label) secondCard.getChildren().get(2),
                        false);
                firstCard = secondCard = null;
                lock = false;
            });
            pause.play();
        }
    }

    private void fadeOutAndRemove(StackPane card) {
        FadeTransition ft = new FadeTransition(millis(300), card);
        ft.setFromValue(1);
        ft.setToValue(0);
        ft.setOnFinished(e -> board.getChildren().remove(card));
        ft.play();
    }



    private void showWin() {
        sm.play(SoundManager.SoundEffect.WIN);
        Alert win = new Alert(Alert.AlertType.INFORMATION);
        win.initOwner(stage);
        win.setTitle("You Win!");
        win.setHeaderText("Completed in " + moves + " moves");
        win.setOnHidden(e -> Platform.runLater(this::resetBoard));
        win.show();
    }

    public void show() {
        stage.setTitle("Play");
        stage.setScene(scene);
        if (!stage.isShowing()) stage.show();
    }
}
