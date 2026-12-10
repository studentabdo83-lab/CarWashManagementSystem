package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import gui.components.Forms;
import gui.components.PagePanel;
import gui.components.RoundedButton;
import gui.components.Tables;
import model.Booking;
import model.BookingStatus;
import model.Employee;
import model.User;
import service.BookingService;
import service.EmployeeService;
import service.UserService;

/** The employee records, and giving a booking to an employee. Admin only. */
public class EmployeePanel extends PagePanel {

    private final EmployeeService employeeService = new EmployeeService();
    private final UserService userService = new UserService();
    private final BookingService bookingService = new BookingService();

    private final DefaultTableModel model = Tables.model("ID", "Name", "Phone", "Position", "Login account");
    private final JTable table = new JTable(model);
    private final List<Employee> rows = new ArrayList<>();
    private final JComboBox<Employee> employeeBox = new JComboBox<>();
    private final JComboBox<Booking> bookingBox = new JComboBox<>();
    private final RoundedButton editButton = RoundedButton.secondary("Edit");
    private final RoundedButton deleteButton = RoundedButton.danger("Delete");

    public EmployeePanel() {
        super("Employees", "The team, their login accounts, and who takes which booking");
        body().add(buildToolbar(), BorderLayout.NORTH);

        JPanel card = Theme.whiteCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        card.add(buildAssignBar(), BorderLayout.SOUTH);
        body().add(card, BorderLayout.CENTER);

        Theme.styleTable(table);
        Tables.zebra(table);
        Tables.widths(table, 70, 180, 130, 200, 160);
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
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        RoundedButton add = RoundedButton.primary("New employee");
        add.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> openForm(selected()));
        deleteButton.addActionListener(e -> deleteEmployee());
        toolbar.add(add);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        return toolbar;
    }

    private JPanel buildAssignBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        bar.setBackground(Theme.PRIMARY_SOFT);
        bar.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        employeeBox.setFont(Theme.BASE);
        employeeBox.setPreferredSize(new Dimension(180, 30));
        bookingBox.setFont(Theme.BASE);
        bookingBox.setPreferredSize(new Dimension(380, 30));
        bookingBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Booking) {
                    Booking booking = (Booking) value;
                    setText(booking.getId() + "  -  " + bookingService.customerNameOf(booking) + "  -  "
                            + booking.getAppointmentDate() + " " + booking.getAppointmentTime());
                }
                return this;
            }
        });
        RoundedButton assign = RoundedButton.primary("Assign");
        assign.addActionListener(e -> assign());
        bar.add(Theme.label("Give this booking", Theme.BASE_BOLD, Theme.INK));
        bar.add(bookingBox);
        bar.add(Theme.label("to", Theme.BASE_BOLD, Theme.INK));
        bar.add(employeeBox);
        bar.add(assign);
        return bar;
    }

    @Override
    public void refresh() {
        rows.clear();
        rows.addAll(employeeService.getAllEmployees());
        model.setRowCount(0);
        for (Employee employee : rows) {
            User account = userService.findUserById(employee.getUserId());
            model.addRow(new Object[]{employee.getId(), employee.getName(), employee.getPhone(),
                employee.getPosition(), account == null ? employee.getUserId() : account.getUsername()});
        }
        employeeBox.removeAllItems();
        for (Employee employee : rows) {
            employeeBox.addItem(employee);
        }
        bookingBox.removeAllItems();
        for (Booking booking : bookingService.getAllBookings()) {
            if (booking.getStatus() == BookingStatus.WAITING || booking.getStatus() == BookingStatus.IN_PROGRESS) {
                bookingBox.addItem(booking);
            }
        }
    }

    private Employee selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= rows.size() ? null : rows.get(row);
    }

    private void openForm(Employee existing) {
        List<User> accounts = userService.getAllUsers();
        if (accounts.isEmpty()) {
            Theme.error(this, "Create a login account first, in the Users page.");
            return;
        }
        JTextField name = Theme.field(existing == null ? "" : existing.getName());
        JTextField phone = Theme.field(existing == null ? "" : existing.getPhone());
        JTextField position = Theme.field(existing == null ? "" : existing.getPosition());
        JComboBox<User> accountBox = new JComboBox<>(accounts.toArray(new User[0]));
        accountBox.setFont(Theme.BASE);
        if (existing != null) {
            for (int i = 0; i < accountBox.getItemCount(); i++) {
                if (accountBox.getItemAt(i).getId().equalsIgnoreCase(existing.getUserId())) {
                    accountBox.setSelectedIndex(i);
                }
            }
        }

        JPanel form = Forms.panel();
        Forms.row(form, "Full name", name);
        Forms.row(form, "Phone", phone);
        Forms.row(form, "Position", position);
        Forms.row(form, "Login account", accountBox);

        String title = existing == null ? "New employee" : "Edit employee " + existing.getId();
        int answer = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Employee employee = new Employee();
            employee.setId(existing == null ? employeeService.nextEmployeeId() : existing.getId());
            employee.setName(name.getText().trim());
            employee.setPhone(phone.getText().trim());
            employee.setPosition(position.getText().trim());
            User account = (User) accountBox.getSelectedItem();
            employee.setUserId(account == null ? "" : account.getId());
            if (existing == null) {
                employeeService.addEmployee(employee);
            } else {
                employeeService.updateEmployee(employee);
            }
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void deleteEmployee() {
        Employee employee = selected();
        if (employee == null) {
            Theme.error(this, "Pick an employee from the table first.");
            return;
        }
        if (!Theme.confirm(this, "Delete the employee " + employee.getName() + "?")) {
            return;
        }
        try {
            employeeService.deleteEmployee(employee.getId());
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void assign() {
        Employee employee = (Employee) employeeBox.getSelectedItem();
        Booking booking = (Booking) bookingBox.getSelectedItem();
        if (employee == null || booking == null) {
            Theme.error(this, "Choose a booking and an employee first.");
            return;
        }
        try {
            employeeService.assignEmployeeToBooking(employee.getId(), booking.getId());
            refresh();
            Theme.info(this, employee.getName() + " now takes booking " + booking.getId() + ".");
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
