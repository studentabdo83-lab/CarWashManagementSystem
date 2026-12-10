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
import model.Customer;
import model.Vehicle;
import service.CustomerService;
import service.VehicleService;

/** Registering the cars of the customers and looking them up by plate number. */
public class VehiclePanel extends PagePanel {

    private final VehicleService vehicleService = new VehicleService();
    private final CustomerService customerService = new CustomerService();

    private final DefaultTableModel model = Tables.model("ID", "Plate number", "Model", "Colour", "Owner");
    private final JTable table = new JTable(model);
    private final JTextField searchField = Theme.field("");
    private final List<Vehicle> rows = new ArrayList<>();
    private final javax.swing.JLabel countLabel = Theme.muted("");
    private final RoundedButton editButton = RoundedButton.secondary("Edit");
    private final RoundedButton deleteButton = RoundedButton.danger("Delete");

    public VehiclePanel() {
        super("Vehicles", "Every car is registered with its plate number and its owner");
        body().add(buildToolbar(), BorderLayout.NORTH);

        JPanel card = Theme.whiteCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        card.add(countLabel, BorderLayout.SOUTH);
        body().add(card, BorderLayout.CENTER);

        Theme.styleTable(table);
        Tables.zebra(table);
        Tables.widths(table, 80, 140, 220, 120, 200);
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
        searchField.setToolTipText("Type a plate number, a model or an owner name");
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
        RoundedButton addButton = RoundedButton.primary("New car");
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> openForm(selected()));
        deleteButton.addActionListener(e -> deleteVehicle());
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
        String key = searchField.getText().trim().toLowerCase();
        for (Vehicle vehicle : vehicleService.getAllVehicles()) {
            String owner = ownerName(vehicle.getOwnerId());
            if (key.isEmpty()
                    || vehicle.getPlateNumber().toLowerCase().contains(key)
                    || vehicle.getModel().toLowerCase().contains(key)
                    || owner.toLowerCase().contains(key)) {
                rows.add(vehicle);
            }
        }
        model.setRowCount(0);
        for (Vehicle vehicle : rows) {
            model.addRow(new Object[]{vehicle.getId(), vehicle.getPlateNumber(), vehicle.getModel(),
                vehicle.getColor(), ownerName(vehicle.getOwnerId())});
        }
        countLabel.setText("  " + rows.size() + " car(s) in the system");
    }

    private String ownerName(String customerId) {
        Customer customer = customerService.findCustomerById(customerId);
        return customer == null ? customerId : customer.getName();
    }

    private Vehicle selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= rows.size() ? null : rows.get(row);
    }

    private void openForm(Vehicle existing) {
        if (existing == null && customerService.getAllCustomers().isEmpty()) {
            Theme.error(this, "Register a customer first, then add the car of that customer.");
            return;
        }
        JTextField plate = Theme.field(existing == null ? "" : existing.getPlateNumber());
        JTextField carModel = Theme.field(existing == null ? "" : existing.getModel());
        JTextField color = Theme.field(existing == null ? "" : existing.getColor());
        JComboBox<Customer> ownerBox = new JComboBox<>(customerService.getAllCustomers().toArray(new Customer[0]));
        ownerBox.setFont(Theme.BASE);
        if (existing != null) {
            for (int i = 0; i < ownerBox.getItemCount(); i++) {
                if (ownerBox.getItemAt(i).getId().equalsIgnoreCase(existing.getOwnerId())) {
                    ownerBox.setSelectedIndex(i);
                }
            }
        }

        JPanel form = Forms.panel();
        Forms.row(form, "Plate number", plate);
        Forms.row(form, "Model", carModel);
        Forms.row(form, "Colour", color);
        Forms.row(form, "Owner", ownerBox);

        String title = existing == null ? "New car" : "Edit car " + existing.getId();
        int answer = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Vehicle vehicle = new Vehicle();
            vehicle.setId(existing == null ? vehicleService.nextVehicleId() : existing.getId());
            vehicle.setPlateNumber(plate.getText().trim());
            vehicle.setModel(carModel.getText().trim());
            vehicle.setColor(color.getText().trim());
            Customer owner = (Customer) ownerBox.getSelectedItem();
            vehicle.setOwnerId(owner == null ? "" : owner.getId());
            if (existing == null) {
                vehicleService.addVehicle(vehicle);
            } else {
                vehicleService.updateVehicle(vehicle);
            }
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void deleteVehicle() {
        Vehicle vehicle = selected();
        if (vehicle == null) {
            Theme.error(this, "Pick a car from the table first.");
            return;
        }
        if (!Theme.confirm(this, "Delete the car " + vehicle.getPlateNumber() + "?")) {
            return;
        }
        try {
            vehicleService.deleteVehicle(vehicle.getId());
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
