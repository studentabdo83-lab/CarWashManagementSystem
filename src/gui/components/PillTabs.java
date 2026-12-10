package gui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * A small tab strip made of the same rounded pills as the top bar, so the whole
 * program keeps one look instead of the default grey tabs of the platform.
 */
public class PillTabs extends JPanel {

    private final java.awt.CardLayout cards = new java.awt.CardLayout();
    private final JPanel body = new JPanel(cards);
    private final JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final Map<String, RoundedButton> buttons = new LinkedHashMap<>();
    private String active;

    public PillTabs() {
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        bar.setOpaque(false);
        body.setOpaque(false);
        add(bar, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    public void addTab(String title, Component content) {
        RoundedButton button = new RoundedButton(title, new Color(0, 0, 0, 0), gui.Theme.MUTED);
        button.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        button.addActionListener(e -> show(title));
        buttons.put(title, button);
        bar.add(button);
        body.add(content, title);
        if (active == null) {
            active = title;
        }
        updateColors();
    }

    public void show(String title) {
        if (!buttons.containsKey(title)) {
            return;
        }
        active = title;
        cards.show(body, title);
        updateColors();
    }

    private void updateColors() {
        for (Map.Entry<String, RoundedButton> entry : buttons.entrySet()) {
            if (entry.getKey().equals(active)) {
                entry.getValue().setColors(gui.Theme.PRIMARY, Color.WHITE);
            } else {
                entry.getValue().setColors(new Color(0, 0, 0, 0), gui.Theme.MUTED);
            }
        }
    }
}
