package org.example.client.ui.dashboard;

import org.example.client.service.ClientSession;
import org.example.client.service.NetworkService;
import org.example.client.ui.customer.CustomerScreen;
import org.example.client.ui.login.LoginScreen;
import org.example.client.ui.attendance.AttendanceScreen;
import org.example.client.ui.order.OrderScreen;
import org.example.client.ui.payroll.PayrollScreen;
import org.example.client.ui.product.ProductScreen;
import org.example.client.ui.profile.ProfileScreen;
import org.example.client.ui.report.ReportScreen;
import org.example.client.ui.stock.StockScreen;
import org.example.client.ui.user.UserManagementScreen;
import org.example.client.ui.voucher.VoucherScreen;
import org.example.client.util.CyberUI;
import org.example.client.util.Theme;
import org.example.shared.dto.Response;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class DashboardScreen {
    private final Stage stage;
    private Label contentTitle;
    private StackPane contentArea;
    private Label statOrders, statRevenue, statProducts, statCustomers;
    private Button activeNavBtn = null;

    public DashboardScreen(Stage stage) { this.stage = stage; }

    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle(Theme.rootBg());
        root.setLeft(buildSidebar());
        root.setTop(buildTopBar());

        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: " + Theme.BG_DEEP + "; -fx-padding: 24;");
        root.setCenter(contentArea);

        showHome();

        Scene scene = new Scene(root, 1200, 750);
        stage.setTitle("SalesMini // " + ClientSession.getCurrentUser().getUsername());
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setResizable(true);
        stage.show();
    }

    // ── SIDEBAR ──────────────────────────────────────────────────────────

    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(230);
        sidebar.setStyle(
                "-fx-background-color: " + Theme.BG_PANEL + ";" +
                        "-fx-border-color: transparent " + Theme.BORDER + " transparent transparent;" +
                        "-fx-border-width: 0 1 0 0;" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.CYAN + "22,20,0,4,0);"
        );

        // Logo block
        VBox logoBox = new VBox(6);
        logoBox.setPadding(new Insets(28, 20, 22, 20));
        logoBox.setStyle("-fx-background-color: " + Theme.BG_DEEP + ";");

        Label logo = new Label("⬡ SALES MINI");
        logo.setStyle(
                "-fx-font-size: 20; -fx-font-weight: bold; -fx-font-family: \'Consolas\';" +
                        "-fx-text-fill: " + Theme.CYAN + ";" +
                        "-fx-effect: dropshadow(three-pass-box," + Theme.CYAN + ",10,0.3,0,0);"
        );

        boolean isAdmin = ClientSession.isAdmin();
        String roleTag = isAdmin ? "ADMIN" : "NHÂN VIÊN";
        String roleColor = isAdmin ? Theme.YELLOW : Theme.CYAN_DIM;

        Label userLabel = new Label("▸ " + ClientSession.getCurrentUser().getUsername());
        userLabel.setStyle("-fx-font-size: 12; -fx-font-family: \'Consolas\'; -fx-text-fill: " + Theme.TEXT_SUB + ";");

        Label roleLabel = new Label("[ " + roleTag + " ]");
        roleLabel.setStyle("-fx-font-size: 11; -fx-font-family: \'Consolas\'; -fx-font-weight: bold; -fx-text-fill: " + roleColor + ";");

        logoBox.getChildren().addAll(logo, userLabel, roleLabel);

        Rectangle div = new Rectangle();
        div.setHeight(1); div.setFill(Color.web(Theme.BORDER));

        // ── Navigation items ──────────────────────────────────────────
        sidebar.getChildren().add(logoBox);
        sidebar.getChildren().add(div);

        // Section: CHUNG (cả hai role)
        sidebar.getChildren().add(sectionLabel("CHUNG"));

        Button btnHome = navBtn("🏠  Tổng quan", null);

        // USER role chỉ thấy: Đơn hàng, Khách hàng, Sản phẩm (xem), Profile
        Button btnOrder    = navBtn("🧾  Đơn hàng",     null);
        Button btnCustomer = navBtn("👥  Khách hàng",   null);
        Button btnProduct  = navBtn("📦  Sản phẩm",     null);
        Button btnAttend  = navBtn("🕐  Chấm công",       null);
        Button btnProfile = navBtn("👤  Hồ sơ cá nhân",  null);

        // Fix forward ref
        btnHome.setOnAction(e -> switchTo(btnHome, buildHomeContent()));
        btnOrder.setOnAction(e    -> { contentTitle.setText("Đơn hàng");       switchTo(btnOrder,    new OrderScreen()); });
        btnCustomer.setOnAction(e -> { contentTitle.setText("Khách hàng");     switchTo(btnCustomer, new CustomerScreen()); });
        btnProduct.setOnAction(e  -> { contentTitle.setText("Sản phẩm");       switchTo(btnProduct,  new ProductScreen()); });
        btnAttend.setOnAction(e   -> { contentTitle.setText("Chấm công");      switchTo(btnAttend,   new AttendanceScreen()); });
        btnProfile.setOnAction(e  -> { contentTitle.setText("Hồ sơ cá nhân"); switchTo(btnProfile,  new ProfileScreen()); });

        sidebar.getChildren().addAll(btnHome, btnOrder, btnCustomer, btnProduct, btnAttend, btnProfile);

        // ── ADMIN-ONLY section ────────────────────────────────────────
        if (isAdmin) {
            Rectangle div2 = new Rectangle();
            div2.setHeight(1); div2.setFill(Color.web(Theme.BORDER));
            sidebar.getChildren().add(div2);
            sidebar.getChildren().add(sectionLabel("QUẢN TRỊ"));

            Button btnUser    = navBtn("🧑‍💼  Nhân viên",    null);
            Button btnPayroll = navBtn("💰  Chấm công / Lương", null);
            Button btnStock   = navBtn("🏭  Quản lý kho",  null);
            Button btnVoucher = navBtn("🎟  Voucher",       null);
            Button btnReport  = navBtn("📊  Báo cáo",      null);

            btnUser.setOnAction(e    -> { contentTitle.setText("Nhân viên"); switchTo(btnUser, new UserManagementScreen()); });
            btnPayroll.setOnAction(e -> { contentTitle.setText("Chấm công / Lương"); switchTo(btnPayroll, new PayrollScreen()); });
            btnStock.setOnAction(e   -> { contentTitle.setText("Quản lý kho"); switchTo(btnStock, new StockScreen()); });
            btnVoucher.setOnAction(e -> { contentTitle.setText("Voucher"); switchTo(btnVoucher, new VoucherScreen()); });
            btnReport.setOnAction(e  -> { contentTitle.setText("Báo cáo"); switchTo(btnReport, new ReportScreen()); });

            sidebar.getChildren().addAll(btnUser, btnPayroll, btnStock, btnVoucher, btnReport);
        }

        // Spacer + logout
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        Rectangle divBottom = new Rectangle();
        divBottom.setHeight(1); divBottom.setFill(Color.web(Theme.BORDER));

        Button logoutBtn = new Button("🚪  Đăng xuất");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: " + Theme.RED + ";" +
                        "-fx-border-color: transparent; -fx-padding: 14 20; -fx-cursor: hand;" +
                        "-fx-font-size: 14; -fx-alignment: center-left;"
        );
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle(
                "-fx-background-color: " + Theme.RED + "11; -fx-text-fill: " + Theme.RED + ";" +
                        "-fx-border-color: transparent; -fx-padding: 14 20; -fx-cursor: hand;" +
                        "-fx-font-size: 14; -fx-alignment: center-left;"
        ));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: " + Theme.RED + ";" +
                        "-fx-border-color: transparent; -fx-padding: 14 20; -fx-cursor: hand;" +
                        "-fx-font-size: 14; -fx-alignment: center-left;"
        ));
        logoutBtn.setOnAction(e -> handleLogout());
        sidebar.getChildren().addAll(divBottom, logoutBtn);

        setActive(btnHome);
        return sidebar;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 10; -fx-font-family: \'Consolas\'; -fx-text-fill: " + Theme.TEXT_DIM + "; -fx-padding: 14 20 4 20;");
        return l;
    }

    private Button navBtn(String text, Runnable action) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle(Theme.navNormal());
        b.setOnMouseEntered(e -> { if (b != activeNavBtn) b.setStyle(Theme.navNormal() + "-fx-background-color: " + Theme.BG_HOVER + ";"); });
        b.setOnMouseExited(e  -> { if (b != activeNavBtn) b.setStyle(Theme.navNormal()); });
        if (action != null) b.setOnAction(e -> action.run());
        return b;
    }

    private void setActive(Button b) {
        if (activeNavBtn != null) activeNavBtn.setStyle(Theme.navNormal());
        activeNavBtn = b;
        b.setStyle(Theme.navActive());
    }

    private void switchTo(Button navBtn, Node content) {
        setActive(navBtn);
        contentArea.getChildren().setAll(content);
    }

    // ── TOPBAR ───────────────────────────────────────────────────────────

    private HBox buildTopBar() {
        HBox top = new HBox();
        top.setPadding(new Insets(14, 24, 14, 24));
        top.setAlignment(Pos.CENTER_LEFT);
        top.setStyle(
                "-fx-background-color: " + Theme.BG_PANEL + ";" +
                        "-fx-border-color: transparent transparent " + Theme.BORDER + " transparent;" +
                        "-fx-border-width: 0 0 1 0;"
        );
        contentTitle = new Label("Tổng quan");
        contentTitle.setStyle(
                "-fx-font-size: 18; -fx-font-weight: bold; -fx-font-family: \'Consolas\';" +
                        "-fx-text-fill: " + Theme.TEXT_MAIN + ";"
        );
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label ver = new Label("[ SALESMINI ]");
        ver.setStyle("-fx-font-size: 11; -fx-font-family: \'Consolas\'; -fx-text-fill: " + Theme.TEXT_DIM + ";");
        top.getChildren().addAll(contentTitle, spacer, ver);
        return top;
    }

    // ── HOME ──────────────────────────────────────────────────────────────

    private void showHome() {
        contentTitle.setText("Tổng quan");
        contentArea.getChildren().setAll(buildHomeContent());
        loadStats();
    }

    private Node buildHomeContent() {
        VBox home = new VBox(28);
        home.setPadding(new Insets(8));

        String displayName = ClientSession.getCurrentUser().getFullName() != null
                && !ClientSession.getCurrentUser().getFullName().isBlank()
                ? ClientSession.getCurrentUser().getFullName()
                : ClientSession.getCurrentUser().getUsername();

        Label welcome = new Label("XIN CHÀO, " + displayName.toUpperCase() + "  ⚡");
        welcome.setStyle(
                "-fx-font-size: 22; -fx-font-weight: bold; -fx-font-family: \'Consolas\';" +
                        "-fx-text-fill: " + Theme.TEXT_MAIN + ";"
        );
        Label sub = new Label("// " + (ClientSession.isAdmin() ? "QUẢN TRỊ HỆ THỐNG" : "NHÂN VIÊN BÁN HÀNG") + " //");
        sub.setStyle("-fx-font-size: 13; -fx-font-family: \'Consolas\'; -fx-text-fill: " + Theme.TEXT_DIM + ";");

        statOrders    = new Label("...");
        statRevenue   = new Label("...");
        statProducts  = new Label("...");
        statCustomers = new Label("...");

        HBox cards = new HBox(16);
        cards.getChildren().addAll(
                CyberUI.statCard("🧾", "TỔNG ĐƠN HÀNG",  statOrders,    Theme.CYAN),
                CyberUI.statCard("💰", "DOANH THU",        statRevenue,   Theme.GREEN),
                CyberUI.statCard("📦", "SẢN PHẨM",         statProducts,  Theme.MAGENTA),
                CyberUI.statCard("👥", "KHÁCH HÀNG",       statCustomers, Theme.YELLOW)
        );

        // Quick-action shortcuts dựa trên role
        VBox shortcutCard = new VBox(10);
        shortcutCard.setPadding(new Insets(20, 24, 20, 24));
        shortcutCard.setStyle(Theme.card());
        Label scTitle = new Label("[ THAO TÁC NHANH ]");
        scTitle.setStyle("-fx-font-size: 13; -fx-font-family: \'Consolas\'; -fx-font-weight: bold; -fx-text-fill: " + Theme.CYAN + ";");

        HBox shortcuts = new HBox(12);
        Button sc1 = CyberUI.btnCyan("🧾  Tạo đơn hàng mới");
        sc1.setOnAction(e -> {
            contentTitle.setText("Đơn hàng");
            switchTo(sc1, new OrderScreen());
        });

        Button sc2 = CyberUI.btnGreen("👥  Thêm khách hàng");
        sc2.setOnAction(e -> {
            contentTitle.setText("Khách hàng");
            switchTo(sc2, new CustomerScreen());
        });
        shortcuts.getChildren().addAll(sc1, sc2);

        if (ClientSession.isAdmin()) {
            Button sc3 = CyberUI.btnYellow("⚠  Xem cảnh báo tồn kho");
            sc3.setOnAction(e -> {
                contentTitle.setText("Quản lý kho");
                switchTo(sc3, new StockScreen());
            });

            Button sc4 = CyberUI.btnMagenta("🎟  Quản lý voucher");
            sc4.setOnAction(e -> {
                contentTitle.setText("Voucher");
                switchTo(sc4, new VoucherScreen());
            });
            shortcuts.getChildren().addAll(sc3, sc4);
        }

        shortcutCard.getChildren().addAll(scTitle, shortcuts);
        home.getChildren().addAll(welcome, sub, cards, shortcutCard);
        return home;
    }

    private void loadStats() {
        new Thread(() -> {
            try {
                Response resp = NetworkService.getInstance().send("GET_DASHBOARD", null);
                if (resp.isSuccess()) {
                    Object[] stats = (Object[]) resp.getData();
                    Platform.runLater(() -> {
                        statOrders.setText(String.valueOf(stats[0]));
                        BigDecimal rev = (BigDecimal) stats[2];
                        statRevenue.setText(String.format("%,.0f ₫", rev.doubleValue()));
                        statProducts.setText(String.valueOf(stats[3]));
                        statCustomers.setText(String.valueOf(stats[4]));
                    });
                }
            } catch (Exception ignored) {}
        }).start();
    }

    private void handleLogout() {
        new Thread(() -> {
            try { NetworkService.getInstance().send("LOGOUT", null); } catch (Exception ignored) {}
            NetworkService.getInstance().disconnect();
            ClientSession.clear();
            Platform.runLater(() -> new LoginScreen(stage).show());
        }).start();
    }
}
