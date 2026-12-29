package vn.sport.desktop.components;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * TableModel Generic hỗ trợ danh sách đối tượng OOP bất kỳ và ánh xạ cột sạch sẽ.
 */
public class ModernTableModel<T> extends AbstractTableModel {
    public record ColumnDef<T>(String header, Function<T, Object> extractor, Class<?> columnClass) {
        public ColumnDef(String header, Function<T, Object> extractor) {
            this(header, extractor, Object.class);
        }
    }

    private final List<ColumnDef<T>> columns;
    private List<T> rows = new ArrayList<>();

    public ModernTableModel(List<ColumnDef<T>> columns) {
        this.columns = columns;
    }

    public void setRows(List<T> data) {
        this.rows = data == null ? new ArrayList<>() : new ArrayList<>(data);
        fireTableDataChanged();
    }

    public T getRowAt(int modelRow) {
        if (modelRow < 0 || modelRow >= rows.size()) return null;
        return rows.get(modelRow);
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.size(); }
    @Override public String getColumnName(int col) { return columns.get(col).header(); }
    @Override public Class<?> getColumnClass(int col) { return columns.get(col).columnClass(); }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return columns.get(columnIndex).extractor().apply(rows.get(rowIndex));
    }
}
