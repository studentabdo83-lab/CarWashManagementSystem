package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import gui.components.Forms;
import gui.components.PagePanel;
import gui.components.RoundedButton;
import gui.components.Tables;
import model.Role;
import model.User;
import service.UserService;

/** The login accounts. Admin only. */
public class UserPanel extends PagePanel {

    private final UserService userService = new UserService();

    private final DefaultTableModel model = Tables.model("ID", "Name", "Username", "Role");
    private final JTable table = new JTable(model);
    private final JTextField searchField = Theme.field("");
    private final List<User> rows = new ArrayList<>();
    private final RoundedButton editButton = RoundedButton.secondary("Edit");
    private final RoundedButton deleteButton = RoundedButton.danger("Delete");

    public UserPanel() {
        super("Users", "The accounts that can sign in to the system");
        body().add(buildToolbar(), BorderLayout.NORTH);
        JPanel card = Theme.whiteCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        card.add(Theme.muted("  An account linked to an employee record cannot be deleted before that record."),
                BorderLayout.SOUTH);
        body().add(card, BorderLayout.CENTER);

        Theme.styleTable(table);
        Tables.zebra(table);
        table.getColumnModel().getColumn(3).setCellRenderer(new Tables.PillCell());
        Tables.widths(table, 80, 220, 180, 120);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean selected = table.getSelectedRow() >= 0;
                editButton.setEnabled(selected);
                deleteButton.setEnabled(selected);
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    openForm(selected());
                }
            }
        });
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        searchField.setPreferredSize(new Dimension(240, 34));
        RoundedButton search = RoundedButton.secondary("Search");
        search.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        left.add(Theme.label("Find", Theme.BASE_BOLD, Theme.INK));
        left.add(searchField);
        left.add(search);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        RoundedButton add = RoundedButton.primary("New account");
        add.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> openForm(selected()));
        deleteButton.addActionListener(e -> deleteUser());
        right.add(add);
        right.add(editButton);
        right.add(deleteButton);
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);
        return toolbar;
    }

    @Override
    public void refresh() {
        rows.clear();
        rows.addAll(userService.searchUsers(searchField.getText()));
        model.setRowCount(0);
        for (User user : rows) {
            model.addRow(new Object[]{user.getId(), user.getName(), user.getUsername(), user.getRole().label()});
        }
    }

    private User selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= rows.size() ? null : rows.get(row);
    }

    private void openForm(User existing) {
        JTextField name = Theme.field(existing == null ? "" : existing.getName());
        JTextField username = Theme.field(existing == null ? "" : existing.getUsername());
        JTextField password = Theme.field(existing == null ? "" : existing.getPassword());
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Employee", "Admin"});
        roleBox.setFont(Theme.BASE);
        if (existing != null) {
            roleBox.setSelectedItem(existing.getRole().label());
        }

        JPanel form = Forms.panel();
        Forms.row(form, "Full name", name);
        Forms.row(form, "Username", username);
        Forms.row(form, "Password", password);
        Forms.row(form, "Role", roleBox);

        String title = existing == null ? "New account" : "Edit account " + existing.getId();
        int answer = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            User user = new User();
            user.setId(existing == null ? userService.nextUserId() : existing.getId());
            user.setName(name.getText().trim());
            user.setUsername(username.getText().trim());
            user.setPassword(password.getText());
            user.setRole("Admin".equals(roleBox.getSelectedItem()) ? Role.ADMIN : Role.EMPLOYEE);
            if (existing == null) {
                userService.addUser(user);
            } else {
                userService.updateUser(user);
            }
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void deleteUser() {
        User user = selected();
        if (user == null) {
            Theme.error(this, "Pick an account from the table first.");
            return;
        }
        if (!Theme.confirm(this, "Delete the account " + user.getUsername() + "?")) {
            return;
        }
        try {
            userService.deleteUser(user.getId());
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
