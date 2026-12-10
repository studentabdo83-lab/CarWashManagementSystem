package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import gui.components.PillLabel;
import gui.components.RoundedButton;
import gui.components.Tables;
import model.Booking;
import model.Payment;
import service.BookingService;
import service.PaymentService;

/** Everything about one order: the packages, the employee, the time, the money and the payments. */
public class OrderDetailsPanel extends JPanel {

    private final BookingService bookingService = new BookingService();
    private final PaymentService paymentService = new PaymentService();

    public OrderDetailsPanel(Booking booking) {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 20, 22));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Order " + booking.getId());
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        PillLabel status = new PillLabel(booking.getStatus().label());
        status.setColors(Theme.statusSoft(booking.getStatus().label()),
                Theme.statusColor(booking.getStatus().label()));
        JPanel statusHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        statusHolder.setOpaque(false);
        statusHolder.add(status);
        header.add(title, BorderLayout.WEST);
        header.add(statusHolder, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel facts = new JPanel(new GridLayout(0, 2, 14, 9));
        facts.setOpaque(false);
        addRow(facts, "Customer", bookingService.customerNameOf(booking));
        addRow(facts, "Vehicle", bookingService.vehicleLabelOf(booking));
        addRow(facts, "Assigned employee", bookingService.employeeNameOf(booking));
        addRow(facts, "Appointment", booking.getAppointmentDate()
                .format(DateTimeFormatter.ofPattern("d MMM yyyy")) + " at " + booking.getAppointmentTime());
        addRow(facts, "Expected duration", bookingService.getTotalDuration(booking) + " minutes");
        addRow(facts, "Packages", bookingService.packageNames(booking));

        double paid = paymentService.getTotalPaid(booking.getId());
        double remaining = booking.getTotalCost() - paid;
        addRow(facts, "Total cost", Theme.money(booking.getTotalCost(), "EGP"));
        addRow(facts, "Paid so far", Theme.money(paid, "EGP"));
        addRow(facts, "Remaining", Theme.money(remaining, "EGP"));

        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));

        JPanel factsCard = Theme.whiteCard();
        factsCard.setLayout(new BorderLayout());
        factsCard.add(facts, BorderLayout.CENTER);
        middle.add(factsCard);
        middle.add(Box.createVerticalStrut(14));

        DefaultTableModel model = Tables.model("Receipt", "Date", "Amount (EGP)");
        JTable payments = new JTable(model);
        Theme.styleTable(payments);
        Tables.zebra(payments);
        payments.getColumnModel().getColumn(2).setCellRenderer(Theme.moneyCell());
        Tables.widths(payments, 150, 140, 130);
        List<Payment> list = paymentService.getPaymentsByBooking(booking.getId());
        for (Payment payment : list) {
            model.addRow(new Object[]{payment.getReceiptNumber(), payment.getPaymentDate(), payment.getAmount()});
        }

        JPanel paymentsCard = Theme.whiteCard();
        paymentsCard.setLayout(new BorderLayout(0, 10));
        paymentsCard.add(Theme.heading("Payments"), BorderLayout.NORTH);
        paymentsCard.add(Theme.scroll(payments), BorderLayout.CENTER);
        middle.add(paymentsCard);
        add(middle, BorderLayout.CENTER);
    }

    private void addRow(JPanel panel, String caption, String value) {
        JLabel label = Theme.label(caption, Theme.BASE, Theme.MUTED);
        JLabel text = Theme.label(value, Theme.BASE_BOLD, Theme.INK);
        panel.add(label);
        panel.add(text);
    }

    /** Opens the details of one order in its own modal window, over a dimmed page. */
    public static void showDialog(Component parent, Booking booking) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        final JDialog dialog = new JDialog(owner, "Order details", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createLineBorder(Theme.PRIMARY_DARK));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.PRIMARY_DARK);
        bar.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        bar.add(Theme.label("Order details", Theme.BASE_BOLD, Color.WHITE), BorderLayout.WEST);
        bar.add(Theme.label(booking.getAppointmentDate()
                .format(DateTimeFormatter.ofPattern("d MMM yyyy")) + " at " + booking.getAppointmentTime(),
                Theme.SMALL, new Color(0xD3, 0xE9, 0xE5)), BorderLayout.EAST);
        root.add(bar, BorderLayout.NORTH);
        root.add(new OrderDetailsPanel(booking), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setBackground(Theme.BG);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        RoundedButton close = RoundedButton.primary("Close");
        close.addActionListener(e -> dialog.dispose());
        footer.add(close);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(new Dimension(720, 600));
        dialog.setLocationRelativeTo(parent);
        dialog.getRootPane().registerKeyboardAction(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        JFrame frame = owner instanceof JFrame ? (JFrame) owner : null;
        Component previousGlass = null;
        if (frame != null) {
            previousGlass = frame.getGlassPane();
            frame.setGlassPane(dimPanel());
            frame.getGlassPane().setVisible(true);
        }
        dialog.setVisible(true);
        if (frame != null && previousGlass != null) {
            frame.setGlassPane(previousGlass);
            previousGlass.setVisible(false);
        }
    }

    private static JPanel dimPanel() {
        JPanel shade = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(31, 41, 51, 120));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        shade.setOpaque(false);
        return shade;
    }
}
