package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Booking;
import model.BookingStatus;
import model.Payment;
import model.WashPackage;
import repository.BookingRepository;
import repository.PaymentRepository;
import repository.WashPackageRepository;

/** The reports of the admin. Every method here needs the ADMIN role. */
public class ReportService {

    private final BookingRepository bookingRepository = new BookingRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final WashPackageRepository packageRepository = new WashPackageRepository();

    public List<Booking> getDailyBookings(LocalDate date) {
        AuthService.requireAdmin();
        List<Booking> bookings = bookingRepository.findByDate(date);
        bookings.sort(Comparator.comparing(Booking::getAppointmentTime));
        return bookings;
    }

    public List<Booking> getCompletedServices(LocalDate from, LocalDate to) {
        AuthService.requireAdmin();
        checkRange(from, to);
        List<Booking> completed = new ArrayList<>();
        for (Booking booking : bookingRepository.loadAll()) {
            if (booking.getStatus() == BookingStatus.COMPLETED
                    && !booking.getAppointmentDate().isBefore(from)
                    && !booking.getAppointmentDate().isAfter(to)) {
                completed.add(booking);
            }
        }
        completed.sort(Comparator.comparing(Booking::getAppointmentDate)
                .thenComparing(Booking::getAppointmentTime));
        return completed;
    }

    /** A short text summary of the money side of the given range. */
    public String getRevenueSummary(LocalDate from, LocalDate to) {
        AuthService.requireAdmin();
        checkRange(from, to);
        StringBuilder summary = new StringBuilder();
        summary.append("Bookings in range : ").append(bookingsInRange(from, to)).append('\n');
        summary.append("Completed services: ").append(getCompletedServices(from, to).size()).append('\n');
        summary.append("Billed            : ").append(String.format("%.2f", getBilledTotal(from, to))).append(" EGP\n");
        summary.append("Collected         : ").append(String.format("%.2f", getCollectedTotal(from, to))).append(" EGP\n");
        summary.append("Outstanding       : ").append(String.format("%.2f", getOutstandingTotal(from, to))).append(" EGP");
        return summary.toString();
    }

    public double getBilledTotal(LocalDate from, LocalDate to) {
        AuthService.requireAdmin();
        double total = 0;
        for (Booking booking : bookingRepository.loadAll()) {
            if (booking.getStatus() != BookingStatus.CANCELLED
                    && !booking.getAppointmentDate().isBefore(from)
                    && !booking.getAppointmentDate().isAfter(to)) {
                total += booking.getTotalCost();
            }
        }
        return total;
    }

    public double getCollectedTotal(LocalDate from, LocalDate to) {
        AuthService.requireAdmin();
        double total = 0;
        for (Payment payment : paymentRepository.loadAll()) {
            if (!payment.getPaymentDate().isBefore(from) && !payment.getPaymentDate().isAfter(to)) {
                total += payment.getAmount();
            }
        }
        return total;
    }

    public double getOutstandingTotal(LocalDate from, LocalDate to) {
        AuthService.requireAdmin();
        double outstanding = 0;
        for (Booking booking : bookingRepository.loadAll()) {
            if (booking.getStatus() == BookingStatus.CANCELLED
                    || booking.getAppointmentDate().isBefore(from)
                    || booking.getAppointmentDate().isAfter(to)) {
                continue;
            }
            double paid = 0;
            for (Payment payment : paymentRepository.findByBooking(booking.getId())) {
                paid += payment.getAmount();
            }
            outstanding += booking.getTotalCost() - paid;
        }
        return outstanding;
    }

    /** How many times each package was booked, the most requested first. */
    public Map<String, Integer> getMostRequestedPackages() {
        AuthService.requireAdmin();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Booking booking : bookingRepository.loadAll()) {
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                continue;
            }
            for (String packageId : booking.getPackageIdList()) {
                WashPackage pkg = packageRepository.findById(packageId);
                String name = pkg == null ? packageId : pkg.getName();
                counts.put(name, counts.getOrDefault(name, 0) + 1);
            }
        }
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        Map<String, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : entries) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }

    public int bookingsInRange(LocalDate from, LocalDate to) {
        int count = 0;
        for (Booking booking : bookingRepository.loadAll()) {
            if (!booking.getAppointmentDate().isBefore(from) && !booking.getAppointmentDate().isAfter(to)) {
                count++;
            }
        }
        return count;
    }

    private void checkRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ValidationException("Choose the from and to dates.");
        }
        if (from.isAfter(to)) {
            throw new ValidationException("The from date must be before the to date.");
        }
    }
}
