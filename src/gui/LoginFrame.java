package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import gui.components.RoundedButton;
import gui.components.RoundedPanel;
import service.AuthService;

/** The sign in window. On success it opens the main window for the role of the account. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = Theme.field("");
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel message = new JLabel(" ");
    private final RoundedButton signInButton = RoundedButton.primary("Sign in");

    public LoginFrame() {
        setTitle("SparkleWash - Car Wash Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 580);
        setMinimumSize(new Dimension(880, 540));
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(brandSide());
        add(formSide());
        getRootPane().setDefaultButton(signInButton);
    }

    private JPanel brandSide() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), getHeight(), Theme.PRIMARY_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 24));
                g2.fillOval(-90, getHeight() - 260, 340, 340);
                g2.fillOval(getWidth() - 150, -100, 280, 280);
                g2.dispose();
            }
        };
        panel.setLayout(new GridBagLayout());
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("SparkleWash");
        brand.setFont(new Font("Tahoma", Font.BOLD, 34));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Car Wash Management System");
        tagline.setFont(new Font("Tahoma", Font.PLAIN, 15));
        tagline.setForeground(new Color(0xD9, 0xF2, 0xEE));
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        inner.add(brand);
        inner.add(Box.createVerticalStrut(6));
        inner.add(tagline);
        inner.add(Box.createVerticalStrut(30));
        inner.add(bullet("Register a customer and a car in seconds"));
        inner.add(Box.createVerticalStrut(10));
        inner.add(bullet("Follow every wash from Waiting to Completed"));
        inner.add(Box.createVerticalStrut(10));
        inner.add(bullet("Payments, receipts and daily reports in one place"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 52, 0, 40);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(inner, gbc);
        return panel;
    }

    private JLabel bullet(String text) {
        JLabel label = new JLabel("\u2022   " + text);
        label.setFont(new Font("Tahoma", Font.PLAIN, 14));
        label.setForeground(new Color(0xEF, 0xFB, 0xF9));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JPanel formSide() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(Theme.BG);

        RoundedPanel card = new RoundedPanel(null, Theme.SURFACE, Theme.BORDER, 22);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 26, 30));
        card.setPreferredSize(new Dimension(370, 340));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("Tahoma", Font.BOLD, 24));
        welcome.setForeground(Theme.INK);
        welcome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Sign in to start the day");
        hint.setFont(Theme.BASE);
        hint.setForeground(Theme.MUTED);
        hint.setAlignmentX(LEFT_ALIGNMENT);

        content.add(welcome);
        content.add(Box.createVerticalStrut(4));
        content.add(hint);
        content.add(Box.createVerticalStrut(22));

        content.add(fieldLabel("Username"));
        content.add(Box.createVerticalStrut(6));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);
        content.add(usernameField);
        content.add(Box.createVerticalStrut(14));

        content.add(fieldLabel("Password"));
        content.add(Box.createVerticalStrut(6));
        passwordField.setFont(Theme.BASE);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        content.add(passwordField);
        content.add(Box.createVerticalStrut(12));

        message.setFont(Theme.SMALL);
        message.setForeground(Theme.DANGER);
        message.setAlignmentX(LEFT_ALIGNMENT);
        content.add(message);
        content.add(Box.createVerticalStrut(10));

        signInButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        signInButton.setAlignmentX(LEFT_ALIGNMENT);
        signInButton.addActionListener(e -> signIn());
        content.add(signInButton);

        card.add(content, BorderLayout.CENTER);
        side.add(card);
        return side;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.BASE_BOLD);
        label.setForeground(Theme.INK);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    private void signIn() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            message.setText("Type your username and password.");
            return;
        }
        if (AuthService.login(username, password)) {
            dispose();
            new MainFrame().setVisible(true);
        } else {
            message.setText("Wrong username or password. Please try again.");
            passwordField.setText("");
        }
    }
}
