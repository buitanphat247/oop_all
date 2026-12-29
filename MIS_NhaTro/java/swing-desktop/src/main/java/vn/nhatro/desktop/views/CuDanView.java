package vn.nhatro.desktop.views;

import vn.nhatro.desktop.components.PaginatedTablePanel;
import vn.nhatro.desktop.dialogs.EntityDialogs;
import vn.nhatro.desktop.models.RentalModels.CuDan;
import vn.nhatro.desktop.services.RentalBusinessService;
import vn.nhatro.desktop.theme.ThemeManager;
import vn.nhatro.desktop.utils.FormatUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Quản lý Cư dân (Thêm / Sửa / Xóa có kiểm tra ràng buộc hợp đồng / Tìm kiếm / Xuất CSV &amp; Excel).
 */
public class CuDanView extends JPanel implements IRefreshableView {
    private final RentalBusinessService service;
    private final PaginatedTablePanel<CuDan> tablePanel;

    public CuDanView(RentalBusinessService service) {
        this.service = service;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(8, 12, 8, 12));

        tablePanel = new PaginatedTablePanel<>(
                "cu_dan_nha_tro",
                new String[]{"Mã CD", "Họ và tên", "CCCD", "Ngày sinh", "Giới tính", "Điện thoại", "Địa chỉ thường trú", "Trạng thái"},
                c -> new Object[]{c.maCuDan, c.hoTen, c.cccd, FormatUtils.date(c.ngaySinh), c.gioiTinh, c.soDienThoai, c.diaChiThuongTru, c.trangThai ? "Đang ở" : "Ngưng"},
                "Đang ở", "Ngưng");
        tablePanel.setPredicates(
                (c, kw) -> c.hoTen.toLowerCase().contains(kw) || c.cccd.contains(kw) || c.soDienThoai.contains(kw),
                (c, opt) -> ("Đang ở".equals(opt) && c.trangThai) || ("Ngưng".equals(opt) && !c.trangThai));

        JButton btnAdd = ThemeManager.primaryButton("+ Thêm cư dân");
        JButton btnEdit = ThemeManager.secondaryButton("Sửa thông tin");
        JButton btnDel = ThemeManager.dangerButton("Xóa cư dân");
        btnAdd.addActionListener(e -> save(null));
        btnEdit.addActionListener(e -> {
            CuDan sel = tablePanel.getSelectedItem();
            if (sel != null) save(sel);
            else JOptionPane.showMessageDialog(this, "Vui lòng chọn cư dân.");
        });
        btnDel.addActionListener(e -> deleteSelected());

        tablePanel.getActionToolbar().add(btnAdd);
        tablePanel.getActionToolbar().add(btnEdit);
        tablePanel.getActionToolbar().add(btnDel);
        add(tablePanel, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        new SwingWorker<List<CuDan>, Void>() {
            @Override protected List<CuDan> doInBackground() throws Exception { return service.listCuDan(null); }
            @Override protected void done() {
                try { tablePanel.setData(get()); }
                catch (Exception ex) { JOptionPane.showMessageDialog(CuDanView.this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }

    private void save(CuDan existing) {
        EntityDialogs.CuDanFormResult res = EntityDialogs.showCuDanDialog(this, existing);
        if (res == null) return;
        try {
            service.saveCuDan(existing != null ? existing.maCuDan : null, res.hoTen(), res.cccd(), res.ngaySinh(), res.gioiTinh(), res.sdt(), res.diaChi(), existing != null ? existing.maNguoiDung : null, res.trangThai());
            refreshData();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nghiệp vụ", JOptionPane.ERROR_MESSAGE); }
    }

    private void deleteSelected() {
        CuDan sel = tablePanel.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn cư dân."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xác nhận xóa cư dân " + sel.hoTen + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { service.deleteCuDan(sel.maCuDan); refreshData(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa", JOptionPane.ERROR_MESSAGE); }
    }
}
