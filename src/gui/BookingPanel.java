package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import gui.components.PagePanel;
import gui.components.PackageImages;
import gui.components.RoundedButton;
import gui.components.Tables;
import model.Booking;
import model.BookingStatus;
import model.Customer;
import model.Employee;
import model.Vehicle;
import model.WashPackage;
import service.BookingService;
import service.CustomerService;
import service.EmployeeService;
import service.VehicleService;
import service.WashPackageService;

/** Creating a booking and following it from Waiting to Completed. */
public class BookingPanel extends PagePanel {

    private final BookingService bookingService = new BookingService();
    private final CustomerService customerService = new CustomerService();
    private final VehicleService vehicleService = new VehicleService();
    private final EmployeeService employeeService = new EmployeeService();
    private final WashPackageService packageService = new WashPackageService();

    private final JComboBox<Customer> customerBox = new JComboBox<>();
    private final JComboBox<Vehicle> vehicleBox = new JComboBox<>();
    private final JList<WashPackage> packageList = new JList<>();
    private final JTextField dateField = Theme.field(LocalDate.now().toString());
    private final JComboBox<String> timeBox = new JComboBox<>();
    private final JComboBox<Employee> employeeBox = new JComboBox<>();
    private final JLabel costLabel = Theme.label("-", Theme.HEADING, Theme.PRIMARY);
    private final JLabel durationLabel = Theme.muted("Pick one or more packages");

