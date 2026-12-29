package vn.sport.desktop.views;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.models.SportModels.AuthSession;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;

import javax.swing.*;
import java.awt.*;

/**
 * Màn hình 23 (Hồ sơ cá nhân + Đổi mật khẩu) và 24 (Cài đặt hệ thống: Chế độ chạy, Light/Dark, Reset Demo).
 */
public class HoSoCaiDatView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final Runnable onSettingsChanged;

    private final JLabel lblInfo = new JLabel();
    private final JPasswordField txtOldPwd = new JPasswordField(18);
    private final JPasswordField txtNewPwd = new JPasswordField(18);
    private final JTextField txtApiUrl = new JTextField(AppConfig.get().getApiBaseUrl(), 24);
    private final JComboBox<AppConfig.RunMode> cboMode = new JComboBox<>(AppConfig.RunMode.values());

    public HoSoCaiDatView(SportBusinessService service, JLabel statusLabel, Runnable onSettingsChanged) {
        this.service = service;
        this.statusLabel = statusLabel;
        this.onSettingsChanged = onSettingsChanged;
        setLayout(new GridLayout(1, 2, 16, 0));
        setOpaque(false);

        JPanel profileCard = new JPanel(new BorderLayout(0, 12));
        profileCard.setBorder(BorderFactory.createTitledBorder("Hồ sơ cá nhân & Đổi mật khẩu"));
        JPanel pForm = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6); gc.anchor = GridBagConstraints.WEST; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2; pForm.add(lblInfo, gc);
        gc.gridwidth = 1;
        gc.gridy = 1; gc.gridx = 0; pForm.add(new JLabel("Mật khẩu hiện tại:"), gc);
        gc.gridx = 1; pForm.add(txtOldPwd, gc);
        gc.gridy = 2; gc.gridx = 0; pForm.add(new JLabel("Mật khẩu mới (>=6 ký tự):"), gc);
        gc.gridx = 1; pForm.add(txtNewPwd, gc);
        JButton btnPwd = ThemeManager.primaryButton("Đổi mật khẩu");
        btnPwd.addActionListener(e -> doChangePassword());
        gc.gridy = 3; gc.gridx = 1; pForm.add(btnPwd, gc);
        profileCard.add(pForm, BorderLayout.NORTH);

        JPanel settingCard = new JPanel(new BorderLayout(0, 12));
        settingCard.setBorder(BorderFactory.createTitledBorder("Cài đặt hệ thống & Nguồn dữ liệu"));
        JPanel sForm = new JPanel(new GridBagLayout());
        GridBagConstraints sc = new GridBagConstraints();
        sc.insets = new Insets(6, 6, 6, 6); sc.anchor = GridBagConstraints.WEST; sc.fill = GridBagConstraints.HORIZONTAL;
        cboMode.setSelectedItem(AppConfig.get().getRunMode());
        sc.gridy = 0; sc.gridx = 0; sForm.add(new JLabel("Chế độ nguồn dữ liệu:"), sc);
        sc.gridx = 1; sForm.add(cboMode, sc);
        sc.gridy = 1; sc.gridx = 0; sForm.add(new JLabel("URL Spring Boot API:"), sc);
        sc.gridx = 1; sForm.add(txtApiUrl, sc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnSave = ThemeManager.primaryButton("Áp dụng cài đặt");
        JButton btnReset = ThemeManager.dangerButton("Khôi phục dữ liệu mẫu Demo");
        btnSave.addActionListener(e -> applySettings());
        btnReset.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Khôi phục bộ dữ liệu mẫu 4.078 bản ghi về trạng thái ban đầu?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                service.resetDemoData();
                JOptionPane.showMessageDialog(this, "Đã khôi phục dữ liệu mẫu Demo thành công!");
                onSettingsChanged.run();
            }
        });
        btns.add(btnSave); btns.add(btnReset);
        sc.gridy = 2; sc.gridx = 0; sc.gridwidth = 2; sForm.add(btns, sc);
        settingCard.add(sForm, BorderLayout.NORTH);

        add(profileCard);
        add(settingCard);
    }

    private void doChangePassword() {
        String oldP = new String(txtOldPwd.getPassword());
        String newP = new String(txtNewPwd.getPassword());
        NavigationController.runAsync(this, statusLabel, () -> { service.changePassword(oldP, newP); return null; }, v -> {
            txtOldPwd.setText(""); txtNewPwd.setText("");
            JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!");
        });
    }

    private void applySettings() {
        AppConfig.get().setRunMode((AppConfig.RunMode) cboMode.getSelectedItem());
        AppConfig.get().setApiBaseUrl(txtApiUrl.getText());
        onSettingsChanged.run();
        JOptionPane.showMessageDialog(this, "Đã lưu cấu hình.");
    }

    @Override public String getBreadcrumbTitle() { return "Hệ thống / Hồ sơ cá nhân & Cài đặt"; }

    @Override
    public void refreshData() {
        AuthSession s = service.getSession();
        if (s != null) {
            lblInfo.setText("<html><b>" + s.hoTen + "</b><br>Tài khoản: " + s.tenDangNhap
                    + " · Vai trò: <span style='color:#0F766E'>" + s.vaiTro + "</span></html>");
        }
        cboMode.setSelectedItem(AppConfig.get().getRunMode());
        txtApiUrl.setText(AppConfig.get().getApiBaseUrl());
    }
}
