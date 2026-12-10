package gui.components;

import java.awt.Component;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import gui.Theme;

/** Small helpers that keep the add / edit dialogs short and consistent. */
public final class Forms {

    private Forms() {
    }

    public static JPanel panel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setBackground(Theme.SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 6));
        return form;
    }

    public static void row(JPanel form, String text, Component field) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.BASE);
        label.setForeground(Theme.INK);
        form.add(label);
        form.add(field);
    }

    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.SMALL);
        label.setForeground(Theme.MUTED);
        return label;
    }
}
