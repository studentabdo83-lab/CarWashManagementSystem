package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Booking;
import model.BookingStatus;
import model.Payment;
import repository.BookingRepository;
import repository.PaymentRepository;

/**
 * Fills the system with a small demo week the first time it is opened, so the
 * dashboard and the reports already show real numbers. It only runs when
 * bookings.txt has no bookings, so it never touches data the team created.
 */
public class DemoDataService {

    private DemoDataService() {
    }

    public static void seedIfEmpty() {
        BookingRepository bookingRepository = new BookingRepository();
        if (!bookingRepository.loadAll().isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();
        List<Booking> bookings = new ArrayList<>();
        bookings.add(booking("B001", "C001", "V001", "P001;P002", "E001", today, "09:00", BookingStatus.COMPLETED, 250));
        bookings.add(booking("B002", "C002", "V003", "P003", "E002", today, "11:30", BookingStatus.IN_PROGRESS, 400));
        bookings.add(booking("B003", "C003", "V004", "P001", "E001", today, "14:00", BookingStatus.WAITING, 100));
        bookings.add(booking("B004", "C001", "V002", "P002", "E002", today.minusDays(1), "10:00", BookingStatus.COMPLETED, 150));
        bookings.add(booking("B005", "C002", "V003", "P001;P004", "E001", today.minusDays(2), "13:00", BookingStatus.COMPLETED, 300));
        bookings.add(booking("B006", "C003", "V004", "P003", "E002", today.plusDays(1), "09:30", BookingStatus.WAITING, 400));
        bookings.add(booking("B007", "C001", "V001", "P001", "E001", today, "16:00", BookingStatus.WAITING, 100));
        bookingRepository.saveAll(bookings);

        PaymentRepository paymentRepository = new PaymentRepository();
        if (!paymentRepository.loadAll().isEmpty()) {
            return;
        }
        List<Payment> payments = new ArrayList<>();
        payments.add(payment("PAY001", "B001", 100, today));
        payments.add(payment("PAY002", "B001", 150, today));
        payments.add(payment("PAY003", "B002", 200, today));
        payments.add(payment("PAY004", "B003", 50, today));
        payments.add(payment("PAY005", "B004", 150, today.minusDays(1)));
        payments.add(payment("PAY006", "B005", 300, today.minusDays(2)));
        paymentRepository.saveAll(payments);
    }

    private static Booking booking(String id, String customerId, String vehicleId, String packageIds,
            String employeeId, LocalDate date, String time, BookingStatus status, double totalCost) {
        Booking booking = new Booking();
        booking.setId(id);
        booking.setCustomerId(customerId);
        booking.setVehicleId(vehicleId);
        booking.setPackageIds(packageIds);
        booking.setEmployeeId(employeeId);
        booking.setAppointmentDate(date);
        booking.setAppointmentTime(time);
        booking.setStatus(status);
        booking.setTotalCost(totalCost);
        return booking;
    }

    private static Payment payment(String id, String bookingId, double amount, LocalDate date) {
        Payment payment = new Payment();
        payment.setId(id);
        payment.setBookingId(bookingId);
        payment.setAmount(amount);
        payment.setPaymentDate(date);
        payment.setReceiptNumber("RCPT-" + id);
        return payment;
    }
}
