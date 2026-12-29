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
import java.util.List;

/**
 * Quản lý Khu trọ, Phòng &amp; Sơ đồ phòng trực quan theo trạng thái (Trống / Đang thuê / Bảo trì).
 */
public class KhuTroPhongView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final AuthSession session;

    private final PaginatedTablePanel<KhuTro> khuTable;
    private final PaginatedTablePanel<Phong> phongTable;
    private final JPanel roomMapContainer = new JPanel(new GridLayout(0, 5, 10, 10));
    private final JComboBox<EntityDialogs.ComboItem<Integer>> cboKhuFilter = new JComboBox<>();

    private List<KhuTro> khus = List.of();
    private List<Phong> phongs = List.of();
    private List<NguoiDung> managers = List.of();
    private java.util.Set<Integer> occupiedRoomIds = java.util.Set.of();

    public KhuTroPhongView(RentalBusinessService service, AuthSession session) {
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(8, 12, 8, 12));

        khuTable = new PaginatedTablePanel<>(
                "khu_tro",
                new String[]{"Mã khu", "Tên khu trọ", "Địa chỉ", "Quản lý", "Điện thoại", "Trạng thái"},
                k -> new Object[]{k.maKhu, k.tenKhu, k.diaChi, k.tenQuanLy, k.soDienThoai, k.trangThai ? "Hoạt động" : "Ngưng"},
                "Hoạt động", "Ngưng");
        khuTable.setPredicates(
                (k, kw) -> k.tenKhu.toLowerCase().contains(kw) || k.diaChi.toLowerCase().contains(kw) || k.tenQuanLy.toLowerCase().contains(kw),
                (k, opt) -> ("Hoạt động".equals(opt) && k.trangThai) || ("Ngưng".equals(opt) && !k.trangThai));

        phongTable = new PaginatedTablePanel<>(
                "danh_sach_phong",
                new String[]{"Mã phòng", "Khu trọ", "Số phòng", "Diện tích (m2)", "Giá thuê", "Sức chứa", "Trạng thái", "Mô tả"},
                p -> new Object[]{p.maPhong, p.tenKhu, p.soPhong, p.dienTich, FormatUtils.vnd(p.giaPhong), p.sucChua, FormatUtils.statusLabel(p.trangThai), p.moTa},
                "SanSang", "BaoTri", "Ngung");
        phongTable.setPredicates(
                (p, kw) -> p.soPhong.toLowerCase().contains(kw) || p.tenKhu.toLowerCase().contains(kw),
                (p, opt) -> opt.equals(p.trangThai));

        buildUi();
    }

    private void buildUi() {
        JTabbedPane tabs = new JTabbedPane();

        // Tab 1: Sơ đồ phòng
        JPanel tpMap = new JPanel(new BorderLayout(0, 8));
        JPanel mapBar = new JPanel(new vn.nhatro.desktop.components.WrapLayout(FlowLayout.LEFT, 10, 6));
        mapBar.add(new JLabel("Chọn khu trọ:"));
        mapBar.add(cboKhuFilter);
        mapBar.add(legendBadge("Trống", ThemeManager.SUCCESS));
        mapBar.add(legendBadge("Đang thuê", ThemeManager.PRIMARY));
        mapBar.add(legendBadge("Bảo trì", ThemeManager.WARNING));
        cboKhuFilter.addActionListener(e -> renderRoomMap());
        roomMapContainer.setBorder(new EmptyBorder(10, 10, 10, 10));
        tpMap.add(mapBar, BorderLayout.NORTH);
        tpMap.add(new JScrollPane(roomMapContainer), BorderLayout.CENTER);

        // Tab 2: Khu trọ
        if (session.isStaff()) {
            JButton btnAddK = ThemeManager.primaryButton("+ Thêm khu trọ");
            JButton btnEditK = ThemeManager.secondaryButton("Sửa khu trọ");
            JButton btnDelK = ThemeManager.dangerButton("Xóa khu trọ");
            btnAddK.addActionListener(e -> saveKhu(null));
            btnEditK.addActionListener(e -> {
                KhuTro sel = khuTable.getSelectedItem();
                if (sel != null) saveKhu(sel); else info("Vui lòng chọn khu trọ.");
            });
            btnDelK.addActionListener(e -> deleteKhu());
            khuTable.getActionToolbar().add(btnAddK);
            khuTable.getActionToolbar().add(btnEditK);
            khuTable.getActionToolbar().add(btnDelK);
        }

        // Tab 3: Phòng
        if (session.isStaff()) {
            JButton btnAddP = ThemeManager.primaryButton("+ Thêm phòng");
            JButton btnEditP = ThemeManager.secondaryButton("Sửa phòng");
            JButton btnDelP = ThemeManager.dangerButton("Xóa phòng");
            btnAddP.addActionListener(e -> savePhong(null));
            btnEditP.addActionListener(e -> {
                Phong sel = phongTable.getSelectedItem();
                if (sel != null) savePhong(sel); else info("Vui lòng chọn phòng.");
            });
            btnDelP.addActionListener(e -> deletePhong());
            phongTable.getActionToolbar().add(btnAddP);
            phongTable.getActionToolbar().add(btnEditP);
            phongTable.getActionToolbar().add(btnDelP);
        }

        tabs.addTab("Sơ đồ phòng trực quan", tpMap);
        tabs.addTab("Quản lý khu trọ", khuTable);
        tabs.addTab("Quản lý phòng", phongTable);
        add(tabs, BorderLayout.CENTER);
    }

    private JLabel legendBadge(String text, Color bg) {
        JLabel l = new JLabel(" " + text + " ");
        l.setOpaque(true);
        l.setBackground(bg);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        return l;
    }

    @Override
    public void refreshData() {
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                khus = service.listKhuTro();
                phongs = service.listPhong(null);
                occupiedRoomIds = service.listHopDong().stream().filter(h -> "HieuLuc".equals(h.trangThai)).map(h -> h.maPhong).collect(java.util.stream.Collectors.toSet());
                if (session.isStaff()) managers = service.listManagers();
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    khuTable.setData(khus);
                    phongTable.setData(phongs);
                    cboKhuFilter.removeAllItems();
                    cboKhuFilter.addItem(new EntityDialogs.ComboItem<>(0, "Tất cả khu trọ (" + phongs.size() + " phòng)"));
                    for (KhuTro k : khus) cboKhuFilter.addItem(new EntityDialogs.ComboItem<>(k.maKhu, k.tenKhu));
                    renderRoomMap();
                } catch (Exception ex) {
                    err(ex.getMessage());
                }
            }
        }.execute();
    }

    private void renderRoomMap() {
        roomMapContainer.removeAll();
        EntityDialogs.ComboItem<Integer> sel = (EntityDialogs.ComboItem<Integer>) cboKhuFilter.getSelectedItem();
        int filterKhu = sel == null ? 0 : sel.value();
        List<Phong> list = phongs.stream().filter(p -> filterKhu == 0 || p.maKhu == filterKhu).limit(120).toList();
        for (Phong p : list) {
            boolean occupied = "SanSang".equals(p.trangThai) && occupiedRoomIds.contains(p.maPhong);
            Color c = switch (p.trangThai) {
                case "SanSang" -> occupied ? ThemeManager.PRIMARY : ThemeManager.SUCCESS;
                case "BaoTri" -> ThemeManager.WARNING;
                default -> Color.GRAY;
            };
            String stLabel = "SanSang".equals(p.trangThai) ? (occupied ? "Đang thuê" : "Trống") : FormatUtils.statusLabel(p.trangThai);
            JPanel card = new JPanel(new BorderLayout(0, 4));
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(c, 2), new EmptyBorder(8, 10, 8, 10)));
            JLabel lblRoom = new JLabel(p.soPhong + " (" + p.dienTich + "m2)");
            lblRoom.setFont(new Font("SansSerif", Font.BOLD, 13));
            lblRoom.setForeground(c);
            JLabel lblMeta = new JLabel("<html>" + p.tenKhu + "<br>" + FormatUtils.vnd(p.giaPhong) + "<br><b>" + stLabel + "</b></html>");
            lblMeta.setFont(new Font("SansSerif", Font.PLAIN, 11));
            card.add(lblRoom, BorderLayout.NORTH);
            card.add(lblMeta, BorderLayout.CENTER);
            roomMapContainer.add(card);
        }
        roomMapContainer.revalidate();
        roomMapContainer.repaint();
    }

    private void saveKhu(KhuTro existing) {
        EntityDialogs.KhuTroFormResult res = EntityDialogs.showKhuTroDialog(this, managers, existing);
        if (res == null) return;
        try {
            service.saveKhuTro(existing != null ? existing.maKhu : null, res.tenKhu(), res.diaChi(), res.maQuanLy(), res.sdt(), res.trangThai());
            refreshData();
        } catch (Exception ex) { err(ex.getMessage()); }
    }

    private void deleteKhu() {
        KhuTro sel = khuTable.getSelectedItem();
        if (sel == null) { info("Vui lòng chọn khu trọ."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa khu trọ " + sel.tenKhu + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { service.deleteKhuTro(sel.maKhu); refreshData(); }
        catch (Exception ex) { err(ex.getMessage()); }
    }

    private void savePhong(Phong existing) {
        EntityDialogs.PhongFormResult res = EntityDialogs.showPhongDialog(this, khus, existing);
        if (res == null) return;
        try {
            service.savePhong(existing != null ? existing.maPhong : null, res.maKhu(), res.soPhong(), res.dienTich(), res.giaPhong(), res.sucChua(), res.trangThai(), res.moTa());
            refreshData();
        } catch (Exception ex) { err(ex.getMessage()); }
    }

    private void deletePhong() {
        Phong sel = phongTable.getSelectedItem();
        if (sel == null) { info("Vui lòng chọn phòng."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa phòng " + sel.soPhong + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { service.deletePhong(sel.maPhong); refreshData(); }
        catch (Exception ex) { err(ex.getMessage()); }
    }

    private void info(String m) { JOptionPane.showMessageDialog(this, m, "Thông báo", JOptionPane.INFORMATION_MESSAGE); }
    private void err(String m) { JOptionPane.showMessageDialog(this, m, "Lỗi nghiệp vụ", JOptionPane.ERROR_MESSAGE); }
}
