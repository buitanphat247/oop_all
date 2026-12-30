package vn.sport.desktop.components;

import vn.sport.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Thẻ KPI tối giản, tinh gọn cho Dashboard MIS Sân Thể Thao.
 */
public class KpiCardPanel extends JPanel {
    private final JLabel lblTitle = new JLabel();
    private final JLabel lblValue = new JLabel();
    private final JLabel lblSub = new JLabel();

    public KpiCardPanel(String title, Color accentColor) {
        setLayout(new BorderLayout(0, 4));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2, 0xE8, 0xF0), 1, true),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, accentColor),
                        new EmptyBorder(10, 12, 10, 12))));
        setOpaque(true);
        setBackground(Color.WHITE);

        lblTitle.setText(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitle.setForeground(ThemeManager.MUTED);

        lblValue.setText("0");
        lblValue.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblValue.setForeground(accentColor);

        lblSub.setText(" ");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(ThemeManager.MUTED);

        add(lblTitle, BorderLayout.NORTH);
        add(lblValue, BorderLayout.CENTER);
        add(lblSub, BorderLayout.SOUTH);
    }

    public void setValue(String value, String subtitle) {
        lblValue.setText(value);
        lblSub.setText(subtitle == null || subtitle.isBlank() ? " " : subtitle);
    }

    public void refreshTheme() {
        setBackground(Color.WHITE);
    }
}
