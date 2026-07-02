package org.example.client.ui.profile;

import org.example.client.service.ClientSession;
import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.model.Payroll;
import org.example.shared.model.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ProfileScreen extends VBox {
    public ProfileScreen() {
        super(20);
        setPadding(new Insets(4));
        setStyle("-fx-background-color:" + Theme.BG_DEEP + ";");

        Label title = new Label("[ THÔNG TIN CÁ NHÂN ]");
        title.setStyle("-fx-font-size:16;-fx-font-weight:bold;-fx-font-family:\'Consolas\';-fx-text-fill:"+Theme.CYAN+";-fx-effect:dropshadow(three-pass-box,"+Theme.CYAN+",8,0.3,0,0);");

        HBox content = new HBox(20);
        VBox.setVgrow(content, Priority.ALWAYS);
        content.getChildren().addAll(buildInfoCard(), buildPayrollCard());

        getChildren().addAll(title, content);
    }

    // ── Thông tin + đổi mật khẩu ──────────────────────────────────────────
    private VBox buildInfoCard() {
        User me = ClientSession.getCurrentUser();
        VBox card = new VBox(14);
        card.setPadding(new Insets(24,28,28,28));
        card.setPrefWidth(400);
        card.setStyle(Theme.card());

        Label cardTitle = new Label("[ HỒ SƠ NHÂN VIÊN ]");
        cardTitle.setStyle("-fx-font-size:13;-fx-font-weight:bold;-fx-font-family:\'Consolas\';-fx-text-fill:"+Theme.CYAN+";");

        TextField fullNameF = CyberUI.input("Họ tên");
        fullNameF.setText(me.getFullName()!=null?me.getFullName():"");
        TextField phoneF = CyberUI.input("Số điện thoại");
        phoneF.setText(me.getPhone()!=null?me.getPhone():"");
        TextField emailF = CyberUI.input("Email");
        emailF.setText(me.getEmail()!=null?me.getEmail():"");
        TextField addrF = CyberUI.input("Địa chỉ");
        addrF.setText(me.getAddress()!=null?me.getAddress():"");

        // Readonly info
        Label roleInfo = new Label("Vai trò: " + me.getRole() + "  |  Username: " + me.getUsername());
        roleInfo.setStyle("-fx-text-fill:"+Theme.TEXT_DIM+";-fx-font-family:\'Consolas\';-fx-font-size:12;");

        Label errProfile = CyberUI.errorLabel();
        Button saveProfileBtn = CyberUI.btnCyan("💾  LƯU THÔNG TIN");
        saveProfileBtn.setMaxWidth(Double.MAX_VALUE);
        saveProfileBtn.setOnAction(e -> {
            if (fullNameF.getText().trim().isEmpty()) { errProfile.setText("⚠  Họ tên không được để trống."); return; }
            User update = new User();
            update.setId(me.getId());
            update.setFullName(fullNameF.getText().trim());
            update.setPhone(phoneF.getText().trim());
            update.setEmail(emailF.getText().trim());
            update.setAddress(addrF.getText().trim());
            saveProfileBtn.setDisable(true);
            new Thread(() -> {
                try {
                    Response resp = NetworkService.getInstance().send("UPDATE_OWN_PROFILE", update);
                    Platform.runLater(() -> {
                        saveProfileBtn.setDisable(false);
                        if (resp.isSuccess()) {
                            // update local session
                            me.setFullName(update.getFullName()); me.setPhone(update.getPhone());
                            me.setEmail(update.getEmail()); me.setAddress(update.getAddress());
                            AlertUtil.showSuccess(resp.getMessage());
                        } else errProfile.setText("⚠  "+resp.getMessage());
                    });
                } catch(Exception ex){ Platform.runLater(() -> {saveProfileBtn.setDisable(false);errProfile.setText("⚠  "+ex.getMessage());}); }
            }).start();
        });

        // Đổi mật khẩu
        Separator sep = new Separator();
        Label pwTitle = new Label("ĐỔI MẬT KHẨU");
        pwTitle.setStyle("-fx-text-fill:"+Theme.MAGENTA+";-fx-font-family:\'Consolas\';-fx-font-size:12;-fx-font-weight:bold;");
        PasswordField newPwF = CyberUI.passwordInput("Mật khẩu mới (≥6 ký tự)");
        PasswordField confirmPwF = CyberUI.passwordInput("Xác nhận mật khẩu mới");
        Label errPw = CyberUI.errorLabel();
        Button changePwBtn = CyberUI.btnMagenta("🔑  ĐỔI MẬT KHẨU");
        changePwBtn.setMaxWidth(Double.MAX_VALUE);
        changePwBtn.setOnAction(e -> {
            String np = newPwF.getText(), cp = confirmPwF.getText();
            if (np.length()<6){errPw.setText("⚠  Mật khẩu tối thiểu 6 ký tự.");return;}
            if (!np.equals(cp)){errPw.setText("⚠  Mật khẩu xác nhận không khớp.");return;}
            changePwBtn.setDisable(true);
            new Thread(() -> {
                try {
                    Response resp = NetworkService.getInstance().send("CHANGE_PASSWORD", Map.of("userId",me.getId(),"newPassword",np));
                    Platform.runLater(() -> {
                        changePwBtn.setDisable(false);
                        if (resp.isSuccess()){newPwF.clear();confirmPwF.clear();AlertUtil.showSuccess(resp.getMessage());}
                        else errPw.setText("⚠  "+resp.getMessage());
                    });
                } catch(Exception ex){ Platform.runLater(() -> {changePwBtn.setDisable(false);errPw.setText("⚠  "+ex.getMessage());}); }
            }).start();
        });

        card.getChildren().addAll(
            cardTitle, roleInfo,
            CyberUI.fieldLabel("HỌ TÊN"), fullNameF,
            CyberUI.fieldLabel("ĐIỆN THOẠI"), phoneF,
            CyberUI.fieldLabel("EMAIL"), emailF,
            CyberUI.fieldLabel("ĐỊA CHỈ"), addrF,
            errProfile, saveProfileBtn,
            sep, pwTitle, newPwF, confirmPwF, errPw, changePwBtn
        );
        return card;
    }

    // ── Lịch sử lương cá nhân ────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private VBox buildPayrollCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(24,28,28,28));
        card.setStyle(Theme.card());
        VBox.setVgrow(card, Priority.ALWAYS);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label cardTitle = new Label("[ LỊCH SỬ LƯƠNG ]");
        cardTitle.setStyle("-fx-font-size:13;-fx-font-weight:bold;-fx-font-family:\'Consolas\';-fx-text-fill:"+Theme.GREEN+";");

        ObservableList<Payroll> data = FXCollections.observableArrayList();
        TableView<Payroll> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setStyle(Theme.tableStyle());
        table.getStylesheets().add("data:text/css,"+
            ".table-view .column-header{-fx-background-color:"+Theme.BG_SURFACE+";-fx-border-color:"+Theme.BORDER+";}"+
            ".table-view .column-header .label{-fx-text-fill:"+Theme.GREEN+";-fx-font-family:Consolas;-fx-font-size:13;-fx-font-weight:bold;}"+
            ".table-view .table-row-cell{-fx-background-color:"+Theme.BG_PANEL+";-fx-border-color:"+Theme.BORDER+";}"+
            ".table-view .table-row-cell:odd{-fx-background-color:"+Theme.BG_SURFACE+";}"+
            ".table-view .table-cell{-fx-text-fill:"+Theme.TEXT_MAIN+";-fx-font-size:13;-fx-font-family:Consolas;-fx-padding:0 10;}"
        );

        TableColumn<Payroll,String> colMonth = new TableColumn<>("Tháng/Năm");
        colMonth.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getMonth()+"/"+c.getValue().getYear()));
        TableColumn<Payroll,Double> colHours = new TableColumn<>("Số giờ");
        colHours.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        colHours.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty||v==null?null:String.format("%.2f h",v));
            }
        });
        TableColumn<Payroll,BigDecimal> colSalary = new TableColumn<>("Tổng lương");
        colSalary.setCellValueFactory(new PropertyValueFactory<>("totalSalary"));
        colSalary.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                setText(String.format("%,.0f₫",v.doubleValue()));
                setStyle("-fx-text-fill:"+Theme.GREEN+";-fx-font-weight:bold;-fx-font-family:Consolas;");
            }
        });
        TableColumn<Payroll,String> colStatus = new TableColumn<>("Trạng thái");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                setText("PAID".equals(v)?"✓ Đã nhận":"○ Chờ");
                setStyle("PAID".equals(v)?"-fx-text-fill:"+Theme.GREEN+";-fx-font-family:Consolas;":"-fx-text-fill:"+Theme.YELLOW+";-fx-font-family:Consolas;");
            }
        });
        table.getColumns().addAll(colMonth, colHours, colSalary, colStatus);

        Button reloadBtn = CyberUI.btnGreen("🔄 Tải lại");
        reloadBtn.setOnAction(ev -> new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_MY_PAYROLL", null);
                if (resp.isSuccess()) {
                    List<Payroll> items = (List<Payroll>) resp.getData();
                    Platform.runLater(() -> data.setAll(items));
                }
            } catch(Exception ex){ Platform.runLater(() -> AlertUtil.showError("Lỗi", ex.getMessage())); }
        }).start());

        card.getChildren().addAll(cardTitle, reloadBtn, table);
        reloadBtn.fire();
        return card;
    }
}
