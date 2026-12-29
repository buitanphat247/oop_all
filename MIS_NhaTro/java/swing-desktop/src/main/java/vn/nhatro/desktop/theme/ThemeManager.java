package vn.nhatro.desktop.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

/**
 * Hệ thống màu sắc chuẩn MIS Nhà Trọ (#2563EB / #4F46E5 / #0EA5E9) và hỗ trợ Light/Dark FlatLaf.
 */
public final class ThemeManager {
    public static final Color PRIMARY = new Color(0x25, 0x63, 0xEB);
    public static final Color SECONDARY = new Color(0x4F, 0x46, 0xE5);
    public static final Color ACCENT = new Color(0x0E, 0xA5, 0xE9);
    public static final Color SUCCESS = new Color(0x16, 0xA3, 0x4A);
    public static final Color WARNING = new Color(0xF5, 0x9E, 0x0B);
    public static final Color ERROR = new Color(0xDC, 0x26, 0x26);
    public static final Color INFO = new Color(0x02, 0x84, 0xC7);
    public static final Color SIDEBAR_BG = new Color(0x0F, 0x17, 0x2A);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 16);

    private ThemeManager() {}

    public static void applyTheme(boolean dark) {
        try {
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.width", 10);
            if (dark) FlatDarkLaf.setup();
            else FlatLightLaf.setup();
            for (Window w : Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(w);
            }
            FlatLaf.updateUI();
        } catch (Exception ignored) {}
    }

    public static Color canvasBg(boolean dark) {
        return dark ? new Color(0x0B, 0x12, 0x20) : new Color(0xF8, 0xFA, 0xFC);
    }

    public static Color surfaceBg(boolean dark) {
        return dark ? new Color(0x16, 0x21, 0x36) : Color.WHITE;
    }

    public static Color textPrimary(boolean dark) {
        return dark ? new Color(0xF1, 0xF5, 0xF9) : new Color(0x0F, 0x17, 0x2A);
    }

    public static Color textMuted(boolean dark) {
        return dark ? new Color(0x94, 0xA3, 0xB8) : new Color(0x64, 0x74, 0x8B);
    }

    public static Color borderColor(boolean dark) {
        return dark ? new Color(0x2A, 0x3A, 0x55) : new Color(0xE2, 0xE8, 0xF0);
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(ERROR);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
