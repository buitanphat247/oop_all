package vn.nhatro.desktop.components;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * AbstractTableModel generic lưu nguyên đối tượng T đằng sau từng dòng JTable.
 */
public class ModernTableModel<T> extends AbstractTableModel {
    private final String[] columns;
    private final Function<T, Object[]> mapper;
    private List<T> rows = new ArrayList<>();

    public ModernTableModel(String[] columns, Function<T, Object[]> mapper) {
        this.columns = columns;
        this.mapper = mapper;
    }

    public void setRows(List<T> data) {
        this.rows = data == null ? new ArrayList<>() : new ArrayList<>(data);
        fireTableDataChanged();
    }

    public T getRowAt(int idx) {
        return (idx >= 0 && idx < rows.size()) ? rows.get(idx) : null;
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int col) { return columns[col]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Object[] vals = mapper.apply(rows.get(rowIndex));
        return columnIndex < vals.length ? vals[columnIndex] : "";
    }
}
