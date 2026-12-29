package vn.sport.desktop.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Hệ thống màu sắc và giao diện FlatLaf thống nhất cho MIS Cụm Sân Thể thao (Teal/Emerald).
 */
public final class ThemeManager {
    public static final Color PRIMARY = Color.decode("#0F766E");
    public static final Color SECONDARY = Color.decode("#14B8A6");
    public static final Color ACCENT = Color.decode("#22C55E");
    public static final Color BG_LIGHT = Color.decode("#F8FAFC");
    public static final Color SURFACE_LIGHT = Color.decode("#FFFFFF");
    public static final Color TEXT_LIGHT = Color.decode("#0F172A");
    public static final Color MUTED = Color.decode("#64748B");
    public static final Color SIDEBAR_BG = Color.decode("#0F2A2E");
    public static final Color SIDEBAR_ACTIVE = Color.decode("#0F766E");

    public static final Color BG_DARK = Color.decode("#0B131E");
    public static final Color SURFACE_DARK = Color.decode("#141E2B");
    public static final Color TEXT_DARK = Color.decode("#F1F5F9");

    public static final Color STATUS_SUCCESS = Color.decode("#16A34A");
    public static final Color STATUS_WARNING = Color.decode("#F59E0B");
    public static final Color STATUS_ERROR = Color.decode("#DC2626");
    public static final Color STATUS_INFO = Color.decode("#0284C7");

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 20);

    private ThemeManager() {}

    public static void applyTheme(boolean darkMode) {
        try {
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("Table.rowHeight", 30);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("defaultFont", FONT_BODY);

            if (darkMode) {
                FlatDarkLaf.setup();
                UIManager.put("Panel.background", BG_DARK);
                UIManager.put("Table.background", SURFACE_DARK);
                UIManager.put("Table.foreground", TEXT_DARK);
            } else {
                FlatLightLaf.setup();
                UIManager.put("Panel.background", BG_LIGHT);
                UIManager.put("Table.background", SURFACE_LIGHT);
                UIManager.put("Table.foreground", TEXT_LIGHT);
            }
            for (Window w : Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(w);
            }
        } catch (Exception ignored) {
        }
    }

    public static Color surfaceColor(boolean dark) { return dark ? SURFACE_DARK : SURFACE_LIGHT; }
    public static Color canvasColor(boolean dark) { return dark ? BG_DARK : BG_LIGHT; }
    public static Color textColor(boolean dark) { return dark ? TEXT_DARK : TEXT_LIGHT; }
    public static Color borderColor(boolean dark) { return dark ? Color.decode("#273549") : Color.decode("#CBD5E1"); }

    public static Border cardBorder(boolean dark) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor(dark), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14));
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(STATUS_ERROR);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
