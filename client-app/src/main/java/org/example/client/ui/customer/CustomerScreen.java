package org.example.client.ui.customer;

import org.example.client.service.ClientSession;
import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.dto.SearchFilter;
import org.example.shared.model.Customer;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

public class CustomerScreen extends VBox {
    private TableView<Customer> table;
    private final ObservableList<Customer> data = FXCollections.observableArrayList();
    private TextField searchField;
    private int currentPage = 1;
    private Label pageLabel;

    public CustomerScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");
        buildUI();
        loadData();
    }

    private void buildUI() {
        Label title = new Label("[ QUẢN LÝ KHÁCH HÀNG ]");
        title.setStyle(
                "-fx-font-size: 16; -fx-font-weight: bold; -fx-font-family: 'Consolas';" +
                        "-fx-text-fill: " + Theme.MAGENTA + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.MAGENTA + ",8,0.3,0,0);"
        );

        // Toolbar
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(14, 18, 14, 18));
        toolbar.setStyle(Theme.cardMagenta());

        searchField = CyberUI.input("🔍  Tên, điện thoại, email...");
        searchField.setPrefWidth(260);
        searchField.setOnAction(e -> { currentPage = 1; loadData(); });

        Button searchBtn = CyberUI.btnMagenta("🔍  Tìm");
        searchBtn.setOnAction(e -> { currentPage = 1; loadData(); });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = CyberUI.btnGreen("＋  Thêm khách hàng");
        addBtn.setOnAction(e -> showPopup(null));

        toolbar.getChildren().addAll(searchField, searchBtn, spacer, addBtn);

        if (ClientSession.isAdmin()) {
            Button exportBtn = CyberUI.btnMagenta("↑  Xuất XML");
            Button importBtn = CyberUI.btnYellow("↓  Nhập XML");
            exportBtn.setOnAction(e -> handleExport());
            importBtn.setOnAction(e -> handleImport());
            toolbar.getChildren().addAll(exportBtn, importBtn);
        }

        // Table
        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        // Pagination
        HBox pages = new HBox(14);
        pages.setAlignment(Pos.CENTER);
        pages.setPadding(new Insets(8));
        Button prev = CyberUI.btnMagenta("◀");
        Button next = CyberUI.btnMagenta("▶");
        pageLabel = new Label("Trang 1");
        pageLabel.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-family: 'Consolas'; -fx-font-size: 14;");
        prev.setOnAction(e -> { if (currentPage > 1) { currentPage--; loadData(); } });
        next.setOnAction(e -> { currentPage++; loadData(); });
        pages.getChildren().addAll(prev, pageLabel, next);

        getChildren().addAll(title, toolbar, table, pages);
    }

    private TableView<Customer> buildTable() {
        TableView<Customer> tv = new TableView<>(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setFixedCellSize(46);
        tv.setStyle(Theme.tableStyle());
        tv.getStylesheets().add("data:text/css," +
                ".table-view .column-header{-fx-background-color:" + Theme.BG_SURFACE + ";-fx-border-color:" + Theme.BORDER + ";}" +
                ".table-view .column-header .label{-fx-text-fill:" + Theme.MAGENTA + ";-fx-font-family:Consolas;-fx-font-size:13;-fx-font-weight:bold;}" +
                ".table-view .table-row-cell{-fx-background-color:" + Theme.BG_PANEL + ";-fx-border-color:" + Theme.BORDER + ";}" +
                ".table-view .table-row-cell:odd{-fx-background-color:" + Theme.BG_SURFACE + ";}" +
                ".table-view .table-row-cell:hover{-fx-background-color:" + Theme.BG_HOVER + ";}" +
                ".table-view .table-row-cell:selected{-fx-background-color:" + Theme.MAGENTA + "22;}" +
                ".table-view .table-cell{-fx-text-fill:" + Theme.TEXT_MAIN + ";-fx-font-size:13;-fx-font-family:Consolas;-fx-padding:0 10;}"
        );

        TableColumn<Customer, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(55);

        TableColumn<Customer, String> colName  = col("Họ tên",       "name");
        TableColumn<Customer, String> colPhone = col("Điện thoại",   "phone");
        colPhone.setPrefWidth(130);
        TableColumn<Customer, String> colEmail = col("Email",         "email");
        TableColumn<Customer, String> colAddr  = col("Địa chỉ",      "address");

        TableColumn<Customer, Void> colAct = new TableColumn<>("Thao tác");
        colAct.setPrefWidth(140);
        colAct.setCellFactory(c -> new TableCell<>() {
            final Button edit = CyberUI.btnMagenta("✎ Sửa");
            final Button del  = CyberUI.btnRed("✕ Xóa");
            {
                edit.setStyle(edit.getStyle() + "-fx-padding:5 12;-fx-font-size:12;");
                del.setStyle(del.getStyle()   + "-fx-padding:5 12;-fx-font-size:12;");
                edit.setOnMouseEntered(e -> edit.setStyle(Theme.btnMagentaHover()+"-fx-padding:5 12;-fx-font-size:12;"));
                edit.setOnMouseExited(e  -> edit.setStyle(Theme.btnMagenta()+"-fx-padding:5 12;-fx-font-size:12;"));
                del.setOnMouseEntered(e  -> del.setStyle(Theme.btnDangerHover()+"-fx-padding:5 12;-fx-font-size:12;"));
                del.setOnMouseExited(e   -> del.setStyle(Theme.btnDanger()+"-fx-padding:5 12;-fx-font-size:12;"));
                edit.setOnAction(e -> showPopup(getTableView().getItems().get(getIndex())));
                del.setOnAction(e  -> handleDelete(getTableView().getItems().get(getIndex())));
                if (!ClientSession.isAdmin()) del.setDisable(true);
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                HBox box = new HBox(8, edit, del);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        tv.getColumns().addAll(colId, colName, colPhone, colEmail, colAddr, colAct);
        return tv;
    }

    @SuppressWarnings("unchecked")
    private <T> TableColumn<Customer, T> col(String title, String prop) {
        TableColumn<Customer, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }

    private void loadData() {
        new Thread(() -> {
            try {
                SearchFilter f = new SearchFilter();
                f.setKeyword(searchField.getText().trim());
                f.setPage(currentPage);
                f.setPageSize(14);
                Response resp = NetworkService.getInstance().send("GET_CUSTOMERS", f);
                if (resp.isSuccess()) {
                    List<Customer> items = (List<Customer>) resp.getData();
                    Platform.runLater(() -> { data.setAll(items); pageLabel.setText("Trang " + currentPage); });
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void showPopup(Customer existing) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        VBox root = new VBox(0);
        root.setStyle(Theme.dialogCard() + "-fx-padding: 0;" +
                "-fx-border-color: " + Theme.MAGENTA_DIM + ";" +
                "-fx-effect: dropshadow(three-pass-box," + Theme.MAGENTA + "55,30,0,0,0);");

        // Header
        HBox header = new HBox();
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle("-fx-background-color: " + Theme.BG_DEEP + "; -fx-background-radius: 14 14 0 0;");
        Label htitle = new Label(existing == null ? "[ THÊM KHÁCH HÀNG ]" : "[ SỬA KHÁCH HÀNG ]");
        htitle.setStyle("-fx-font-size:14;-fx-font-weight:bold;-fx-font-family:'Consolas';-fx-text-fill:" + Theme.MAGENTA + ";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button closeX = new Button("✕");
        closeX.setStyle("-fx-background-color:transparent;-fx-text-fill:" + Theme.TEXT_DIM + ";-fx-cursor:hand;-fx-font-size:16;");
        closeX.setOnAction(e -> popup.close());
        header.getChildren().addAll(htitle, sp, closeX);

        // Form
        VBox form = new VBox(12);
        form.setPadding(new Insets(22, 28, 28, 28));
        form.setPrefWidth(400);

        TextField nameF  = CyberUI.input("Họ tên *");
        TextField phoneF = CyberUI.input("Số điện thoại");
        TextField emailF = CyberUI.input("Email");
        TextField addrF  = CyberUI.input("Địa chỉ");

        if (existing != null) {
            nameF.setText(existing.getName());
            phoneF.setText(existing.getPhone() != null ? existing.getPhone() : "");
            emailF.setText(existing.getEmail() != null ? existing.getEmail() : "");
            addrF.setText(existing.getAddress() != null ? existing.getAddress() : "");
        }

        Label errLabel = CyberUI.errorLabel();

        Button saveBtn = existing == null ? CyberUI.btnGreen("✓  THÊM KHÁCH HÀNG")
                : CyberUI.btnMagenta("✎  LƯU THAY ĐỔI");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> {
            if (nameF.getText().trim().isEmpty()) { errLabel.setText("⚠  Tên không được để trống."); return; }
            Customer c = existing != null ? existing : new Customer();
            c.setName(nameF.getText().trim());
            c.setPhone(phoneF.getText().trim());
            c.setEmail(emailF.getText().trim());
            c.setAddress(addrF.getText().trim());
            c.setActive(true);
            saveBtn.setDisable(true);
            new Thread(() -> {
                try {
                    String action = existing == null ? "ADD_CUSTOMER" : "UPDATE_CUSTOMER";
                    Response resp = NetworkService.getInstance().send(action, c);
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
                CyberUI.fieldLabel("HỌ TÊN"),       nameF,
                CyberUI.fieldLabel("ĐIỆN THOẠI"),    phoneF,
                CyberUI.fieldLabel("EMAIL"),          emailF,
                CyberUI.fieldLabel("ĐỊA CHỈ"),       addrF,
                errLabel, saveBtn
        );
        root.getChildren().addAll(header, form);
        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    private void handleDelete(Customer c) {
        if (!AlertUtil.confirm("Xác nhận", "Xóa khách hàng: " + c.getName() + "?")) return;
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("DELETE_CUSTOMER", c.getId());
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
                Response resp = NetworkService.getInstance().send("EXPORT_CUSTOMERS_XML", null);
                if (resp.isSuccess()) {
                    String xml = (String) resp.getData();
                    Platform.runLater(() -> {
                        FileChooser fc = new FileChooser();
                        fc.setTitle("Lưu file XML");
                        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML","*.xml"));
                        fc.setInitialFileName("customers.xml");
                        File f = fc.showSaveDialog(getScene().getWindow());
                        if (f != null) {
                            try { Files.writeString(f.toPath(), xml); AlertUtil.showSuccess("Xuất thành công!"); }
                            catch (Exception ex) { AlertUtil.showError("Lỗi", ex.getMessage()); }
                        }
                    });
                }
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void handleImport() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML","*.xml"));
        File f = fc.showOpenDialog(getScene().getWindow());
        if (f == null) return;
        new Thread(() -> {
            try {
                String xml = Files.readString(f.toPath());
                Response resp = NetworkService.getInstance().send("IMPORT_CUSTOMERS_XML", xml);
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { loadData(); AlertUtil.showSuccess(resp.getMessage()); }
                    else AlertUtil.showError("Lỗi", resp.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }
}
