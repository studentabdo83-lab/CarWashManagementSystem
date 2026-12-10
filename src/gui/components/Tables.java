package gui.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import gui.Theme;

/** Table helpers: an uneditable model, the shared styling and the status pill cell. */
public final class Tables {

    private Tables() {
    }

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void widths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            javax.swing.table.TableColumn column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
            column.setMinWidth(widths[i]);
        }
    }

    /** Draws the value as a coloured pill, for the status and role columns. */
    public static class PillCell extends JPanel implements javax.swing.table.TableCellRenderer {

        private final PillLabel pill = new PillLabel("");

        public PillCell() {
            super(new FlowLayout(FlowLayout.LEFT, 6, 5));
            setOpaque(true);
            add(pill);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            String text = value == null ? "" : value.toString();
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            pill.setText(text);
            pill.setColors(Theme.statusSoft(text), Theme.statusColor(text));
            return this;
        }
    }

    /** A plain text cell with the theme colours, used for the money columns. */
    public static class MoneyCell extends DefaultTableCellRenderer {

        public MoneyCell() {
            setHorizontalAlignment(RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(Theme.SMALL);
            setText(value instanceof Number ? Theme.money(((Number) value).doubleValue())
                    : (value == null ? "" : value.toString()));
            if (!isSelected) {
                setBackground(table.getBackground());
                setForeground(Theme.INK);
            }
            return component;
        }
    }

    /** Alternating row colours, applied by hand because the table is not sorted. */
    public static void zebra(JTable table) {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setFont(Theme.SMALL);
                if (!isSelected) {
                    component.setBackground(row % 2 == 0 ? Color.WHITE : Theme.ALT_ROW);
                    component.setForeground(Theme.INK);
                }
                return component;
            }
        });
    }

    /** A cell that shows an image and nothing else. */
    public static class IconCell extends DefaultTableCellRenderer {

        public IconCell() {
            setHorizontalAlignment(CENTER);
        }

        @Override
        protected void setValue(Object value) {
            if (value instanceof javax.swing.Icon) {
                setIcon((javax.swing.Icon) value);
                setText("");
            } else {
                setIcon(null);
                setText(value == null ? "" : value.toString());
            }
        }
    }
}
