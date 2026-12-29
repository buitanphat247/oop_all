package vn.nhatro.desktop.components;

import vn.nhatro.desktop.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Thẻ KPI tối giản, tinh gọn cho Dashboard MIS Nhà Trọ.
 */
public class KpiCardPanel extends JPanel {
    private final JLabel lblTitle = new JLabel();
    private final JLabel lblValue = new JLabel("0");
    private final JLabel lblSub = new JLabel();
    private final Color accent;

    public KpiCardPanel(String title, Color accent, String subtitle) {
        this.accent = accent;
        setLayout(new BorderLayout(0, 4));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2, 0xE8, 0xF0), 1, true),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
                        new EmptyBorder(10, 12, 10, 12))));
        setOpaque(true);

        lblTitle.setText(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblValue.setFont(ThemeManager.FONT_KPI);
        lblSub.setText(subtitle == null ? "" : subtitle);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));

        add(lblTitle, BorderLayout.NORTH);
        add(lblValue, BorderLayout.CENTER);
        add(lblSub, BorderLayout.SOUTH);
        refreshThemeColors();
    }

    public void setValue(String value) { lblValue.setText(value); }
    public void setSubtitle(String sub) { lblSub.setText(sub); }

    @Override
    public void updateUI() {
        super.updateUI();
        if (lblTitle != null && lblValue != null && lblSub != null && accent != null) {
            refreshThemeColors();
        }
    }

    public void refreshThemeColors() {
        setBackground(Color.WHITE);
        lblTitle.setForeground(ThemeManager.textMuted(false));
        lblSub.setForeground(ThemeManager.textMuted(false));
        lblValue.setForeground(accent);
    }
}
