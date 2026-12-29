package vn.nhatro.desktop.views;

import vn.nhatro.desktop.charts.RentalChartFactory;
import vn.nhatro.desktop.components.ModernTableModel;
import vn.nhatro.desktop.components.PaginatedTablePanel;
import vn.nhatro.desktop.dialogs.EntityDialogs;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/**
 * Báo cáo Thống kê MIS (Q01-Q30 + Biểu đồ Doanh thu/Công nợ/Điện nước) + Tài khoản &amp; Phân quyền.
 */
public class BaoCaoTaiKhoanView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final AuthSession session;

    private final JPanel reportCharts = new JPanel(new GridLayout(1, 2, 10, 10));
    private final PaginatedTablePanel<NguoiDung> userTable;
    private final ModernTableModel<VaiTro> roleModel = new ModernTableModel<>(
            new String[]{"Mã VT", "Tên vai trò", "Mô tả", "Phạm vi phân quyền MIS"},
            r -> new Object[]{r.maVaiTro, r.tenVaiTro, r.moTa, roleScope(r.tenVaiTro)});

    public BaoCaoTaiKhoanView(RentalBusinessService service, AuthSession session) {
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(8, 12, 8, 12));

        userTable = new PaginatedTablePanel<>(
                "tai_khoan_nha_tro",
                new String[]{"Mã ND", "Tên đăng nhập", "Họ và tên", "Email", "Điện thoại", "Vai trò", "Trạng thái"},
                u -> new Object[]{u.maNguoiDung, u.tenDangNhap, u.hoTen, u.email, u.soDienThoai, u.tenVaiTro, u.trangThai ? "Hoạt động" : "Đã khóa"},
                "Admin", "QuanLy", "CuDan", "Hoạt động");
        userTable.setPredicates(
                (u, kw) -> u.tenDangNhap.toLowerCase().contains(kw) || u.hoTen.toLowerCase().contains(kw),
                (u, opt) -> opt.equals(u.tenVaiTro) || ("Hoạt động".equals(opt) && u.trangThai));

        buildUi();
    }

    private void buildUi() {
        JTabbedPane tabs = new JTabbedPane();

        if (session.isAdmin()) {
            JButton btnAdd = ThemeManager.primaryButton("+ Tạo tài khoản");
            JButton btnToggle = ThemeManager.secondaryButton("Khóa / Mở khóa");
            btnAdd.addActionListener(e -> addUser());
            btnToggle.addActionListener(e -> toggleUser());
            userTable.getActionToolbar().add(btnAdd);
            userTable.getActionToolbar().add(btnToggle);
        }

        tabs.addTab("Báo cáo Thống kê MIS (Q01-Q30)", reportCharts);
        tabs.addTab("Quản lý tài khoản", userTable);
        tabs.addTab("Vai trò & Phân quyền", new JScrollPane(new JTable(roleModel)));
        add(tabs, BorderLayout.CENTER);
    }

    private static String roleScope(String role) {
        return switch (role) {
            case "Admin" -> "Toàn quyền hệ thống, tài khoản, phân quyền, báo cáo Q01-Q30";
            case "QuanLy" -> "Quản lý khu trọ được phân công, phòng, hợp đồng, ghi chỉ số, hóa đơn";
            default -> "Xem phòng, hợp đồng cá nhân, hóa đơn cá nhân, báo sự cố & xem thông báo";
        };
    }

    @Override
    public void refreshData() {
        new SwingWorker<Void, Void>() {
            Map<Integer, BigDecimal> rev12;
            Map<Integer, BigDecimal> debt12;
            List<NguoiDung> users;
            List<VaiTro> roles;

            @Override protected Void doInBackground() throws Exception {
                int y = LocalDate.now().getYear();
                rev12 = service.revenueByMonth(y);
                debt12 = service.debtByMonth(y);
                if (rev12.values().stream().allMatch(v -> v.compareTo(BigDecimal.ZERO) == 0)) {
                    rev12 = service.revenueByMonth(y - 1);
                    debt12 = service.debtByMonth(y - 1);
                }
                users = service.listUsers();
                roles = service.listRoles();
                return null;
            }

            @Override protected void done() {
                try {
                    get();
                    reportCharts.removeAll();
                    reportCharts.add(RentalChartFactory.lineChart("Xu hướng Thực thu 12 tháng", "Thực thu", rev12, ThemeManager.SUCCESS));
                    reportCharts.add(RentalChartFactory.lineChart("Xu hướng Công nợ theo tháng", "Công nợ", debt12, ThemeManager.ERROR));
                    reportCharts.revalidate();
                    reportCharts.repaint();

                    userTable.setData(users);
                    roleModel.setRows(roles);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(BaoCaoTaiKhoanView.this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void addUser() {
        EntityDialogs.CreateUserResult res = EntityDialogs.showCreateUserDialog(this);
        if (res == null) return;
        try { service.createUser(res.vaiTro(), res.user(), res.pass(), res.hoTen(), res.email(), res.sdt()); refreshData(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void toggleUser() {
        NguoiDung sel = userTable.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn tài khoản."); return; }
        try { service.toggleUserStatus(sel.maNguoiDung, !sel.trangThai); refreshData(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }
}
