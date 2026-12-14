package studentrecords;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

final class Theme {
    static final Color CANVAS = new Color(0xF1F5F8);
    static final Color WHITE = Color.WHITE;
    static final Color NAVY = new Color(0x142C41);
    static final Color NAVY_BORDER = new Color(0x456073);
    static final Color SOFT_BLUE = new Color(0xC8DCE8);
    static final Color INK = new Color(0x172D3E);
    static final Color MUTED = new Color(0x4C6272);
    static final Color LINE = new Color(0xCFDBE3);
    static final Color TEAL = new Color(0x006D65);
    static final Color TEAL_LIGHT = new Color(0xDBF1ED);
    static final Color RED = new Color(0xA02E39);

    private Theme() { }

    static void install() {
        UIManager.put("Label.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("Button.font", new FontUIResource(font(Font.BOLD, 13)));
        UIManager.put("TextField.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("PasswordField.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("ComboBox.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("RadioButton.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("OptionPane.messageFont", new FontUIResource(font(Font.PLAIN, 14)));
        UIManager.put("Panel.background", CANVAS);
    }

    static Font font(int weight, int size) {
        Font font = new Font("Segoe UI", weight, size);
        return font.getFamily().equals("Dialog") ? new Font(Font.SANS_SERIF, weight, size) : font;
    }

    static JLabel label(String text, int size, int weight, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(weight, size));
        label.setForeground(color);
        return label;
    }

    static JLabel feedback(String name) {
        JLabel label = label(" ", 12, Font.BOLD, TEAL);
        label.setName(name);
        return label;
    }

    static void tell(JLabel label, String message, boolean error) {
        label.setForeground(error ? RED : TEAL);
        label.setText(message.isEmpty() ? " " : "<html>" + message + "</html>");
        label.getAccessibleContext().setAccessibleName(message);
    }

    static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(17, 18, 17, 18)));
        return panel;
    }

    static void field(JComponent field, String name) {
        field.setName(name);
        field.setForeground(INK);
        field.setBackground(WHITE);
        field.setFont(font(Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(125, 31));
        if (field instanceof JTextField text) {
            text.setCaretColor(INK);
            text.setSelectionColor(TEAL_LIGHT);
            text.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                    BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        }
    }

    static JButton button(String text, String name, Color fill, Color ink, Color stroke) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D draw = (Graphics2D) graphics.create();
                try {
                    draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color background = fill;
                    if (getModel().isArmed() || getModel().isRollover()) {
                        background = fill.darker();
                        if (fill.equals(WHITE)) {
                            background = CANVAS;
                        }
                    }
                    draw.setColor(isEnabled() ? background : CANVAS);
                    draw.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                    draw.setColor(isFocusOwner() ? (fill.equals(NAVY) ? SOFT_BLUE : TEAL) : stroke);
                    draw.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                } finally {
                    draw.dispose();
                }
                super.paintComponent(graphics);
            }
        };
        button.setName(name);
        button.setForeground(ink);
        button.setFont(font(Font.BOLD, 13));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        return button;
    }

    static JPanel clearPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    static void alignLeft(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
    }
}
