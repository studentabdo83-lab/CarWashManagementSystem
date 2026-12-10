package gui.components;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import gui.Theme;

/**
 * The shared frame of every page: a title, one line of explanation and a body area.
 * Each page only fills the body.
 */
public abstract class PagePanel extends JPanel implements Refreshable {

    private final JPanel body;

    protected PagePanel(String title, String subtitle) {
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE);
        titleLabel.setForeground(Theme.INK);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        subtitleLabel.setForeground(Theme.MUTED);
        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subtitleLabel, BorderLayout.CENTER);

        body = new JPanel(new BorderLayout());
        body.setOpaque(false);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    protected JPanel body() {
        return body;
    }

    @Override
    public void refresh() {
        // pages that show live data override this
    }
}
