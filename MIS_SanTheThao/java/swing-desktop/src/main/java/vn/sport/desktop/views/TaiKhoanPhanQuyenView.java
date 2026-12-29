package vn.sport.desktop.views;

import vn.sport.desktop.components.ModernTableModel;
import vn.sport.desktop.components.PaginatedTablePanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.dialogs.EntityDialogs;
import vn.sport.desktop.models.SportModels.NguoiDung;
import vn.sport.desktop.models.SportModels.VaiTro;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Màn hình 20 (Quản lý tài khoản) và 21 (Vai trò và phân quyền RBAC).
 */
public class TaiKhoanPhanQuyenView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final JTabbedPane tabs = new JTabbedPane();
    private final PaginatedTablePanel<NguoiDung> tblUsers;
    private final PaginatedTablePanel<VaiTro> tblRoles;

    public TaiKhoanPhanQuyenView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout());
        setOpaque(false);

        tblUsers = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã", u -> u.maNguoiDung, Integer.class),
                new ModernTableModel.ColumnDef<>("Tên đăng nhập", u -> u.tenDangNhap),
                new ModernTableModel.ColumnDef<>("Họ và tên", u -> u.hoTen),
                new ModernTableModel.ColumnDef<>("Vai trò", u -> u.tenVaiTro),
                new ModernTableModel.ColumnDef<>("Email", u -> u.email),
                new ModernTableModel.ColumnDef<>("SĐT", u -> u.soDienThoai),
                new ModernTableModel.ColumnDef<>("Trạng thái", u -> Boolean.TRUE.equals(u.trangThai) ? "Hoạt động" : "Đã khóa")
        ), "TaiKhoan", "Danh sách Tài khoản hệ thống");
        tblUsers.setFilterOptions("Admin", "QuanLy", "KhachHang");
        tblUsers.setMatchers(
                (u, kw) -> u.tenDangNhap.toLowerCase().contains(kw) || u.hoTen.toLowerCase().contains(kw),
                (u, opt) -> opt.equals(u.tenVaiTro));

        JButton btnCreate = ThemeManager.primaryButton("+ Tạo tài khoản");
        JButton btnToggle = ThemeManager.secondaryButton("Khóa / Mở khóa");
        btnCreate.addActionListener(e -> { if (EntityDialogs.showCreateUserDialog(this, service)) refreshData(); });
        btnToggle.addActionListener(e -> {
            NguoiDung sel = tblUsers.getSelectedItem();
            if (sel != null) {
                NavigationController.runAsync(this, statusLabel,
                        () -> { service.toggleUserStatus(sel.maNguoiDung, !Boolean.TRUE.equals(sel.trangThai)); return null; },
                        v -> refreshData());
            }
        });
        tblUsers.getToolbar().add(btnCreate); tblUsers.getToolbar().add(btnToggle);

        tblRoles = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã vai trò", r -> r.maVaiTro, Integer.class),
                new ModernTableModel.ColumnDef<>("Tên vai trò", r -> r.tenVaiTro),
                new ModernTableModel.ColumnDef<>("Phạm vi & quyền hạn", r -> r.moTa),
                new ModernTableModel.ColumnDef<>("Trạng thái", r -> Boolean.TRUE.equals(r.trangThai) ? "Hiệu lực" : "Khóa")
        ), "VaiTro", "Danh mục Vai trò & Phân quyền");

        tabs.addTab("Quản lý tài khoản", tblUsers);
        tabs.addTab("Vai trò & Phân quyền", tblRoles);
        add(tabs, BorderLayout.CENTER);
    }

    @Override public String getBreadcrumbTitle() { return "Quản trị / Tài khoản, Vai trò & Phân quyền"; }

    @Override
    public void refreshData() {
        NavigationController.runAsync(this, statusLabel, () -> {
            List<NguoiDung> users = service.listUsers();
            List<VaiTro> roles = service.listVaiTro();
            return new Object[]{users, roles};
        }, res -> {
            tblUsers.setData((List<NguoiDung>) res[0]);
            tblRoles.setData((List<VaiTro>) res[1]);
        });
    }
}
