package org.example.client.ui.login;

import org.example.client.service.ClientSession;
import org.example.client.service.NetworkService;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.model.User;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.util.Map;

public class LoginScreen {
    private final Stage stage;

    public LoginScreen(Stage stage) { this.stage = stage; }

    public void show() {
        StackPane root = new StackPane();
        root.setStyle(Theme.rootBg());

        VBox wrapper = new VBox(36);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(60));

        // ── Glowing title block ──────────────────────────────────────────
        Label titleA = new Label("SALES");
        titleA.setStyle(
                "-fx-font-size: 68; -fx-font-weight: bold; -fx-font-family: 'Consolas';" +
                        "-fx-text-fill: " + Theme.CYAN + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.CYAN + ",28,0.5,0,0);"
        );

        Label titleB = new Label("M  I  N  I");
        titleB.setStyle(
                "-fx-font-size: 20; -fx-font-family: 'Consolas'; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.MAGENTA + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.MAGENTA + ",14,0.4,0,0);"
        );

        Label ver = new Label("// SYSTEM v1.0 //");
        ver.setStyle("-fx-font-size: 11; -fx-font-family: 'Consolas'; -fx-text-fill: " + Theme.TEXT_DIM + ";");

        VBox titleBox = new VBox(6, titleA, titleB, ver);
        titleBox.setAlignment(Pos.CENTER);

        // ── Login card ──────────────────────────────────────────────────
        VBox card = new VBox(16);
        card.setPadding(new Insets(38, 44, 38, 44));
        card.setMaxWidth(430);
        card.setStyle(Theme.dialogCard());

        Label cardTitle = new Label("[ ĐĂNG NHẬP HỆ THỐNG ]");
        cardTitle.setStyle(
                "-fx-font-size: 13; -fx-font-family: 'Consolas'; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.CYAN + ";"
        );
        cardTitle.setMaxWidth(Double.MAX_VALUE);
        cardTitle.setTextAlignment(TextAlignment.CENTER);
        cardTitle.setAlignment(Pos.CENTER);

        // separator line
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: " + Theme.BORDER + ";");

        TextField usernameField = CyberUI.input("Nhập tên đăng nhập...");
        usernameField.setMaxWidth(Double.MAX_VALUE);

        PasswordField passwordField = CyberUI.passwordInput("Nhập mật khẩu...");
        passwordField.setMaxWidth(Double.MAX_VALUE);

        Label errorLabel = CyberUI.errorLabel();

        Button loginBtn = CyberUI.btnCyan("⟩⟩  ĐĂNG NHẬP");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle(loginBtn.getStyle() + "-fx-font-size: 15; -fx-padding: 14 22; -fx-font-family: 'Consolas';");
        // override hover with same enlarged style
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(
                Theme.btnPrimaryHover() + "-fx-font-size: 15; -fx-padding: 14 22; -fx-font-family: 'Consolas';"
        ));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(
                Theme.btnPrimary() + "-fx-font-size: 15; -fx-padding: 14 22; -fx-font-family: 'Consolas';"
        ));

        card.getChildren().addAll(
                cardTitle, sep,
                CyberUI.fieldLabel("▸ USERNAME"), usernameField,
                CyberUI.fieldLabel("▸ PASSWORD"), passwordField,
                errorLabel, loginBtn
        );

        wrapper.getChildren().addAll(titleBox, card);
        root.getChildren().add(wrapper);

        loginBtn.setOnAction(e -> handleLogin(usernameField, passwordField, errorLabel, loginBtn));
        passwordField.setOnAction(e -> loginBtn.fire());

        Scene scene = new Scene(root, 560, 640);
        stage.setTitle("SalesMini — Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    @SuppressWarnings("unchecked")
    private void handleLogin(TextField uf, PasswordField pf, Label err, Button btn) {
        String u = uf.getText().trim(), p = pf.getText();
        if (u.isEmpty() || p.isEmpty()) { err.setText("⚠  Nhập đầy đủ thông tin."); return; }
        btn.setDisable(true);
        btn.setText("⟩⟩  KẾT NỐI...");
        err.setText("");
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("LOGIN", Map.of("username", u, "password", p));
                Platform.runLater(() -> {
                    btn.setDisable(false);
                    btn.setText("⟩⟩  ĐĂNG NHẬP");
                    if (resp.isSuccess()) {
                        var data = (Map<String, Object>) resp.getData();
                        ClientSession.setSession((String) data.get("token"), (User) data.get("user"));
                        new org.example.client.ui.dashboard.DashboardScreen(stage).show();
                    } else {
                        err.setText("⚠  " + resp.getMessage());
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    btn.setDisable(false);
                    btn.setText("⟩⟩  ĐĂNG NHẬP");
                    err.setText("⚠  Không kết nối được server.");
                });
            }
        }).start();
    }
}
