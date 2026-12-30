package vn.sport.desktop.views;

import vn.sport.desktop.components.ModernTableModel;
import vn.sport.desktop.components.PaginatedTablePanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.dialogs.EntityDialogs;
import vn.sport.desktop.models.SportModels.KhachHang;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Giao diện 05: Quản lý hồ sơ Khách hàng (CRUD, lọc hạng VIP/Thường, phân trang, xuất báo cáo).
 */
public class KhachHangView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final PaginatedTablePanel<KhachHang> tbl;

    public KhachHangView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout());
        setOpaque(false);

        tbl = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã KH", k -> k.maKhachHang, Integer.class),
                new ModernTableModel.ColumnDef<>("Họ và tên", k -> k.hoTen),
                new ModernTableModel.ColumnDef<>("Số điện thoại", k -> k.soDienThoai),
                new ModernTableModel.ColumnDef<>("CCCD", k -> k.cccd == null ? "-" : k.cccd),
                new ModernTableModel.ColumnDef<>("Giới tính", k -> k.gioiTinh),
                new ModernTableModel.ColumnDef<>("Hạng", k -> k.hangThanhVien),
                new ModernTableModel.ColumnDef<>("Trạng thái", k -> Boolean.TRUE.equals(k.trangThai) ? "Hoạt động" : "Ngưng"),
                new ModernTableModel.ColumnDef<>("Ngày tạo", k -> FormatUtils.date(k.ngayTao))
        ), "KhachHang", "Danh sách Khách hàng");
        tbl.setFilterOptions("VIP", "Thuong");
        tbl.setMatchers(
                (k, kw) -> k.hoTen.toLowerCase().contains(kw) || k.soDienThoai.contains(kw) || (k.cccd != null && k.cccd.contains(kw)),
                (k, opt) -> opt.equals(k.hangThanhVien));

        if (service.getSession().isStaff()) {
            JButton btnAdd = ThemeManager.primaryButton("+ Thêm khách");
            JButton btnEdit = ThemeManager.secondaryButton("Sửa hồ sơ");
            JButton btnDel = ThemeManager.dangerButton("Xóa");
            Runnable onEdit = () -> {
                KhachHang sel = tbl.requireSelected("khách hàng");
                if (sel != null && EntityDialogs.showKhachHangDialog(this, service, sel)) refreshData();
            };
            btnAdd.addActionListener(e -> { if (EntityDialogs.showKhachHangDialog(this, service, null)) refreshData(); });
            btnEdit.addActionListener(e -> onEdit.run());
            tbl.setOnDoubleClick(onEdit);
            btnDel.addActionListener(e -> {
                KhachHang sel = tbl.requireSelected("khách hàng");
                if (sel != null && JOptionPane.showConfirmDialog(this, "Xóa khách hàng " + sel.hoTen + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    NavigationController.runAsync(this, statusLabel, () -> { service.deleteKhachHang(sel.maKhachHang); return null; }, v -> refreshData());
                }
            });
            tbl.getToolbar().add(btnAdd); tbl.getToolbar().add(btnEdit); tbl.getToolbar().add(btnDel);
        }

        add(tbl, BorderLayout.CENTER);
    }

    @Override public String getBreadcrumbTitle() { return "Danh mục / Quản lý Khách hàng"; }

    @Override
    public void refreshData() {
        NavigationController.runAsync(this, statusLabel, () -> service.searchKhachHang(null), tbl::setData);
    }
}
