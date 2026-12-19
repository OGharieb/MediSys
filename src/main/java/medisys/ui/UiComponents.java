package medisys.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public final class UiComponents {

    private UiComponents() {}

    public static Label pageTitle(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        return lbl;
    }

    public static Label sectionTitle(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        return lbl;
    }

    public static VBox card() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16));
        box.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;"
            + "-fx-border-color: #e2e8f0; -fx-border-radius: 10;"
        );
        return box;
    }

    public static VBox statCard(String title, String value, String accentHex) {
        VBox card = card();
        card.setPrefWidth(210);
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        Label lblVal = new Label(value);
        lblVal.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");
        card.getChildren().addAll(lblTitle, lblVal);
        return card;
    }

    public static Button primaryButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"
            + "-fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        return btn;
    }

    public static Button secondaryButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; -fx-font-weight: bold;"
            + "-fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        return btn;
    }

    public static Button dangerButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold;"
            + "-fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        return btn;
    }

    public static TextField input(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");
        return tf;
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
