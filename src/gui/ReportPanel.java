package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import gui.components.PagePanel;
import gui.components.PillTabs;
import gui.components.RoundedButton;
import gui.components.Tables;
import model.Booking;
import model.Payment;
import service.BookingService;
import service.PaymentService;
import service.ReportService;

/** The four reports of the admin: the day, the completed work, the money and the packages. */
public class ReportPanel extends PagePanel {

    private final ReportService reportService = new ReportService();
    private final BookingService bookingService = new BookingService();
    private final PaymentService paymentService = new PaymentService();

    private final JTextField fromField = Theme.field(LocalDate.now().withDayOfMonth(1).toString());
    private final JTextField toField = Theme.field(LocalDate.now().toString());
    private final JTextField dayField = Theme.field(LocalDate.now().toString());

    private final DefaultTableModel dailyModel = Tables.model("ID", "Time", "Customer", "Car", "Packages", "Employee", "Status", "Total");
    private final JTable dailyTable = new JTable(dailyModel);
    private final DefaultTableModel completedModel = Tables.model("ID", "Date", "Customer", "Packages", "Total", "Paid");
    private final JTable completedTable = new JTable(completedModel);
    private final DefaultTableModel packageModel = Tables.model("Package", "Times booked");
    private final JTable packageTable = new JTable(packageModel);
    private final DefaultTableModel revenueModel = Tables.model("Booking", "Date", "Customer", "Total", "Paid", "Remaining");
    private final JTable revenueTable = new JTable(revenueModel);

    private final JLabel billedValue = Theme.label("-", Theme.HEADING, Theme.INK);
    private final JLabel collectedValue = Theme.label("-", Theme.HEADING, Theme.SUCCESS);
    private final JLabel outstandingValue = Theme.label("-", Theme.HEADING, Theme.ACCENT);
    private final JLabel bookingsValue = Theme.label("-", Theme.HEADING, Theme.INK);
    private final JLabel completedValue = Theme.label("-", Theme.HEADING, Theme.INK);

    public ReportPanel() {
        super("Reports", "Today's bookings, the completed work, the money and the most requested packages");
        body().add(buildToolbar(), BorderLayout.NORTH);
        body().add(buildTabs(), BorderLayout.CENTER);
        Theme.styleTable(dailyTable);
        Tables.zebra(dailyTable);
        dailyTable.getColumnModel().getColumn(6).setCellRenderer(new Tables.PillCell());
        dailyTable.getColumnModel().getColumn(7).setCellRenderer(Theme.moneyCell());
        Tables.widths(dailyTable, 55, 55, 130, 150, 170, 110, 95, 80);
        Theme.styleTable(completedTable);
        Tables.zebra(completedTable);
        completedTable.getColumnModel().getColumn(4).setCellRenderer(Theme.moneyCell());
        completedTable.getColumnModel().getColumn(5).setCellRenderer(Theme.moneyCell());
        Tables.widths(completedTable, 60, 90, 160, 220, 100, 100);
        Theme.styleTable(packageTable);
        Tables.zebra(packageTable);
        Tables.widths(packageTable, 320, 130);
        Theme.styleTable(revenueTable);
        Tables.zebra(revenueTable);
        revenueTable.getColumnModel().getColumn(3).setCellRenderer(Theme.moneyCell());
        revenueTable.getColumnModel().getColumn(4).setCellRenderer(Theme.moneyCell());
        revenueTable.getColumnModel().getColumn(5).setCellRenderer(Theme.moneyCell());
        Tables.widths(revenueTable, 70, 100, 200, 100, 100, 110);
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        fromField.setPreferredSize(new Dimension(120, 32));
        toField.setPreferredSize(new Dimension(120, 32));
        RoundedButton run = RoundedButton.primary("Run reports");
        run.addActionListener(e -> runReports());
        toolbar.add(Theme.label("From", Theme.BASE_BOLD, Theme.INK));
        toolbar.add(fromField);
        toolbar.add(Theme.label("To", Theme.BASE_BOLD, Theme.INK));
        toolbar.add(toField);
        toolbar.add(run);
        toolbar.add(Theme.muted("Dates look like 2026-12-10"));
        return toolbar;
    }

