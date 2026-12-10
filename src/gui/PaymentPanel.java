package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import gui.components.PagePanel;
import gui.components.RoundedButton;
import gui.components.Tables;
import model.Booking;
import model.Payment;
import service.BookingService;
import service.PaymentService;

/** Recording a payment, watching the remaining amount and printing the receipt. */
public class PaymentPanel extends PagePanel {

    private final PaymentService paymentService = new PaymentService();
    private final BookingService bookingService = new BookingService();

    private final JComboBox<Booking> bookingBox = new JComboBox<>();
    private final JTextField amountField = Theme.field("");
    private final JLabel customerValue = value();
    private final JLabel carValue = value();
    private final JLabel packagesValue = value();
    private final JLabel statusValue = value();
    private final JLabel totalValue = value();
    private final JLabel paidValue = value();
    private final JLabel remainingValue = Theme.label("-", Theme.BIG_NUMBER, Theme.ACCENT);
    private final DefaultTableModel model = Tables.model("Receipt", "Date", "Amount (EGP)");
    private final JTable table = new JTable(model);
    private final JTextArea receiptArea = new JTextArea();

    public PaymentPanel() {
        super("Payments", "Record what the customer paid and print the receipt");
        body().add(buildContent(), BorderLayout.CENTER);
        Theme.styleTable(table);
        Tables.zebra(table);
        table.getColumnModel().getColumn(2).setCellRenderer(Theme.moneyCell());
        Tables.widths(table, 140, 110, 110);
        bookingBox.addActionListener(e -> loadBooking());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    showReceiptOfSelectedPayment();
                }
            }
        });
    }

    private static JLabel value() {
        return Theme.label("-", Theme.BASE_BOLD, Theme.INK);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);

        JPanel top = Theme.whiteCard();
        top.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bookingBox.setFont(Theme.BASE);
        bookingBox.setPreferredSize(new Dimension(420, 32));
        bookingBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Booking) {
                    Booking booking = (Booking) value;
                    setText(booking.getId() + "  -  " + bookingService.customerNameOf(booking) + "  -  "
                            + Theme.money(booking.getTotalCost(), "EGP") + "  -  " + booking.getStatus().label());
                }
                return this;
            }
        });
        top.add(Theme.label("Booking", Theme.BASE_BOLD, Theme.INK));
        top.add(bookingBox);
        content.add(top, BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridBagLayout());
        columns.setOpaque(false);
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 1;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(0, 0, 0, 16);
        columns.add(buildPaymentCard(), left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = 0;
        right.weightx = 1;
        right.weighty = 1;
        right.fill = GridBagConstraints.BOTH;
        columns.add(buildReceiptCard(), right);
        content.add(columns, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildPaymentCard() {
        JPanel card = Theme.whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("Payment details");
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(row("Customer", customerValue));
        card.add(row("Car", carValue));
        card.add(row("Packages", packagesValue));
        card.add(row("Status", statusValue));
        card.add(Box.createVerticalStrut(10));
        card.add(row("Total cost", totalValue));
        card.add(row("Paid so far", paidValue));
        card.add(Box.createVerticalStrut(10));

        JPanel remainingRow = new JPanel(new BorderLayout());
        remainingRow.setOpaque(false);
        remainingRow.setAlignmentX(LEFT_ALIGNMENT);
        remainingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        remainingRow.add(Theme.label("Remaining", Theme.BASE_BOLD, Theme.MUTED), BorderLayout.WEST);
        remainingRow.add(remainingValue, BorderLayout.EAST);
        card.add(remainingRow);
        card.add(Box.createVerticalStrut(14));

        JPanel amountRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        amountRow.setOpaque(false);
        amountRow.setAlignmentX(LEFT_ALIGNMENT);
        amountRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        amountField.setPreferredSize(new Dimension(140, 34));
        RoundedButton record = RoundedButton.primary("Record payment");
        record.addActionListener(e -> recordPayment());
        RoundedButton payAll = RoundedButton.secondary("Pay the rest");
        payAll.addActionListener(e -> {
            Booking booking = (Booking) bookingBox.getSelectedItem();
            if (booking != null) {
                double remaining = paymentService.getRemainingAmount(booking.getId());
                amountField.setText(String.format(java.util.Locale.US, "%.2f", remaining));
            }
        });
        amountRow.add(Theme.label("Amount", Theme.BASE_BOLD, Theme.INK));
        amountRow.add(amountField);
        amountRow.add(record);
        amountRow.add(payAll);
        card.add(amountRow);
        card.add(Box.createVerticalStrut(16));

        JLabel historyTitle = Theme.heading("Payments of this booking");
        historyTitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(historyTitle);
        card.add(Box.createVerticalStrut(8));
        JScrollPane scroll = Theme.scroll(table);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        card.add(scroll);
        return card;
    }

    private JPanel row(String caption, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        row.add(Theme.label(caption, Theme.BASE, Theme.MUTED), BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    private JPanel buildReceiptCard() {
        JPanel card = Theme.whiteCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.heading("Receipt"), BorderLayout.NORTH);
        receiptArea.setEditable(false);
        receiptArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        receiptArea.setBackground(Theme.SURFACE);
        receiptArea.setForeground(Theme.INK);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        receiptArea.setText("\n  Record a payment and the receipt of that payment\n  appears here, ready to print.");
        card.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        RoundedButton show = RoundedButton.secondary("Receipt of selected payment");
        show.addActionListener(e -> showReceiptOfSelectedPayment());
        footer.add(show);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refresh() {
        Object keep = bookingBox.getSelectedItem();
        bookingBox.removeAllItems();
        List<Booking> bookings = bookingService.getAllBookings();
        for (int i = bookings.size() - 1; i >= 0; i--) {
            bookingBox.addItem(bookings.get(i));
        }
        if (keep instanceof Booking) {
            for (int i = 0; i < bookingBox.getItemCount(); i++) {
                if (bookingBox.getItemAt(i).getId().equals(((Booking) keep).getId())) {
                    bookingBox.setSelectedIndex(i);
                }
            }
        }
        loadBooking();
    }

    private void loadBooking() {
        Booking booking = (Booking) bookingBox.getSelectedItem();
        model.setRowCount(0);
        if (booking == null) {
            customerValue.setText("-");
            carValue.setText("-");
            packagesValue.setText("-");
            statusValue.setText("-");
            totalValue.setText("-");
            paidValue.setText("-");
            remainingValue.setText("-");
            return;
        }
        customerValue.setText(bookingService.customerNameOf(booking));
        carValue.setText(bookingService.vehicleLabelOf(booking));
        packagesValue.setText(bookingService.packageNames(booking));
        statusValue.setText(booking.getStatus().label());
        totalValue.setText(Theme.money(booking.getTotalCost(), "EGP"));
        double paid = paymentService.getTotalPaid(booking.getId());
        paidValue.setText(Theme.money(paid, "EGP"));
        remainingValue.setText(Theme.money(booking.getTotalCost() - paid, "EGP"));
        for (Payment payment : paymentService.getPaymentsByBooking(booking.getId())) {
            model.addRow(new Object[]{payment.getReceiptNumber(), payment.getPaymentDate(), payment.getAmount()});
        }
    }

    private void recordPayment() {
        Booking booking = (Booking) bookingBox.getSelectedItem();
        if (booking == null) {
            Theme.error(this, "Choose a booking first.");
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException e) {
            Theme.error(this, "Type the amount as a number, for example 100.");
            return;
        }
        try {
            Payment payment = new Payment();
            payment.setBookingId(booking.getId());
            payment.setAmount(amount);
            paymentService.recordPayment(payment);
            receiptArea.setText(paymentService.generateReceipt(payment.getId()));
            amountField.setText("");
            refresh();
            Theme.info(this, "Payment saved. Remaining amount: "
                    + Theme.money(paymentService.getRemainingAmount(booking.getId()), "EGP"));
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void showReceiptOfSelectedPayment() {
        int row = table.getSelectedRow();
        Booking booking = (Booking) bookingBox.getSelectedItem();
        if (row < 0 || booking == null) {
            Theme.error(this, "Pick a payment from the table first.");
            return;
        }
        List<Payment> payments = paymentService.getPaymentsByBooking(booking.getId());
        if (row >= payments.size()) {
            return;
        }
        try {
            receiptArea.setText(paymentService.generateReceipt(payments.get(row).getId()));
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
