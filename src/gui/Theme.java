package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Enumeration;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * One place for the colours, the fonts and the small building blocks of the interface.
 * The look of this system is a warm cream background with teal and orange accents,
 * a top navigation bar, and white rounded cards.
 */
public final class Theme {

    public static final Color BG = new Color(0xFA, 0xF6, 0xF0);
    public static final Color SURFACE = Color.WHITE;
    public static final Color PRIMARY = new Color(0x0F, 0x76, 0x6E);
    public static final Color PRIMARY_DARK = new Color(0x0B, 0x4F, 0x4A);
    public static final Color PRIMARY_SOFT = new Color(0xE3, 0xF4, 0xF1);
    public static final Color ACCENT = new Color(0xEA, 0x58, 0x0C);
    public static final Color ACCENT_SOFT = new Color(0xFE, 0xEC, 0xDC);
    public static final Color INK = new Color(0x1F, 0x29, 0x33);
    public static final Color MUTED = new Color(0x6B, 0x72, 0x80);
    public static final Color BORDER = new Color(0xE7, 0xE0, 0xD5);
    public static final Color ALT_ROW = new Color(0xFB, 0xF9, 0xF5);

    public static final Color SUCCESS = new Color(0x15, 0x80, 0x3D);
    public static final Color SUCCESS_SOFT = new Color(0xDC, 0xFC, 0xE7);
    public static final Color INFO = new Color(0x0E, 0x74, 0x90);
    public static final Color INFO_SOFT = new Color(0xCF, 0xFA, 0xFE);
    public static final Color WARNING = new Color(0xB4, 0x53, 0x09);
    public static final Color WARNING_SOFT = new Color(0xFE, 0xF3, 0xC7);
    public static final Color DANGER = new Color(0xB9, 0x1C, 0x1C);
    public static final Color DANGER_SOFT = new Color(0xFE, 0xE2, 0xE2);

    public static final Font TITLE = new Font("Tahoma", Font.BOLD, 22);
    public static final Font HEADING = new Font("Tahoma", Font.BOLD, 15);
    public static final Font BASE = new Font("Tahoma", Font.PLAIN, 13);
    public static final Font BASE_BOLD = new Font("Tahoma", Font.BOLD, 13);
    public static final Font SMALL = new Font("Tahoma", Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font("Tahoma", Font.BOLD, 12);
    public static final Font BIG_NUMBER = new Font("Tahoma", Font.BOLD, 26);

    private Theme() {
    }

    /** Called once at start up, before any window is built. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look and feel is fine
        }
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, BASE);
            }
        }
        UIManager.put("OptionPane.messageFont", BASE);
        UIManager.put("OptionPane.buttonFont", BASE);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("ToolTip.font", SMALL);
    }

    public static String money(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }

    public static String money(double value, String currency) {
        return money(value) + " " + currency;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JLabel title(String text) {
        return label(text, TITLE, INK);
    }

    public static JLabel heading(String text) {
        return label(text, HEADING, INK);
    }

    public static JLabel muted(String text) {
        return label(text, SMALL, MUTED);
    }

    public static JTextField field(String value) {
        JTextField field = new JTextField(value);
        field.setFont(BASE);
        field.setForeground(INK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        field.setBackground(SURFACE);
        return field;
    }

    public static JPanel whiteCard() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setFont(SMALL);
        table.setRowHeight(32);
        table.setBackground(SURFACE);
        table.setForeground(INK);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new java.awt.Dimension(8, 1));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(false);
        table.getTableHeader().setFont(BASE_BOLD);
        table.getTableHeader().setBackground(BG);
        table.getTableHeader().setForeground(INK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(10, 34));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createLineBorder(BORDER));
        pane.getViewport().setBackground(SURFACE);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        return pane;
    }

    public static Color statusColor(String label) {
        if (label == null) {
            return MUTED;
        }
        switch (label.toLowerCase(Locale.ROOT)) {
            case "waiting":
                return WARNING;
            case "in progress":
                return INFO;
            case "completed":
                return SUCCESS;
            case "cancelled":
                return DANGER;
            case "admin":
                return PRIMARY;
            case "employee":
                return INFO;
            default:
                return MUTED;
        }
    }

    public static Color statusSoft(String label) {
        if (label == null) {
            return ALT_ROW;
        }
        switch (label.toLowerCase(Locale.ROOT)) {
            case "waiting":
                return WARNING_SOFT;
            case "in progress":
                return INFO_SOFT;
            case "completed":
                return SUCCESS_SOFT;
            case "cancelled":
                return DANGER_SOFT;
            case "admin":
                return PRIMARY_SOFT;
            case "employee":
                return INFO_SOFT;
            default:
                return ALT_ROW;
        }
    }

    /** Right aligned money column renderer. */
    public static DefaultTableCellRenderer moneyCell() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(money(((Number) value).doubleValue()));
                } else {
                    setText(value == null ? "" : value.toString());
                }
            }
        };
        renderer.setHorizontalAlignment(JLabel.RIGHT);
        renderer.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        return renderer;
    }

    public static void error(Component parent, String message) {
        javax.swing.JOptionPane.showMessageDialog(parent, message, "Please check", javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String message) {
        javax.swing.JOptionPane.showMessageDialog(parent, message, "Done", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return javax.swing.JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.QUESTION_MESSAGE) == javax.swing.JOptionPane.YES_OPTION;
    }

    public static void padding(JComponent component, int top, int left, int bottom, int right) {
        component.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
    }
}
