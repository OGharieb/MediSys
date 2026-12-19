package medisys.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import medisys.model.user.User;
import medisys.service.HospitalFacade;

public class LoginView extends StackPane {

    public LoginView(HospitalFacade facade, Runnable onLoginSuccess) {
        setStyle("-fx-background-color: #0f172a;");

        VBox card = new VBox(14);
        card.setMaxWidth(390);
        card.setMaxHeight(410);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(32));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        Label brand = new Label("MediSys HMS");
        brand.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        Label sub = new Label("Sign in to access clinical & operational modules");
        sub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        TextField txtUser = UiComponents.input("Username (e.g., admin, doctor, reception)");
        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Password (1234)");
        txtPass.setStyle("-fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");

        Button btnLogin = UiComponents.primaryButton("Sign In");
        btnLogin.setMaxWidth(Double.MAX_VALUE);

        Runnable doLogin = () -> {
            User loggedIn = facade.login(txtUser.getText(), txtPass.getText());
            if (loggedIn == null) {
                lblError.setText("Invalid credentials or deactivated doctor account.");
            } else {
                lblError.setText("");
                onLoginSuccess.run();
            }
        };

        btnLogin.setOnAction(e -> doLogin.run());
        txtPass.setOnAction(e -> doLogin.run());

        Label hint = new Label("Demo logins (pass 1234): admin | doctor | salma | reception | pharma | billing");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");

        card.getChildren().addAll(
            brand, sub,
            new Label("Username"), txtUser,
            new Label("Password"), txtPass,
            lblError, btnLogin, hint
        );

        getChildren().add(card);
    }
}
