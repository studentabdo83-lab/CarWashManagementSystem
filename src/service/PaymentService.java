package service;

import java.time.LocalDate;
import java.util.List;

import model.Booking;
import model.BookingStatus;
import model.Customer;
import model.Payment;
import model.Vehicle;
import model.WashPackage;
import repository.BookingRepository;
import repository.CustomerRepository;
import repository.PaymentRepository;
import repository.VehicleRepository;
import repository.WashPackageRepository;

/** Recording the payments of a booking, the remaining amount and the printed receipt. */
public class PaymentService {

    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final BookingRepository bookingRepository = new BookingRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();
    private final VehicleRepository vehicleRepository = new VehicleRepository();
    private final WashPackageRepository packageRepository = new WashPackageRepository();

    public void recordPayment(Payment payment) {
        AuthService.requireLogin();
        if (payment == null) {
            throw new ValidationException("Nothing to save.");
        }
        Booking booking = bookingRepository.findById(payment.getBookingId());
        if (booking == null) {
            throw new ValidationException("Choose the booking this payment is for.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ValidationException("A cancelled booking cannot take a payment.");
        }
        if (payment.getAmount() <= 0) {
            throw new ValidationException("The payment amount must be greater than zero.");
        }
        double alreadyPaid = getTotalPaid(booking.getId());
        double remaining = booking.getTotalCost() - alreadyPaid;
        if (payment.getAmount() > remaining + 0.001) {
            throw new ValidationException("The payment is more than the remaining amount of "
                    + String.format("%.2f", remaining) + " EGP.");
        }
        if (payment.getId() == null || payment.getId().trim().isEmpty()) {
            payment.setId(paymentRepository.nextId("PAY", 3));
        }
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDate.now());
        }
        if (payment.getReceiptNumber() == null || payment.getReceiptNumber().trim().isEmpty()) {
            payment.setReceiptNumber("RCPT-" + payment.getId());
        }
        paymentRepository.insert(payment);
    }

    public List<Payment> getPaymentsByBooking(String bookingId) {
        AuthService.requireLogin();
        return paymentRepository.findByBooking(bookingId);
    }

    public double getTotalPaid(String bookingId) {
        double paid = 0;
        for (Payment payment : paymentRepository.findByBooking(bookingId)) {
            paid += payment.getAmount();
        }
        return paid;
    }

    public double getRemainingAmount(String bookingId) {
        AuthService.requireLogin();
        Booking booking = bookingRepository.findById(bookingId);
        if (booking == null) {
            throw new ValidationException("Booking " + bookingId + " was not found.");
        }
        return booking.getTotalCost() - getTotalPaid(bookingId);
    }

    /** The text receipt of one payment, ready to print or save. */
    public String generateReceipt(String paymentId) {
        AuthService.requireLogin();
        Payment payment = paymentRepository.findById(paymentId);
        if (payment == null) {
            throw new ValidationException("Payment " + paymentId + " was not found.");
        }
        Booking booking = bookingRepository.findById(payment.getBookingId());
        if (booking == null) {
            throw new ValidationException("The booking of this payment was not found.");
        }
        Customer customer = customerRepository.findById(booking.getCustomerId());
        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId());
        StringBuilder packages = new StringBuilder();
        for (String packageId : booking.getPackageIdList()) {
            WashPackage pkg = packageRepository.findById(packageId);
            if (pkg != null) {
                if (packages.length() > 0) {
                    packages.append(", ");
                }
                packages.append(pkg.getName());
            }
        }
        double paidNow = payment.getAmount();
        double paidTotal = getTotalPaid(booking.getId());
        double remaining = booking.getTotalCost() - paidTotal;

        StringBuilder receipt = new StringBuilder();
        receipt.append("============================================\n");
        receipt.append("             SPARKLEWASH CAR WASH\n");
        receipt.append("               PAYMENT RECEIPT\n");
        receipt.append("============================================\n");
        receipt.append("Receipt no : ").append(payment.getReceiptNumber()).append('\n');
        receipt.append("Date       : ").append(payment.getPaymentDate()).append('\n');
        receipt.append("Booking    : ").append(booking.getId()).append('\n');
        receipt.append("--------------------------------------------\n");
        receipt.append("Customer   : ").append(customer == null ? booking.getCustomerId() : customer.getName()).append('\n');
        receipt.append("Vehicle    : ").append(vehicle == null ? booking.getVehicleId()
                : vehicle.getPlateNumber() + " - " + vehicle.getModel()).append('\n');
        receipt.append("Packages   : ").append(packages.length() == 0 ? "-" : packages.toString()).append('\n');
        receipt.append("--------------------------------------------\n");
        receipt.append("Total cost : ").append(String.format("%10.2f", booking.getTotalCost())).append(" EGP\n");
        receipt.append("Paid now   : ").append(String.format("%10.2f", paidNow)).append(" EGP\n");
        receipt.append("Total paid : ").append(String.format("%10.2f", paidTotal)).append(" EGP\n");
        receipt.append("Remaining  : ").append(String.format("%10.2f", remaining)).append(" EGP\n");
        receipt.append("--------------------------------------------\n");
        receipt.append("     Thank you, and see you next time!\n");
        receipt.append("============================================\n");
        return receipt.toString();
    }
}
