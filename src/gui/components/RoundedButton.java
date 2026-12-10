package gui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

import gui.Theme;

/** A flat rounded button, used everywhere instead of the default square button. */
public class RoundedButton extends JButton {

    private Color base;
    private Color textColor;
    private int arc = 14;

    public RoundedButton(String text, Color base, Color textColor) {
        super(text);
        this.base = base;
        this.textColor = textColor;
        setForeground(textColor);
        setFont(Theme.BASE_BOLD);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
    }

    public static RoundedButton primary(String text) {
        return new RoundedButton(text, Theme.PRIMARY, Color.WHITE);
    }

    public static RoundedButton secondary(String text) {
        return new RoundedButton(text, Theme.PRIMARY_SOFT, Theme.PRIMARY_DARK);
    }

    public static RoundedButton danger(String text) {
        return new RoundedButton(text, Theme.DANGER_SOFT, Theme.DANGER);
    }

    public static RoundedButton plain(String text) {
        return new RoundedButton(text, new Color(0, 0, 0, 0), Theme.MUTED);
    }

    public void setColors(Color base, Color textColor) {
        this.base = base;
        this.textColor = textColor;
        setForeground(textColor);
        repaint();
    }

    public void setArc(int arc) {
        this.arc = arc;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color paint = base;
        if (!isEnabled()) {
            paint = new Color(0xEE, 0xEA, 0xE2);
        } else if (getModel().isRollover() && base.getAlpha() > 0) {
            paint = base.darker();
        } else if (getModel().isPressed() && base.getAlpha() > 0) {
            paint = base.darker().darker();
        }
        if (paint.getAlpha() > 0) {
            g2.setColor(paint);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
