package vn.sport.desktop.views;

import vn.sport.desktop.components.ModernTableModel;
import vn.sport.desktop.components.PaginatedTablePanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.dialogs.EntityDialogs;
import vn.sport.desktop.models.SportModels.*;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Giao diện 03 (Cụm sân), 04 (Sân thể thao) và 06 (Khung giờ giá) với CRUD đầy đủ.
 */
public class CumSanSanView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final JTabbedPane tabs = new JTabbedPane();

    private final PaginatedTablePanel<CumSan> tblCum;
    private final PaginatedTablePanel<SanTheThao> tblSan;
    private final PaginatedTablePanel<KhungGioGia> tblGia;

    private List<CumSan> currentClusters = List.of();
    private List<NguoiDung> currentManagers = List.of();

    public CumSanSanView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout());
        setOpaque(false);

        tblCum = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã", c -> c.maCum, Integer.class),
                new ModernTableModel.ColumnDef<>("Tên cụm sân", c -> c.tenCum),
                new ModernTableModel.ColumnDef<>("Địa chỉ", c -> c.diaChi),
                new ModernTableModel.ColumnDef<>("Quản lý", c -> c.tenQuanLy),
                new ModernTableModel.ColumnDef<>("SĐT", c -> c.soDienThoai),
                new ModernTableModel.ColumnDef<>("Giờ mở-đóng", c -> FormatUtils.time(c.gioMoCua) + " - " + FormatUtils.time(c.gioDongCua)),
                new ModernTableModel.ColumnDef<>("Trạng thái", c -> Boolean.TRUE.equals(c.trangThai) ? "Hoạt động" : "Ngưng")
        ), "CumSan", "Danh sách Cụm sân thể thao");
        tblCum.setFilterOptions("Hoạt động", "Ngưng");
        tblCum.setMatchers(
                (c, kw) -> c.tenCum.toLowerCase().contains(kw) || c.diaChi.toLowerCase().contains(kw) || (c.tenQuanLy != null && c.tenQuanLy.toLowerCase().contains(kw)),
                (c, opt) -> ("Hoạt động".equals(opt)) == Boolean.TRUE.equals(c.trangThai));

        tblSan = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã sân", s -> s.maSan, Integer.class),
                new ModernTableModel.ColumnDef<>("Cụm sân", s -> s.tenCum),
                new ModernTableModel.ColumnDef<>("Mã số", s -> s.maSoSan),
                new ModernTableModel.ColumnDef<>("Loại sân", s -> FormatUtils.statusLabel(s.loaiSan)),
                new ModernTableModel.ColumnDef<>("Giá cơ bản", s -> FormatUtils.currency(s.giaCoBan)),
                new ModernTableModel.ColumnDef<>("Trạng thái", s -> FormatUtils.statusLabel(s.trangThai)),
                new ModernTableModel.ColumnDef<>("Mô tả", s -> s.moTa)
        ), "SanTheThao", "Danh sách Sân thể thao");
        tblSan.setFilterOptions("SanSang", "BaoTri", "Ngung");
        tblSan.setMatchers(
                (s, kw) -> s.maSoSan.toLowerCase().contains(kw) || (s.tenCum != null && s.tenCum.toLowerCase().contains(kw)),
                (s, opt) -> opt.equals(s.trangThai));

        tblGia = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã", g -> g.maKhungGio, Integer.class),
                new ModernTableModel.ColumnDef<>("Cụm sân", g -> g.tenCum),
                new ModernTableModel.ColumnDef<>("Loại sân", g -> FormatUtils.statusLabel(g.loaiSan)),
                new ModernTableModel.ColumnDef<>("Loại ngày", g -> FormatUtils.statusLabel(g.loaiNgay)),
                new ModernTableModel.ColumnDef<>("Tên khung giờ", g -> g.tenKhungGio),
                new ModernTableModel.ColumnDef<>("Khung giờ", g -> FormatUtils.time(g.gioBatDau) + " - " + FormatUtils.time(g.gioKetThuc)),
                new ModernTableModel.ColumnDef<>("Đơn giá/giờ", g -> FormatUtils.currency(g.donGiaGio)),
                new ModernTableModel.ColumnDef<>("Hiệu lực", g -> Boolean.TRUE.equals(g.trangThai) ? "Đang bật" : "Tắt")
        ), "KhungGioGia", "Bảng giá theo khung giờ");
        tblGia.setFilterOptions("NgayThuong", "CuoiTuan");
        tblGia.setMatchers(
                (g, kw) -> g.tenKhungGio.toLowerCase().contains(kw) || (g.tenCum != null && g.tenCum.toLowerCase().contains(kw)),
                (g, opt) -> opt.equals(g.loaiNgay));

        buildToolbars();
        tabs.addTab("Cụm sân", tblCum);
        tabs.addTab("Sân thể thao", tblSan);
        tabs.addTab("Khung giờ & Bảng giá", tblGia);
        add(tabs, BorderLayout.CENTER);
    }

    public void selectTab(int idx) {
        if (idx >= 0 && idx < tabs.getTabCount()) tabs.setSelectedIndex(idx);
    }

    private void buildToolbars() {
        boolean isAdmin = service.getSession().isAdmin();
        boolean isStaff = service.getSession().isStaff();

        if (isAdmin) {
            JButton addC = ThemeManager.primaryButton("+ Thêm cụm");
            JButton editC = ThemeManager.secondaryButton("Sửa cụm");
            JButton delC = ThemeManager.dangerButton("Xóa cụm");
            Runnable onEditCum = () -> {
                CumSan sel = tblCum.requireSelected("cụm sân");
                if (sel != null && EntityDialogs.showCumSanDialog(this, service, sel, currentManagers)) refreshData();
            };
            addC.addActionListener(e -> { if (EntityDialogs.showCumSanDialog(this, service, null, currentManagers)) refreshData(); });
            editC.addActionListener(e -> onEditCum.run());
            tblCum.setOnDoubleClick(onEditCum);
            delC.addActionListener(e -> {
                CumSan sel = tblCum.requireSelected("cụm sân");
                if (sel != null && JOptionPane.showConfirmDialog(this, "Xóa cụm sân " + sel.tenCum + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    NavigationController.runAsync(this, statusLabel, () -> { service.deleteCumSan(sel.maCum); return null; }, v -> refreshData());
                }
            });
            tblCum.getToolbar().add(addC); tblCum.getToolbar().add(editC); tblCum.getToolbar().add(delC);

            JButton addG = ThemeManager.primaryButton("+ Thêm khung giá");
            JButton editG = ThemeManager.secondaryButton("Sửa khung giá");
            JButton delG = ThemeManager.dangerButton("Xóa");
            Runnable onEditGia = () -> {
                KhungGioGia sel = tblGia.requireSelected("khung giờ giá");
                if (sel != null && EntityDialogs.showKhungGioDialog(this, service, sel, currentClusters)) refreshData();
            };
            addG.addActionListener(e -> { if (EntityDialogs.showKhungGioDialog(this, service, null, currentClusters)) refreshData(); });
            editG.addActionListener(e -> onEditGia.run());
            tblGia.setOnDoubleClick(onEditGia);
            delG.addActionListener(e -> {
                KhungGioGia sel = tblGia.requireSelected("khung giờ giá");
                if (sel != null && JOptionPane.showConfirmDialog(this, "Xóa khung giờ " + sel.tenKhungGio + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    NavigationController.runAsync(this, statusLabel, () -> { service.deleteKhungGio(sel.maKhungGio); return null; }, v -> refreshData());
                }
            });
            tblGia.getToolbar().add(addG); tblGia.getToolbar().add(editG); tblGia.getToolbar().add(delG);
        }

        if (isStaff) {
            JButton addS = ThemeManager.primaryButton("+ Thêm sân");
            JButton editS = ThemeManager.secondaryButton("Sửa / Đổi trạng thái");
            JButton delS = ThemeManager.dangerButton("Xóa sân");
            Runnable onEditSan = () -> {
                SanTheThao sel = tblSan.requireSelected("sân thể thao");
                if (sel != null && EntityDialogs.showSanDialog(this, service, sel, currentClusters)) refreshData();
            };
            addS.addActionListener(e -> { if (EntityDialogs.showSanDialog(this, service, null, currentClusters)) refreshData(); });
            editS.addActionListener(e -> onEditSan.run());
            tblSan.setOnDoubleClick(onEditSan);
            delS.addActionListener(e -> {
                SanTheThao sel = tblSan.requireSelected("sân thể thao");
                if (sel != null && JOptionPane.showConfirmDialog(this, "Xóa sân " + sel.maSoSan + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    NavigationController.runAsync(this, statusLabel, () -> { service.deleteSan(sel.maSan); return null; }, v -> refreshData());
                }
            });
            tblSan.getToolbar().add(addS); tblSan.getToolbar().add(editS); tblSan.getToolbar().add(delS);
        }
    }

    @Override public String getBreadcrumbTitle() { return "Danh mục / Cụm sân, Sân thể thao & Bảng giá"; }

    @Override
    public void refreshData() {
        NavigationController.runAsync(this, statusLabel, () -> {
            List<CumSan> cums = service.listCumSan();
            List<SanTheThao> sans = service.listSan(null);
            List<KhungGioGia> gias = service.listKhungGio(null);
            List<NguoiDung> mgrs = service.getSession().isStaff() ? service.listManagers() : List.of();
            return new Object[]{cums, sans, gias, mgrs};
        }, res -> {
            currentClusters = (List<CumSan>) res[0];
            currentManagers = (List<NguoiDung>) res[3];
            tblCum.setData(currentClusters);
            tblSan.setData((List<SanTheThao>) res[1]);
            tblGia.setData((List<KhungGioGia>) res[2]);
        });
    }
}
