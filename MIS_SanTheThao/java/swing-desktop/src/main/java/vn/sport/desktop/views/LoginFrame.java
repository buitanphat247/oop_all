package vn.sport.desktop.views;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.models.SportModels.AuthSession;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;

import javax.swing.*;
import java.awt.*;

/**
 * Màn hình 01: Đăng nhập (hỗ trợ API Mode Spring Boot JWT & Demo Mode cục bộ).
 */
public class LoginFrame extends JFrame {
    private final SportBusinessService service;
    private final java.util.function.Consumer<AuthSession> onLoggedIn;

    private final JComboBox<AppConfig.RunMode> cboMode = new JComboBox<>(AppConfig.RunMode.values());
    private final JTextField txtApiUrl = new JTextField(AppConfig.get().getApiBaseUrl(), 24);
    private final JTextField txtUser = new JTextField("admin_khang", 22);
    private final JPasswordField txtPass = new JPasswordField("Admin@123", 22);
    private final JLabel lblStatus = new JLabel("Sẵn sàng đăng nhập.");

    public LoginFrame(SportBusinessService service, java.util.function.Consumer<AuthSession> onLoggedIn) {
        this.service = service;
        this.onLoggedIn = onLoggedIn;
        setTitle("Đăng nhập — MIS Cụm Sân Thể thao (Khang & Thành)");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(true);
        buildUi();
        pack();
        setSize(Math.max(getWidth(), 640), Math.max(getHeight(), 490));
        setMinimumSize(new Dimension(600, 460));
        setLocationRelativeTo(null);
        autoDetectMode();
    }

    private void buildUi() {
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(ThemeManager.SIDEBAR_BG);
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel title = new JLabel("SPORT COURT MIS — JAVA SWING");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Đặng Đoàn Minh Khang (25110227) · Ngô Đức Thành (25110335)");
        sub.setForeground(Color.decode("#99F6E4"));
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 12, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 4, 6, 8); gc.anchor = GridBagConstraints.WEST; gc.fill = GridBagConstraints.HORIZONTAL;

        cboMode.setSelectedItem(AppConfig.get().getRunMode());
        cboMode.addActionListener(e -> txtApiUrl.setEnabled(cboMode.getSelectedItem() == AppConfig.RunMode.API));
        txtApiUrl.setEnabled(cboMode.getSelectedItem() == AppConfig.RunMode.API);

        addRow(form, gc, 0, "Chế độ hoạt động:", cboMode);
        addRow(form, gc, 1, "URL Backend API:", txtApiUrl);
        addRow(form, gc, 2, "Tên đăng nhập:", txtUser);
        addRow(form, gc, 3, "Mật khẩu:", txtPass);

        JPanel demoBtns = new JPanel(new GridLayout(1, 3, 8, 6));
        demoBtns.add(quickBtn("Admin (Khang)", "admin_khang", "Admin@123"));
        demoBtns.add(quickBtn("Quản lý (Thành)", "ql_thanh", "QuanLy@123"));
        demoBtns.add(quickBtn("Khách (Minh)", "kh_minh", "Khach@123"));
        addRow(form, gc, 4, "Tài khoản mẫu:", demoBtns);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnPing = ThemeManager.secondaryButton("Kiểm tra API");
        btnPing.addActionListener(e -> doPing());
        JButton btnLogin = ThemeManager.primaryButton("Đăng nhập");
        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin);

        actions.add(btnPing);
        actions.add(btnLogin);

        lblStatus.setBorder(BorderFactory.createEmptyBorder(6, 22, 10, 22));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(lblStatus, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private JButton quickBtn(String text, String u, String p) {
        JButton b = ThemeManager.secondaryButton(text);
        b.addActionListener(e -> { txtUser.setText(u); txtPass.setText(p); });
        return b;
    }

    private static void addRow(JPanel p, GridBagConstraints gc, int row, String lbl, Component field) {
        gc.gridy = row; gc.gridx = 0; gc.weightx = 0; p.add(new JLabel(lbl), gc);
        gc.gridx = 1; gc.weightx = 1.0; p.add(field, gc);
    }

    private void doPing() {
        AppConfig.get().setApiBaseUrl(txtApiUrl.getText());
        lblStatus.setText("Đang kiểm tra kết nối tới " + AppConfig.get().getApiBaseUrl() + " ...");
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() { return service.pingApi(); }
            @Override protected void done() {
                try {
                    boolean ok = get();
                    lblStatus.setText(ok ? "API đang hoạt động bình thường." : "Không kết nối được API — có thể dùng Demo Mode.");
                } catch (Exception ex) {
                    lblStatus.setText("Lỗi kiểm tra API.");
                }
            }
        }.execute();
    }

    private void autoDetectMode() {
        lblStatus.setText("Đang kiểm tra kết nối API Server (" + AppConfig.get().getApiBaseUrl() + ")...");
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() { return service.pingApi(); }
            @Override protected void done() {
                try {
                    boolean ok = get();
                    AppConfig.RunMode mode = ok ? AppConfig.RunMode.API : AppConfig.RunMode.DEMO;
                    AppConfig.get().setRunMode(mode);
                    cboMode.setSelectedItem(mode);
                    lblStatus.setForeground(ok ? Color.decode("#16A34A") : Color.decode("#64748B"));
                    lblStatus.setText(ok
                        ? "Đã kết nối API Server + SQL Server (Dữ liệu chính)."
                        : "Không kết nối được API — tự động dùng Demo Mode JSON cục bộ.");
                } catch (Exception ignored) {
                    AppConfig.get().setRunMode(AppConfig.RunMode.DEMO);
                    cboMode.setSelectedItem(AppConfig.RunMode.DEMO);
                }
            }
        }.execute();
    }

    private void doLogin() {
        AppConfig.RunMode selected = (AppConfig.RunMode) cboMode.getSelectedItem();
        AppConfig.get().setApiBaseUrl(txtApiUrl.getText());
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());
        lblStatus.setText("Đang xác thực...");
        new SwingWorker<AuthSession, Void>() {
            @Override protected AuthSession doInBackground() {
                AppConfig.RunMode effective = selected;
                if (selected == AppConfig.RunMode.API && !service.pingApi()) {
                    effective = AppConfig.RunMode.DEMO;
                }
                AppConfig.get().setRunMode(effective);
                return service.login(u, p);
            }
            @Override protected void done() {
                try {
                    AuthSession s = get();
                    dispose();
                    onLoggedIn.accept(s);
                } catch (Exception ex) {
                    Throwable root = ex.getCause() != null ? ex.getCause() : ex;
                    lblStatus.setForeground(Color.decode("#DC2626"));
                    lblStatus.setText(root.getMessage());
                    JOptionPane.showMessageDialog(LoginFrame.this, root.getMessage(), "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
