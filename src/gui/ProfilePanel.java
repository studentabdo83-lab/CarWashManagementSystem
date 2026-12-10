package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import gui.components.PagePanel;
import gui.components.PillLabel;
import gui.components.RoundedButton;
import model.Employee;
import model.User;
import service.AuthService;
import service.EmployeeService;
import service.UserService;

/** The signed in user can see the account and change the name or the password. */
public class ProfilePanel extends PagePanel {

    private final UserService userService = new UserService();
    private final EmployeeService employeeService = new EmployeeService();

    private final JTextField nameField = Theme.field("");
    private final JLabel usernameValue = Theme.label("-", Theme.BASE_BOLD, Theme.INK);
    private final JLabel roleValue = Theme.label("-", Theme.BASE_BOLD, Theme.INK);
    private final JLabel positionValue = Theme.label("-", Theme.BASE_BOLD, Theme.INK);
    private final JPasswordField currentField = new JPasswordField();
    private final JPasswordField newField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();

    public ProfilePanel() {
        super("My profile", "Your account details and your password");
        body().add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);

        JPanel details = Theme.whiteCard();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        JLabel detailsTitle = Theme.heading("Account");
        detailsTitle.setAlignmentX(LEFT_ALIGNMENT);
        details.add(detailsTitle);
        details.add(Box.createVerticalStrut(14));
        details.add(fieldLabel("Full name"));
        details.add(Box.createVerticalStrut(6));
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        nameField.setAlignmentX(LEFT_ALIGNMENT);
        details.add(nameField);
        details.add(Box.createVerticalStrut(12));
        details.add(row("Username", usernameValue));
        details.add(Box.createVerticalStrut(8));
        details.add(row("Role", roleValue));
        details.add(Box.createVerticalStrut(8));
        details.add(row("Position", positionValue));
        details.add(Box.createVerticalStrut(20));
        RoundedButton save = RoundedButton.primary("Save my details");
        save.setAlignmentX(LEFT_ALIGNMENT);
        save.addActionListener(e -> saveProfile(false));
        details.add(save);
        details.add(Box.createVerticalGlue());

        JPanel password = Theme.whiteCard();
        password.setLayout(new BoxLayout(password, BoxLayout.Y_AXIS));
        JLabel passwordTitle = Theme.heading("Change password");
        passwordTitle.setAlignmentX(LEFT_ALIGNMENT);
        password.add(passwordTitle);
        password.add(Box.createVerticalStrut(14));
        password.add(fieldLabel("Current password"));
        password.add(Box.createVerticalStrut(6));
        password.add(smallPassword(currentField));
        password.add(Box.createVerticalStrut(10));
        password.add(fieldLabel("New password"));
        password.add(Box.createVerticalStrut(6));
        password.add(smallPassword(newField));
        password.add(Box.createVerticalStrut(10));
        password.add(fieldLabel("Repeat the new password"));
        password.add(Box.createVerticalStrut(6));
        password.add(smallPassword(confirmField));
        password.add(Box.createVerticalStrut(20));
        RoundedButton change = RoundedButton.primary("Change my password");
        change.setAlignmentX(LEFT_ALIGNMENT);
        change.addActionListener(e -> saveProfile(true));
        password.add(change);
        password.add(Box.createVerticalGlue());

        content.add(details);
        content.add(password);
        return content;
    }

    private JPasswordField smallPassword(JPasswordField field) {
        field.setFont(Theme.BASE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setAlignmentX(LEFT_ALIGNMENT);
        return field;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = Theme.label(text, Theme.BASE_BOLD, Theme.INK);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JPanel row(String caption, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        row.add(Theme.label(caption, Theme.BASE, Theme.MUTED), BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    @Override
    public void refresh() {
        User user = AuthService.getCurrentUser();
        if (user == null) {
            return;
        }
        nameField.setText(user.getName());
        usernameValue.setText(user.getUsername());
        roleValue.setText(user.getRole().label());
        Employee employee = employeeService.findEmployeeOfCurrentUser();
        positionValue.setText(employee == null ? "No employee record" : employee.getPosition());
        currentField.setText("");
        newField.setText("");
        confirmField.setText("");
    }

    private void saveProfile(boolean changePassword) {
        try {
            String name = nameField.getText().trim();
            if (changePassword) {
                userService.updateOwnProfile(name, new String(currentField.getPassword()),
                        new String(newField.getPassword()), new String(confirmField.getPassword()));
                Theme.info(this, "Your password was changed.");
            } else {
                userService.updateOwnProfile(name, null, null, null);
                Theme.info(this, "Your details were saved.");
            }
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
