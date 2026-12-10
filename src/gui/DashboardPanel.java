package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import gui.components.PagePanel;
import gui.components.RoundedPanel;
import gui.components.Tables;
import model.Booking;
import model.BookingStatus;
import model.Payment;
import model.User;
import service.AuthService;
import service.BookingService;
import service.PaymentService;
import service.WashPackageService;

/** The first page after signing in: the numbers of today and today's schedule. */
public class DashboardPanel extends PagePanel {

    private final BookingService bookingService = new BookingService();
    private final PaymentService paymentService = new PaymentService();
    private final WashPackageService packageService = new WashPackageService();

    private final JLabel waitingValue = value();
    private final JLabel progressValue = value();
    private final JLabel completedValue = value();
    private final JLabel bookedValue = value();
    private final JLabel billedValue = small();
    private final JLabel collectedValue = small();
    private final JLabel outstandingValue = small();
    private final JLabel topPackageValue = small();
    private final JLabel topPackageHint = Theme.muted(" ");

    private final DefaultTableModel model = Tables.model("Time", "Customer", "Car", "Employee", "Status");
    private final JTable table = new JTable(model);

    public DashboardPanel() {
        super(greeting(), "Here is what the wash is doing today");
        body().add(buildStrip(), BorderLayout.NORTH);
        body().add(buildContent(), BorderLayout.CENTER);
        Theme.styleTable(table);
        Tables.zebra(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new gui.components.Tables.PillCell());
        Tables.widths(table, 70, 160, 185, 130, 105);
    }

    private static String greeting() {
        User user = AuthService.getCurrentUser();
        String name = user == null ? "" : user.getName();
        int hour = LocalTime.now().getHour();
        String part = hour < 12 ? "Good morning" : (hour < 17 ? "Good afternoon" : "Good evening");
        return part + ", " + name;
    }

    private static JLabel value() {
        JLabel label = Theme.label("0", Theme.BIG_NUMBER, Theme.INK);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private static JLabel small() {
        JLabel label = Theme.label("-", Theme.HEADING, Theme.INK);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JPanel buildStrip() {
        RoundedPanel strip = new RoundedPanel(new BorderLayout(), Theme.PRIMARY_SOFT);
        strip.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.add(stat("Waiting now", waitingValue));
        row.add(Box.createHorizontalStrut(30));
        row.add(separator());
        row.add(Box.createHorizontalStrut(30));
        row.add(stat("In progress", progressValue));
        row.add(Box.createHorizontalStrut(30));
        row.add(separator());
        row.add(Box.createHorizontalStrut(30));
        row.add(stat("Completed today", completedValue));
        row.add(Box.createHorizontalStrut(30));
        row.add(separator());
        row.add(Box.createHorizontalStrut(30));
        row.add(stat("Bookings today", bookedValue));
        row.add(Box.createHorizontalGlue());
        JLabel day = Theme.label(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH).format(LocalDate.now()),
                Theme.BASE, Theme.PRIMARY_DARK);
        row.add(day);
        strip.add(row, BorderLayout.CENTER);
        return strip;
    }

    private JPanel stat(String caption, JLabel valueLabel) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel captionLabel = Theme.label(caption, Theme.SMALL, Theme.PRIMARY_DARK);
        captionLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(valueLabel);
        panel.add(captionLabel);
        return panel;
    }

    private JSeparator separator() {
        JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
        separator.setForeground(new java.awt.Color(0xBF, 0xE3, 0xDD));
        separator.setPreferredSize(new Dimension(1, 40));
        separator.setMaximumSize(new Dimension(1, 40));
        return separator;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        JPanel scheduleCard = Theme.whiteCard();
        scheduleCard.setLayout(new BorderLayout(0, 10));
        scheduleCard.add(Theme.heading("Today's schedule"), BorderLayout.NORTH);
        scheduleCard.add(Theme.scroll(table), BorderLayout.CENTER);
        content.add(scheduleCard, BorderLayout.CENTER);

        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(320, 100));

