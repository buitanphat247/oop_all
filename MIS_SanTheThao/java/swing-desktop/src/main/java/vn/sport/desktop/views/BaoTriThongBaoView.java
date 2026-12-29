package vn.sport.desktop.views;

import vn.sport.desktop.components.ModernTableModel;
import vn.sport.desktop.components.PaginatedTablePanel;
import vn.sport.desktop.controllers.NavigationController;
import vn.sport.desktop.dialogs.EntityDialogs;
import vn.sport.desktop.models.SportModels.*;
import vn.sport.desktop.services.SportBusinessService;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.FormatUtils;
import vn.sport.desktop.utils.ValidatorUtils;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Màn hình 18 (Quản lý bảo trì sân/dụng cụ) và 19 (Quản lý thông báo).
 */
public class BaoTriThongBaoView extends JPanel implements NavigationController.RefreshablePanel {
    private final SportBusinessService service;
    private final JLabel statusLabel;
    private final JTabbedPane tabs = new JTabbedPane();

    private final PaginatedTablePanel<BaoTriSan> tblBaoTri;
    private final PaginatedTablePanel<ThongBao> tblThongBao;

    private List<SanTheThao> sans = List.of();
    private List<DungCu> dcs = List.of();
    private List<CumSan> cums = List.of();
    private List<KhachHang> khs = List.of();

    public BaoTriThongBaoView(SportBusinessService service, JLabel statusLabel) {
        this.service = service;
        this.statusLabel = statusLabel;
        setLayout(new BorderLayout());
        setOpaque(false);

        tblBaoTri = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã", b -> b.maBaoTri, Integer.class),
                new ModernTableModel.ColumnDef<>("Cụm", b -> b.tenCum),
                new ModernTableModel.ColumnDef<>("Đối tượng", b -> b.doiTuongBaoTri),
                new ModernTableModel.ColumnDef<>("Tiêu đề", b -> b.tieuDe),
                new ModernTableModel.ColumnDef<>("Ưu tiên", b -> b.tenMucUuTien),
                new ModernTableModel.ColumnDef<>("Trạng thái", b -> FormatUtils.statusLabel(b.trangThai)),
                new ModernTableModel.ColumnDef<>("Người xử lý", b -> b.nguoiXuLy == null ? "-" : b.nguoiXuLy),
                new ModernTableModel.ColumnDef<>("Ngày báo", b -> FormatUtils.dateTime(b.ngayBao)),
                new ModernTableModel.ColumnDef<>("Chi phí", b -> FormatUtils.currency(b.chiPhi))
        ), "BaoTriSan", "Danh sách Bảo trì Sân & Dụng cụ");
        tblBaoTri.setFilterOptions("Moi", "DangXuLy", "HoanTat", "Huy");
        tblBaoTri.setMatchers(
                (b, kw) -> b.tieuDe.toLowerCase().contains(kw) || b.doiTuongBaoTri.toLowerCase().contains(kw) || b.tenCum.toLowerCase().contains(kw),
                (b, opt) -> opt.equals(b.trangThai));

        if (service.getSession().isStaff()) {
            JButton btnAdd = ThemeManager.primaryButton("+ Báo sự cố bảo trì");
            JButton btnWork = ThemeManager.secondaryButton("Nhận xử lý");
            JButton btnFinish = ThemeManager.primaryButton("Hoàn tất & Nhập chi phí");
            btnAdd.addActionListener(e -> { if (EntityDialogs.showBaoTriDialog(this, service, sans, dcs)) refreshData(); });
            btnWork.addActionListener(e -> process(tblBaoTri.getSelectedItem(), "DangXuLy", false));
            btnFinish.addActionListener(e -> process(tblBaoTri.getSelectedItem(), "HoanTat", true));
            tblBaoTri.getToolbar().add(btnAdd); tblBaoTri.getToolbar().add(btnWork); tblBaoTri.getToolbar().add(btnFinish);
        }

        tblThongBao = new PaginatedTablePanel<>(List.of(
                new ModernTableModel.ColumnDef<>("Mã", t -> t.maThongBao, Integer.class),
                new ModernTableModel.ColumnDef<>("Tiêu đề", t -> t.tieuDe),
                new ModernTableModel.ColumnDef<>("Nội dung", t -> t.noiDung),
                new ModernTableModel.ColumnDef<>("Đối tượng", t -> t.doiTuong),
                new ModernTableModel.ColumnDef<>("Từ ngày", t -> FormatUtils.date(t.ngayBatDau)),
                new ModernTableModel.ColumnDef<>("Đến ngày", t -> FormatUtils.date(t.ngayKetThuc)),
                new ModernTableModel.ColumnDef<>("Người đăng", t -> t.nguoiDang),
                new ModernTableModel.ColumnDef<>("Trạng thái", t -> FormatUtils.statusLabel(t.trangThai))
        ), "ThongBao", "Danh sách Thông báo");
        tblThongBao.setFilterOptions("TatCa", "CumSan", "KhachHang");
        tblThongBao.setMatchers((t, kw) -> t.tieuDe.toLowerCase().contains(kw) || t.noiDung.toLowerCase().contains(kw), (t, opt) -> opt.equals(t.doiTuong));

        if (service.getSession().isStaff()) {
            JButton btnPost = ThemeManager.primaryButton("+ Đăng thông báo");
            btnPost.addActionListener(e -> { if (EntityDialogs.showThongBaoDialog(this, service, cums, khs)) refreshData(); });
            tblThongBao.getToolbar().add(btnPost);
        }

        if (service.getSession().isStaff()) tabs.addTab("Bảo trì sân & dụng cụ", tblBaoTri);
        tabs.addTab("Thông báo nội bộ & ưu đãi", tblThongBao);
        add(tabs, BorderLayout.CENTER);
    }

    public void selectTab(int idx) { if (idx >= 0 && idx < tabs.getTabCount()) tabs.setSelectedIndex(idx); }

    private void process(BaoTriSan sel, String status, boolean askCost) {
        if (sel == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu bảo trì."); return; }
        BigDecimal cost = sel.chiPhi == null ? BigDecimal.ZERO : sel.chiPhi;
        if (askCost) {
            String raw = JOptionPane.showInputDialog(this, "Nhập chi phí bảo trì thực tế (VNĐ):", cost.toPlainString());
            if (raw == null) return;
            try { cost = ValidatorUtils.parseNonNegativeMoney(raw, "Chi phí"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); return; }
        }
        final BigDecimal finalCost = cost;
        NavigationController.runAsync(this, statusLabel,
                () -> service.processBaoTri(sel.maBaoTri, service.getSession().maNguoiDung, status, finalCost),
                b -> refreshData());
    }

    @Override public String getBreadcrumbTitle() { return "Vận hành / Bảo trì & Thông báo"; }

    @Override
    public void refreshData() {
        NavigationController.runAsync(this, statusLabel, () -> {
            List<ThongBao> tbs = service.listThongBao(null);
            if (!service.getSession().isStaff()) return new Object[]{List.of(), tbs, List.of(), List.of(), List.of(), List.of()};
            return new Object[]{service.listBaoTri(), tbs, service.listSan(null), service.listDungCu(null), service.listCumSan(), service.searchKhachHang(null)};
        }, res -> {
            tblBaoTri.setData((List<BaoTriSan>) res[0]);
            tblThongBao.setData((List<ThongBao>) res[1]);
            sans = (List<SanTheThao>) res[2];
            dcs = (List<DungCu>) res[3];
            cums = (List<CumSan>) res[4];
            khs = (List<KhachHang>) res[5];
        });
    }
}
