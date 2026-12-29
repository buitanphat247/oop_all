package vn.nhatro.desktop.components;

import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.theme.ThemeManager;
import vn.nhatro.desktop.utils.ExportUtils;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * Component bảng dữ liệu chuẩn hóa: Search, Lọc trạng thái, Sắp xếp, Phân trang, Empty State, Xuất CSV/Excel.
 */
public class PaginatedTablePanel<T> extends JPanel {
    private final ModernTableModel<T> model;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<String> cboFilter = new JComboBox<>();
    private final JLabel lblPage = new JLabel("Trang 1/1 (0 bản ghi)");
    private final JPanel actionToolbar = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
    private final JPanel centerCards = new JPanel(new CardLayout());
    private final String exportBaseName;
    private final String[] headers;
    private final Function<T, Object[]> mapper;

    private List<T> allData = List.of();
    private List<T> filteredData = List.of();
    private int page = 1;
    private BiPredicate<T, String> searchPredicate = (item, kw) -> true;
    private BiPredicate<T, String> filterPredicate = (item, opt) -> true;

    public PaginatedTablePanel(String exportBaseName, String[] headers, Function<T, Object[]> mapper, String... filterOptions) {
        this.exportBaseName = exportBaseName;
        this.headers = headers;
        this.mapper = mapper;
        this.model = new ModernTableModel<>(headers, mapper);
        this.table = new JTable(model);

        setLayout(new BorderLayout(0, 6));
        buildUi(filterOptions);
    }

    private void buildUi(String[] filterOptions) {
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowSorter(new TableRowSorter<>(model));

        JPanel topBar = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm kiếm nhanh...");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { page = 1; applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { page = 1; applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { page = 1; applyFilter(); }
        });

        cboFilter.addItem("Tất cả");
        for (String opt : filterOptions) cboFilter.addItem(opt);
        cboFilter.addActionListener(e -> { page = 1; applyFilter(); });

        JButton btnCsv = ThemeManager.secondaryButton("Xuất CSV");
        JButton btnExcel = ThemeManager.secondaryButton("Xuất Excel");
        btnCsv.addActionListener(e -> exportFile(false));
        btnExcel.addActionListener(e -> exportFile(true));

        searchPanel.add(new JLabel("Tìm:"));
        searchPanel.add(txtSearch);
        searchPanel.add(new JLabel("Lọc:"));
        searchPanel.add(cboFilter);
        searchPanel.add(btnCsv);
        searchPanel.add(btnExcel);

        topBar.add(searchPanel, BorderLayout.NORTH);
        topBar.add(actionToolbar, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(table);
        JLabel emptyLbl = new JLabel("Không có dữ liệu phù hợp.", SwingConstants.CENTER);
        emptyLbl.setFont(ThemeManager.FONT_SECTION);
        centerCards.add(scroll, "TABLE");
        centerCards.add(emptyLbl, "EMPTY");

        JPanel paging = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnPrev = ThemeManager.secondaryButton("< Trước");
        JButton btnNext = ThemeManager.secondaryButton("Sau >");
        btnPrev.addActionListener(e -> { if (page > 1) { page--; applyFilter(); } });
        btnNext.addActionListener(e -> {
            int max = Math.max(1, (int) Math.ceil(filteredData.size() / (double) AppConfig.getInstance().getPageSize()));
            if (page < max) { page++; applyFilter(); }
        });
        paging.add(lblPage);
        paging.add(btnPrev);
        paging.add(btnNext);

        add(topBar, BorderLayout.NORTH);
        add(centerCards, BorderLayout.CENTER);
        add(paging, BorderLayout.SOUTH);
    }

    public JPanel getActionToolbar() { return actionToolbar; }
    public JTable getTable() { return table; }

    public void setPredicates(BiPredicate<T, String> searchPredicate, BiPredicate<T, String> filterPredicate) {
        this.searchPredicate = searchPredicate;
        this.filterPredicate = filterPredicate;
    }

    public void setData(List<T> data) {
        this.allData = data == null ? List.of() : data;
        this.page = 1;
        applyFilter();
    }

    public T getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        return model.getRowAt(modelRow);
    }

    private void applyFilter() {
        String kw = txtSearch.getText().trim().toLowerCase(Locale.ROOT);
        String filterOpt = Objects.toString(cboFilter.getSelectedItem(), "Tất cả");
        filteredData = allData.stream()
                .filter(x -> kw.isEmpty() || searchPredicate.test(x, kw))
                .filter(x -> "Tất cả".equals(filterOpt) || filterPredicate.test(x, filterOpt))
                .toList();

        int pageSize = AppConfig.getInstance().getPageSize();
        int maxPage = Math.max(1, (int) Math.ceil(filteredData.size() / (double) pageSize));
        if (page > maxPage) page = maxPage;
        int from = (page - 1) * pageSize;
        int to = Math.min(filteredData.size(), from + pageSize);
        List<T> slice = from < filteredData.size() ? filteredData.subList(from, to) : List.of();

        model.setRows(slice);
        lblPage.setText("Trang " + page + "/" + maxPage + " (" + filteredData.size() + " bản ghi)");
        ((CardLayout) centerCards.getLayout()).show(centerCards, slice.isEmpty() ? "EMPTY" : "TABLE");
    }

    private void exportFile(boolean excel) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(exportBaseName + (excel ? ".xls" : ".csv")));
        fc.setFileFilter(new FileNameExtensionFilter(excel ? "Excel (.xls)" : "CSV (.csv)", excel ? "xls" : "csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            List<List<String>> rows = filteredData.stream()
                    .map(item -> Arrays.stream(mapper.apply(item)).map(o -> o == null ? "" : String.valueOf(o)).toList())
                    .toList();
            if (excel) ExportUtils.exportExcelXml(fc.getSelectedFile().toPath(), exportBaseName, List.of(headers), rows);
            else ExportUtils.exportCsv(fc.getSelectedFile().toPath(), List.of(headers), rows);
            JOptionPane.showMessageDialog(this, "Đã xuất " + rows.size() + " dòng thành công!", "Xuất dữ liệu", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
