package gui.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JLabel;

/** A small rounded label used for statuses and roles. */
public class PillLabel extends JLabel {

    private Color fill = new Color(0xEE, 0xEA, 0xE2);
    private int arc = 14;

    public PillLabel(String text) {
        super(text);
        setOpaque(false);
        setFont(gui.Theme.SMALL);
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
    }

    public void setColors(Color fill, Color textColor) {
        this.fill = fill;
        setForeground(textColor);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
