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
 * Quản lý Sự cố - Bảo trì phòng &amp; Thông báo đến cư dân.
 */
public class SuCoThongBaoView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final AuthSession session;

    private final PaginatedTablePanel<SuCoBaoTri> suCoTable;
    private final PaginatedTablePanel<ThongBao> tbTable;

    private final JComboBox<EntityDialogs.ComboItem<Integer>> cboPhong = new JComboBox<>();
    private final JTextField txtScTitle = new JTextField(16);
    private final JTextField txtScCost = new JTextField("300000", 8);

    public SuCoThongBaoView(RentalBusinessService service, AuthSession session) {
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(8, 12, 8, 12));

        suCoTable = new PaginatedTablePanel<>(
                "su_co_bao_tri",
                new String[]{"Mã SC", "Khu trọ", "Phòng", "Tiêu đề sự cố", "Ưu tiên", "Trạng thái", "Chi phí", "Người xử lý", "Ngày báo"},
                s -> new Object[]{s.maSuCo, s.tenKhu, s.soPhong, s.tieuDe, s.tenMucUuTien, FormatUtils.statusLabel(s.trangThai), FormatUtils.vnd(s.chiPhi), s.nguoiXuLy, FormatUtils.date(s.ngayBao)},
                "Moi", "DangXuLy", "HoanTat");
        suCoTable.setPredicates(
                (s, kw) -> s.tieuDe.toLowerCase().contains(kw) || s.soPhong.toLowerCase().contains(kw),
                (s, opt) -> opt.equals(s.trangThai));

        tbTable = new PaginatedTablePanel<>(
                "thong_bao_cu_dan",
                new String[]{"Mã TB", "Tiêu đề", "Nội dung", "Đối tượng", "Từ ngày", "Đến ngày", "Trạng thái", "Người đăng"},
                t -> new Object[]{t.maThongBao, t.tieuDe, t.noiDung, t.doiTuong, FormatUtils.date(t.ngayBatDau), FormatUtils.date(t.ngayKetThuc), FormatUtils.statusLabel(t.trangThai), t.nguoiDang},
                "TatCa", "CuDan", "QuanLy");
        tbTable.setPredicates(
                (t, kw) -> t.tieuDe.toLowerCase().contains(kw) || t.noiDung.toLowerCase().contains(kw),
                (t, opt) -> opt.equals(t.doiTuong));

        buildUi();
    }

    private void buildUi() {
        JTabbedPane tabs = new JTabbedPane();

        JButton btnCreateSc = ThemeManager.primaryButton("+ Báo sự cố");
        btnCreateSc.addActionListener(e -> createSuCo());
        suCoTable.getActionToolbar().add(new JLabel("Phòng:"));
        suCoTable.getActionToolbar().add(cboPhong);
        txtScTitle.putClientProperty("JTextField.placeholderText", "Mô tả ngắn sự cố...");
        suCoTable.getActionToolbar().add(txtScTitle);
        suCoTable.getActionToolbar().add(btnCreateSc);

        if (session.isStaff()) {
            JButton btnStart = ThemeManager.secondaryButton("Nhận xử lý");
            JButton btnDone = ThemeManager.primaryButton("Hoàn tất");
            btnStart.addActionListener(e -> processSuCo("DangXuLy"));
            btnDone.addActionListener(e -> processSuCo("HoanTat"));
            suCoTable.getActionToolbar().add(new JLabel("Chi phí:"));
            suCoTable.getActionToolbar().add(txtScCost);
            suCoTable.getActionToolbar().add(btnStart);
            suCoTable.getActionToolbar().add(btnDone);

            JTextField txtTbTitle = new JTextField(16);
            txtTbTitle.putClientProperty("JTextField.placeholderText", "Tiêu đề thông báo...");
            JTextField txtTbBody = new JTextField(22);
            txtTbBody.putClientProperty("JTextField.placeholderText", "Nội dung thông báo...");
            JButton btnAddTb = ThemeManager.primaryButton("Đăng thông báo");
            btnAddTb.addActionListener(e -> {
                if (txtTbTitle.getText().isBlank()) return;
                try {
                    service.createThongBao(txtTbTitle.getText().trim(), txtTbBody.getText().trim(), "TatCa", null, null, LocalDate.now().toString(), LocalDate.now().plusDays(15).toString());
                    txtTbTitle.setText("");
                    txtTbBody.setText("");
                    refreshData();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
            });
            tbTable.getActionToolbar().add(txtTbTitle);
            tbTable.getActionToolbar().add(txtTbBody);
            tbTable.getActionToolbar().add(btnAddTb);
        }

        tabs.addTab("Sự cố & Bảo trì", suCoTable);
        tabs.addTab("Thông báo cư dân", tbTable);
        add(tabs, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        new SwingWorker<Void, Void>() {
            List<Phong> rooms;
            List<SuCoBaoTri> sc;
            List<ThongBao> tb;

            @Override protected Void doInBackground() throws Exception {
                rooms = service.listPhong(null);
                sc = service.listSuCo();
                tb = service.listThongBao(null);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    cboPhong.removeAllItems();
                    for (Phong p : rooms) cboPhong.addItem(new EntityDialogs.ComboItem<>(p.maPhong, p.tenKhu + " - " + p.soPhong));
                    suCoTable.setData(sc);
                    tbTable.setData(tb);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SuCoThongBaoView.this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void createSuCo() {
        EntityDialogs.ComboItem<Integer> p = (EntityDialogs.ComboItem<Integer>) cboPhong.getSelectedItem();
        if (p == null || txtScTitle.getText().isBlank()) return;
        try {
            service.createSuCo(p.value(), null, txtScTitle.getText().trim(), "Ghi nhận từ Swing Desktop", 2);
            txtScTitle.setText("");
            refreshData();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void processSuCo(String status) {
        SuCoBaoTri sel = suCoTable.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn sự cố."); return; }
        try {
            service.processSuCo(sel.maSuCo, session.maNguoiDung, status, new BigDecimal(txtScCost.getText().trim()));
            refreshData();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }
}
