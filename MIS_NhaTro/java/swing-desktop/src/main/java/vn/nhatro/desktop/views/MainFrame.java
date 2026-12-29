package vn.nhatro.desktop.views;

import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.controllers.NavigationController;
import vn.nhatro.desktop.models.RentalModels.AuthSession;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cửa sổ chính MIS Nhà Trọ &amp; Dịch vụ Cư dân: Sidebar phân quyền, Breadcrumb, Mode Badge &amp; Khung nội dung.
 */
public class MainFrame extends JFrame {
    private final RentalBusinessService service;
    private final AuthSession session;
    private final NavigationController navController;

    private final JPanel sidebarMenu = new JPanel();
    private final JPanel contentCardPanel = new JPanel(new CardLayout());
    private final JLabel lblBreadcrumb = new JLabel("MIS Nhà Trọ / Dashboard tổng quan");
    private final JLabel lblModeBadge = new JLabel();
    private final JLabel lblStatusBar = new JLabel();

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, JPanel> views = new LinkedHashMap<>();
    private final Map<String, String> breadcrumbs = new LinkedHashMap<>();
    private final java.util.Set<String> preloadedViews = new java.util.HashSet<>();
    private String currentKey = "dashboard";

    public MainFrame(RentalBusinessService service, AuthSession session) {
        this.service = service;
        this.session = session;
        this.navController = new NavigationController(this);
        buildShell();
        showView("dashboard");
        preloadOtherViewsInRam();
    }

