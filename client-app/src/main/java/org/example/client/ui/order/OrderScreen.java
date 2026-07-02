package org.example.client.ui.order;

import org.example.client.service.ClientSession;
import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.dto.SearchFilter;
import org.example.shared.model.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderScreen extends VBox {
    private TableView<Order> table;
    private final ObservableList<Order> data = FXCollections.observableArrayList();
    private ComboBox<String> filterStatus;
    private TextField searchField;
    private int currentPage = 1;
    private Label pageLabel;
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public OrderScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");
        buildUI();
        loadData();
    }

    private void buildUI() {
        Label title = new Label("[ QUẢN LÝ ĐƠN HÀNG ]");
        title.setStyle(
                "-fx-font-size: 16; -fx-font-weight: bold; -fx-font-family: 'Consolas';" +
                        "-fx-text-fill: " + Theme.CYAN + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.CYAN + ",8,0.3,0,0);"
        );

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(14, 18, 14, 18));
        toolbar.setStyle(Theme.card());

        searchField = CyberUI.input("🔍  Tên khách hàng...");
        searchField.setPrefWidth(220);

        filterStatus = new ComboBox<>(FXCollections.observableArrayList("Tất cả", "PENDING", "COMPLETED", "CANCELLED"));
        filterStatus.setValue("Tất cả");
        filterStatus.setStyle(Theme.comboStyle());
        filterStatus.setOnAction(e -> { currentPage = 1; loadData(); });

        Button searchBtn = CyberUI.btnCyan("🔍  Tìm");
        searchBtn.setOnAction(e -> { currentPage = 1; loadData(); });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newOrderBtn = CyberUI.btnGreen("＋  Tạo đơn hàng");
        newOrderBtn.setOnAction(e -> showNewOrderForm());

        toolbar.getChildren().addAll(searchField, filterStatus, searchBtn, spacer, newOrderBtn);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        HBox pages = new HBox(14);
        pages.setAlignment(Pos.CENTER);
        pages.setPadding(new Insets(8));
        Button prev = CyberUI.btnCyan("◀");
        Button next = CyberUI.btnCyan("▶");
        pageLabel = new Label("Trang 1");
        pageLabel.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas'; -fx-font-size: 14;");
        prev.setOnAction(e -> { if (currentPage > 1) { currentPage--; loadData(); } });
        next.setOnAction(e -> { currentPage++; loadData(); });
        pages.getChildren().addAll(prev, pageLabel, next);

        getChildren().addAll(title, toolbar, table, pages);
    }

    private TableView<Order> buildTable() {
        TableView<Order> tv = new TableView<>(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setFixedCellSize(46);
        tv.setStyle(Theme.tableStyle());
        tv.getStylesheets().add("data:text/css," +
                ".table-view .column-header{-fx-background-color:" + Theme.BG_SURFACE + ";-fx-border-color:" + Theme.BORDER + ";}" +
                ".table-view .column-header .label{-fx-text-fill:" + Theme.CYAN_DIM + ";-fx-font-family:Consolas;-fx-font-size:13;-fx-font-weight:bold;}" +
                ".table-view .table-row-cell{-fx-background-color:" + Theme.BG_PANEL + ";-fx-border-color:" + Theme.BORDER + ";}" +
                ".table-view .table-row-cell:odd{-fx-background-color:" + Theme.BG_SURFACE + ";}" +
                ".table-view .table-cell{-fx-text-fill:" + Theme.TEXT_MAIN + ";-fx-font-size:13;-fx-font-family:Consolas;-fx-padding:0 10;}"
        );

        TableColumn<Order, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(55);

        TableColumn<Order, String> colCustomer = new TableColumn<>("Khách hàng");
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        TableColumn<Order, String> colDate = new TableColumn<>("Thời gian");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(DTF) : ""));
        colDate.setPrefWidth(140);

        TableColumn<Order, String> colStatus = new TableColumn<>("Trạng thái");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                switch (item) {
                    case "COMPLETED":
                        setStyle("-fx-text-fill: #44bd32; -fx-font-weight: bold;");
                        break;
                    case "CANCELLED":
                        setStyle("-fx-text-fill: #e94560; -fx-font-weight: bold;");
                        break;
                    default:
                        setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
                        break;
                }
            }
        });

        TableColumn<Order, BigDecimal> colTotal = new TableColumn<>("Tổng tiền (₫)");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colTotal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(String.format("%,.0f", item.doubleValue()));
                setStyle("-fx-text-fill: " + Theme.GREEN + "; -fx-font-family: Consolas;");
            }
        });

        TableColumn<Order, Void> colAct = new TableColumn<>("Thao tác");
        colAct.setPrefWidth(190);
        colAct.setCellFactory(col -> new TableCell<>() {
            final Button viewBtn = CyberUI.btnCyan("👁");
            final Button completeBtn = CyberUI.btnGreen("✓");
            final Button cancelBtn = CyberUI.btnRed("✕");
            {
                viewBtn.setStyle(viewBtn.getStyle() + "-fx-padding:5 10;-fx-font-size:12;");
                completeBtn.setStyle(completeBtn.getStyle() + "-fx-padding:5 10;-fx-font-size:12;");
                cancelBtn.setStyle(cancelBtn.getStyle() + "-fx-padding:5 10;-fx-font-size:12;");
                viewBtn.setOnAction(e -> showDetail(getTableView().getItems().get(getIndex())));
                completeBtn.setOnAction(e -> updateStatus(getTableView().getItems().get(getIndex()), "COMPLETED"));
                cancelBtn.setOnAction(e -> updateStatus(getTableView().getItems().get(getIndex()), "CANCELLED"));
                if (!ClientSession.isAdmin()) { completeBtn.setDisable(true); cancelBtn.setDisable(true); }
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                HBox box = new HBox(6, viewBtn, completeBtn, cancelBtn);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        tv.getColumns().addAll(colId, colCustomer, colDate, colStatus, colTotal, colAct);
        return tv;
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        new Thread(() -> {
            try {
                SearchFilter filter = new SearchFilter();
                filter.setKeyword(searchField.getText().trim());
                String status = filterStatus.getValue();
                if (!"Tất cả".equals(status)) filter.setStatus(status);
                filter.setPage(currentPage);
                filter.setPageSize(14);
                Response resp = NetworkService.getInstance().send("GET_ORDERS", filter);
                if (resp.isSuccess()) {
                    List<Order> items = (List<Order>) resp.getData();
                    Platform.runLater(() -> { data.setAll(items); pageLabel.setText("Trang " + currentPage); });
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    // ── POPUP: Tạo đơn hàng mới ─────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void showNewOrderForm() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.UNDECORATED);

        VBox root = new VBox(0);
        root.setStyle(Theme.dialogCard() + "-fx-padding: 0;");

        HBox header = new HBox();
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle("-fx-background-color: " + Theme.BG_DEEP + "; -fx-background-radius: 14 14 0 0;");
        Label headerTitle = new Label("[ TẠO ĐƠN HÀNG MỚI ]");
        headerTitle.setStyle("-fx-font-size:14;-fx-font-weight:bold;-fx-font-family:'Consolas';-fx-text-fill:" + Theme.CYAN + ";");
        Region hSpacer = new Region(); HBox.setHgrow(hSpacer, Priority.ALWAYS);
        Button closeX = new Button("✕");
        closeX.setStyle("-fx-background-color:transparent;-fx-text-fill:" + Theme.TEXT_DIM + ";-fx-cursor:hand;-fx-font-size:16;");
        closeX.setOnAction(e -> dialog.close());
        header.getChildren().addAll(headerTitle, hSpacer, closeX);

        // Left: chọn khách hàng + sản phẩm
        VBox left = new VBox(12);
        left.setPrefWidth(400);
        left.setPadding(new Insets(20, 16, 20, 24));

        ComboBox<Customer> customerBox = new ComboBox<>();
        customerBox.setPromptText("Chọn khách hàng");
        customerBox.setMaxWidth(Double.MAX_VALUE);
        customerBox.setStyle(Theme.comboStyle());
        customerBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Customer c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null : c.getName() + " — " + c.getPhone() + " (★" + c.getLoyaltyPoints() + ")");
            }
        });
        customerBox.setButtonCell(customerBox.getCellFactory().call(null));

        ComboBox<Product> productBox = new ComboBox<>();
        productBox.setPromptText("Chọn sản phẩm");
        productBox.setMaxWidth(Double.MAX_VALUE);
        productBox.setStyle(Theme.comboStyle());
        productBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getName() + " — " + String.format("%,.0f₫", p.getPrice().doubleValue()) + " (Tồn:" + p.getQuantity() + ")");
            }
        });
        productBox.setButtonCell(productBox.getCellFactory().call(null));

        TextField qtyField = CyberUI.input("Số lượng");
        qtyField.setText("1");

        Button addItemBtn = CyberUI.btnCyan("＋  Thêm vào giỏ");
        addItemBtn.setMaxWidth(Double.MAX_VALUE);

        // Voucher row
        TextField voucherField = CyberUI.input("Nhập mã voucher (tùy chọn)");
        Button applyVoucherBtn = CyberUI.btnMagenta("Áp dụng");
        HBox voucherRow = new HBox(8, voucherField, applyVoucherBtn);
        HBox.setHgrow(voucherField, Priority.ALWAYS);

        left.getChildren().addAll(
                CyberUI.fieldLabel("KHÁCH HÀNG"), customerBox,
                CyberUI.fieldLabel("SẢN PHẨM"), productBox,
                CyberUI.fieldLabel("SỐ LƯỢNG"), qtyField,
                addItemBtn,
                CyberUI.fieldLabel("MÃ VOUCHER"), voucherRow
        );

        // Right: giỏ hàng
        VBox right = new VBox(10);
        right.setPrefWidth(400);
        right.setPadding(new Insets(20, 24, 20, 16));

        ObservableList<OrderItem> cartItems = FXCollections.observableArrayList();
        TableView<OrderItem> cartTable = new TableView<>(cartItems);
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        cartTable.setStyle(Theme.tableStyle());
        cartTable.setPrefHeight(220);
        cartTable.getStylesheets().add("data:text/css," +
                ".table-view .column-header .label{-fx-text-fill:" + Theme.CYAN_DIM + ";-fx-font-family:Consolas;-fx-font-size:12;}" +
                ".table-view .table-cell{-fx-text-fill:" + Theme.TEXT_MAIN + ";-fx-font-size:12;-fx-font-family:Consolas;}"
        );

        TableColumn<OrderItem, String> ci1 = new TableColumn<>("Sản phẩm");
        ci1.setCellValueFactory(new PropertyValueFactory<>("productName"));
        TableColumn<OrderItem, Integer> ci2 = new TableColumn<>("SL");
        ci2.setCellValueFactory(new PropertyValueFactory<>("quantity")); ci2.setMaxWidth(50);
        TableColumn<OrderItem, BigDecimal> ci4 = new TableColumn<>("Thành tiền");
        ci4.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        ci4.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,.0f", v.doubleValue()));
            }
        });
        TableColumn<OrderItem, Void> ciDel = new TableColumn<>("");
        ciDel.setMaxWidth(40);
        ciDel.setCellFactory(c -> new TableCell<>() {
            final Button del = new Button("✕");
            { del.setStyle("-fx-background-color:transparent;-fx-text-fill:" + Theme.RED + ";-fx-cursor:hand;"); del.setOnAction(e -> cartItems.remove(getIndex())); }
            @Override protected void updateItem(Void v, boolean empty) { super.updateItem(v, empty); setGraphic(empty ? null : del); }
        });
        cartTable.getColumns().addAll(ci1, ci2, ci4, ciDel);

        Label subAmountLabel = new Label("Tạm tính: 0 ₫");
        subAmountLabel.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas'; -fx-font-size: 13;");
        Label discountLabel = new Label("Giảm giá: 0 ₫");
        discountLabel.setStyle("-fx-text-fill: " + Theme.MAGENTA + "; -fx-font-family: 'Consolas'; -fx-font-size: 13;");
        Label totalLabel = new Label("TỔNG: 0 ₫");
        totalLabel.setStyle("-fx-text-fill: " + Theme.GREEN + "; -fx-font-family: 'Consolas'; -fx-font-size: 18; -fx-font-weight: bold;");

        TextArea noteField = CyberUI.textArea("Ghi chú đơn hàng...", 2);

        Label errLabel = CyberUI.errorLabel();
        Button createBtn = CyberUI.btnGreen("✓  TẠO ĐƠN HÀNG");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setStyle(createBtn.getStyle() + "-fx-font-size:14;-fx-padding:12 20;");

        right.getChildren().addAll(
                CyberUI.fieldLabel("GIỎ HÀNG"), cartTable,
                subAmountLabel, discountLabel, totalLabel,
                CyberUI.fieldLabel("GHI CHÚ"), noteField,
                errLabel, createBtn
        );

        // ── state ──
        final BigDecimal[] appliedDiscount = {BigDecimal.ZERO};
        final String[] appliedVoucherCode = {null};

        Runnable recalc = () -> {
            BigDecimal sub = cartItems.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal total = sub.subtract(appliedDiscount[0]);
            if (total.signum() < 0) total = BigDecimal.ZERO;
            subAmountLabel.setText("Tạm tính: " + String.format("%,.0f ₫", sub.doubleValue()));
            discountLabel.setText("Giảm giá: " + String.format("%,.0f ₫", appliedDiscount[0].doubleValue()));
            totalLabel.setText("TỔNG: " + String.format("%,.0f ₫", total.doubleValue()));
        };

        addItemBtn.setOnAction(e -> {
            Product p = productBox.getValue();
            if (p == null) { errLabel.setText("⚠  Chọn sản phẩm."); return; }
            int qty;
            try { qty = Integer.parseInt(qtyField.getText().trim()); } catch (Exception ex) { errLabel.setText("⚠  Số lượng không hợp lệ."); return; }
            if (qty <= 0) { errLabel.setText("⚠  Số lượng phải > 0."); return; }
            cartItems.add(new OrderItem(p.getId(), p.getName(), qty, p.getPrice()));
            recalc.run();
            errLabel.setText("");
        });

        applyVoucherBtn.setOnAction(e -> {
            String code = voucherField.getText().trim();
            if (code.isEmpty()) { errLabel.setText("⚠  Nhập mã voucher."); return; }
            BigDecimal sub = cartItems.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sub.signum() == 0) { errLabel.setText("⚠  Thêm sản phẩm vào giỏ trước."); return; }
            new Thread(() -> {
                try {
                    Response resp = NetworkService.getInstance().send("VALIDATE_VOUCHER", Map.of("code", code, "orderAmount", sub));
                    Platform.runLater(() -> {
                        if (resp.isSuccess()) {
                            Map<String, Object> vdata = (Map<String, Object>) resp.getData();
                            appliedDiscount[0] = (BigDecimal) vdata.get("discountAmount");
                            appliedVoucherCode[0] = code;
                            recalc.run();
                            errLabel.setText("");
                            AlertUtil.showSuccess("Áp dụng voucher thành công! Giảm " + String.format("%,.0f₫", appliedDiscount[0].doubleValue()));
                        } else {
                            errLabel.setText("⚠  " + resp.getMessage());
                        }
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> errLabel.setText("⚠  " + ex.getMessage()));
                }
            }).start();
        });

        createBtn.setOnAction(e -> {
            if (customerBox.getValue() == null) { errLabel.setText("⚠  Chọn khách hàng."); return; }
            if (cartItems.isEmpty()) { errLabel.setText("⚠  Giỏ hàng trống."); return; }

            BigDecimal sub = cartItems.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal total = sub.subtract(appliedDiscount[0]);
            if (total.signum() < 0) total = BigDecimal.ZERO;

            Order order = new Order();
            order.setCustomerId(customerBox.getValue().getId());
            order.setCustomerName(customerBox.getValue().getName());
            order.setCreatedByUserId(ClientSession.getCurrentUser().getId());
            order.setSubAmount(sub);
            order.setDiscountAmount(appliedDiscount[0]);
            order.setTotalAmount(total);
            order.setVoucherCode(appliedVoucherCode[0]);
            order.setNote(noteField.getText().trim());
            order.setItems(new ArrayList<>(cartItems));

            createBtn.setDisable(true);
            new Thread(() -> {
                try {
                    Response resp = NetworkService.getInstance().send("CREATE_ORDER", order);
                    Platform.runLater(() -> {
                        createBtn.setDisable(false);
                        if (resp.isSuccess()) { dialog.close(); loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                        else errLabel.setText("⚠  " + resp.getMessage());
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> { createBtn.setDisable(false); errLabel.setText("⚠  " + ex.getMessage()); });
                }
            }).start();
        });

        HBox content = new HBox(left, right);
        VBox body = new VBox(header, content);
        root.getChildren().add(body);

        dialog.setScene(new Scene(root));

        // Load customers + products vào ComboBox
        new Thread(() -> {
            try {
                Response r1 = NetworkService.getInstance().send("GET_ALL_CUSTOMERS", null);
                SearchFilter pf = new SearchFilter(); pf.setPageSize(999);
                Response r2 = NetworkService.getInstance().send("GET_PRODUCTS", pf);
                Platform.runLater(() -> {
                    if (r1.isSuccess()) customerBox.setItems(FXCollections.observableArrayList((List<Customer>) r1.getData()));
                    if (r2.isSuccess()) {
                        Map<String, Object> res = (Map<String, Object>) r2.getData();
                        productBox.setItems(FXCollections.observableArrayList((List<Product>) res.get("items")));
                    }
                });
            } catch (Exception ignored) {}
        }).start();

        dialog.showAndWait();
    }

    // ── Chi tiết đơn hàng ────────────────────────────────────────────────

    private void showDetail(Order order) {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_ORDER", order.getId());
                if (resp.isSuccess()) {
                    Order full = (Order) resp.getData();
                    Platform.runLater(() -> {
                        StringBuilder sb = new StringBuilder();
                        for (OrderItem item : full.getItems()) {
                            sb.append(item.getProductName()).append(" x").append(item.getQuantity())
                                    .append(" = ").append(String.format("%,.0f₫", item.getSubtotal().doubleValue())).append("\n");
                        }
                        sb.append("\nTạm tính: ").append(String.format("%,.0f₫", full.getSubAmount() != null ? full.getSubAmount().doubleValue() : 0));
                        sb.append("\nGiảm giá: ").append(String.format("%,.0f₫", full.getDiscountAmount() != null ? full.getDiscountAmount().doubleValue() : 0));
                        if (full.getVoucherCode() != null) sb.append(" (").append(full.getVoucherCode()).append(")");
                        sb.append("\nTổng: ").append(String.format("%,.0f₫", full.getTotalAmount().doubleValue()));
                        sb.append("\nĐiểm tích lũy: +").append(full.getPointsEarned());
                        if (full.getNote() != null && !full.getNote().isBlank()) sb.append("\nGhi chú: ").append(full.getNote());

                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Chi tiết đơn #" + full.getId());
                        alert.setHeaderText("Khách: " + full.getCustomerName() + " | Trạng thái: " + full.getStatus());
                        alert.setContentText(sb.toString());
                        alert.showAndWait();
                    });
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void updateStatus(Order order, String status) {
        if (!AlertUtil.confirm("Xác nhận", "Đổi trạng thái đơn #" + order.getId() + " thành " + status + "?")) return;
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("UPDATE_ORDER_STATUS",
                        Map.of("orderId", order.getId(), "status", status));
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                    else AlertUtil.showError("Lỗi", resp.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }
}
