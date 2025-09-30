package com.example.memorycardgames;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Window;

public class ExitView {

    /**
     * Hiển thị confirmation dialog không block, tự động đóng và exit nếu OK.
     */
    public static void showNonBlocking(Window owner) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "", ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(owner);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setTitle("Exit Game");
        alert.setHeaderText("Are you sure you want to exit?");
        alert.setContentText("All unsaved progress will be lost.");

        alert.show();  // KHÔNG dùng showAndWait()

        // Lắng nghe khi dialog đóng
        alert.resultProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == ButtonType.OK) {
                Platform.exit();
            }
        });
    }
}
