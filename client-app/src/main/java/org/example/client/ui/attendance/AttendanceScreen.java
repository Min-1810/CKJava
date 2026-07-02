package org.example.client.ui.attendance;

import org.example.client.service.ClientSession;
import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.model.Attendance;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class AttendanceScreen extends VBox {
    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm:ss");
    private Label statusLabel;
    private Button checkInBtn, checkOutBtn;
    private TableView<Attendance> table;
    private final ObservableList<Attendance> data = FXCollections.observableArrayList();
    private ComboBox<Integer> monthBox, yearBox;

    public AttendanceScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");
        buildUI();
        loadTodayStatus();
        loadHistory();
    }

    private void buildUI() {
        Label title = new Label("[ CHẤM CÔNG ]");
        title.setStyle(
                "-fx-font-size: 16; -fx-font-weight: bold; -fx-font-family: 'Consolas';" +
                        "-fx-text-fill: " + Theme.GREEN + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.GREEN + ",8,0.3,0,0);"
        );

        VBox checkCard = new VBox(14);
        checkCard.setPadding(new Insets(22, 28, 22, 28));
        checkCard.setStyle(Theme.card());
        checkCard.setAlignment(Pos.CENTER);

        Label todayLabel = new Label(LocalDate.now().toString() + " — " + ClientSession.getCurrentUser().getUsername());
        todayLabel.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas'; -fx-font-size: 13;");

        statusLabel = new Label("Đang tải...");
        statusLabel.setStyle("-fx-text-fill: " + Theme.CYAN + "; -fx-font-family: 'Consolas'; -fx-font-size: 18; -fx-font-weight: bold;");

        HBox btnRow = new HBox(14);
        btnRow.setAlignment(Pos.CENTER);
        checkInBtn = CyberUI.btnGreen("▶  CHECK-IN");
        checkOutBtn = CyberUI.btnRed("■  CHECK-OUT");
        checkInBtn.setOnAction(e -> doCheckIn());
        checkOutBtn.setOnAction(e -> doCheckOut());
        btnRow.getChildren().addAll(checkInBtn, checkOutBtn);

        checkCard.getChildren().addAll(todayLabel, statusLabel, btnRow);

        HBox histToolbar = new HBox(12);
        histToolbar.setAlignment(Pos.CENTER_LEFT);
        histToolbar.setPadding(new Insets(10, 0, 0, 0));

        Label histLabel = new Label(ClientSession.isAdmin() ? "Lịch sử chấm công (tất cả nhân viên)" : "Lịch sử chấm công của tôi");
        histLabel.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas'; -fx-font-size: 13;");

        int curMonth = LocalDate.now().getMonthValue(), curYear = LocalDate.now().getYear();
        monthBox = new ComboBox<>();
        for (int m = 1; m <= 12; m++) monthBox.getItems().add(m);
        monthBox.setValue(curMonth);
        monthBox.setStyle(Theme.comboStyle());

        yearBox = new ComboBox<>();
        for (int y = curYear - 2; y <= curYear; y++) yearBox.getItems().add(y);
        yearBox.setValue(curYear);
        yearBox.setStyle(Theme.comboStyle());

        Button loadBtn = CyberUI.btnCyan("🔍 Xem");
        loadBtn.setOnAction(e -> loadHistory());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label monthLbl = new Label("Tháng:");
        Label yearLbl = new Label("Năm:");
        monthLbl.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas';");
        yearLbl.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas';");

        histToolbar.getChildren().addAll(histLabel, spacer, monthLbl, monthBox, yearLbl, yearBox, loadBtn);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(title, checkCard, histToolbar, table);
    }

    private TableView<Attendance> buildTable() {
        TableView<Attendance> tv = new TableView<>(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setFixedCellSize(42);
        tv.setStyle(Theme.tableStyle());
        tv.getStylesheets().add("data:text/css," +
                ".table-view .column-header{-fx-background-color:" + Theme.BG_SURFACE + ";-fx-border-color:" + Theme.BORDER + ";}" +
                ".table-view .column-header .label{-fx-text-fill:" + Theme.GREEN + ";-fx-font-family:Consolas;-fx-font-size:13;-fx-font-weight:bold;}" +
                ".table-view .table-row-cell{-fx-background-color:" + Theme.BG_PANEL + ";-fx-border-color:" + Theme.BORDER + ";}" +
                ".table-view .table-row-cell:odd{-fx-background-color:" + Theme.BG_SURFACE + ";}" +
                ".table-view .table-cell{-fx-text-fill:" + Theme.TEXT_MAIN + ";-fx-font-size:13;-fx-font-family:Consolas;-fx-padding:0 10;}"
        );

        if (ClientSession.isAdmin()) {
            TableColumn<Attendance, String> colUser = new TableColumn<>("Nhân viên");
            colUser.setCellValueFactory(new PropertyValueFactory<>("username"));
            tv.getColumns().add(colUser);
        }

        TableColumn<Attendance, String> colDate = new TableColumn<>("Ngày");
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getWorkDate() != null ? c.getValue().getWorkDate().toString() : ""));

        TableColumn<Attendance, String> colIn = new TableColumn<>("Giờ vào");
        colIn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getCheckIn() != null ? c.getValue().getCheckIn().toLocalTime().format(TF) : "—"));

        TableColumn<Attendance, String> colOut = new TableColumn<>("Giờ ra");
        colOut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getCheckOut() != null ? c.getValue().getCheckOut().toLocalTime().format(TF) : "—"));

        TableColumn<Attendance, Double> colHours = new TableColumn<>("Số giờ");
        colHours.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        colHours.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(String.format("%.2f giờ", v));
                setStyle("-fx-text-fill: " + Theme.GREEN + "; -fx-font-family: Consolas;");
            }
        });

        tv.getColumns().addAll(colDate, colIn, colOut, colHours);
        return tv;
    }

    @SuppressWarnings("unchecked")
    private void loadTodayStatus() {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_MY_ATTENDANCE_TODAY", null);
                Platform.runLater(() -> {
                    if (resp.isSuccess() && resp.getData() != null) {
                        Attendance a = (Attendance) resp.getData();
                        if (a.getCheckOut() != null) {
                            statusLabel.setText("✓ Đã hoàn tất hôm nay — " + String.format("%.2f giờ", a.getTotalHours()));
                            checkInBtn.setDisable(true);
                            checkOutBtn.setDisable(true);
                        } else if (a.getCheckIn() != null) {
                            statusLabel.setText("● Đang làm việc — vào lúc " + a.getCheckIn().toLocalTime().format(TF));
                            checkInBtn.setDisable(true);
                            checkOutBtn.setDisable(false);
                        }
                    } else {
                        statusLabel.setText("○ Chưa check-in hôm nay");
                        checkInBtn.setDisable(false);
                        checkOutBtn.setDisable(true);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> statusLabel.setText("⚠ Lỗi tải trạng thái"));
            }
        }).start();
    }

    private void doCheckIn() {
        checkInBtn.setDisable(true);
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("CHECK_IN", null);
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { AlertUtil.showSuccess(resp.getMessage()); loadTodayStatus(); loadHistory(); }
                    else { AlertUtil.showError("Lỗi", resp.getMessage()); checkInBtn.setDisable(false); }
                });
            } catch (Exception e) {
                Platform.runLater(() -> { AlertUtil.showError("Lỗi", e.getMessage()); checkInBtn.setDisable(false); });
            }
        }).start();
    }

    private void doCheckOut() {
        checkOutBtn.setDisable(true);
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("CHECK_OUT", null);
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { AlertUtil.showSuccess(resp.getMessage()); loadTodayStatus(); loadHistory(); }
                    else { AlertUtil.showError("Lỗi", resp.getMessage()); checkOutBtn.setDisable(false); }
                });
            } catch (Exception e) {
                Platform.runLater(() -> { AlertUtil.showError("Lỗi", e.getMessage()); checkOutBtn.setDisable(false); });
            }
        }).start();
    }

    @SuppressWarnings("unchecked")
    private void loadHistory() {
        new Thread(() -> {
            try {
                String action = ClientSession.isAdmin() ? "GET_ALL_ATTENDANCE" : "GET_MY_ATTENDANCE_MONTH";
                Response resp = NetworkService.getInstance().send(action,
                        Map.of("month", monthBox.getValue(), "year", yearBox.getValue()));
                if (resp.isSuccess()) {
                    List<Attendance> items = (List<Attendance>) resp.getData();
                    Platform.runLater(() -> data.setAll(items));
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }
}
