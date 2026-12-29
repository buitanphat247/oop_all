package vn.sport.desktop.components;

import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.theme.ThemeManager;

import javax.swing.*;
import java.awt.*;

/**
 * Thẻ KPI Dashboard hiện đại có thanh nhấn màu bên trái và tự thích ứng Light/Dark Mode.
 */
public class KpiCardPanel extends JPanel {
    private final JLabel lblTitle = new JLabel();
    private final JLabel lblValue = new JLabel();
    private final JLabel lblSub = new JLabel();
    private final JPanel accentBar = new JPanel();

    public KpiCardPanel(String title, Color accentColor) {
        setLayout(new BorderLayout(10, 4));
        accentBar.setPreferredSize(new Dimension(5, 0));
        accentBar.setBackground(accentColor);

        lblTitle.setText(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitle.setForeground(ThemeManager.MUTED);

        lblValue.setText("0");
        lblValue.setFont(ThemeManager.FONT_KPI);

        lblSub.setText(" ");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(ThemeManager.MUTED);

        JPanel body = new JPanel(new BorderLayout(0, 4));
        body.setOpaque(false);
        body.add(lblTitle, BorderLayout.NORTH);
        body.add(lblValue, BorderLayout.CENTER);
        body.add(lblSub, BorderLayout.SOUTH);

        add(accentBar, BorderLayout.WEST);
        add(body, BorderLayout.CENTER);
        refreshTheme();
    }

    public void setValue(String value, String subtitle) {
        lblValue.setText(value);
        lblSub.setText(subtitle == null || subtitle.isBlank() ? " " : subtitle);
    }

    public final void refreshTheme() {
        boolean dark = AppConfig.get().isDarkMode();
        setBackground(ThemeManager.surfaceColor(dark));
        setBorder(ThemeManager.cardBorder(dark));
        lblValue.setForeground(ThemeManager.textColor(dark));
    }
}
