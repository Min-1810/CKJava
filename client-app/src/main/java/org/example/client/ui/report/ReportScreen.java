package org.example.client.ui.report;

import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.dto.SearchFilter;
import org.example.shared.model.Order;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ReportScreen extends VBox {

    public ReportScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");
        buildUI();
    }

    private void buildUI() {
        Label title = new Label("[ BÁO CÁO DOANH THU ]");
        title.setStyle(
                "-fx-font-size: 16; -fx-font-weight: bold; -fx-font-family: 'Consolas';" +
                        "-fx-text-fill: " + Theme.YELLOW + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.YELLOW + ",8,0.3,0,0);"
        );

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: " + Theme.BG_PANEL + ";");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        tabs.getTabs().addAll(buildDailyTab(), buildMonthlyTab(), buildTopProductsTab());

        getChildren().addAll(title, tabs);
    }

    private Tab buildDailyTab() {
        Tab tab = new Tab("📅 Theo ngày");
        VBox content = new VBox(14);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");

        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_LEFT);
        DatePicker fromDate = new DatePicker(LocalDate.now().minusDays(6));
        DatePicker toDate = new DatePicker(LocalDate.now());
        fromDate.setStyle(Theme.comboStyle());
        toDate.setStyle(Theme.comboStyle());
        Button loadBtn = CyberUI.btnCyan("🔍 Xem báo cáo");
        controls.getChildren().addAll(label("Từ:"), fromDate, label("Đến:"), toDate, loadBtn);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Doanh thu theo ngày");
        chart.setLegendVisible(false);
        chart.setPrefHeight(280);
        VBox.setVgrow(chart, Priority.ALWAYS);

        Label totalLabel = new Label();
        totalLabel.setStyle("-fx-text-fill: " + Theme.GREEN + "; -fx-font-family: 'Consolas'; -fx-font-size: 15; -fx-font-weight: bold;");

        loadBtn.setOnAction(e -> {
            LocalDate from = fromDate.getValue(), to = toDate.getValue();
            if (from == null || to == null || from.isAfter(to)) { AlertUtil.showWarning("Lỗi", "Khoảng ngày không hợp lệ."); return; }
            loadBtn.setDisable(true);
            new Thread(() -> {
                try {
                    SearchFilter filter = new SearchFilter();
                    filter.setStatus("COMPLETED");
                    filter.setPageSize(9999);
                    Response resp = NetworkService.getInstance().send("GET_ORDERS", filter);
                    if (resp.isSuccess()) {
                        @SuppressWarnings("unchecked")
                        List<Order> orders = (List<Order>) resp.getData();
                        TreeMap<String, BigDecimal> byDay = new TreeMap<>();
                        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
                        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) byDay.put(d.format(fmt), BigDecimal.ZERO);
                        for (Order o : orders) {
                            if (o.getCreatedAt() == null) continue;
                            LocalDate d = o.getCreatedAt().toLocalDate();
                            if (!d.isBefore(from) && !d.isAfter(to)) byDay.merge(d.format(fmt), o.getTotalAmount(), BigDecimal::add);
                        }
                        BigDecimal grand = byDay.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                        Platform.runLater(() -> {
                            loadBtn.setDisable(false);
                            XYChart.Series<String, Number> series = new XYChart.Series<>();
                            byDay.forEach((day, rev) -> series.getData().add(new XYChart.Data<>(day, rev)));
                            chart.getData().setAll(series);
                            totalLabel.setText("Tổng doanh thu: " + String.format("%,.0f ₫", grand.doubleValue()));
                        });
                    }
                } catch (Exception ex) {
                    Platform.runLater(() -> { loadBtn.setDisable(false); AlertUtil.showError("Lỗi", ex.getMessage()); });
                }
            }).start();
        });

        content.getChildren().addAll(controls, chart, totalLabel);
        tab.setContent(content);
        return tab;
    }

    private Tab buildMonthlyTab() {
        Tab tab = new Tab("📆 Theo tháng");
        VBox content = new VBox(14);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");

        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_LEFT);
        int curYear = LocalDate.now().getYear();
        ComboBox<Integer> yearBox = new ComboBox<>(FXCollections.observableArrayList(curYear - 2, curYear - 1, curYear));
        yearBox.setValue(curYear);
        yearBox.setStyle(Theme.comboStyle());
        Button loadBtn = CyberUI.btnCyan("🔍 Xem báo cáo");
        controls.getChildren().addAll(label("Năm:"), yearBox, loadBtn);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Doanh thu theo tháng");
        chart.setLegendVisible(false);
        chart.setPrefHeight(300);
        VBox.setVgrow(chart, Priority.ALWAYS);

        Label totalLabel = new Label();
        totalLabel.setStyle("-fx-text-fill: " + Theme.GREEN + "; -fx-font-family: 'Consolas'; -fx-font-size: 15; -fx-font-weight: bold;");

        loadBtn.setOnAction(e -> {
            int year = yearBox.getValue();
            loadBtn.setDisable(true);
            new Thread(() -> {
                try {
                    SearchFilter filter = new SearchFilter();
                    filter.setStatus("COMPLETED");
                    filter.setPageSize(9999);
                    Response resp = NetworkService.getInstance().send("GET_ORDERS", filter);
                    if (resp.isSuccess()) {
                        @SuppressWarnings("unchecked")
                        List<Order> orders = (List<Order>) resp.getData();
                        LinkedHashMap<String, BigDecimal> byMonth = new LinkedHashMap<>();
                        for (int m = 1; m <= 12; m++) byMonth.put("T" + m, BigDecimal.ZERO);
                        for (Order o : orders) {
                            if (o.getCreatedAt() == null || o.getCreatedAt().getYear() != year) continue;
                            byMonth.merge("T" + o.getCreatedAt().getMonthValue(), o.getTotalAmount(), BigDecimal::add);
                        }
                        BigDecimal total = byMonth.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                        Platform.runLater(() -> {
                            loadBtn.setDisable(false);
                            XYChart.Series<String, Number> series = new XYChart.Series<>();
                            byMonth.forEach((m, rev) -> series.getData().add(new XYChart.Data<>(m, rev)));
                            chart.getData().setAll(series);
                            totalLabel.setText("Tổng doanh thu năm " + year + ": " + String.format("%,.0f ₫", total.doubleValue()));
                        });
                    }
                } catch (Exception ex) {
                    Platform.runLater(() -> { loadBtn.setDisable(false); AlertUtil.showError("Lỗi", ex.getMessage()); });
                }
            }).start();
        });

        content.getChildren().addAll(controls, chart, totalLabel);
        tab.setContent(content);
        return tab;
    }

    private Tab buildTopProductsTab() {
        Tab tab = new Tab("🏆 Bán chạy");
        VBox content = new VBox(14);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");

        Button loadBtn = CyberUI.btnMagenta("🔄 Tải dữ liệu");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Top sản phẩm theo doanh thu");
        chart.setLegendVisible(false);
        chart.setPrefHeight(360);
        VBox.setVgrow(chart, Priority.ALWAYS);

        loadBtn.setOnAction(e -> {
            loadBtn.setDisable(true);
            new Thread(() -> {
                try {
                    SearchFilter filter = new SearchFilter();
                    filter.setStatus("COMPLETED");
                    filter.setPageSize(9999);
                    Response resp = NetworkService.getInstance().send("GET_ORDERS", filter);
                    if (resp.isSuccess()) {
                        @SuppressWarnings("unchecked")
                        List<Order> orders = (List<Order>) resp.getData();
                        Map<String, BigDecimal> byProduct = new TreeMap<>();
                        for (Order o : orders) {
                            if (o.getItems() == null) continue;
                            for (var item : o.getItems()) byProduct.merge(item.getProductName(), item.getSubtotal(), BigDecimal::add);
                        }
                        List<Map.Entry<String, BigDecimal>> sorted = byProduct.entrySet().stream()
                                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                                .limit(10).toList();
                        Platform.runLater(() -> {
                            loadBtn.setDisable(false);
                            XYChart.Series<String, Number> series = new XYChart.Series<>();
                            sorted.forEach(entry -> series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue())));
                            chart.getData().setAll(series);
                        });
                    }
                } catch (Exception ex) {
                    Platform.runLater(() -> { loadBtn.setDisable(false); AlertUtil.showError("Lỗi", ex.getMessage()); });
                }
            }).start();
        });

        content.getChildren().addAll(loadBtn, chart);
        tab.setContent(content);
        return tab;
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas';");
        return l;
    }
}
