package org.example.client.ui.payroll;

import org.example.client.service.ClientSession;
import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.model.Payroll;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PayrollScreen extends VBox {
    private TableView<Payroll> table;
    private final ObservableList<Payroll> data = FXCollections.observableArrayList();
    private ComboBox<Integer> monthBox, yearBox;

    public PayrollScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");
        buildUI();
        loadData();
    }

    private void buildUI() {
        Label title = new Label("[ TÍNH LƯƠNG NHÂN VIÊN ]");
        title.setStyle(
            "-fx-font-size: 16; -fx-font-weight: bold; -fx-font-family: 'Consolas';" +
            "-fx-text-fill: " + Theme.YELLOW + ";" +
            "-fx-effect: dropshadow(three-pass-box," + Theme.YELLOW + ",8,0.3,0,0);"
        );

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(14, 18, 14, 18));
        toolbar.setStyle(Theme.card());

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
        loadBtn.setOnAction(e -> loadData());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button calcAllBtn = CyberUI.btnGreen("⚡  Tính lương TẤT CẢ");
        calcAllBtn.setOnAction(e -> calculateAll());

        toolbar.getChildren().addAll(label("Tháng:"), monthBox, label("Năm:"), yearBox, loadBtn, spacer, calcAllBtn);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(title, toolbar, table);
    }

    private TableView<Payroll> buildTable() {
        TableView<Payroll> tv = new TableView<>(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setFixedCellSize(46);
        tv.setStyle(Theme.tableStyle());
        tv.getStylesheets().add("data:text/css," +
            ".table-view .column-header{-fx-background-color:" + Theme.BG_SURFACE + ";-fx-border-color:" + Theme.BORDER + ";}" +
            ".table-view .column-header .label{-fx-text-fill:" + Theme.YELLOW + ";-fx-font-family:Consolas;-fx-font-size:13;-fx-font-weight:bold;}" +
            ".table-view .table-row-cell{-fx-background-color:" + Theme.BG_PANEL + ";-fx-border-color:" + Theme.BORDER + ";}" +
            ".table-view .table-row-cell:odd{-fx-background-color:" + Theme.BG_SURFACE + ";}" +
            ".table-view .table-cell{-fx-text-fill:" + Theme.TEXT_MAIN + ";-fx-font-size:13;-fx-font-family:Consolas;-fx-padding:0 10;}"
        );

        TableColumn<Payroll, String> colUser = new TableColumn<>("Nhân viên");
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<Payroll, Double> colHours = new TableColumn<>("Tổng giờ");
        colHours.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        colHours.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f h", v));
            }
        });

        TableColumn<Payroll, BigDecimal> colRate = new TableColumn<>("Đơn giá/giờ");
        colRate.setCellValueFactory(new PropertyValueFactory<>("hourlyRate"));
        colRate.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,.0f₫", v.doubleValue()));
            }
        });

        TableColumn<Payroll, BigDecimal> colTotal = new TableColumn<>("Tổng lương");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalSalary"));
        colTotal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(String.format("%,.0f₫", v.doubleValue()));
                setStyle("-fx-text-fill:" + Theme.GREEN + ";-fx-font-weight:bold;-fx-font-family:Consolas;");
            }
        });

        TableColumn<Payroll, String> colStatus = new TableColumn<>("Trạng thái");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText("PAID".equals(v) ? "✓ Đã trả" : "○ Chưa trả");
                setStyle("PAID".equals(v) ? "-fx-text-fill:" + Theme.GREEN + ";-fx-font-family:Consolas;" : "-fx-text-fill:" + Theme.YELLOW + ";-fx-font-family:Consolas;");
            }
        });

        TableColumn<Payroll, Void> colAct = new TableColumn<>("Thao tác");
        colAct.setPrefWidth(120);
        colAct.setCellFactory(col -> new TableCell<>() {
            final Button payBtn = CyberUI.btnGreen("💰 Trả lương");
            {
                payBtn.setStyle(payBtn.getStyle() + "-fx-padding:5 10;-fx-font-size:12;");
                payBtn.setOnAction(e -> markPaid(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Payroll p = getTableView().getItems().get(getIndex());
                payBtn.setDisable("PAID".equals(p.getStatus()));
                setGraphic(payBtn);
            }
        });

        tv.getColumns().addAll(colUser, colHours, colRate, colTotal, colStatus, colAct);
        return tv;
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_PAYROLL_BY_MONTH",
                    Map.of("month", monthBox.getValue(), "year", yearBox.getValue()));
                if (resp.isSuccess()) {
                    List<Payroll> items = (List<Payroll>) resp.getData();
                    Platform.runLater(() -> data.setAll(items));
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void calculateAll() {
        if (!AlertUtil.confirm("Xác nhận", "Tính lương cho TẤT CẢ nhân viên tháng " + monthBox.getValue() + "/" + yearBox.getValue() + "?")) return;
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("CALCULATE_ALL_PAYROLL",
                    Map.of("month", monthBox.getValue(), "year", yearBox.getValue()));
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                    else AlertUtil.showError("Lỗi", resp.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void markPaid(Payroll p) {
        if (!AlertUtil.confirm("Xác nhận", "Đánh dấu đã trả lương cho " + p.getUsername() + "?")) return;
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("MARK_PAYROLL_PAID", p.getId());
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                    else AlertUtil.showError("Lỗi", resp.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas';");
        return l;
    }
}
