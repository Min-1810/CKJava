package org.example.client.ui.stock;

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
import java.util.*;

public class StockScreen extends VBox {

    public StockScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");
        Label title = new Label("[ QUẢN LÝ KHO ]");
        title.setStyle("-fx-font-size:16;-fx-font-weight:bold;-fx-font-family:\'Consolas\';-fx-text-fill:" + Theme.GREEN + ";-fx-effect:dropshadow(three-pass-box," + Theme.GREEN + ",8,0.3,0,0);");
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        tabs.getTabs().addAll(buildTransactionTab(), buildLowStockTab(), buildStockCheckTab());
        getChildren().addAll(title, tabs);
    }

    // ── TAB 1: Phiếu nhập/xuất ─────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private Tab buildTransactionTab() {
        Tab tab = new Tab("📦 Nhập / Xuất kho");
        ObservableList<StockTransaction> data = FXCollections.observableArrayList();
        ComboBox<String> typeFilter = new ComboBox<>(FXCollections.observableArrayList("Tất cả", "IMPORT", "EXPORT"));
        typeFilter.setValue("Tất cả"); typeFilter.setStyle(Theme.comboStyle());
        Runnable reload = () -> loadTransactions(data, typeFilter.getValue());

        HBox toolbar = new HBox(12); toolbar.setAlignment(Pos.CENTER_LEFT);
        Button importBtn = CyberUI.btnGreen("⬇  Nhập kho");
        Button exportBtn = CyberUI.btnRed("⬆  Xuất kho");
        importBtn.setOnAction(e -> showTransactionForm("IMPORT", reload));
        exportBtn.setOnAction(e -> showTransactionForm("EXPORT", reload));
        Button reloadBtn = CyberUI.btnCyan("🔄 Tải lại");
        reloadBtn.setOnAction(e -> reload.run());
        toolbar.getChildren().addAll(importBtn, exportBtn, lbl("Lọc:"), typeFilter, reloadBtn);

        TableView<StockTransaction> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(Theme.tableStyle()); table.setFixedCellSize(44);
        VBox.setVgrow(table, Priority.ALWAYS);
        applyTableCss(table, Theme.CYAN_DIM);

        TableColumn<StockTransaction,Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id")); colId.setMaxWidth(50);
        TableColumn<StockTransaction,String> colType = new TableColumn<>("Loại");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                setText("IMPORT".equals(v)?"⬇ Nhập":"⬆ Xuất");
                setStyle("IMPORT".equals(v)?"-fx-text-fill:"+Theme.GREEN+";-fx-font-family:Consolas;":"-fx-text-fill:"+Theme.RED+";-fx-font-family:Consolas;");
            }
        });
        TableColumn<StockTransaction,String> colMeta = new TableColumn<>("NCC / Lý do");
        colMeta.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getSupplier()!=null?c.getValue().getSupplier():(c.getValue().getReason()!=null?c.getValue().getReason():"")));
        TableColumn<StockTransaction,String> colDate = new TableColumn<>("Thời gian");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getCreatedAt()!=null?c.getValue().getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")):""));
        TableColumn<StockTransaction,BigDecimal> colVal = new TableColumn<>("Giá trị (₫)");
        colVal.setCellValueFactory(new PropertyValueFactory<>("totalValue"));
        colVal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty||v==null?null:String.format("%,.0f",v.doubleValue()));
            }
        });
        table.getColumns().addAll(colId, colType, colMeta, colDate, colVal);

        VBox content = new VBox(12, toolbar, table);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color:"+Theme.BG_DEEP+";");
        tab.setContent(content);
        reload.run();
        return tab;
    }

    private void loadTransactions(ObservableList<StockTransaction> data, String type) {
        new Thread(() -> {
            try {
                Map<String,Object> req = new HashMap<>();
                req.put("type", "Tất cả".equals(type)?null:type);
                req.put("page", 1); req.put("pageSize", 100);
                Response resp = NetworkService.getInstance().send("GET_STOCK_TRANSACTIONS", req);
                if (resp.isSuccess()) {
                    @SuppressWarnings("unchecked") List<StockTransaction> items = (List<StockTransaction>) resp.getData();
                    Platform.runLater(() -> data.setAll(items));
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    @SuppressWarnings("unchecked")
    private void showTransactionForm(String type, Runnable onSuccess) {
        boolean isImport = "IMPORT".equals(type);
        String accent = isImport ? Theme.GREEN : Theme.RED;
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        VBox root = new VBox(0);
        root.setStyle("-fx-background-color:"+Theme.BG_PANEL+";-fx-border-color:"+accent+";-fx-border-width:1;-fx-border-radius:14;-fx-background-radius:14;");

        HBox header = new HBox();
        header.setPadding(new Insets(16,20,16,20));
        header.setStyle("-fx-background-color:"+Theme.BG_DEEP+";-fx-background-radius:14 14 0 0;");
        Label htitle = new Label(isImport?"[ PHIẾU NHẬP KHO ]":"[ PHIẾU XUẤT KHO ]");
        htitle.setStyle("-fx-font-size:14;-fx-font-weight:bold;-fx-font-family:\'Consolas\';-fx-text-fill:"+accent+";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button closeX = new Button("✕");
        closeX.setStyle("-fx-background-color:transparent;-fx-text-fill:"+Theme.TEXT_DIM+";-fx-cursor:hand;-fx-font-size:16;");
        closeX.setOnAction(e -> popup.close());
        header.getChildren().addAll(htitle, sp, closeX);

        VBox left = new VBox(12); left.setPrefWidth(380); left.setPadding(new Insets(20,16,20,24));
        TextField metaF = CyberUI.input(isImport?"Nhà cung cấp":"Lý do xuất kho");
        ComboBox<Product> productBox = new ComboBox<>();
        productBox.setPromptText("Chọn sản phẩm"); productBox.setMaxWidth(Double.MAX_VALUE); productBox.setStyle(Theme.comboStyle());
        productBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty||p==null?null:p.getName()+" (Tồn:"+p.getQuantity()+")");
            }
        });
        productBox.setButtonCell(productBox.getCellFactory().call(null));
        TextField qtyF = CyberUI.input("Số lượng");
        TextField priceF = CyberUI.input("Đơn giá (₫)");
        Button addBtn = CyberUI.btnCyan("＋  Thêm"); addBtn.setMaxWidth(Double.MAX_VALUE);
        left.getChildren().addAll(
            CyberUI.fieldLabel(isImport?"NHÀ CUNG CẤP":"LÝ DO"), metaF,
            CyberUI.fieldLabel("SẢN PHẨM"), productBox,
            CyberUI.fieldLabel("SỐ LƯỢNG"), qtyF,
            CyberUI.fieldLabel("ĐƠN GIÁ"), priceF, addBtn
        );

        VBox right = new VBox(10); right.setPrefWidth(380); right.setPadding(new Insets(20,24,20,16));
        ObservableList<StockTransactionItem> items = FXCollections.observableArrayList();
        TableView<StockTransactionItem> cart = new TableView<>(items);
        cart.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        cart.setPrefHeight(220); cart.setStyle(Theme.tableStyle());
        TableColumn<StockTransactionItem,String> ci1 = new TableColumn<>("Sản phẩm");
        ci1.setCellValueFactory(new PropertyValueFactory<>("productName"));
        TableColumn<StockTransactionItem,Integer> ci2 = new TableColumn<>("SL");
        ci2.setCellValueFactory(new PropertyValueFactory<>("quantity")); ci2.setMaxWidth(50);
        TableColumn<StockTransactionItem,BigDecimal> ci3 = new TableColumn<>("Thành tiền");
        ci3.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        ci3.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty||v==null?null:String.format("%,.0f",v.doubleValue()));
            }
        });
        TableColumn<StockTransactionItem,Void> ciDel = new TableColumn<>("");
        ciDel.setMaxWidth(36);
        ciDel.setCellFactory(c -> new TableCell<>() {
            final Button d = new Button("✕");
            { d.setStyle("-fx-background-color:transparent;-fx-text-fill:"+Theme.RED+";-fx-cursor:hand;"); d.setOnAction(e -> items.remove(getIndex())); }
            @Override protected void updateItem(Void v, boolean empty) { super.updateItem(v, empty); setGraphic(empty?null:d); }
        });
        cart.getColumns().addAll(ci1, ci2, ci3, ciDel);

        Label totalLbl = new Label("Tổng: 0 ₫");
        totalLbl.setStyle("-fx-text-fill:"+accent+";-fx-font-family:\'Consolas\';-fx-font-size:15;-fx-font-weight:bold;");
        TextArea noteF = CyberUI.textArea("Ghi chú...", 2);
        Label errLbl = CyberUI.errorLabel();
        Button createBtn = isImport ? CyberUI.btnGreen("✓  TẠO PHIẾU NHẬP") : CyberUI.btnRed("✓  TẠO PHIẾU XUẤT");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        right.getChildren().addAll(CyberUI.fieldLabel("DANH SÁCH"), cart, totalLbl, CyberUI.fieldLabel("GHI CHÚ"), noteF, errLbl, createBtn);

        Runnable recalc = () -> {
            BigDecimal t = items.stream().map(StockTransactionItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            totalLbl.setText("Tổng: "+String.format("%,.0f ₫",t.doubleValue()));
        };
        addBtn.setOnAction(e -> {
            Product p = productBox.getValue();
            if (p==null) { errLbl.setText("⚠  Chọn sản phẩm."); return; }
            int qty; BigDecimal price;
            try { qty = Integer.parseInt(qtyF.getText().trim()); } catch(Exception ex) { errLbl.setText("⚠  Số lượng không hợp lệ."); return; }
            try { price = new BigDecimal(priceF.getText().trim()); } catch(Exception ex) { errLbl.setText("⚠  Đơn giá không hợp lệ."); return; }
            if (!isImport && qty > p.getQuantity()) { errLbl.setText("⚠  Tồn kho chỉ còn "+p.getQuantity()+"."); return; }
            items.add(new StockTransactionItem(p.getId(), p.getName(), qty, price));
            recalc.run(); errLbl.setText("");
        });
        createBtn.setOnAction(e -> {
            if (items.isEmpty()) { errLbl.setText("⚠  Phiếu phải có ít nhất 1 sản phẩm."); return; }
            StockTransaction txn = new StockTransaction();
            txn.setType(type);
            if (isImport) txn.setSupplier(metaF.getText().trim()); else txn.setReason(metaF.getText().trim());
            txn.setTotalValue(items.stream().map(StockTransactionItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add));
            txn.setNote(noteF.getText().trim());
            txn.setItems(new ArrayList<>(items));
            createBtn.setDisable(true);
            new Thread(() -> {
                try {
                    Response resp = NetworkService.getInstance().send("CREATE_STOCK_TRANSACTION", txn);
                    Platform.runLater(() -> {
                        createBtn.setDisable(false);
                        if (resp.isSuccess()) { popup.close(); onSuccess.run(); AlertUtil.showSuccess(resp.getMessage()); }
                        else errLbl.setText("⚠  "+resp.getMessage());
                    });
                } catch(Exception ex) { Platform.runLater(() -> { createBtn.setDisable(false); errLbl.setText("⚠  "+ex.getMessage()); }); }
            }).start();
        });

        HBox body = new HBox(left, right);
        root.getChildren().addAll(header, body);
        popup.setScene(new Scene(root));

        new Thread(() -> {
            try {
                SearchFilter pf = new SearchFilter(); pf.setPageSize(999);
                Response r = NetworkService.getInstance().send("GET_PRODUCTS", pf);
                if (r.isSuccess()) {
                    @SuppressWarnings("unchecked") Map<String,Object> res = (Map<String,Object>) r.getData();
                    Platform.runLater(() -> productBox.setItems(FXCollections.observableArrayList((List<Product>) res.get("items"))));
                }
            } catch(Exception ignored) {}
        }).start();
        popup.showAndWait();
    }

    // ── TAB 2: Cảnh báo tồn kho thấp ─────────────────────────────────────
    @SuppressWarnings("unchecked")
    private Tab buildLowStockTab() {
        Tab tab = new Tab("⚠ Tồn kho thấp");
        ObservableList<Product> data = FXCollections.observableArrayList();
        Button refreshBtn = CyberUI.btnYellow("🔄 Làm mới");

        TableView<Product> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(Theme.tableStyle()); table.setFixedCellSize(44);
        VBox.setVgrow(table, Priority.ALWAYS);
        applyTableCss(table, Theme.YELLOW);

        TableColumn<Product,String> colName = new TableColumn<>("Sản phẩm");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Product,Integer> colQty = new TableColumn<>("Tồn kho");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colQty.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                setText(String.valueOf(v));
                setStyle("-fx-text-fill:"+Theme.RED+";-fx-font-weight:bold;-fx-font-family:Consolas;");
            }
        });
        TableColumn<Product,Integer> colThr = new TableColumn<>("Ngưỡng");
        colThr.setCellValueFactory(new PropertyValueFactory<>("lowStockThreshold")); colThr.setMaxWidth(80);
        TableColumn<Product,Void> colAct = new TableColumn<>("Cập nhật ngưỡng");
        colAct.setCellFactory(col -> new TableCell<>() {
            final TextField tf = new TextField(); final Button sv = CyberUI.btnCyan("Lưu");
            {
                tf.setPrefWidth(60); tf.setStyle(Theme.input());
                sv.setStyle(sv.getStyle()+"-fx-padding:4 10;-fx-font-size:11;");
                sv.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx<0||idx>=getTableView().getItems().size()) return;
                    Product p = getTableView().getItems().get(idx);
                    try {
                        int t = Integer.parseInt(tf.getText().trim());
                        new Thread(() -> {
                            try {
                                Response resp = NetworkService.getInstance().send("UPDATE_LOW_STOCK_THRESHOLD", Map.of("productId",p.getId(),"threshold",t));
                                Platform.runLater(() -> { if(resp.isSuccess()){loadLowStock(data);AlertUtil.showSuccess(resp.getMessage());}else AlertUtil.showError("Lỗi",resp.getMessage()); });
                            } catch(Exception ex) { Platform.runLater(() -> AlertUtil.showError("Lỗi", ex.getMessage())); }
                        }).start();
                    } catch(Exception ex) { AlertUtil.showError("Lỗi","Ngưỡng không hợp lệ."); }
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty){setGraphic(null);return;}
                Product p = getTableView().getItems().get(getIndex());
                tf.setText(String.valueOf(p.getLowStockThreshold()));
                HBox box = new HBox(6, tf, sv); box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });
        table.getColumns().addAll(colName, colQty, colThr, colAct);

        refreshBtn.setOnAction(e -> loadLowStock(data));
        VBox content = new VBox(12, refreshBtn, table);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color:"+Theme.BG_DEEP+";");
        tab.setContent(content);
        loadLowStock(data);
        return tab;
    }

    @SuppressWarnings("unchecked")
    private void loadLowStock(ObservableList<Product> data) {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_LOW_STOCK", null);
                if (resp.isSuccess()) {
                    List<Product> items = (List<Product>) resp.getData();
                    Platform.runLater(() -> data.setAll(items));
                }
            } catch(Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    // ── TAB 3: Kiểm kê ────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private Tab buildStockCheckTab() {
        Tab tab = new Tab("📋 Kiểm kê");
        ObservableList<StockCheck> data = FXCollections.observableArrayList();
        Button newBtn = CyberUI.btnMagenta("＋  Tạo phiếu kiểm kê");
        Runnable reload = () -> loadStockChecks(data);

        TableView<StockCheck> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(Theme.tableStyle()); table.setFixedCellSize(44);
        VBox.setVgrow(table, Priority.ALWAYS);
        applyTableCss(table, Theme.MAGENTA);

        TableColumn<StockCheck,Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id")); colId.setMaxWidth(50);
        TableColumn<StockCheck,String> colDate = new TableColumn<>("Thời gian");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getCheckedAt()!=null?c.getValue().getCheckedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")):""));
        TableColumn<StockCheck,String> colStatus = new TableColumn<>("Trạng thái");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                setText("COMPLETED".equals(v)?"✓ Hoàn tất":"○ Đang kiểm");
                setStyle("COMPLETED".equals(v)?"-fx-text-fill:"+Theme.GREEN+";-fx-font-family:Consolas;":"-fx-text-fill:"+Theme.YELLOW+";-fx-font-family:Consolas;");
            }
        });
        TableColumn<StockCheck,Void> colAct = new TableColumn<>("Thao tác");
        colAct.setPrefWidth(100);
        colAct.setCellFactory(col -> new TableCell<>() {
            final Button viewBtn = CyberUI.btnCyan("📝 Kiểm");
            {
                viewBtn.setStyle(viewBtn.getStyle()+"-fx-padding:5 10;-fx-font-size:12;");
                viewBtn.setOnAction(e -> showCheckDetail(getTableView().getItems().get(getIndex()), reload));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty?null:viewBtn);
            }
        });
        table.getColumns().addAll(colId, colDate, colStatus, colAct);

        newBtn.setOnAction(e -> {
            if (!AlertUtil.confirm("Xác nhận","Tạo phiếu kiểm kê mới? Hệ thống sẽ chụp snapshot toàn bộ tồn kho hiện tại.")) return;
            new Thread(() -> {
                try {
                    Response resp = NetworkService.getInstance().send("CREATE_STOCK_CHECK", null);
                    Platform.runLater(() -> {
                        if (resp.isSuccess()) {
                            reload.run();
                            AlertUtil.showSuccess(resp.getMessage());
                            showCheckDetail((StockCheck) resp.getData(), reload);
                        } else AlertUtil.showError("Lỗi", resp.getMessage());
                    });
                } catch(Exception ex) { Platform.runLater(() -> AlertUtil.showError("Lỗi", ex.getMessage())); }
            }).start();
        });

        VBox content = new VBox(12, newBtn, table);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color:"+Theme.BG_DEEP+";");
        tab.setContent(content);
        reload.run();
        return tab;
    }

    private void loadStockChecks(ObservableList<StockCheck> data) {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_ALL_STOCK_CHECKS", null);
                if (resp.isSuccess()) {
                    @SuppressWarnings("unchecked") List<StockCheck> items = (List<StockCheck>) resp.getData();
                    Platform.runLater(() -> data.setAll(items));
                }
            } catch(Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void showCheckDetail(StockCheck check, Runnable onClose) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);
        VBox root = new VBox(0);
        root.setStyle(Theme.dialogCard()+"-fx-padding:0;");

        HBox header = new HBox();
        header.setPadding(new Insets(16,20,16,20));
        header.setStyle("-fx-background-color:"+Theme.BG_DEEP+";-fx-background-radius:14 14 0 0;");
        Label ht = new Label("[ KIỂM KÊ #"+check.getId()+" ]");
        ht.setStyle("-fx-font-size:14;-fx-font-weight:bold;-fx-font-family:\'Consolas\';-fx-text-fill:"+Theme.MAGENTA+";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button closeX = new Button("✕");
        closeX.setStyle("-fx-background-color:transparent;-fx-text-fill:"+Theme.TEXT_DIM+";-fx-cursor:hand;-fx-font-size:16;");
        closeX.setOnAction(e -> { popup.close(); onClose.run(); });
        header.getChildren().addAll(ht, sp, closeX);

        VBox body = new VBox(12); body.setPadding(new Insets(20,24,24,24)); body.setPrefWidth(560);

        ObservableList<StockCheckItem> items = FXCollections.observableArrayList(check.getItems());
        TableView<StockCheckItem> table = new TableView<>(items);
        table.setEditable(true);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(Theme.tableStyle()); table.setPrefHeight(300);

        TableColumn<StockCheckItem,String> c1 = new TableColumn<>("Sản phẩm");
        c1.setCellValueFactory(new PropertyValueFactory<>("productName"));
        TableColumn<StockCheckItem,Integer> c2 = new TableColumn<>("Hệ thống");
        c2.setCellValueFactory(new PropertyValueFactory<>("systemQuantity"));
        TableColumn<StockCheckItem,Integer> c3 = new TableColumn<>("Thực tế (nhập)");
        c3.setCellFactory(col -> new TableCell<StockCheckItem, Integer>() {
            final TextField tf = new TextField(); 
            {
                tf.setStyle(Theme.input());
                tf.setOnAction(e -> commit());
                tf.focusedProperty().addListener((o,ov,nv) -> { if(!nv) commit(); });
            }
            void commit() {
                int idx = getIndex();
                if (idx<0||idx>=getTableView().getItems().size()) return;
                StockCheckItem item = getTableView().getItems().get(idx);
                try {
                    int nv = Integer.parseInt(tf.getText().trim());
                    if (nv != item.getActualQuantity()) {
                        item.setActualQuantity(nv);
                        new Thread(() -> {
                            try { NetworkService.getInstance().send("UPDATE_STOCK_CHECK_ITEM", Map.of("itemId",item.getId(),"actualQuantity",nv)); }
                            catch(Exception ignored) {}
                        }).start();
                    }
                } catch(Exception ignored) {}
            }
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                tf.setText(String.valueOf(getTableView().getItems().get(getIndex()).getActualQuantity()));
                if ("COMPLETED".equals(check.getStatus())) tf.setDisable(true);
                setGraphic(tf);
            }
        });
        TableColumn<StockCheckItem,Integer> c4 = new TableColumn<>("Chênh lệch");
        c4.setCellValueFactory(new PropertyValueFactory<>("difference"));
        c4.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                setText((v>0?"+":"")+v);
                setStyle(v==0?"-fx-text-fill:"+Theme.TEXT_SUB+";-fx-font-family:Consolas;":v>0?"-fx-text-fill:"+Theme.GREEN+";-fx-font-family:Consolas;":"-fx-text-fill:"+Theme.RED+";-fx-font-family:Consolas;");
            }
        });
        table.getColumns().addAll(c1, c2, c3, c4);

        Button completeBtn = CyberUI.btnGreen("✓  HOÀN TẤT — Đồng bộ tồn kho thực tế");
        completeBtn.setMaxWidth(Double.MAX_VALUE);
        if ("COMPLETED".equals(check.getStatus())) {
            completeBtn.setDisable(true);
            completeBtn.setText("✓ Đã hoàn tất");
        }
        completeBtn.setOnAction(e -> {
            if (!AlertUtil.confirm("Xác nhận","Hoàn tất kiểm kê? Tồn kho hệ thống sẽ được cập nhật theo số thực tế.")) return;
            new Thread(() -> {
                try {
                    Response resp = NetworkService.getInstance().send("COMPLETE_STOCK_CHECK", check.getId());
                    Platform.runLater(() -> {
                        if (resp.isSuccess()) { popup.close(); onClose.run(); AlertUtil.showSuccess(resp.getMessage()); }
                        else AlertUtil.showError("Lỗi", resp.getMessage());
                    });
                } catch(Exception ex) { Platform.runLater(() -> AlertUtil.showError("Lỗi", ex.getMessage())); }
            }).start();
        });

        body.getChildren().addAll(table, completeBtn);
        root.getChildren().addAll(header, body);
        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    private <T> void applyTableCss(TableView<T> tv, String headerColor) {
        tv.getStylesheets().add("data:text/css,"+
            ".table-view .column-header{-fx-background-color:"+Theme.BG_SURFACE+";-fx-border-color:"+Theme.BORDER+";}"+
            ".table-view .column-header .label{-fx-text-fill:"+headerColor+";-fx-font-family:Consolas;-fx-font-size:13;-fx-font-weight:bold;}"+
            ".table-view .table-row-cell{-fx-background-color:"+Theme.BG_PANEL+";-fx-border-color:"+Theme.BORDER+";}"+
            ".table-view .table-row-cell:odd{-fx-background-color:"+Theme.BG_SURFACE+";}"+
            ".table-view .table-cell{-fx-text-fill:"+Theme.TEXT_MAIN+";-fx-font-size:13;-fx-font-family:Consolas;-fx-padding:0 10;}"
        );
    }

    private Label lbl(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:"+Theme.TEXT_SUB+";-fx-font-family:\'Consolas\';");
        return l;
    }
}
