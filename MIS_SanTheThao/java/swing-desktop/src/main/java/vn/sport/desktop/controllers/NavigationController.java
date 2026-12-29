package vn.sport.desktop.controllers;

import vn.sport.desktop.services.SportBusinessService;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Controller điều phối tác vụ bất đồng bộ SwingWorker, hiển thị loading và chuẩn hóa thông báo lỗi tiếng Việt.
 */
public final class NavigationController {
    private NavigationController() {}

    public static <T> void runAsync(Component parent, JLabel statusLabel, Callable<T> task, Consumer<T> onSuccess) {
        if (parent != null) parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if (statusLabel != null) statusLabel.setText("Đang tải / xử lý dữ liệu...");

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                if (parent != null) parent.setCursor(Cursor.getDefaultCursor());
                try {
                    T result = get();
                    if (statusLabel != null) statusLabel.setText("Sẵn sàng.");
                    if (onSuccess != null) onSuccess.accept(result);
                } catch (Exception ex) {
                    Throwable root = ex.getCause() != null ? ex.getCause() : ex;
                    if (statusLabel != null) statusLabel.setText("Lỗi: " + root.getMessage());
                    JOptionPane.showMessageDialog(parent, root.getMessage(), "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public interface RefreshablePanel {
        void refreshData();
        String getBreadcrumbTitle();
    }

    public static void ensureServiceAvailable(SportBusinessService service) {
        if (service.getSession() == null) {
            throw new IllegalStateException("Chưa đăng nhập.");
        }
    }
}