    private void buildShell() {
        setTitle("MIS Nhà Trọ & Dịch vụ Cư dân — " + session.hoTen + " (" + session.vaiTro + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1380, 840);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBackground(ThemeManager.SIDEBAR_BG);

        JPanel brand = new JPanel(new BorderLayout());
        brand.setBackground(ThemeManager.SIDEBAR_BG);
        brand.setBorder(new EmptyBorder(16, 16, 12, 16));
        JLabel lblBrand = new JLabel("NHÀ TRỌ & CƯ DÂN MIS");
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel lblTeam = new JLabel("Trang · Nhi · Phát");
        lblTeam.setForeground(new Color(148, 163, 184));
        lblTeam.setFont(new Font("SansSerif", Font.PLAIN, 11));
        brand.add(lblBrand, BorderLayout.NORTH);
        brand.add(lblTeam, BorderLayout.SOUTH);

        sidebarMenu.setLayout(new BoxLayout(sidebarMenu, BoxLayout.Y_AXIS));
        sidebarMenu.setBackground(ThemeManager.SIDEBAR_BG);
        sidebarMenu.setBorder(new EmptyBorder(6, 8, 6, 8));

        JLabel footerUser = new JLabel("<html><font color='#CBD5E1'>" + session.tenDangNhap + " (" + session.vaiTro + ")</font></html>");
        footerUser.setBorder(new EmptyBorder(10, 14, 12, 14));

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(new JScrollPane(sidebarMenu) {{
            setBorder(null);
            getViewport().setBackground(ThemeManager.SIDEBAR_BG);
        }}, BorderLayout.CENTER);
        sidebar.add(footerUser, BorderLayout.SOUTH);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
        lblBreadcrumb.setFont(ThemeManager.FONT_TITLE);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        lblModeBadge.setOpaque(true);
        lblModeBadge.setForeground(Color.WHITE);
        lblModeBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblModeBadge.setBorder(new EmptyBorder(5, 10, 5, 10));

        JButton btnRefresh = ThemeManager.primaryButton("Làm mới");
        JButton btnLogout = ThemeManager.secondaryButton("Đăng xuất");
        btnRefresh.addActionListener(e -> refreshCurrentView());
        btnLogout.addActionListener(e -> {
            service.logout();
            new LoginFrame(service).setVisible(true);
            dispose();
        });

        rightHeader.add(lblModeBadge);
        rightHeader.add(btnRefresh);
        rightHeader.add(btnLogout);

        header.add(lblBreadcrumb, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        // Register Views
        registerPages();

        lblStatusBar.setBorder(new EmptyBorder(4, 14, 4, 14));
        JPanel center = new JPanel(new BorderLayout());
        center.add(header, BorderLayout.NORTH);
        center.add(contentCardPanel, BorderLayout.CENTER);
        center.add(lblStatusBar, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        refreshModeIndicators();
    }

    private void registerPages() {
        addPage("dashboard", "01. Dashboard tổng quan", "MIS Nhà Trọ / Dashboard tổng quan", new DashboardView(service, session));
        addPage("khu_phong", "02. Khu trọ, Phòng & Sơ đồ", "MIS Nhà Trọ / Khu trọ, Phòng & Sơ đồ phòng", new KhuTroPhongView(service, session));

        if (session.isStaff()) {
            addPage("cu_dan", "03. Quản lý cư dân", "MIS Nhà Trọ / Hồ sơ cư dân", new CuDanView(service));
        }

        addPage("hop_dong", "04. Hợp đồng & Dịch vụ", "MIS Nhà Trọ / Hợp đồng thuê & Dịch vụ", new HopDongDichVuView(service, session));

        if (session.isStaff()) {
            addPage("chi_so", "05. Chỉ số điện & nước", "MIS Nhà Trọ / Ghi chỉ số & Lịch sử điện nước", new ChiSoDienNuocView(service));
        }

        addPage("hoa_don", "06. Hóa đơn, Thu tiền & Nợ", "MIS Nhà Trọ / Hóa đơn, Thanh toán & Công nợ", new HoaDonCongNoView(service, session));
        addPage("su_co", "07. Sự cố, Bảo trì & Thông báo", "MIS Nhà Trọ / Sự cố & Thông báo", new SuCoThongBaoView(service, session));

        addPage("ho_so", "08. Hồ sơ & Cài đặt", "MIS Nhà Trọ / Hồ sơ cá nhân & Cài đặt", new HoSoCaiDatView(service, session, this::refreshModeIndicators));
    }

    private void addPage(String key, String navTitle, String breadcrumb, JPanel view) {
        JButton btn = new JButton(navTitle);
        btn.setMaximumSize(new Dimension(244, 38));
        btn.setPreferredSize(new Dimension(244, 38));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(ThemeManager.SIDEBAR_BG);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> navController.navigateTo(key));

        sidebarMenu.add(btn);
        sidebarMenu.add(Box.createVerticalStrut(4));
        navButtons.put(key, btn);
        views.put(key, view);
        breadcrumbs.put(key, breadcrumb);
        contentCardPanel.add(view, key);
    }

    public void showView(String key) {
        if (!views.containsKey(key)) return;
        currentKey = key;
        navButtons.forEach((k, btn) -> {
            boolean active = k.equals(key);
            btn.setBackground(active ? ThemeManager.PRIMARY : ThemeManager.SIDEBAR_BG);
            btn.setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 12));
        });
        lblBreadcrumb.setText(breadcrumbs.get(key));
        ((CardLayout) contentCardPanel.getLayout()).show(contentCardPanel, key);
        if (preloadedViews.add(key)) {
            refreshCurrentView();
        }
    }

    private void preloadOtherViewsInRam() {
        SwingUtilities.invokeLater(() -> {
            for (Map.Entry<String, JPanel> entry : views.entrySet()) {
                if (preloadedViews.add(entry.getKey()) && entry.getValue() instanceof IRefreshableView r) {
                    r.refreshData();
                }
            }
        });
    }

    public void refreshCurrentView() {
        JPanel view = views.get(currentKey);
        if (view instanceof IRefreshableView r) {
            r.refreshData();
        }
    }

    public void refreshModeIndicators() {
        boolean api = AppConfig.getInstance().getRunMode() == AppConfig.RunMode.API;
        lblModeBadge.setText(api ? "API MODE (SQL Server)" : "DEMO MODE (JSON Local)");
        lblModeBadge.setBackground(api ? ThemeManager.SUCCESS : ThemeManager.PRIMARY);
        lblStatusBar.setText("Phiên làm việc: " + session.hoTen + " (" + session.vaiTro + ")  |  Nguồn: "
                + (api ? AppConfig.getInstance().getApiBaseUrl() : "demo-data/rental_demo_data.json"));
    }
}
