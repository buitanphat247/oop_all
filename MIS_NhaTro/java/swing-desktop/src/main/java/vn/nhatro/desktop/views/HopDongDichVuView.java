package vn.nhatro.desktop.views;

import vn.nhatro.desktop.components.PaginatedTablePanel;
import vn.nhatro.desktop.dialogs.EntityDialogs;
import vn.nhatro.desktop.models.RentalModels.*;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;
import vn.nhatro.desktop.utils.FormatUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Quản lý Hợp đồng thuê (Tạo mới kiểm tra trùng lịch, Gia hạn, Thanh lý) + Dịch vụ &amp; Đăng ký dịch vụ.
 */
public class HopDongDichVuView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final AuthSession session;

    private final PaginatedTablePanel<HopDongThue> hdTable;
    private final PaginatedTablePanel<DichVu> dvTable;
    private final PaginatedTablePanel<DangKyDichVu> dkTable;

    private List<Phong> allRooms = List.of();
    private List<CuDan> allCudans = List.of();
    private List<DichVu> allDichVu = List.of();
    private List<HopDongThue> allContracts = List.of();

    private final JComboBox<EntityDialogs.ComboItem<Integer>> cboActiveContract = new JComboBox<>();
    private final JComboBox<EntityDialogs.ComboItem<Integer>> cboServicePick = new JComboBox<>();
    private final JSpinner spQty = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

    public HopDongDichVuView(RentalBusinessService service, AuthSession session) {
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(8, 12, 8, 12));

        hdTable = new PaginatedTablePanel<>(
                "hop_dong_thue",
                new String[]{"Mã HĐ", "Số hợp đồng", "Khu trọ", "Phòng", "Cư dân", "Bắt đầu", "Kết thúc", "Giá thuê", "Tiền cọc", "Trạng thái"},
                h -> new Object[]{h.maHopDong, h.soHopDong, h.tenKhu, h.soPhong, h.tenCuDan, FormatUtils.date(h.ngayBatDau), FormatUtils.date(h.ngayKetThuc), FormatUtils.vnd(h.giaThue), FormatUtils.vnd(h.tienCoc), FormatUtils.statusLabel(h.trangThai)},
                "HieuLuc", "ThanhLy", "Huy");
        hdTable.setPredicates(
                (h, kw) -> h.soHopDong.toLowerCase().contains(kw) || h.tenCuDan.toLowerCase().contains(kw) || h.soPhong.toLowerCase().contains(kw),
                (h, opt) -> opt.equals(h.trangThai));

        dvTable = new PaginatedTablePanel<>(
                "danh_muc_dich_vu",
                new String[]{"Mã DV", "Tên dịch vụ", "Loại", "ĐVT", "Đơn giá", "Trạng thái", "Mô tả"},
                d -> new Object[]{d.maDichVu, d.tenDichVu, d.loaiDichVu, d.donViTinh, FormatUtils.vnd(d.donGia), d.trangThai ? "Hoạt động" : "Ngưng", d.moTa},
                "Dien", "Nuoc", "CoDinh");
        dvTable.setPredicates(
                (d, kw) -> d.tenDichVu.toLowerCase().contains(kw) || d.loaiDichVu.toLowerCase().contains(kw),
                (d, opt) -> opt.equals(d.loaiDichVu));

        dkTable = new PaginatedTablePanel<>(
                "dang_ky_dich_vu",
                new String[]{"Mã ĐK", "Số hợp đồng", "Dịch vụ", "Loại", "Từ ngày", "Đơn giá", "SL", "Trạng thái"},
                r -> new Object[]{r.maDangKy, r.soHopDong, r.tenDichVu, r.loaiDichVu, FormatUtils.date(r.ngayBatDau), FormatUtils.vnd(r.donGiaApDung), r.soLuong, FormatUtils.statusLabel(r.trangThai)},
                "HoatDong", "Huy");
        dkTable.setPredicates(
                (r, kw) -> r.tenDichVu.toLowerCase().contains(kw) || r.soHopDong.toLowerCase().contains(kw),
                (r, opt) -> opt.equals(r.trangThai));

        buildUi();
    }

    private void buildUi() {
        JTabbedPane tabs = new JTabbedPane();

        if (session.isStaff()) {
            JButton btnCreate = ThemeManager.primaryButton("+ Tạo hợp đồng");
            JButton btnExtend = ThemeManager.secondaryButton("Gia hạn hợp đồng");
            JButton btnLiq = ThemeManager.dangerButton("Thanh lý hợp đồng");
            btnCreate.addActionListener(e -> createContract());
            btnExtend.addActionListener(e -> extendContract());
            btnLiq.addActionListener(e -> liquidateContract());
            hdTable.getActionToolbar().add(btnCreate);
            hdTable.getActionToolbar().add(btnExtend);
            hdTable.getActionToolbar().add(btnLiq);

            JButton btnAddDv = ThemeManager.primaryButton("+ Thêm dịch vụ");
            JButton btnEditDv = ThemeManager.secondaryButton("Sửa dịch vụ");
            btnAddDv.addActionListener(e -> saveService(null));
            btnEditDv.addActionListener(e -> {
                DichVu sel = dvTable.getSelectedItem();
                if (sel != null) saveService(sel); else info("Vui lòng chọn dịch vụ.");
            });
            dvTable.getActionToolbar().add(btnAddDv);
            dvTable.getActionToolbar().add(btnEditDv);
        }

        JButton btnLoadDk = ThemeManager.secondaryButton("Xem ĐK theo HĐ");
        JButton btnReg = ThemeManager.primaryButton("Đăng ký dịch vụ");
        JButton btnCancelReg = ThemeManager.dangerButton("Hủy đăng ký");
        btnLoadDk.addActionListener(e -> loadSelectedContractServices());
        btnReg.addActionListener(e -> registerService());
        btnCancelReg.addActionListener(e -> cancelService());

        dkTable.getActionToolbar().add(new JLabel("Hợp đồng:"));
        dkTable.getActionToolbar().add(cboActiveContract);
        dkTable.getActionToolbar().add(btnLoadDk);
        dkTable.getActionToolbar().add(new JLabel("Dịch vụ:"));
        dkTable.getActionToolbar().add(cboServicePick);
        dkTable.getActionToolbar().add(new JLabel("SL:"));
        dkTable.getActionToolbar().add(spQty);
        dkTable.getActionToolbar().add(btnReg);
        if (session.isStaff()) dkTable.getActionToolbar().add(btnCancelReg);

        tabs.addTab("Hợp đồng thuê phòng", hdTable);
        tabs.addTab("Danh mục dịch vụ", dvTable);
        tabs.addTab("Đăng ký dịch vụ cư dân", dkTable);
        add(tabs, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                allContracts = service.listHopDong();
                allDichVu = service.listDichVu();
                allRooms = service.findAvailableRooms(null, null, null);
                if (session.isStaff()) allCudans = service.listCuDan(null);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    hdTable.setData(allContracts);
                    dvTable.setData(allDichVu);
                    cboActiveContract.removeAllItems();
                    for (HopDongThue h : allContracts.stream().filter(x -> "HieuLuc".equals(x.trangThai)).limit(80).toList()) {
                        cboActiveContract.addItem(new EntityDialogs.ComboItem<>(h.maHopDong, h.soHopDong + " — " + h.soPhong + " (" + h.tenCuDan + ")"));
                    }
                    cboServicePick.removeAllItems();
                    for (DichVu d : allDichVu) cboServicePick.addItem(new EntityDialogs.ComboItem<>(d.maDichVu, d.tenDichVu + " (" + FormatUtils.vnd(d.donGia) + ")"));
                    loadSelectedContractServices();
                } catch (Exception ex) { err(ex.getMessage()); }
            }
        }.execute();
    }

    private void loadSelectedContractServices() {
        EntityDialogs.ComboItem<Integer> sel = (EntityDialogs.ComboItem<Integer>) cboActiveContract.getSelectedItem();
        if (sel == null) { dkTable.setData(List.of()); return; }
        try { dkTable.setData(service.listDangKyDichVu(sel.value())); }
        catch (Exception ex) { err(ex.getMessage()); }
    }

    private void createContract() {
        EntityDialogs.HopDongFormResult res = EntityDialogs.showHopDongDialog(this, allRooms, allCudans);
        if (res == null) return;
        try {
            service.createHopDong(res.maPhong(), res.maCuDan(), res.soHopDong(), res.ngayBd(), res.ngayKt(), res.giaThue(), res.tienCoc(), res.ghiChu());
            refreshData();
            info("Đã tạo hợp đồng thuê thành công.");
        } catch (Exception ex) { err(ex.getMessage()); }
    }

    private void extendContract() {
        HopDongThue sel = hdTable.getSelectedItem();
        if (sel == null) { info("Vui lòng chọn hợp đồng cần gia hạn."); return; }
        String defaultNewEnd = LocalDate.parse(sel.ngayKetThuc).plusMonths(6).toString();
        String newDate = JOptionPane.showInputDialog(this, "Ngày kết thúc mới (yyyy-MM-dd):", defaultNewEnd);
        if (newDate == null || newDate.isBlank()) return;
        try {
            service.giaHanHopDong(sel.maHopDong, newDate.trim(), sel.giaThue, "Gia hạn thêm trên Swing Desktop");
            refreshData();
            info("Đã gia hạn hợp đồng " + sel.soHopDong);
        } catch (Exception ex) { err(ex.getMessage()); }
    }

    private void liquidateContract() {
        HopDongThue sel = hdTable.getSelectedItem();
        if (sel == null) { info("Vui lòng chọn hợp đồng cần thanh lý."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xác nhận thanh lý hợp đồng " + sel.soHopDong + " và trả phòng " + sel.soPhong + "?", "Thanh lý", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            service.thanhLyHopDong(sel.maHopDong, LocalDate.now().toString(), "Thanh lý hoàn trả cọc");
            refreshData();
            info("Đã thanh lý hợp đồng và cập nhật phòng trống.");
        } catch (Exception ex) { err(ex.getMessage()); }
    }

    private void saveService(DichVu existing) {
        EntityDialogs.DichVuFormResult res = EntityDialogs.showDichVuDialog(this, existing);
        if (res == null) return;
        try {
            service.saveDichVu(existing != null ? existing.maDichVu : null, res.ten(), res.loai(), res.dvt(), res.donGia(), res.trangThai(), res.moTa());
            refreshData();
        } catch (Exception ex) { err(ex.getMessage()); }
    }

    private void registerService() {
        EntityDialogs.ComboItem<Integer> hd = (EntityDialogs.ComboItem<Integer>) cboActiveContract.getSelectedItem();
        EntityDialogs.ComboItem<Integer> dv = (EntityDialogs.ComboItem<Integer>) cboServicePick.getSelectedItem();
        if (hd == null || dv == null) { info("Vui lòng chọn hợp đồng và dịch vụ."); return; }
        try {
            service.registerService(hd.value(), dv.value(), LocalDate.now().toString(), null, ((Number) spQty.getValue()).intValue());
            loadSelectedContractServices();
        } catch (Exception ex) { err(ex.getMessage()); }
    }

    private void cancelService() {
        DangKyDichVu sel = dkTable.getSelectedItem();
        if (sel == null) { info("Vui lòng chọn dòng đăng ký."); return; }
        try { service.cancelRegisteredService(sel.maDangKy); loadSelectedContractServices(); }
        catch (Exception ex) { err(ex.getMessage()); }
    }

    private void info(String m) { JOptionPane.showMessageDialog(this, m, "Thông báo", JOptionPane.INFORMATION_MESSAGE); }
    private void err(String m) { JOptionPane.showMessageDialog(this, m, "Lỗi nghiệp vụ", JOptionPane.ERROR_MESSAGE); }
}
