package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import gui.components.Forms;
import gui.components.PagePanel;
import gui.components.RoundedButton;
import gui.components.Tables;
import model.Customer;
import service.CustomerService;
import service.VehicleService;

/** Registering customers, changing their details and searching for them. */
public class CustomerPanel extends PagePanel {

    private final CustomerService customerService = new CustomerService();
    private final VehicleService vehicleService = new VehicleService();

    private final DefaultTableModel model = Tables.model("ID", "Name", "Phone", "Email", "Cars");
    private final JTable table = new JTable(model);
    private final JTextField searchField = Theme.field("");
    private final List<Customer> rows = new ArrayList<>();
    private final javax.swing.JLabel countLabel = Theme.muted("");
    private final RoundedButton editButton = RoundedButton.secondary("Edit");
    private final RoundedButton deleteButton = RoundedButton.danger("Delete");

    public CustomerPanel() {
        super("Customers", "Register a customer, update the details, or search by name or phone");
        body().add(buildToolbar(), BorderLayout.NORTH);

        JPanel card = Theme.whiteCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        card.add(countLabel, BorderLayout.SOUTH);
        body().add(card, BorderLayout.CENTER);

        Theme.styleTable(table);
        Tables.zebra(table);
        Tables.widths(table, 80, 200, 150, 240, 70);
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
        searchField.setPreferredSize(new Dimension(260, 34));
        searchField.setToolTipText("Type a name, a phone number or an id");
        RoundedButton searchButton = RoundedButton.secondary("Search");
        searchButton.addActionListener(e -> refresh());
        RoundedButton clearButton = RoundedButton.plain("Clear");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
        left.add(Theme.label("Find", Theme.BASE_BOLD, Theme.INK));
        left.add(searchField);
        left.add(searchButton);
        left.add(clearButton);
        searchField.addActionListener(e -> refresh());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        RoundedButton addButton = RoundedButton.primary("New customer");
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> openForm(selected()));
        deleteButton.addActionListener(e -> deleteCustomer());
        right.add(addButton);
        right.add(editButton);
        right.add(deleteButton);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);
        return toolbar;
    }

    @Override
    public void refresh() {
        rows.clear();
        rows.addAll(customerService.searchCustomers(searchField.getText()));
        model.setRowCount(0);
        for (Customer customer : rows) {
            int cars = vehicleService.getVehiclesByOwner(customer.getId()).size();
            model.addRow(new Object[]{customer.getId(), customer.getName(), customer.getPhone(),
                customer.getEmail(), cars});
        }
        countLabel.setText("  " + rows.size() + " customer(s) in the system");
    }

    private Customer selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= rows.size() ? null : rows.get(row);
    }

    private void openForm(Customer existing) {
        JTextField name = Theme.field(existing == null ? "" : existing.getName());
        JTextField phone = Theme.field(existing == null ? "" : existing.getPhone());
        JTextField email = Theme.field(existing == null ? "" : existing.getEmail());

        JPanel form = Forms.panel();
        Forms.row(form, "Full name", name);
        Forms.row(form, "Phone", phone);
        Forms.row(form, "Email", email);

        String title = existing == null ? "New customer" : "Edit customer " + existing.getId();
        int answer = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Customer customer = new Customer();
            customer.setId(existing == null ? customerService.nextCustomerId() : existing.getId());
            customer.setName(name.getText().trim());
            customer.setPhone(phone.getText().trim());
            customer.setEmail(email.getText().trim());
            if (existing == null) {
                customerService.addCustomer(customer);
            } else {
                customerService.updateCustomer(customer);
            }
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void deleteCustomer() {
        Customer customer = selected();
        if (customer == null) {
            Theme.error(this, "Pick a customer from the table first.");
            return;
        }
        if (!Theme.confirm(this, "Delete " + customer.getName() + " (" + customer.getId() + ")?")) {
            return;
        }
        try {
            customerService.deleteCustomer(customer.getId());
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