    private JPanel buildTabs() {
        PillTabs tabs = new PillTabs();

        JPanel daily = new JPanel(new BorderLayout(0, 10));
        daily.setBackground(Theme.SURFACE);
        daily.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel dailyBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dailyBar.setOpaque(false);
        dayField.setPreferredSize(new Dimension(120, 32));
        RoundedButton showDay = RoundedButton.secondary("Show this day");
        showDay.addActionListener(e -> runReports());
        dailyBar.add(Theme.label("Day", Theme.BASE_BOLD, Theme.INK));
        dailyBar.add(dayField);
        dailyBar.add(showDay);
        daily.add(dailyBar, BorderLayout.NORTH);
        daily.add(Theme.scroll(dailyTable), BorderLayout.CENTER);
        tabs.addTab("Daily bookings", daily);

        JPanel completed = new JPanel(new BorderLayout(0, 10));
        completed.setBackground(Theme.SURFACE);
        completed.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        completed.add(Theme.muted("Completed services between the From and To dates"), BorderLayout.NORTH);
        completed.add(Theme.scroll(completedTable), BorderLayout.CENTER);
        tabs.addTab("Completed services", completed);

        JPanel revenue = new JPanel(new BorderLayout(0, 12));
        revenue.setBackground(Theme.SURFACE);
        revenue.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel grid = new JPanel(new GridLayout(1, 5, 12, 0));
        grid.setBackground(Theme.SURFACE);
        grid.add(statBox("Bookings", bookingsValue));
        grid.add(statBox("Completed", completedValue));
        grid.add(statBox("Billed", billedValue));
        grid.add(statBox("Collected", collectedValue));
        grid.add(statBox("Outstanding", outstandingValue));
        revenue.add(grid, BorderLayout.NORTH);
        JPanel money = new JPanel(new BorderLayout(0, 10));
        money.setBackground(Theme.SURFACE);
        money.add(Theme.muted("The money of every booking between the From and To dates"), BorderLayout.NORTH);
        money.add(Theme.scroll(revenueTable), BorderLayout.CENTER);
        revenue.add(money, BorderLayout.CENTER);
        tabs.addTab("Revenue", revenue);

        JPanel packages = new JPanel(new BorderLayout(0, 10));
        packages.setBackground(Theme.SURFACE);
        packages.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        packages.add(Theme.muted("How many times each package was booked, the most requested first"), BorderLayout.NORTH);
        packages.add(Theme.scroll(packageTable), BorderLayout.CENTER);
        tabs.addTab("Top packages", packages);
        return tabs;
    }

    private JPanel statBox(String caption, JLabel valueLabel) {
        JPanel box = new JPanel();
        box.setBackground(Theme.PRIMARY_SOFT);
        box.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        box.setLayout(new java.awt.BorderLayout());
        box.add(Theme.label(caption, Theme.SMALL, Theme.PRIMARY_DARK), BorderLayout.NORTH);
        box.add(valueLabel, BorderLayout.CENTER);
        return box;
    }

    @Override
    public void refresh() {
        runReports();
    }

    private void runReports() {
        LocalDate from;
        LocalDate to;
        LocalDate day;
        try {
            from = LocalDate.parse(fromField.getText().trim());
            to = LocalDate.parse(toField.getText().trim());
            day = LocalDate.parse(dayField.getText().trim());
        } catch (DateTimeParseException e) {
            Theme.error(this, "The dates must look like 2026-12-10.");
            return;
        }
        try {
            dailyModel.setRowCount(0);
            List<Booking> ofDay = reportService.getDailyBookings(day);
            for (Booking booking : ofDay) {
                dailyModel.addRow(new Object[]{booking.getId(), booking.getAppointmentTime(),
                    bookingService.customerNameOf(booking), bookingService.vehicleLabelOf(booking),
                    bookingService.packageNames(booking), bookingService.employeeNameOf(booking),
                    booking.getStatus().label(), booking.getTotalCost()});
            }

            completedModel.setRowCount(0);
            for (Booking booking : reportService.getCompletedServices(from, to)) {
                double paid = 0;
                for (Payment payment : paymentService.getPaymentsByBooking(booking.getId())) {
                    paid += payment.getAmount();
                }
                completedModel.addRow(new Object[]{booking.getId(), booking.getAppointmentDate().toString(),
                    bookingService.customerNameOf(booking), bookingService.packageNames(booking),
                    booking.getTotalCost(), paid});
            }

            bookingsValue.setText(String.valueOf(reportService.bookingsInRange(from, to)));
            completedValue.setText(String.valueOf(reportService.getCompletedServices(from, to).size()));
            billedValue.setText(Theme.money(reportService.getBilledTotal(from, to)));
            collectedValue.setText(Theme.money(reportService.getCollectedTotal(from, to)));
            outstandingValue.setText(Theme.money(reportService.getOutstandingTotal(from, to)));
            revenueModel.setRowCount(0);
            for (Booking booking : bookingService.getAllBookings()) {
                LocalDate date = booking.getAppointmentDate();
                if (date.isBefore(from) || date.isAfter(to)) {
                    continue;
                }
                double paid = paymentService.getTotalPaid(booking.getId());
                revenueModel.addRow(new Object[]{booking.getId(), date.toString(),
                    bookingService.customerNameOf(booking), booking.getTotalCost(), paid,
                    booking.getTotalCost() - paid});
            }

            packageModel.setRowCount(0);
            Map<String, Integer> counts = reportService.getMostRequestedPackages();
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                packageModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
