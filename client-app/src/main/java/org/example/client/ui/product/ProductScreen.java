package org.example.client.ui.product;

import org.example.client.service.ClientSession;
import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.dto.SearchFilter;
import org.example.shared.model.Product;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

public class ProductScreen extends VBox {
    private TableView<Product> table;
    private final ObservableList<Product> data = FXCollections.observableArrayList();
    private TextField searchField;
    private ComboBox<String> sortBox;
    private int currentPage = 1;
    private Label pageLabel;

    public ProductScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");
        buildUI();
        loadData();
    }

    private void buildUI() {
        // ── Screen title ─────────────────────────────────────────────
        Label title = new Label("[ QUẢN LÝ SẢN PHẨM ]");
        title.setStyle(
                "-fx-font-size: 16; -fx-font-weight: bold; -fx-font-family: 'Consolas';" +
                        "-fx-text-fill: " + Theme.CYAN + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.CYAN + ",8,0.3,0,0);"
        );

        // ── Toolbar ──────────────────────────────────────────────────
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(14, 18, 14, 18));
        toolbar.setStyle(Theme.card());

        searchField = CyberUI.input("🔍  Tìm tên, danh mục...");
        searchField.setPrefWidth(240);
        searchField.setOnAction(e -> { currentPage = 1; loadData(); });

        sortBox = new ComboBox<>(FXCollections.observableArrayList(
                "Tên A-Z", "Tên Z-A", "Giá tăng", "Giá giảm", "Tồn kho"
        ));
        sortBox.setValue("Tên A-Z");
        sortBox.setStyle(Theme.comboStyle());
        sortBox.setOnAction(e -> loadData());

        Button searchBtn = CyberUI.btnCyan("🔍  Tìm");
        searchBtn.setOnAction(e -> { currentPage = 1; loadData(); });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = CyberUI.btnGreen("＋  Thêm sản phẩm");
        addBtn.setOnAction(e -> showPopup(null));

        toolbar.getChildren().addAll(searchField, sortBox, searchBtn, spacer, addBtn);

        if (ClientSession.isAdmin()) {
            Button exportBtn = CyberUI.btnMagenta("↑  Xuất XML");
            Button importBtn = CyberUI.btnYellow("↓  Nhập XML");
            exportBtn.setOnAction(e -> handleExport());
            importBtn.setOnAction(e -> handleImport());
            toolbar.getChildren().addAll(exportBtn, importBtn);
        }

        // ── Table ────────────────────────────────────────────────────
        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        // ── Pagination ───────────────────────────────────────────────
        HBox pages = buildPagination();

        getChildren().addAll(title, toolbar, table, pages);
    }

    private TableView<Product> buildTable() {
        TableView<Product> tv = new TableView<>(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setStyle(Theme.tableStyle());
        tv.setFixedCellSize(46);

        // Style column headers via CSS
        tv.getStylesheets().add("data:text/css," +
                ".table-view .column-header { -fx-background-color: " + Theme.BG_SURFACE + "; -fx-border-color: " + Theme.BORDER + "; }" +
                ".table-view .column-header .label { -fx-text-fill: " + Theme.CYAN_DIM + "; -fx-font-family: Consolas; -fx-font-size: 13; -fx-font-weight: bold; }" +
                ".table-view .table-row-cell { -fx-background-color: " + Theme.BG_PANEL + "; -fx-border-color: " + Theme.BORDER + "; -fx-text-fill: " + Theme.TEXT_MAIN + "; }" +
                ".table-view .table-row-cell:odd { -fx-background-color: " + Theme.BG_SURFACE + "; }" +
                ".table-view .table-row-cell:hover { -fx-background-color: " + Theme.BG_HOVER + "; }" +
                ".table-view .table-row-cell:selected { -fx-background-color: " + Theme.CYAN + "22; }" +
                ".table-view .table-cell { -fx-text-fill: " + Theme.TEXT_MAIN + "; -fx-font-size: 13; -fx-font-family: Consolas; -fx-padding: 0 10; }"
        );

        TableColumn<Product, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(55);

        TableColumn<Product, String> colName = new TableColumn<>("Tên sản phẩm");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, String> colCat = new TableColumn<>("Danh mục");
        colCat.setCellValueFactory(new PropertyValueFactory<>("category"));
        colCat.setPrefWidth(130);

        TableColumn<Product, BigDecimal> colPrice = new TableColumn<>("Giá (₫)");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(String.format("%,.0f", v.doubleValue()));
                setStyle("-fx-text-fill: " + Theme.GREEN + "; -fx-font-family: Consolas;");
            }
        });

        TableColumn<Product, Integer> colQty = new TableColumn<>("Tồn kho");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colQty.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(String.valueOf(v));
                setStyle(v < 5 ? "-fx-text-fill: " + Theme.RED + "; -fx-font-weight: bold; -fx-font-family: Consolas;"
                        : "-fx-text-fill: " + Theme.TEXT_MAIN + "; -fx-font-family: Consolas;");
            }
        });
        colQty.setPrefWidth(90);

        TableColumn<Product, String> colDesc = new TableColumn<>("Mô tả");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Product, Void> colAct = new TableColumn<>("Thao tác");
        colAct.setPrefWidth(140);
        colAct.setCellFactory(col -> new TableCell<>() {
            final Button edit = CyberUI.btnCyan("✎ Sửa");
            final Button del  = CyberUI.btnRed("✕ Xóa");
            {
                edit.setStyle(edit.getStyle() + "-fx-padding: 5 12; -fx-font-size: 12;");
                del.setStyle(del.getStyle() + "-fx-padding: 5 12; -fx-font-size: 12;");
                del.setOnMouseEntered(e -> del.setStyle(Theme.btnDangerHover() + "-fx-padding: 5 12; -fx-font-size: 12;"));
                del.setOnMouseExited(e -> del.setStyle(Theme.btnDanger() + "-fx-padding: 5 12; -fx-font-size: 12;"));
                edit.setOnMouseEntered(e -> edit.setStyle(Theme.btnPrimaryHover() + "-fx-padding: 5 12; -fx-font-size: 12;"));
                edit.setOnMouseExited(e -> edit.setStyle(Theme.btnPrimary() + "-fx-padding: 5 12; -fx-font-size: 12;"));
                edit.setOnAction(e -> showPopup(getTableView().getItems().get(getIndex())));
                del.setOnAction(e -> handleDelete(getTableView().getItems().get(getIndex())));
                if (!ClientSession.isAdmin()) { edit.setDisable(true); del.setDisable(true); }
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                HBox box = new HBox(8, edit, del);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        tv.getColumns().addAll(colId, colName, colCat, colPrice, colQty, colDesc, colAct);
        return tv;
    }

    private HBox buildPagination() {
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
        return pages;
    }

    private void loadData() {
        new Thread(() -> {
            try {
                SearchFilter f = new SearchFilter();
                f.setKeyword(searchField.getText().trim());
                f.setPage(currentPage);
                f.setPageSize(14);
                switch (sortBox.getValue()) {
                    case "Tên A-Z"  -> { f.setSortBy("name"); f.setSortDir("ASC"); }
                    case "Tên Z-A"  -> { f.setSortBy("name"); f.setSortDir("DESC"); }
                    case "Giá tăng" -> { f.setSortBy("price"); f.setSortDir("ASC"); }
                    case "Giá giảm" -> { f.setSortBy("price"); f.setSortDir("DESC"); }
                    case "Tồn kho"  -> { f.setSortBy("quantity"); f.setSortDir("ASC"); }
                }
                Response resp = NetworkService.getInstance().send("GET_PRODUCTS", f);
                if (resp.isSuccess()) {
                    @SuppressWarnings("unchecked")
                    List<Product> items = (List<Product>) ((Map<?,?>) resp.getData()).get("items");
                    Platform.runLater(() -> { data.setAll(items); pageLabel.setText("Trang " + currentPage); });
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    // ── POPUP form ────────────────────────────────────────────────────────

    private void showPopup(Product existing) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);
        popup.setTitle(existing == null ? "Thêm sản phẩm" : "Sửa sản phẩm");

        VBox root = new VBox(0);
        root.setStyle(Theme.dialogCard() + "-fx-padding: 0;");

        // Popup header
        HBox header = new HBox();
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle("-fx-background-color: " + Theme.BG_DEEP + "; -fx-background-radius: 14 14 0 0;");
        Label headerTitle = new Label(existing == null ? "[ THÊM SẢN PHẨM ]" : "[ SỬA SẢN PHẨM ]");
        headerTitle.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-font-family: 'Consolas'; -fx-text-fill: " + Theme.CYAN + ";");
        Region hSpacer = new Region(); HBox.setHgrow(hSpacer, Priority.ALWAYS);
        Button closeX = new Button("✕");
        closeX.setStyle("-fx-background-color: transparent; -fx-text-fill: " + Theme.TEXT_DIM + "; -fx-cursor: hand; -fx-font-size: 16;");
        closeX.setOnAction(e -> popup.close());
        header.getChildren().addAll(headerTitle, hSpacer, closeX);

        // Form body
        VBox form = new VBox(12);
        form.setPadding(new Insets(22, 28, 28, 28));
        form.setPrefWidth(420);

        TextField nameF  = CyberUI.input("Tên sản phẩm *");
        TextField catF   = CyberUI.input("Danh mục");
        TextField priceF = CyberUI.input("Giá (VNĐ) *");
        TextField qtyF   = CyberUI.input("Số lượng tồn kho");
        TextArea  descF  = CyberUI.textArea("Mô tả...", 3);

        if (existing != null) {
            nameF.setText(existing.getName());
            catF.setText(existing.getCategory() != null ? existing.getCategory() : "");
            priceF.setText(existing.getPrice().toPlainString());
            qtyF.setText(String.valueOf(existing.getQuantity()));
            descF.setText(existing.getDescription() != null ? existing.getDescription() : "");
        } else { qtyF.setText("0"); }

        Label errLabel = CyberUI.errorLabel();

        Button saveBtn = existing == null ? CyberUI.btnGreen("✓  THÊM SẢN PHẨM")
                : CyberUI.btnCyan("✎  LƯU THAY ĐỔI");
        saveBtn.setMaxWidth(Double.MAX_VALUE);

        saveBtn.setOnAction(e -> {
            String name = nameF.getText().trim();
            if (name.isEmpty()) { errLabel.setText("⚠  Tên không được để trống."); return; }
            BigDecimal price;
            int qty;
            try { price = new BigDecimal(priceF.getText().trim()); }
            catch (Exception ex) { errLabel.setText("⚠  Giá không hợp lệ."); return; }
            try { qty = Integer.parseInt(qtyF.getText().trim()); }
            catch (Exception ex) { errLabel.setText("⚠  Số lượng không hợp lệ."); return; }

            Product p = existing != null ? existing : new Product();
            p.setName(name);
            p.setCategory(catF.getText().trim());
            p.setPrice(price);
            p.setQuantity(qty);
            p.setDescription(descF.getText().trim());
            p.setActive(true);

            saveBtn.setDisable(true);
            new Thread(() -> {
                try {
                    String action = existing == null ? "ADD_PRODUCT" : "UPDATE_PRODUCT";
                    Response resp = NetworkService.getInstance().send(action, p);
                    Platform.runLater(() -> {
                        saveBtn.setDisable(false);
                        if (resp.isSuccess()) { popup.close(); loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                        else errLabel.setText("⚠  " + resp.getMessage());
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> { saveBtn.setDisable(false); errLabel.setText("⚠  " + ex.getMessage()); });
                }
            }).start();
        });

        form.getChildren().addAll(
                CyberUI.fieldLabel("TÊN SẢN PHẨM"), nameF,
                CyberUI.fieldLabel("DANH MỤC"), catF,
                CyberUI.fieldLabel("GIÁ (₫)"), priceF,
                CyberUI.fieldLabel("SỐ LƯỢNG"), qtyF,
                CyberUI.fieldLabel("MÔ TẢ"), descF,
                errLabel, saveBtn
        );

        root.getChildren().addAll(header, form);
        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    private void handleDelete(Product p) {
        if (!AlertUtil.confirm("Xác nhận xóa", "Xóa sản phẩm: " + p.getName() + "?")) return;
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("DELETE_PRODUCT", p.getId());
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                    else AlertUtil.showError("Lỗi", resp.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void handleExport() {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("EXPORT_PRODUCTS_XML", null);
                if (resp.isSuccess()) {
                    String xml = (String) resp.getData();
                    Platform.runLater(() -> {
                        FileChooser fc = new FileChooser();
                        fc.setTitle("Lưu file XML");
                        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML", "*.xml"));
                        fc.setInitialFileName("products.xml");
                        File file = fc.showSaveDialog(getScene().getWindow());
                        if (file != null) {
                            try { Files.writeString(file.toPath(), xml); AlertUtil.showSuccess("Xuất thành công!"); }
                            catch (Exception ex) { AlertUtil.showError("Lỗi", ex.getMessage()); }
                        }
                    });
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void handleImport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Chọn file XML");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML", "*.xml"));
        File file = fc.showOpenDialog(getScene().getWindow());
        if (file == null) return;
        new Thread(() -> {
            try {
                String xml = Files.readString(file.toPath());
                Response resp = NetworkService.getInstance().send("IMPORT_PRODUCTS_XML", xml);
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                    else AlertUtil.showError("Lỗi", resp.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }
}
