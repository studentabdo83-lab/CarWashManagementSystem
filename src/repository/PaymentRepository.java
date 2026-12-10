package repository;

import java.util.ArrayList;
import java.util.List;

import model.Payment;

/** Reads and writes data/payments.txt (id|bookingId|amount|paymentDate|receiptNumber). */
public class PaymentRepository extends TextRepository<Payment> {

    public PaymentRepository() {
        super("payments.txt");
    }

    @Override
    protected Payment fromLine(String line) {
        String[] f = fields(line);
        Payment payment = new Payment();
        payment.setId(value(f, 0));
        payment.setBookingId(value(f, 1));
        payment.setAmount(money(f, 2));
        payment.setPaymentDate(java.time.LocalDate.parse(value(f, 3).trim()));
        payment.setReceiptNumber(value(f, 4));
        return payment;
    }

    @Override
    protected String toLine(Payment payment) {
        return String.join("|", payment.getId(), payment.getBookingId(), String.valueOf(payment.getAmount()),
                payment.getPaymentDate().toString(), payment.getReceiptNumber());
    }

    @Override
    protected String getIdOf(Payment payment) {
        return payment.getId();
    }

    public List<Payment> findByBooking(String bookingId) {
        List<Payment> found = new ArrayList<>();
        for (Payment payment : loadAll()) {
            if (payment.getBookingId().equalsIgnoreCase(bookingId)) {
                found.add(payment);
            }
        }
        return found;
    }
}
