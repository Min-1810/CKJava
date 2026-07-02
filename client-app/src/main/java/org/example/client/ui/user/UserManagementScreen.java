package org.example.client.ui.user;

import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.model.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class UserManagementScreen extends VBox {
    private TableView<User> table;
    private final ObservableList<User> data = FXCollections.observableArrayList();

    public UserManagementScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");
        buildUI();
        loadData();
    }

    private void buildUI() {
        Label title = new Label("[ QUẢN LÝ NHÂN VIÊN ]");
        title.setStyle(
                "-fx-font-size: 16; -fx-font-weight: bold; -fx-font-family: 'Consolas';" +
                        "-fx-text-fill: " + Theme.MAGENTA + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.MAGENTA + ",8,0.3,0,0);"
        );

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(14, 18, 14, 18));
        toolbar.setStyle(Theme.cardMagenta());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = CyberUI.btnGreen("＋  Thêm tài khoản");
        addBtn.setOnAction(e -> showPopup(null));
        toolbar.getChildren().addAll(spacer, addBtn);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(title, toolbar, table);
    }

    private TableView<User> buildTable() {
        TableView<User> tv = new TableView<>(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setFixedCellSize(46);
        tv.setStyle(Theme.tableStyle());
        tv.getStylesheets().add("data:text/css," +
                ".table-view .column-header{-fx-background-color:" + Theme.BG_SURFACE + ";-fx-border-color:" + Theme.BORDER + ";}" +
                ".table-view .column-header .label{-fx-text-fill:" + Theme.MAGENTA + ";-fx-font-family:Consolas;-fx-font-size:13;-fx-font-weight:bold;}" +
                ".table-view .table-row-cell{-fx-background-color:" + Theme.BG_PANEL + ";-fx-border-color:" + Theme.BORDER + ";}" +
                ".table-view .table-row-cell:odd{-fx-background-color:" + Theme.BG_SURFACE + ";}" +
                ".table-view .table-cell{-fx-text-fill:" + Theme.TEXT_MAIN + ";-fx-font-size:13;-fx-font-family:Consolas;-fx-padding:0 10;}"
        );

        TableColumn<User, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(50);

        TableColumn<User, String> colUser = new TableColumn<>("Username");
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<User, String> colName = new TableColumn<>("Họ tên");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<User, String> colRole = new TableColumn<>("Vai trò");
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colRole.setMaxWidth(90);
        colRole.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(v);
                setStyle("ADMIN".equals(v) ? "-fx-text-fill:" + Theme.YELLOW + ";-fx-font-weight:bold;-fx-font-family:Consolas;"
                        : "-fx-text-fill:" + Theme.TEXT_MAIN + ";-fx-font-family:Consolas;");
            }
        });

        TableColumn<User, BigDecimal> colRate = new TableColumn<>("Lương/giờ");
        colRate.setCellValueFactory(new PropertyValueFactory<>("hourlyRate"));
        colRate.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,.0f₫", v.doubleValue()));
            }
        });

        TableColumn<User, Boolean> colActive = new TableColumn<>("Trạng thái");
        colActive.setCellValueFactory(new PropertyValueFactory<>("active"));
        colActive.setMaxWidth(100);
        colActive.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(v ? "● Hoạt động" : "○ Bị khóa");
                setStyle(v ? "-fx-text-fill:" + Theme.GREEN + ";-fx-font-family:Consolas;" : "-fx-text-fill:" + Theme.RED + ";-fx-font-family:Consolas;");
            }
        });

        TableColumn<User, Void> colAct = new TableColumn<>("Thao tác");
        colAct.setPrefWidth(160);
        colAct.setCellFactory(col -> new TableCell<>() {
            final Button edit = CyberUI.btnMagenta("✎ Sửa");
            final Button toggle = CyberUI.btnYellow("🔓");
            {
                edit.setStyle(edit.getStyle() + "-fx-padding:5 10;-fx-font-size:12;");
                toggle.setStyle(toggle.getStyle() + "-fx-padding:5 10;-fx-font-size:12;");
                edit.setOnAction(e -> showPopup(getTableView().getItems().get(getIndex())));
                toggle.setOnAction(e -> handleToggle(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                User u = getTableView().getItems().get(getIndex());
                toggle.setText(u.isActive() ? "🔒 Khóa" : "🔓 Mở");
                HBox box = new HBox(6, edit, toggle);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        tv.getColumns().addAll(colId, colUser, colName, colRole, colRate, colActive, colAct);
        return tv;
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_USERS", null);
                if (resp.isSuccess()) {
                    List<User> items = (List<User>) resp.getData();
                    Platform.runLater(() -> data.setAll(items));
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void showPopup(User existing) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        VBox root = new VBox(0);
        root.setStyle(Theme.dialogCard() + "-fx-padding: 0;" +
                "-fx-border-color: " + Theme.MAGENTA_DIM + ";" +
                "-fx-effect: dropshadow(three-pass-box," + Theme.MAGENTA + "55,30,0,0,0);");

        HBox header = new HBox();
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle("-fx-background-color: " + Theme.BG_DEEP + "; -fx-background-radius: 14 14 0 0;");
        Label htitle = new Label(existing == null ? "[ THÊM TÀI KHOẢN ]" : "[ SỬA TÀI KHOẢN ]");
        htitle.setStyle("-fx-font-size:14;-fx-font-weight:bold;-fx-font-family:'Consolas';-fx-text-fill:" + Theme.MAGENTA + ";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button closeX = new Button("✕");
        closeX.setStyle("-fx-background-color:transparent;-fx-text-fill:" + Theme.TEXT_DIM + ";-fx-cursor:hand;-fx-font-size:16;");
        closeX.setOnAction(e -> popup.close());
        header.getChildren().addAll(htitle, sp, closeX);

        VBox form = new VBox(12);
        form.setPadding(new Insets(22, 28, 28, 28));
        form.setPrefWidth(420);

        TextField usernameF = CyberUI.input("Username *");
        PasswordField passwordF = CyberUI.passwordInput(existing == null ? "Mật khẩu * (≥6 ký tự)" : "Để trống nếu không đổi mật khẩu");
        TextField fullNameF = CyberUI.input("Họ tên *");
        TextField phoneF = CyberUI.input("Số điện thoại");
        TextField emailF = CyberUI.input("Email");
        TextField rateF = CyberUI.input("Lương theo giờ (₫)");
        ComboBox<String> roleBox = new ComboBox<>(FXCollections.observableArrayList("USER", "ADMIN"));
        roleBox.setValue("USER");
        roleBox.setStyle(Theme.comboStyle());
        roleBox.setMaxWidth(Double.MAX_VALUE);

        if (existing != null) {
            usernameF.setText(existing.getUsername());
            usernameF.setDisable(true);
            fullNameF.setText(existing.getFullName() != null ? existing.getFullName() : "");
            phoneF.setText(existing.getPhone() != null ? existing.getPhone() : "");
            emailF.setText(existing.getEmail() != null ? existing.getEmail() : "");
            rateF.setText(existing.getHourlyRate() != null ? existing.getHourlyRate().toPlainString() : "0");
            roleBox.setValue(existing.getRole());
        } else {
            rateF.setText("0");
        }

        Label errLabel = CyberUI.errorLabel();
        Button saveBtn = existing == null ? CyberUI.btnGreen("✓  TẠO TÀI KHOẢN") : CyberUI.btnMagenta("✎  LƯU THAY ĐỔI");
        saveBtn.setMaxWidth(Double.MAX_VALUE);

        saveBtn.setOnAction(e -> {
            String fullName = fullNameF.getText().trim();
            if (fullName.isEmpty()) { errLabel.setText("⚠  Họ tên không được để trống."); return; }
            BigDecimal rate;
            try { rate = new BigDecimal(rateF.getText().trim().isEmpty() ? "0" : rateF.getText().trim()); }
            catch (Exception ex) { errLabel.setText("⚠  Lương/giờ không hợp lệ."); return; }

            saveBtn.setDisable(true);
            if (existing == null) {
                String username = usernameF.getText().trim();
                String password = passwordF.getText();
                if (username.isEmpty()) { errLabel.setText("⚠  Username không được để trống."); saveBtn.setDisable(false); return; }
                if (password.length() < 6) { errLabel.setText("⚠  Mật khẩu tối thiểu 6 ký tự."); saveBtn.setDisable(false); return; }
                Map<String, Object> reqData = Map.of(
                        "username", username, "password", password, "role", roleBox.getValue(),
                        "fullName", fullName, "phone", phoneF.getText().trim(),
                        "email", emailF.getText().trim(), "address", "", "hourlyRate", rate
                );
                new Thread(() -> {
                    try {
                        Response resp = NetworkService.getInstance().send("ADD_USER", reqData);
                        Platform.runLater(() -> {
                            saveBtn.setDisable(false);
                            if (resp.isSuccess()) { popup.close(); loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                            else errLabel.setText("⚠  " + resp.getMessage());
                        });
                    } catch (Exception ex) {
                        Platform.runLater(() -> { saveBtn.setDisable(false); errLabel.setText("⚠  " + ex.getMessage()); });
                    }
                }).start();
            } else {
                existing.setFullName(fullName);
                existing.setPhone(phoneF.getText().trim());
                existing.setEmail(emailF.getText().trim());
                existing.setHourlyRate(rate);
                existing.setRole(roleBox.getValue());
                new Thread(() -> {
                    try {
                        Response resp = NetworkService.getInstance().send("UPDATE_USER", existing);
                        Platform.runLater(() -> {
                            saveBtn.setDisable(false);
                            if (resp.isSuccess()) {
                                if (!passwordF.getText().isBlank()) {
                                    if (passwordF.getText().length() < 6) { errLabel.setText("⚠  Mật khẩu mới tối thiểu 6 ký tự."); return; }
                                    new Thread(() -> {
                                        try {
                                            NetworkService.getInstance().send("CHANGE_PASSWORD",
                                                    Map.of("userId", existing.getId(), "newPassword", passwordF.getText()));
                                        } catch (Exception ignored) {}
                                    }).start();
                                }
                                popup.close(); loadData(); AlertUtil.showSuccess(resp.getMessage());
                            } else errLabel.setText("⚠  " + resp.getMessage());
                        });
                    } catch (Exception ex) {
                        Platform.runLater(() -> { saveBtn.setDisable(false); errLabel.setText("⚠  " + ex.getMessage()); });
                    }
                }).start();
            }
        });

        form.getChildren().addAll(
                CyberUI.fieldLabel("USERNAME"), usernameF,
                CyberUI.fieldLabel("MẬT KHẨU"), passwordF,
                CyberUI.fieldLabel("HỌ TÊN"), fullNameF,
                CyberUI.fieldLabel("SỐ ĐIỆN THOẠI"), phoneF,
                CyberUI.fieldLabel("EMAIL"), emailF,
                CyberUI.fieldLabel("LƯƠNG/GIỜ (₫)"), rateF,
                CyberUI.fieldLabel("VAI TRÒ"), roleBox,
                errLabel, saveBtn
        );

        root.getChildren().addAll(header, form);
        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    private void handleToggle(User u) {
        String action = u.isActive() ? "khóa" : "mở khóa";
        if (!AlertUtil.confirm("Xác nhận", "Bạn muốn " + action + " tài khoản " + u.getUsername() + "?")) return;
        new Thread(() -> {
            try {
                Response resp;
                if (u.isActive()) {
                    resp = NetworkService.getInstance().send("DELETE_USER", u.getId());
                } else {
                    u.setActive(true);
                    resp = NetworkService.getInstance().send("UPDATE_USER", u);
                }
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                    else AlertUtil.showError("Lỗi", resp.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }
}