    private final DefaultTableModel model = Tables.model("ID", "Date", "Time", "Customer", "Car",
            "Packages", "Employee", "Status", "Total");
    private final JTable table = new JTable(model);
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{
        "All statuses", "Waiting", "In Progress", "Completed", "Cancelled"});
    private final JTextField dateFilter = Theme.field("");
    private final List<Booking> rows = new ArrayList<>();
    private final RoundedButton detailsButton = RoundedButton.secondary("Details");
    private final RoundedButton startButton = RoundedButton.secondary("Start service");
    private final RoundedButton completeButton = RoundedButton.secondary("Mark completed");
    private final RoundedButton cancelButton = RoundedButton.danger("Cancel booking");

    public BookingPanel() {
        super("Bookings", "Create a booking, then move it from Waiting to In Progress to Completed. Double click a row for the order details.");
        body().add(buildContent(), BorderLayout.CENTER);
        Theme.styleTable(table);
        Tables.zebra(table);
        table.getColumnModel().getColumn(7).setCellRenderer(new Tables.PillCell());
        table.getColumnModel().getColumn(8).setCellRenderer(Theme.moneyCell());
        Tables.widths(table, 38, 78, 44, 108, 175, 115, 92, 90, 52);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                setActionsEnabled(table.getSelectedRow() >= 0);
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    showDetails();
                }
            }
        });
        setActionsEnabled(false);
        packageList.addListSelectionListener(e -> updateCost());
        customerBox.addActionListener(e -> loadVehicles());
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 0;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(0, 0, 0, 16);
        content.add(buildForm(), left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = 0;
        right.weightx = 1;
        right.weighty = 1;
        right.fill = GridBagConstraints.BOTH;
        content.add(buildTableCard(), right);
        return content;
    }

    private JPanel buildForm() {
        JPanel card = Theme.whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(330, 100));
        card.setMinimumSize(new Dimension(320, 100));

        JLabel title = Theme.heading("New booking");
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(12));

        card.add(fieldLabel("Customer"));
        card.add(Box.createVerticalStrut(5));
        customerBox.setFont(Theme.BASE);
        customerBox.setAlignmentX(LEFT_ALIGNMENT);
        customerBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        card.add(customerBox);
        card.add(Box.createVerticalStrut(10));

        card.add(fieldLabel("Car of that customer"));
        card.add(Box.createVerticalStrut(5));
        vehicleBox.setFont(Theme.BASE);
        vehicleBox.setAlignmentX(LEFT_ALIGNMENT);
        vehicleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        card.add(vehicleBox);
        card.add(Box.createVerticalStrut(10));

        card.add(fieldLabel("Wash packages (Ctrl-click for more)"));
        card.add(Box.createVerticalStrut(5));
        packageList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        packageList.setFont(Theme.BASE);
        packageList.setVisibleRowCount(3);
        packageList.setFixedCellHeight(44);
        packageList.setCellRenderer(new PackageListCell());
        packageList.setBackground(Theme.SURFACE);
        packageList.setSelectionBackground(Theme.PRIMARY_SOFT);
        packageList.setSelectionForeground(Theme.INK);
        javax.swing.JScrollPane packageScroll = new javax.swing.JScrollPane(packageList);
        packageScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        packageScroll.setAlignmentX(LEFT_ALIGNMENT);
        packageScroll.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        packageScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        packageScroll.setPreferredSize(new Dimension(300, 140));
        card.add(packageScroll);
        card.add(Box.createVerticalStrut(6));
        costLabel.setAlignmentX(LEFT_ALIGNMENT);
        durationLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(costLabel);
        card.add(durationLabel);
        card.add(Box.createVerticalStrut(10));

        JPanel dateTime = new JPanel(new java.awt.GridLayout(1, 2, 10, 0));
        dateTime.setOpaque(false);
        dateTime.setAlignmentX(LEFT_ALIGNMENT);
        dateTime.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel dateBox = new JPanel();
        dateBox.setOpaque(false);
        dateBox.setLayout(new BoxLayout(dateBox, BoxLayout.Y_AXIS));
        dateBox.add(fieldLabel("Date"));
        dateBox.add(Box.createVerticalStrut(5));
        dateField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        dateBox.add(dateField);

        JPanel timeBoxPanel = new JPanel();
        timeBoxPanel.setOpaque(false);
        timeBoxPanel.setLayout(new BoxLayout(timeBoxPanel, BoxLayout.Y_AXIS));
        timeBoxPanel.add(fieldLabel("Time"));
        timeBoxPanel.add(Box.createVerticalStrut(5));
        timeBox.setFont(Theme.BASE);
        timeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        for (int hour = 8; hour <= 19; hour++) {
            timeBox.addItem(String.format("%02d:00", hour));
            timeBox.addItem(String.format("%02d:30", hour));
        }
        timeBox.setSelectedItem("09:00");
        timeBoxPanel.add(timeBox);

        dateTime.add(dateBox);
        dateTime.add(timeBoxPanel);
        card.add(dateTime);
        card.add(Box.createVerticalStrut(10));

        card.add(fieldLabel("Assign to employee"));
        card.add(Box.createVerticalStrut(5));
        employeeBox.setFont(Theme.BASE);
        employeeBox.setAlignmentX(LEFT_ALIGNMENT);
        employeeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        card.add(employeeBox);
        card.add(Box.createVerticalStrut(14));

        RoundedButton create = RoundedButton.primary("Create booking");
        create.setAlignmentX(LEFT_ALIGNMENT);
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        create.addActionListener(e -> createBooking());
        card.add(create);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = Theme.label(text, Theme.BASE_BOLD, Theme.INK);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JPanel buildTableCard() {
        JPanel card = Theme.whiteCard();
        card.setLayout(new BorderLayout(0, 10));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        statusFilter.setFont(Theme.BASE);
        dateFilter.setPreferredSize(new Dimension(120, 30));
        dateFilter.setToolTipText("Leave empty to see every day");
        RoundedButton refresh = RoundedButton.secondary("Refresh");
        refresh.addActionListener(e -> refresh());
        filters.add(Theme.label("Status", Theme.BASE_BOLD, Theme.INK));
        filters.add(statusFilter);
        filters.add(Theme.label("Day", Theme.BASE_BOLD, Theme.INK));
        filters.add(dateFilter);
        filters.add(refresh);

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        detailsButton.addActionListener(e -> showDetails());
        startButton.addActionListener(e -> changeStatus(BookingStatus.IN_PROGRESS));
        completeButton.addActionListener(e -> changeStatus(BookingStatus.COMPLETED));
        cancelButton.addActionListener(e -> cancelSelected());
        actions.add(detailsButton);
        actions.add(startButton);
        actions.add(completeButton);
        actions.add(cancelButton);
        footer.add(actions, BorderLayout.EAST);

        card.add(filters, BorderLayout.NORTH);
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void setActionsEnabled(boolean enabled) {
        detailsButton.setEnabled(enabled);
        startButton.setEnabled(enabled);
        completeButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
    }

    @Override
    public void refresh() {
        loadCustomers();
        loadEmployees();
        loadPackages();
        loadBookings();
    }

    private void loadCustomers() {
        String keep = customerBox.getSelectedItem() instanceof Customer
                ? ((Customer) customerBox.getSelectedItem()).getId() : null;
        customerBox.removeAllItems();
        for (Customer customer : customerService.getAllCustomers()) {
            customerBox.addItem(customer);
            if (keep != null && customer.getId().equalsIgnoreCase(keep)) {
                customerBox.setSelectedItem(customer);
            }
        }
        loadVehicles();
    }

    private void loadVehicles() {
        Customer customer = (Customer) customerBox.getSelectedItem();
        vehicleBox.removeAllItems();
        if (customer == null) {
            return;
        }
        for (Vehicle vehicle : vehicleService.getVehiclesByOwner(customer.getId())) {
            vehicleBox.addItem(vehicle);
        }
    }

    private void loadPackages() {
        DefaultListModel<WashPackage> listModel = new DefaultListModel<>();
        for (WashPackage pkg : packageService.getAllPackages()) {
            listModel.addElement(pkg);
        }
        packageList.setModel(listModel);
        updateCost();
    }

    private void loadEmployees() {
        Object keep = employeeBox.getSelectedItem();
        employeeBox.removeAllItems();
        employeeBox.addItem(new Employee("", "Unassigned", "", "", ""));
        for (Employee employee : employeeService.getAllEmployees()) {
            employeeBox.addItem(employee);
        }
        if (keep instanceof Employee) {
            for (int i = 0; i < employeeBox.getItemCount(); i++) {
                if (employeeBox.getItemAt(i).getId().equals(((Employee) keep).getId())) {
                    employeeBox.setSelectedIndex(i);
                }
            }
        }
    }

    private void updateCost() {
        double total = 0;
        int minutes = 0;
        for (WashPackage pkg : packageList.getSelectedValuesList()) {
            total += pkg.getPrice();
            minutes += pkg.getDurationMinutes();
        }
        costLabel.setText(Theme.money(total, "EGP"));
        durationLabel.setText(minutes == 0 ? "Pick one or more packages" : "About " + minutes + " minutes of work");
    }

    private void loadBookings() {
        rows.clear();
        String status = (String) statusFilter.getSelectedItem();
        String day = dateFilter.getText().trim();
        LocalDate wanted = null;
        if (!day.isEmpty()) {
            try {
                wanted = LocalDate.parse(day);
            } catch (DateTimeParseException e) {
                Theme.error(this, "The day filter must look like 2026-12-10.");
                dateFilter.setText("");
            }
        }
        for (Booking booking : bookingService.getAllBookings()) {
            if (status != null && !"All statuses".equals(status)
                    && !booking.getStatus().label().equalsIgnoreCase(status)) {
                continue;
            }
            if (wanted != null && !booking.getAppointmentDate().equals(wanted)) {
                continue;
            }
            rows.add(booking);
        }
        Map<String, Vehicle> cars = new HashMap<>();
        for (Vehicle vehicle : vehicleService.getAllVehicles()) {
            cars.put(vehicle.getId(), vehicle);
        }
        model.setRowCount(0);
        for (Booking booking : rows) {
            model.addRow(new Object[]{
                booking.getId(),
                booking.getAppointmentDate().toString(),
                booking.getAppointmentTime(),
                bookingService.customerNameOf(booking),
                shortCarLabel(booking, cars),
                packageSummary(booking),
                bookingService.employeeNameOf(booking),
                booking.getStatus().label(),
                booking.getTotalCost()
            });
        }
    }

    private String shortCarLabel(Booking booking, Map<String, Vehicle> cars) {
        Vehicle vehicle = cars.get(booking.getVehicleId());
        if (vehicle == null) {
            return bookingService.vehicleLabelOf(booking);
        }
        String name = vehicle.getModel();
        int lastSpace = name.lastIndexOf(' ');
        if (lastSpace > 0 && name.substring(lastSpace + 1).matches("\\d{4}")) {
            name = name.substring(0, lastSpace);
        }
        return vehicle.getPlateNumber() + " - " + name;
    }

    private String packageSummary(Booking booking) {
        List<WashPackage> packages = bookingService.getPackagesOf(booking);
        if (packages.isEmpty()) {
            return "-";
        }
        String first = packages.get(0).getName();
        return packages.size() == 1 ? first : first + " +" + (packages.size() - 1);
    }

    private Booking selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= rows.size() ? null : rows.get(row);
    }

    private void createBooking() {
        Customer customer = (Customer) customerBox.getSelectedItem();
        Vehicle vehicle = (Vehicle) vehicleBox.getSelectedItem();
        Employee employee = (Employee) employeeBox.getSelectedItem();
        List<WashPackage> chosen = packageList.getSelectedValuesList();
        if (customer == null) {
            Theme.error(this, "Choose the customer first.");
            return;
        }
        if (vehicle == null) {
            Theme.error(this, "This customer has no car yet. Register the car in the Vehicles page first.");
            return;
        }
        if (chosen.isEmpty()) {
            Theme.error(this, "Pick at least one wash package.");
            return;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException e) {
            Theme.error(this, "The date must look like 2026-12-10.");
            return;
        }
        try {
            Booking booking = new Booking();
            booking.setCustomerId(customer.getId());
            booking.setVehicleId(vehicle.getId());
            List<String> ids = new ArrayList<>();
            for (WashPackage pkg : chosen) {
                ids.add(pkg.getId());
            }
            booking.setPackageIdList(ids);
            booking.setAppointmentDate(date);
            booking.setAppointmentTime((String) timeBox.getSelectedItem());
            booking.setEmployeeId(employee == null ? "" : employee.getId());
            bookingService.createBooking(booking);
            Theme.info(this, "Booking " + booking.getId() + " saved.\nTotal cost: "
                    + Theme.money(booking.getTotalCost(), "EGP") + "\nIt starts as Waiting.");
            packageList.clearSelection();
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void changeStatus(BookingStatus status) {
        Booking booking = selected();
        if (booking == null) {
            Theme.error(this, "Pick a booking from the table first.");
            return;
        }
        try {
            bookingService.updateStatus(booking.getId(), status);
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void cancelSelected() {
        Booking booking = selected();
        if (booking == null) {
            Theme.error(this, "Pick a booking from the table first.");
            return;
        }
        if (!Theme.confirm(this, "Cancel booking " + booking.getId() + "?")) {
            return;
        }
        try {
            bookingService.cancelBooking(booking.getId());
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void showDetails() {
        Booking booking = selected();
        if (booking == null) {
            Theme.error(this, "Pick a booking from the table first.");
            return;
        }
        OrderDetailsPanel.showDialog(this, bookingService.findBookingById(booking.getId()));
    }

    /** A package in the picker: its photo, its name and its price. */
    private static class PackageListCell extends JPanel implements javax.swing.ListCellRenderer<WashPackage> {

        private final JLabel picture = new JLabel();
        private final JLabel name = Theme.label("", Theme.SMALL_BOLD, Theme.INK);
        private final JLabel price = Theme.label("", Theme.SMALL, Theme.PRIMARY);

        PackageListCell() {
            super(new BorderLayout(8, 0));
            setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 10));
            add(picture, BorderLayout.WEST);
            add(name, BorderLayout.CENTER);
            add(price, BorderLayout.EAST);
        }

        @Override
        public java.awt.Component getListCellRendererComponent(javax.swing.JList<? extends WashPackage> list,
                WashPackage value, int index, boolean selected, boolean focused) {
            setBackground(selected ? Theme.PRIMARY_SOFT : Theme.SURFACE);
            if (value == null) {
                picture.setIcon(null);
                name.setText("");
                price.setText("");
                return this;
            }
            picture.setIcon(PackageImages.of(value.getId(), 48, 30));
            name.setText(value.getName());
            price.setText(Theme.money(value.getPrice()));
            return this;
        }
    }
}
