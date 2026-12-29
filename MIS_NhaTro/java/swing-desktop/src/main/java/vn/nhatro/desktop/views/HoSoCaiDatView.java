package vn.nhatro.desktop.views;

import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.models.RentalModels.AuthSession;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Hồ sơ cá nhân, Đổi mật khẩu &amp; Cài đặt hệ thống (Demo/API Mode, Light/Dark, Reset Demo JSON).
 */
public class HoSoCaiDatView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final AuthSession session;
    private final Runnable onConfigChanged;

    private final JLabel lblInfo = new JLabel();
    private final JPasswordField txtOld = new JPasswordField(18);
    private final JPasswordField txtNew = new JPasswordField(18);
    private final JComboBox<String> cboMode = new JComboBox<>(new String[]{"Demo Mode (Offline JSON)", "API Mode (Spring Boot + SQL Server)"});
    private final JTextField txtApiUrl = new JTextField(AppConfig.getInstance().getApiBaseUrl(), 22);

    public HoSoCaiDatView(RentalBusinessService service, AuthSession session, Runnable onConfigChanged) {
        this.service = service;
        this.session = session;
        this.onConfigChanged = onConfigChanged;
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(14, 18, 14, 18));
        buildUi();
    }

    private void buildUi() {
        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        JPanel pProfile = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        pProfile.setBorder(BorderFactory.createTitledBorder("Hồ sơ tài khoản đang đăng nhập"));
        pProfile.add(lblInfo);

        JPanel pPwd = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pPwd.setBorder(BorderFactory.createTitledBorder("Đổi mật khẩu"));
        JButton btnPwd = ThemeManager.primaryButton("Cập nhật mật khẩu");
        btnPwd.addActionListener(e -> {
            try {
                service.changePassword(new String(txtOld.getPassword()), new String(txtNew.getPassword()));
                txtOld.setText(""); txtNew.setText("");
                JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE); }
        });
        pPwd.add(new JLabel("Mật khẩu cũ:")); pPwd.add(txtOld);
        pPwd.add(new JLabel("Mật khẩu mới:")); pPwd.add(txtNew);
        pPwd.add(btnPwd);

        JPanel pSys = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pSys.setBorder(BorderFactory.createTitledBorder("Cài đặt hệ thống & Nguồn dữ liệu"));
        JButton btnSave = ThemeManager.primaryButton("Lưu cài đặt");
        JButton btnReset = ThemeManager.dangerButton("Khôi phục dữ liệu mẫu Demo");
        btnSave.addActionListener(e -> {
            AppConfig.getInstance().setRunMode(cboMode.getSelectedIndex() == 1 ? AppConfig.RunMode.API : AppConfig.RunMode.DEMO);
            AppConfig.getInstance().setApiBaseUrl(txtApiUrl.getText().trim());
            onConfigChanged.run();
            JOptionPane.showMessageDialog(this, "Đã lưu cài đặt.", "Cài đặt", JOptionPane.INFORMATION_MESSAGE);
        });
        btnReset.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Khôi phục lại nguyên trạng 11.912 bản ghi mẫu?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    service.resetDemoData();
                    JOptionPane.showMessageDialog(this, "Đã khôi phục dữ liệu mẫu Demo!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
            }
        });
        pSys.add(new JLabel("Chế độ:")); pSys.add(cboMode);
        pSys.add(new JLabel("API URL:")); pSys.add(txtApiUrl);
        pSys.add(btnSave);
        pSys.add(btnReset);

        stack.add(pProfile);
        stack.add(Box.createVerticalStrut(10));
        stack.add(pPwd);
        stack.add(Box.createVerticalStrut(10));
        stack.add(pSys);
        add(stack, BorderLayout.NORTH);
    }

    @Override
    public void refreshData() {
        lblInfo.setText(String.format("<html><b>%s</b> (@%s)  |  Vai trò: <b>%s</b>  |  Mã ND: #%d<br>Nhóm thực hiện MIS Nhà Trọ: Huỳnh Thị Thùy Trang (25110371) · Lê Thị Tuyết Nhi (25110283) · Bùi Tấn Phát (25110289)</html>",
                session.hoTen, session.tenDangNhap, session.vaiTro, session.maNguoiDung));
        cboMode.setSelectedIndex(AppConfig.getInstance().getRunMode() == AppConfig.RunMode.API ? 1 : 0);
        txtApiUrl.setText(AppConfig.getInstance().getApiBaseUrl());
    }
}
