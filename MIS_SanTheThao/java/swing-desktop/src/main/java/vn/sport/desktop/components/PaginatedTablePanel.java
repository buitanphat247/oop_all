package vn.sport.desktop.components;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.theme.ThemeManager;
import vn.sport.desktop.utils.ExportUtils;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Component bảng dữ liệu chuẩn Enterprise: Tìm kiếm, Lọc trạng thái, Sắp xếp, Phân trang, Empty State & Xuất CSV/Excel/In.
 */
public class PaginatedTablePanel<T> extends JPanel {
    private final ModernTableModel<T> model;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<String> cboFilter = new JComboBox<>();
    private final JLabel lblPageInfo = new JLabel("Trang 1/1 (0 bản ghi)");
    private final JLabel lblEmpty = new JLabel("Không có dữ liệu phù hợp bộ lọc.", SwingConstants.CENTER);
    private final JPanel centerCards = new JPanel(new CardLayout());
    private final JPanel customToolbar = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));

    private List<T> allData = new ArrayList<>();
    private List<T> filteredData = new ArrayList<>();
    private int currentPage = 1;
    private Predicate<T> extraPredicate = x -> true;
    private java.util.function.BiPredicate<T, String> searchMatcher = (item, kw) -> true;
    private java.util.function.BiPredicate<T, String> filterMatcher = (item, opt) -> true;

    public PaginatedTablePanel(List<ModernTableModel.ColumnDef<T>> columns, String exportBaseName, String titleForPrint) {
        setLayout(new BorderLayout(0, 8));
        setOpaque(false);

        this.model = new ModernTableModel<>(columns);
        this.table = new JTable(model);
        this.table.setRowSorter(new TableRowSorter<>(model));
        this.table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        this.table.setFillsViewportHeight(true);

        JPanel topBar = new JPanel(new BorderLayout(8, 6));
        topBar.setOpaque(false);

        JPanel searchFilterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchFilterPanel.setOpaque(false);
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm kiếm nhanh...");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { currentPage = 1; applyFilterAndPage(); }
            @Override public void removeUpdate(DocumentEvent e) { currentPage = 1; applyFilterAndPage(); }
            @Override public void changedUpdate(DocumentEvent e) { currentPage = 1; applyFilterAndPage(); }
        });
        cboFilter.addItem("Tất cả");
        cboFilter.addActionListener(e -> { currentPage = 1; applyFilterAndPage(); });

        searchFilterPanel.add(new JLabel("Tìm:"));
        searchFilterPanel.add(txtSearch);
        searchFilterPanel.add(new JLabel("Lọc:"));
        searchFilterPanel.add(cboFilter);

        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        exportPanel.setOpaque(false);
        JButton btnCsv = ThemeManager.secondaryButton("Xuất CSV");
        btnCsv.setToolTipText("Xuất dữ liệu trang hiện tại ra file CSV UTF-8");
        btnCsv.addActionListener(e -> ExportUtils.exportCsv(this, table, exportBaseName));

        JButton btnExcel = ThemeManager.secondaryButton("Xuất Excel");
        btnExcel.setToolTipText("Xuất dữ liệu ra file .xls mở trực tiếp bằng Excel");
        btnExcel.addActionListener(e -> ExportUtils.exportExcelXml(this, table, exportBaseName, titleForPrint));

        JButton btnPrint = ThemeManager.secondaryButton("In / PDF");
        btnPrint.setToolTipText("In bảng hoặc lưu thành tài liệu PDF");
        btnPrint.addActionListener(e -> ExportUtils.printOrExportPdf(this, table, titleForPrint));

        exportPanel.add(btnCsv);
        exportPanel.add(btnExcel);
        exportPanel.add(btnPrint);

        customToolbar.setOpaque(false);
        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);
        topRow.add(searchFilterPanel, BorderLayout.CENTER);
        topRow.add(exportPanel, BorderLayout.EAST);

        topBar.add(topRow, BorderLayout.NORTH);
        topBar.add(customToolbar, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(table);
        lblEmpty.setFont(ThemeManager.FONT_SECTION);
        lblEmpty.setForeground(ThemeManager.MUTED);
        centerCards.add(scroll, "TABLE");
        centerCards.add(lblEmpty, "EMPTY");

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottomBar.setOpaque(false);
        JButton btnPrev = ThemeManager.secondaryButton("< Trước");
        JButton btnNext = ThemeManager.secondaryButton("Sau >");
        btnPrev.addActionListener(e -> {
            if (currentPage > 1) { currentPage--; applyFilterAndPage(); }
        });
        btnNext.addActionListener(e -> {
            int maxPage = Math.max(1, (int) Math.ceil(filteredData.size() / (double) AppConfig.get().getPageSize()));
            if (currentPage < maxPage) { currentPage++; applyFilterAndPage(); }
        });
        bottomBar.add(lblPageInfo);
        bottomBar.add(btnPrev);
        bottomBar.add(btnNext);

        add(topBar, BorderLayout.NORTH);
        add(centerCards, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);
    }

    public JPanel getToolbar() { return customToolbar; }
    public JTable getTable() { return table; }

    public void setFilterOptions(String... options) {
        cboFilter.removeAllItems();
        cboFilter.addItem("Tất cả");
        for (String o : options) cboFilter.addItem(o);
    }

    public void setMatchers(java.util.function.BiPredicate<T, String> searchMatcher,
                            java.util.function.BiPredicate<T, String> filterMatcher) {
        this.searchMatcher = searchMatcher;
        this.filterMatcher = filterMatcher;
    }

    public void setExtraPredicate(Predicate<T> predicate) {
        this.extraPredicate = predicate != null ? predicate : x -> true;
        this.currentPage = 1;
        applyFilterAndPage();
    }

    public void setData(List<T> data) {
        this.allData = data == null ? new ArrayList<>() : new ArrayList<>(data);
        this.currentPage = 1;
        applyFilterAndPage();
    }

    public T getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        return model.getRowAt(modelRow);
    }

    public T requireSelected(String entityLabel) {
        T item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 " + entityLabel + " trong bảng trước khi thao tác.", "Chưa chọn dữ liệu", JOptionPane.INFORMATION_MESSAGE);
        }
        return item;
    }

    public void setOnDoubleClick(Runnable action) {
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e) && getSelectedItem() != null) {
                    action.run();
                }
            }
        });
    }

    private void applyFilterAndPage() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String filterOpt = cboFilter.getSelectedItem() == null ? "Tất cả" : cboFilter.getSelectedItem().toString();

        filteredData = allData.stream()
                .filter(extraPredicate)
                .filter(item -> kw.isEmpty() || searchMatcher.test(item, kw))
                .filter(item -> "Tất cả".equals(filterOpt) || filterMatcher.test(item, filterOpt))
                .toList();

        int pageSize = AppConfig.get().getPageSize();
        int totalPages = Math.max(1, (int) Math.ceil(filteredData.size() / (double) pageSize));
        if (currentPage > totalPages) currentPage = totalPages;
        int from = (currentPage - 1) * pageSize;
        int to = Math.min(filteredData.size(), from + pageSize);

        List<T> slice = filteredData.isEmpty() ? List.of() : filteredData.subList(from, to);
        model.setRows(slice);
        lblPageInfo.setText("Trang " + currentPage + "/" + totalPages + " (" + filteredData.size() + " bản ghi)");

        CardLayout cl = (CardLayout) centerCards.getLayout();
        cl.show(centerCards, filteredData.isEmpty() ? "EMPTY" : "TABLE");
    }
}
