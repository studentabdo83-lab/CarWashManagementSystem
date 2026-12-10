package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import gui.components.PillLabel;
import gui.components.RoundedButton;
import model.User;

/**
 * The top bar of the window: the brand and the signed in user on the first row,
 * one pill per page on the second row. This system uses a top bar instead of a
 * side menu, so it looks nothing like the usual dashboard layout.
 */
public class Sidebar extends JPanel {

    public interface Listener {
        void navigate(String key);

        void logout();
    }

    private final JPanel items = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    private final Map<String, RoundedButton> buttons = new LinkedHashMap<>();
    private final Listener listener;

    public Sidebar(User user, Listener listener) {
        this.listener = listener;
        setLayout(new BorderLayout(0, 6));
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        JLabel name = new JLabel("SparkleWash");
        name.setFont(new Font("Tahoma", Font.BOLD, 19));
        name.setForeground(Theme.PRIMARY);
        JLabel tag = new JLabel("   Car wash management");
        tag.setFont(new Font("Tahoma", Font.PLAIN, 11));
        tag.setForeground(Theme.MUTED);
        brand.add(name);
        brand.add(tag);
        top.add(brand, BorderLayout.WEST);

        JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        account.setOpaque(false);
        JLabel userName = new JLabel(user.getName());
        userName.setFont(Theme.BASE_BOLD);
        userName.setForeground(Theme.INK);
        PillLabel role = new PillLabel(user.getRole().label());
        role.setColors(Theme.statusSoft(user.getRole().label()), Theme.statusColor(user.getRole().label()));
        RoundedButton logout = RoundedButton.secondary("Log out");
        logout.addActionListener(e -> this.listener.logout());
        account.add(userName);
        account.add(role);
        account.add(Box.createHorizontalStrut(4));
        account.add(logout);
        top.add(account, BorderLayout.EAST);

        items.setOpaque(false);
        JPanel navHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        navHolder.setOpaque(false);
        navHolder.add(items);

        add(top, BorderLayout.NORTH);
        add(navHolder, BorderLayout.CENTER);
    }

    public void addItem(String key, String label) {
        RoundedButton button = new RoundedButton(label, new Color(0, 0, 0, 0), Theme.MUTED);
        button.setFont(new Font("Tahoma", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        button.addActionListener(e -> listener.navigate(key));
        buttons.put(key, button);
        items.add(button);
    }

    public void setActive(String key) {
        for (Map.Entry<String, RoundedButton> entry : buttons.entrySet()) {
            if (entry.getKey().equals(key)) {
                entry.getValue().setColors(Theme.PRIMARY, Color.WHITE);
            } else {
                entry.getValue().setColors(new Color(0, 0, 0, 0), Theme.MUTED);
            }
        }
    }
}
