package vn.sport.desktop.views;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.models.SportModels.AuthSession;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cửa sổ chính Enterprise Desktop cho MIS Quản lý Cụm Sân Thể thao (Java Swing + FlatLaf + JFreeChart).
 */
public class MainFrame extends JFrame {
    private final SportBusinessService service;
    private final Runnable onLogout;

    private final JLabel lblBreadcrumb = new JLabel("Trang chủ / Dashboard");
    private final JLabel lblModeBadge = new JLabel();
    private final JLabel lblStatus = new JLabel("Sẵn sàng.");
    private final JPanel contentHost = new JPanel(new CardLayout());
    private final JPanel navList = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, JPanel> views = new LinkedHashMap<>();
    private final java.util.Set<String> preloadedViews = new java.util.HashSet<>();
    private String activeKey = "dashboard";

    public MainFrame(SportBusinessService service, Runnable onLogout) {
        this.service = service;
        this.onLogout = onLogout;
        AuthSession s = service.getSession();
        setTitle("Sport Court MIS — " + s.hoTen + " (" + s.vaiTro + ")");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1366, 820);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);
        buildLayout(s);
        activateView("dashboard");
        preloadOtherViewsInRam();
    }

    private void buildLayout(AuthSession s) {
        setLayout(new BorderLayout());

        // Sidebar bên trái
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(ThemeManager.SIDEBAR_BG);

        JPanel brand = new JPanel(new BorderLayout(0, 4));
        brand.setBackground(ThemeManager.SIDEBAR_BG);
        brand.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));
        JLabel lblApp = new JLabel("SPORT COURT MIS");
        lblApp.setForeground(Color.WHITE);
        lblApp.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel lblSub = new JLabel("Khang (25110227) · Thành (25110335)");
        lblSub.setForeground(Color.decode("#99F6E4"));
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        brand.add(lblApp, BorderLayout.NORTH);
        brand.add(lblSub, BorderLayout.SOUTH);

        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBackground(ThemeManager.SIDEBAR_BG);
        navList.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));

        JLabel userCard = new JLabel("<html><div style='color:#E2E8F0;padding:10px;'><b>" + s.hoTen + "</b><br>"
                + "<span style='color:#94A3B8'>" + s.tenDangNhap + " · " + s.vaiTro + "</span></div></html>");

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(new JScrollPane(navList), BorderLayout.CENTER);
        sidebar.add(userCard, BorderLayout.SOUTH);

        // Header phía trên (có nút đóng/mở Sidebar)
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        lblBreadcrumb.setFont(ThemeManager.FONT_TITLE);

        JButton btnToggleSidebar = ThemeManager.secondaryButton("☰");
        btnToggleSidebar.setToolTipText("Đóng / mở thanh điều hướng");
        btnToggleSidebar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnToggleSidebar.addActionListener(e -> {
            sidebar.setVisible(!sidebar.isVisible());
            revalidate();
            repaint();
        });
        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerLeft.setOpaque(false);
        headerLeft.add(btnToggleSidebar);
        headerLeft.add(lblBreadcrumb);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerRight.setOpaque(false);
        updateModeBadge();

        JButton btnRefresh = ThemeManager.primaryButton("Làm mới");
        btnRefresh.addActionListener(e -> {
            preloadedViews.remove(activeKey);
            activateView(activeKey);
        });
        JButton btnLogout = ThemeManager.secondaryButton("Đăng xuất");
        btnLogout.addActionListener(e -> {
            service.logout();
            dispose();
            onLogout.run();
        });

        headerRight.add(lblModeBadge);
        headerRight.add(btnRefresh);
        headerRight.add(btnLogout);
        header.add(headerLeft, BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);

        // Status bar dưới cùng
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        statusBar.add(lblStatus, BorderLayout.WEST);
        statusBar.add(new JLabel("MIS Cụm Sân Thể thao v1.0"), BorderLayout.EAST);

        contentHost.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.add(header, BorderLayout.NORTH);
        mainArea.add(contentHost, BorderLayout.CENTER);
        mainArea.add(statusBar, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(mainArea, BorderLayout.CENTER);

        registerViews(s);
    }

    private void registerViews(AuthSession s) {
        addNav("dashboard", "01. Dashboard tổng quan", new DashboardView(service, lblStatus));
        DatSanHubView bookingView = new DatSanHubView(service, lblStatus);
        addNav("datsan", "02. Đặt sân & Lịch trống", bookingView);
        if (s.isStaff()) {
            addNav("cumsan", "03. Cụm sân, Sân & Bảng giá", new CumSanSanView(service, lblStatus));
            addNav("khachhang", "04. Khách hàng", new KhachHangView(service, lblStatus));
            addNav("dungcu", "05. Dụng cụ & Cho thuê", new DungCuHubView(service, lblStatus));
        }
        addNav("hoadon", "06. Hóa đơn & Thanh toán", new HoaDonThanhToanView(service, lblStatus));
        addNav("baotri", s.isStaff() ? "07. Bảo trì & Thông báo" : "07. Thông báo", new BaoTriThongBaoView(service, lblStatus));
        addNav("caidat", "08. Hồ sơ & Cài đặt", new HoSoCaiDatView(service, lblStatus, () -> {
            updateModeBadge();
            preloadedViews.clear();
            activateView(activeKey);
        }));
    }

    private void addNav(String key, String label, JPanel panel) {
        JButton btn = new JButton(label);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> activateView(key));
        navList.add(btn);
        navList.add(Box.createVerticalStrut(4));
        navButtons.put(key, btn);
        views.put(key, panel);
        contentHost.add(panel, key);
    }

    public void activateView(String key) {
        if (!views.containsKey(key)) return;
        this.activeKey = key;
        navButtons.forEach((k, b) -> {
            boolean active = k.equals(key);
            b.setBackground(active ? ThemeManager.SIDEBAR_ACTIVE : ThemeManager.SIDEBAR_BG);
            b.setForeground(active ? Color.WHITE : Color.decode("#CBD5E1"));
            b.setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 13));
        });
        ((CardLayout) contentHost.getLayout()).show(contentHost, key);
        JPanel v = views.get(key);
        if (v instanceof NavigationController.RefreshablePanel rp) {
            lblBreadcrumb.setText(rp.getBreadcrumbTitle());
            if (preloadedViews.add(key)) {
                rp.refreshData();
            }
        }
    }

    private void preloadOtherViewsInRam() {
        SwingUtilities.invokeLater(() -> {
            for (Map.Entry<String, JPanel> e : views.entrySet()) {
                if (preloadedViews.add(e.getKey()) && e.getValue() instanceof NavigationController.RefreshablePanel rp) {
                    rp.refreshData();
                }
            }
        });
    }

    private void updateModeBadge() {
        boolean isApi = AppConfig.get().getRunMode() == AppConfig.RunMode.API;
        lblModeBadge.setOpaque(true);
        lblModeBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        if (isApi) {
            lblModeBadge.setText("API MODE · " + AppConfig.get().getApiBaseUrl());
            lblModeBadge.setBackground(ThemeManager.STATUS_SUCCESS);
            lblModeBadge.setForeground(Color.WHITE);
        } else {
            lblModeBadge.setText("DEMO MODE · Dữ liệu cục bộ");
            lblModeBadge.setBackground(ThemeManager.STATUS_WARNING);
            lblModeBadge.setForeground(Color.BLACK);
        }
    }
}