        JPanel money = Theme.whiteCard();
        money.setLayout(new BoxLayout(money, BoxLayout.Y_AXIS));
        JLabel moneyTitle = Theme.heading("Money today");
        moneyTitle.setAlignmentX(LEFT_ALIGNMENT);
        money.add(moneyTitle);
        money.add(Box.createVerticalStrut(12));
        money.add(moneyRow("Billed", billedValue));
        money.add(Box.createVerticalStrut(8));
        money.add(moneyRow("Collected", collectedValue));
        money.add(Box.createVerticalStrut(8));
        money.add(moneyRow("Still to collect", outstandingValue));

        JPanel top = Theme.whiteCard();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel topTitle = Theme.heading("Most requested package");
        topTitle.setAlignmentX(LEFT_ALIGNMENT);
        topPackageValue.setAlignmentX(LEFT_ALIGNMENT);
        topPackageHint.setAlignmentX(LEFT_ALIGNMENT);
        top.add(topTitle);
        top.add(Box.createVerticalStrut(10));
        top.add(topPackageValue);
        top.add(Box.createVerticalStrut(4));
        top.add(topPackageHint);

        side.add(money);
        side.add(Box.createVerticalStrut(16));
        side.add(top);
        side.add(Box.createVerticalGlue());
        content.add(side, BorderLayout.EAST);
        return content;
    }

    private JPanel moneyRow(String caption, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(Theme.label(caption, Theme.BASE, Theme.MUTED), BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        return row;
    }

    @Override
    public void refresh() {
        LocalDate today = LocalDate.now();
        List<Booking> todays = bookingService.getBookingsByDate(today);
        int waiting = 0;
        int inProgress = 0;
        int completed = 0;
        double billed = 0;
        double paid = 0;
        for (Booking booking : todays) {
            if (booking.getStatus() == BookingStatus.WAITING) {
                waiting++;
            } else if (booking.getStatus() == BookingStatus.IN_PROGRESS) {
                inProgress++;
            } else if (booking.getStatus() == BookingStatus.COMPLETED) {
                completed++;
            }
            if (booking.getStatus() != BookingStatus.CANCELLED) {
                billed += booking.getTotalCost();
                for (Payment payment : paymentService.getPaymentsByBooking(booking.getId())) {
                    paid += payment.getAmount();
                }
            }
        }
        waitingValue.setText(String.valueOf(waiting));
        progressValue.setText(String.valueOf(inProgress));
        completedValue.setText(String.valueOf(completed));
        bookedValue.setText(String.valueOf(todays.size()));
        billedValue.setText(Theme.money(billed, "EGP"));
        collectedValue.setText(Theme.money(paid, "EGP"));
        outstandingValue.setText(Theme.money(billed - paid, "EGP"));

        Map<String, Integer> packages = topPackages();
        if (packages.isEmpty()) {
            topPackageValue.setText("No bookings yet");
            topPackageHint.setText("Create a booking to see it here");
        } else {
            Map.Entry<String, Integer> first = packages.entrySet().iterator().next();
            topPackageValue.setText(first.getKey());
            topPackageHint.setText(first.getValue() + " booking(s) so far");
        }

        model.setRowCount(0);
        for (Booking booking : todays) {
            model.addRow(new Object[]{
                booking.getAppointmentTime(),
                bookingService.customerNameOf(booking),
                bookingService.vehicleLabelOf(booking),
                bookingService.employeeNameOf(booking),
                booking.getStatus().label()
            });
        }
    }

    private Map<String, Integer> topPackages() {
        Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        for (Booking booking : bookingService.getAllBookings()) {
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                continue;
            }
            for (String packageId : booking.getPackageIdList()) {
                model.WashPackage pkg = packageService.findPackageById(packageId);
                String name = pkg == null ? packageId : pkg.getName();
                counts.put(name, counts.getOrDefault(name, 0) + 1);
            }
        }
        List<Map.Entry<String, Integer>> entries = new java.util.ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        Map<String, Integer> sorted = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : entries) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }
}
