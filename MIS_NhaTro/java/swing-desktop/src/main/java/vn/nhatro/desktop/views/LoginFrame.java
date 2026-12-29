package vn.nhatro.desktop.views;

import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.models.RentalModels.AuthSession;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Màn hình đăng nhập MIS Nhà Trọ &amp; Dịch vụ Cư dân (Demo Mode JSON vs API Mode Spring Boot 8081).
 */
public class LoginFrame extends JFrame {
    private final RentalBusinessService service;
    private final JComboBox<String> cboMode = new JComboBox<>(new String[]{
            "Demo Mode (Offline JSON — 11.912 bản ghi)",
            "API Mode (Spring Boot 8081 + SQL Server)"
    });
    private final JTextField txtApiUrl = new JTextField(AppConfig.getInstance().getApiBaseUrl());
    private final JTextField txtUser = new JTextField("admin");
    private final JPasswordField txtPass = new JPasswordField("Admin@123");
    private final JLabel lblStatus = new JLabel("Sẵn sàng ở chế độ Demo Mode (lưu cục bộ JSON).");
    private final JButton btnLogin = ThemeManager.primaryButton("Đăng nhập");
    private final JButton btnPing = ThemeManager.secondaryButton("Kiểm tra API");

    public LoginFrame(RentalBusinessService service) {
        this.service = service;
        buildUi();
    }

    private void buildUi() {
        setTitle("Đăng nhập — MIS Quản lý Nhà trọ & Dịch vụ Cư dân");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);
        setLayout(new BorderLayout());

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(ThemeManager.SIDEBAR_BG);
        banner.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel("RENTAL & RESIDENT MIS");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Huỳnh Thị Thùy Trang (25110371) · Lê Thị Tuyết Nhi (25110283) · Bùi Tấn Phát (25110289)");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(148, 163, 184));
        banner.add(title, BorderLayout.NORTH);
        banner.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Chế độ chạy:", cboMode);
        addRow(form, gbc, 1, "API Server:", txtApiUrl);
        addRow(form, gbc, 2, "Tên đăng nhập:", txtUser);
        addRow(form, gbc, 3, "Mật khẩu:", txtPass);

        JPanel quick = new JPanel(new GridLayout(2, 2, 8, 6));
        quick.add(demoUserBtn("Admin (Trang)", "admin", "Admin@123"));
        quick.add(demoUserBtn("QL Khu A (Nhi)", "ql_khua", "QuanLy@123"));
        quick.add(demoUserBtn("QL Khu B (Phát)", "ql_khub", "QuanLy@123"));
        quick.add(demoUserBtn("Cư dân (An)", "cd_an", "CuDan@123"));
        addRow(form, gbc, 4, "Tài khoản mẫu:", quick);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.add(btnPing);
        actions.add(btnLogin);
        addRow(form, gbc, 5, "", actions);

        lblStatus.setForeground(ThemeManager.SUCCESS);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        form.add(lblStatus, gbc);
        gbc.gridwidth = 1;

        txtApiUrl.setEnabled(false);
        btnPing.setEnabled(false);

        cboMode.addActionListener(e -> {
            boolean api = cboMode.getSelectedIndex() == 1;
            AppConfig.getInstance().setRunMode(api ? AppConfig.RunMode.API : AppConfig.RunMode.DEMO);
            txtApiUrl.setEnabled(api);
            btnPing.setEnabled(api);
            lblStatus.setForeground(api ? ThemeManager.PRIMARY : ThemeManager.SUCCESS);
            lblStatus.setText(api ? "API Mode: Spring Boot 8081 + SQL Server." : "Demo Mode: đọc/ghi cục bộ JSON, không giả lập SQL Server.");
        });

        btnPing.addActionListener(e -> checkApi());
        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin);

        add(banner, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        pack();
        setSize(Math.max(getWidth(), 680), Math.max(getHeight(), 520));
        setMinimumSize(new Dimension(640, 490));
        setLocationRelativeTo(null);
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(comp, gbc);
    }

    private JButton demoUserBtn(String label, String u, String p) {
        JButton b = ThemeManager.secondaryButton(label);
        b.addActionListener(e -> { txtUser.setText(u); txtPass.setText(p); });
        return b;
    }

    private void checkApi() {
        AppConfig.getInstance().setApiBaseUrl(txtApiUrl.getText().trim());
        btnPing.setEnabled(false);
        lblStatus.setText("Đang kiểm tra kết nối Spring Boot 8081...");
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() { return service.testApiHealth(); }
            @Override protected void done() {
                try {
                    boolean ok = get();
                    lblStatus.setForeground(ok ? ThemeManager.SUCCESS : ThemeManager.ERROR);
                    lblStatus.setText(ok ? "Backend API sẵn sàng (/api/health OK)." : "Không kết nối được cổng 8081! Hãy bật Backend hoặc chọn Demo Mode.");
                } catch (Exception ignored) {}
                btnPing.setEnabled(true);
            }
        }.execute();
    }

    public void doLogin() {
        AppConfig.getInstance().setRunMode(cboMode.getSelectedIndex() == 1 ? AppConfig.RunMode.API : AppConfig.RunMode.DEMO);
        AppConfig.getInstance().setApiBaseUrl(txtApiUrl.getText().trim());
        btnLogin.setEnabled(false);
        lblStatus.setText("Đang xác thực...");
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());

        new SwingWorker<AuthSession, Void>() {
            @Override protected AuthSession doInBackground() throws Exception { return service.login(u, p); }
            @Override protected void done() {
                try {
                    AuthSession s = get();
                    MainFrame main = new MainFrame(service, s);
                    main.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    lblStatus.setForeground(ThemeManager.ERROR);
                    lblStatus.setText(msg);
                    JOptionPane.showMessageDialog(LoginFrame.this, msg, "Đăng nhập thất bại", JOptionPane.WARNING_MESSAGE);
                } finally {
                    btnLogin.setEnabled(true);
                }
            }
        }.execute();
    }
}
