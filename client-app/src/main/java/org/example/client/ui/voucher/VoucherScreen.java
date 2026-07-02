package org.example.client.ui.voucher;

import org.example.client.service.NetworkService;
import org.example.client.util.AlertUtil;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import org.example.shared.model.Voucher;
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
import java.time.LocalDate;
import java.util.List;

public class VoucherScreen extends VBox {
    private TableView<Voucher> table;
    private final ObservableList<Voucher> data = FXCollections.observableArrayList();

    public VoucherScreen() {
        super(16);
        setPadding(new Insets(4));
        setStyle("-fx-background-color:" + Theme.BG_DEEP + ";");
        Label title = new Label("[ QUẢN LÝ VOUCHER & TÍCH ĐIỂM ]");
        title.setStyle("-fx-font-size:16;-fx-font-weight:bold;-fx-font-family:\'Consolas\';-fx-text-fill:" + Theme.YELLOW + ";-fx-effect:dropshadow(three-pass-box," + Theme.YELLOW + ",8,0.3,0,0);");

        HBox toolbar = new HBox(12); toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(14,18,14,18)); toolbar.setStyle(Theme.card());
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button addBtn = CyberUI.btnGreen("＋  Tạo voucher");
        addBtn.setOnAction(e -> showPopup(null));
        toolbar.getChildren().addAll(sp, addBtn);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().addAll(title, toolbar, table);
        loadData();
    }

    private TableView<Voucher> buildTable() {
        TableView<Voucher> tv = new TableView<>(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setFixedCellSize(46); tv.setStyle(Theme.tableStyle());
        tv.getStylesheets().add("data:text/css,"+
            ".table-view .column-header{-fx-background-color:"+Theme.BG_SURFACE+";-fx-border-color:"+Theme.BORDER+";}"+
            ".table-view .column-header .label{-fx-text-fill:"+Theme.YELLOW+";-fx-font-family:Consolas;-fx-font-size:13;-fx-font-weight:bold;}"+
            ".table-view .table-row-cell{-fx-background-color:"+Theme.BG_PANEL+";-fx-border-color:"+Theme.BORDER+";}"+
            ".table-view .table-row-cell:odd{-fx-background-color:"+Theme.BG_SURFACE+";}"+
            ".table-view .table-cell{-fx-text-fill:"+Theme.TEXT_MAIN+";-fx-font-size:13;-fx-font-family:Consolas;-fx-padding:0 10;}"
        );

        TableColumn<Voucher,String> colCode = new TableColumn<>("Mã voucher");
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        TableColumn<Voucher,String> colType = new TableColumn<>("Loại");
        colType.setCellValueFactory(new PropertyValueFactory<>("type")); colType.setMaxWidth(90);
        TableColumn<Voucher,BigDecimal> colVal = new TableColumn<>("Giá trị");
        colVal.setCellValueFactory(new PropertyValueFactory<>("value"));
        colVal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                Voucher vc = getTableView().getItems().get(getIndex());
                setText("PERCENT".equals(vc.getType()) ? String.format("%.0f%%",v.doubleValue()) : String.format("%,.0f₫",v.doubleValue()));
                setStyle("-fx-text-fill:"+Theme.GREEN+";-fx-font-family:Consolas;");
            }
        });
        TableColumn<Voucher,Integer> colPts = new TableColumn<>("Điểm đổi");
        colPts.setCellValueFactory(new PropertyValueFactory<>("pointsCost")); colPts.setMaxWidth(90);
        colPts.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                setText(v==0?"(miễn phí)":String.valueOf(v)+" pts");
                setStyle(v==0?"-fx-text-fill:"+Theme.TEXT_DIM+";-fx-font-family:Consolas;":"-fx-text-fill:"+Theme.MAGENTA+";-fx-font-family:Consolas;");
            }
        });
        TableColumn<Voucher,String> colExpiry = new TableColumn<>("Hết hạn");
        colExpiry.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
            c.getValue().getExpiryDate()!=null?c.getValue().getExpiryDate().toString():"Không giới hạn"));
        TableColumn<Voucher,String> colUsage = new TableColumn<>("Dùng / Giới hạn");
        colUsage.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
            c.getValue().getUsedCount()+"/"+( c.getValue().getUsageLimit()==0?"∞":c.getValue().getUsageLimit())));
        TableColumn<Voucher,Boolean> colActive = new TableColumn<>("Trạng thái");
        colActive.setCellValueFactory(new PropertyValueFactory<>("active")); colActive.setMaxWidth(90);
        colActive.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setText(null);return;}
                setText(v?"● Hoạt động":"○ Tắt");
                setStyle(v?"-fx-text-fill:"+Theme.GREEN+";-fx-font-family:Consolas;":"-fx-text-fill:"+Theme.TEXT_DIM+";-fx-font-family:Consolas;");
            }
        });
        TableColumn<Voucher,Void> colAct = new TableColumn<>("Thao tác"); colAct.setPrefWidth(140);
        colAct.setCellFactory(col -> new TableCell<>() {
            final Button edit = CyberUI.btnCyan("✎ Sửa");
            final Button del  = CyberUI.btnRed("✕ Xóa");
            {
                edit.setStyle(edit.getStyle()+"-fx-padding:5 10;-fx-font-size:12;");
                del.setStyle(del.getStyle()+"-fx-padding:5 10;-fx-font-size:12;");
                edit.setOnAction(e -> showPopup(getTableView().getItems().get(getIndex())));
                del.setOnAction(e -> handleDelete(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty){setGraphic(null);return;}
                HBox box = new HBox(6, edit, del); box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });
        tv.getColumns().addAll(colCode, colType, colVal, colPts, colExpiry, colUsage, colActive, colAct);
        return tv;
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_VOUCHERS", null);
                if (resp.isSuccess()) {
                    List<Voucher> items = (List<Voucher>) resp.getData();
                    Platform.runLater(() -> data.setAll(items));
                }
            } catch(Exception e) { Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }

    private void showPopup(Voucher existing) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color:"+Theme.BG_PANEL+";-fx-border-color:"+Theme.YELLOW+";-fx-border-width:1;-fx-border-radius:14;-fx-background-radius:14;");

        HBox header = new HBox(); header.setPadding(new Insets(16,20,16,20));
        header.setStyle("-fx-background-color:"+Theme.BG_DEEP+";-fx-background-radius:14 14 0 0;");
        Label ht = new Label(existing==null?"[ TẠO VOUCHER ]":"[ SỬA VOUCHER ]");
        ht.setStyle("-fx-font-size:14;-fx-font-weight:bold;-fx-font-family:\'Consolas\';-fx-text-fill:"+Theme.YELLOW+";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button closeX = new Button("✕");
        closeX.setStyle("-fx-background-color:transparent;-fx-text-fill:"+Theme.TEXT_DIM+";-fx-cursor:hand;-fx-font-size:16;");
        closeX.setOnAction(e -> popup.close());
        header.getChildren().addAll(ht, sp, closeX);

        VBox form = new VBox(12); form.setPadding(new Insets(22,28,28,28)); form.setPrefWidth(400);

        TextField codeF = CyberUI.input("Mã voucher * (duy nhất, VD: SALE20)");
        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("PERCENT","AMOUNT"));
        typeBox.setValue("PERCENT"); typeBox.setStyle(Theme.comboStyle()); typeBox.setMaxWidth(Double.MAX_VALUE);
        TextField valueF = CyberUI.input("Giá trị (* = % hoặc ₫ tùy loại)");
        TextField minOrderF = CyberUI.input("Giá trị đơn hàng tối thiểu (₫, 0=không giới hạn)");
        TextField ptsF = CyberUI.input("Điểm cần đổi (0 = admin tạo tự do, không đổi điểm)");
        DatePicker expiryPicker = new DatePicker();
        expiryPicker.setPromptText("Ngày hết hạn (để trống = không giới hạn)");
        expiryPicker.setStyle(Theme.comboStyle()); expiryPicker.setMaxWidth(Double.MAX_VALUE);
        TextField limitF = CyberUI.input("Giới hạn lượt dùng (0 = không giới hạn)");

        if (existing != null) {
            codeF.setText(existing.getCode()); codeF.setDisable(true);
            typeBox.setValue(existing.getType());
            valueF.setText(existing.getValue().toPlainString());
            minOrderF.setText(existing.getMinOrderAmount()!=null?existing.getMinOrderAmount().toPlainString():"0");
            ptsF.setText(String.valueOf(existing.getPointsCost()));
            if (existing.getExpiryDate()!=null) expiryPicker.setValue(existing.getExpiryDate());
            limitF.setText(String.valueOf(existing.getUsageLimit()));
        } else {
            minOrderF.setText("0"); ptsF.setText("0"); limitF.setText("0");
        }

        Label errLbl = CyberUI.errorLabel();
        Button saveBtn = existing==null?CyberUI.btnGreen("✓  TẠO VOUCHER"):CyberUI.btnYellow("✎  LƯU THAY ĐỔI");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> {
            BigDecimal val, minOrder; int pts, limit;
            try { val = new BigDecimal(valueF.getText().trim()); } catch(Exception ex){errLbl.setText("⚠  Giá trị không hợp lệ.");return;}
            try { minOrder = new BigDecimal(minOrderF.getText().trim().isEmpty()?"0":minOrderF.getText().trim()); } catch(Exception ex){errLbl.setText("⚠  Giá trị tối thiểu không hợp lệ.");return;}
            try { pts = Integer.parseInt(ptsF.getText().trim().isEmpty()?"0":ptsF.getText().trim()); } catch(Exception ex){errLbl.setText("⚠  Điểm đổi không hợp lệ.");return;}
            try { limit = Integer.parseInt(limitF.getText().trim().isEmpty()?"0":limitF.getText().trim()); } catch(Exception ex){errLbl.setText("⚠  Giới hạn không hợp lệ.");return;}

            Voucher v = existing!=null?existing:new Voucher();
            v.setCode(codeF.getText().trim().toUpperCase());
            v.setType(typeBox.getValue()); v.setValue(val);
            v.setMinOrderAmount(minOrder); v.setPointsCost(pts);
            v.setExpiryDate(expiryPicker.getValue());
            v.setUsageLimit(limit); v.setActive(true);

            saveBtn.setDisable(true);
            new Thread(() -> {
                try {
                    String action = existing==null?"ADD_VOUCHER":"UPDATE_VOUCHER";
                    Response resp = NetworkService.getInstance().send(action, v);
                    Platform.runLater(() -> {
                        saveBtn.setDisable(false);
                        if (resp.isSuccess()){popup.close();loadData();AlertUtil.showSuccess(resp.getMessage());}
                        else errLbl.setText("⚠  "+resp.getMessage());
                    });
                } catch(Exception ex){ Platform.runLater(() -> {saveBtn.setDisable(false);errLbl.setText("⚠  "+ex.getMessage());}); }
            }).start();
        });

        form.getChildren().addAll(
            CyberUI.fieldLabel("MÃ VOUCHER"), codeF,
            CyberUI.fieldLabel("LOẠI (PERCENT=% / AMOUNT=₫)"), typeBox,
            CyberUI.fieldLabel("GIÁ TRỊ GIẢM"), valueF,
            CyberUI.fieldLabel("ĐƠN HÀNG TỐI THIỂU (₫)"), minOrderF,
            CyberUI.fieldLabel("ĐIỂM CẦN ĐỔI"), ptsF,
            CyberUI.fieldLabel("NGÀY HẾT HẠN"), expiryPicker,
            CyberUI.fieldLabel("GIỚI HẠN LƯỢT DÙNG"), limitF,
            errLbl, saveBtn
        );
        root.getChildren().addAll(header, form);
        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    private void handleDelete(Voucher v) {
        if (!AlertUtil.confirm("Xác nhận","Xóa voucher "+v.getCode()+"?")) return;
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("DELETE_VOUCHER", v.getId());
                Platform.runLater(() -> {
                    if (resp.isSuccess()){loadData();AlertUtil.showSuccess(resp.getMessage());}
                    else AlertUtil.showError("Lỗi", resp.getMessage());
                });
            } catch(Exception e){ Platform.runLater(() -> AlertUtil.showError("Lỗi", e.getMessage())); }
        }).start();
    }
}
