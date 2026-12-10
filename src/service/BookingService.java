package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import model.Booking;
import model.BookingStatus;
import model.Customer;
import model.Employee;
import model.Vehicle;
import model.WashPackage;
import repository.BookingRepository;
import repository.CustomerRepository;
import repository.EmployeeRepository;
import repository.PaymentRepository;
import repository.VehicleRepository;
import repository.WashPackageRepository;

/**
 * The booking rules: the cost, the status changes and the employee time clash check.
 * totalCost is calculated once, when the booking is created, and stored with it.
 */
public class BookingService {

    private final BookingRepository bookingRepository = new BookingRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();
    private final VehicleRepository vehicleRepository = new VehicleRepository();
    private final WashPackageRepository packageRepository = new WashPackageRepository();
    private final EmployeeRepository employeeRepository = new EmployeeRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();

    public void createBooking(Booking booking) {
        AuthService.requireLogin();
        if (booking == null) {
            throw new ValidationException("Nothing to save.");
        }
        if (booking.getCustomerId() == null || booking.getCustomerId().trim().isEmpty()
                || customerRepository.findById(booking.getCustomerId()) == null) {
            throw new ValidationException("Choose a customer for this booking.");
        }
        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId());
        if (vehicle == null) {
            throw new ValidationException("Choose the car for this booking.");
        }
        if (!vehicle.getOwnerId().equalsIgnoreCase(booking.getCustomerId())) {
            throw new ValidationException("The car " + vehicle.getPlateNumber()
                    + " belongs to another customer. Pick the right car for this customer.");
        }
        if (booking.getPackageIdList().isEmpty()) {
            throw new ValidationException("Choose at least one wash package.");
        }
        for (String packageId : booking.getPackageIdList()) {
            if (packageRepository.findById(packageId) == null) {
                throw new ValidationException("The package " + packageId + " does not exist.");
            }
        }
        if (booking.getAppointmentDate() == null) {
            throw new ValidationException("Choose the appointment date.");
        }
        if (booking.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new ValidationException("The appointment date cannot be in the past.");
        }
        int startMinutes = parseMinutes(booking.getAppointmentTime());

        if (booking.getEmployeeId() != null && !booking.getEmployeeId().trim().isEmpty()) {
            if (employeeRepository.findById(booking.getEmployeeId()) == null) {
                throw new ValidationException("The assigned employee does not exist.");
            }
            int duration = calculateTotalDuration(booking.getPackageIds());
            if (isEmployeeBusy(booking.getEmployeeId(), booking.getAppointmentDate(),
                    booking.getAppointmentTime(), duration, null)) {
                throw new ValidationException("That employee already has a booking that overlaps "
                        + booking.getAppointmentDate() + " at " + formatMinutes(startMinutes) + ".");
            }
        }

        booking.setTotalCost(calculateTotalCost(booking.getPackageIds()));
        booking.setStatus(BookingStatus.WAITING);
        if (booking.getId() == null || booking.getId().trim().isEmpty()) {
            booking.setId(bookingRepository.nextId("B", 3));
        }
        if (bookingRepository.existsById(booking.getId())) {
            throw new ValidationException("A booking with the id " + booking.getId() + " already exists.");
        }
        bookingRepository.insert(booking);
    }

    /** Cancelling is only possible while the service has not been completed. */
    public void cancelBooking(String id) {
        AuthService.requireLogin();
        Booking booking = requireBooking(id);
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new ValidationException("A completed booking cannot be cancelled.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ValidationException("This booking is already cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.update(booking);
    }

    /** Waiting -> In Progress -> Completed. Cancelled is allowed from Waiting or In Progress only. */
    public void updateStatus(String bookingId, BookingStatus status) {
        AuthService.requireLogin();
        Booking booking = requireBooking(bookingId);
        if (status == null) {
            throw new ValidationException("Choose the new status.");
        }
        BookingStatus current = booking.getStatus();
        if (current == BookingStatus.COMPLETED || current == BookingStatus.CANCELLED) {
            throw new ValidationException("A " + current.label().toLowerCase()
                    + " booking can no longer change.");
        }
        if (status == BookingStatus.WAITING) {
            throw new ValidationException("A booking cannot go back to Waiting.");
        }
        if (status == BookingStatus.IN_PROGRESS && current != BookingStatus.WAITING) {
            throw new ValidationException("A booking can start only when it is Waiting.");
        }
        if (status == BookingStatus.COMPLETED && current != BookingStatus.IN_PROGRESS) {
            throw new ValidationException("Start the service before completing it.");
        }
        booking.setStatus(status);
        bookingRepository.update(booking);
    }

    /** Sum of the prices of the chosen packages. */
    public double calculateTotalCost(String packageIds) {
        AuthService.requireLogin();
        double total = 0;
        for (String packageId : splitIds(packageIds)) {
            WashPackage pkg = packageRepository.findById(packageId);
            if (pkg == null) {
                throw new ValidationException("The package " + packageId + " does not exist.");
            }
            total += pkg.getPrice();
        }
        return total;
    }

    /** Sum of the expected durations of the chosen packages, in minutes. */
    public int calculateTotalDuration(String packageIds) {
        int total = 0;
        for (String packageId : splitIds(packageIds)) {
            WashPackage pkg = packageRepository.findById(packageId);
            if (pkg != null) {
                total += pkg.getDurationMinutes();
            }
        }
        return total;
    }

    public int getTotalDuration(Booking booking) {
        return calculateTotalDuration(booking.getPackageIds());
    }

    /** True when the employee already has a booking that overlaps that date and time. */
    public boolean isEmployeeBusy(String employeeId, LocalDate date, String time) {
        AuthService.requireLogin();
        int start = parseMinutes(time);
        for (Booking booking : bookingRepository.findByEmployee(employeeId)) {
            if (booking.getStatus() == BookingStatus.CANCELLED
                    || booking.getAppointmentDate() == null
                    || !booking.getAppointmentDate().equals(date)) {
                continue;
            }
            int bookingStart = parseMinutes(booking.getAppointmentTime());
            int bookingEnd = bookingStart + Math.max(calculateTotalDuration(booking.getPackageIds()), 1);
            if (start >= bookingStart && start < bookingEnd) {
                return true;
            }
        }
        return false;
    }

    /** Full overlap check: two slots clash when one starts before the other ends. */
    public boolean isEmployeeBusy(String employeeId, LocalDate date, String time, int durationMinutes,
            String ignoreBookingId) {
        AuthService.requireLogin();
        if (employeeId == null || employeeId.trim().isEmpty()) {
            return false;
        }
        int start = parseMinutes(time);
        int end = start + Math.max(durationMinutes, 1);
        for (Booking booking : bookingRepository.findByEmployee(employeeId)) {
            if (booking.getStatus() == BookingStatus.CANCELLED
                    || booking.getAppointmentDate() == null
                    || !booking.getAppointmentDate().equals(date)) {
                continue;
            }
            if (ignoreBookingId != null && booking.getId().equalsIgnoreCase(ignoreBookingId)) {
                continue;
            }
            int otherStart = parseMinutes(booking.getAppointmentTime());
            int otherEnd = otherStart + Math.max(calculateTotalDuration(booking.getPackageIds()), 1);
            if (start < otherEnd && otherStart < end) {
                return true;
            }
        }
        return false;
    }

    public List<Booking> getAllBookings() {
        AuthService.requireLogin();
        List<Booking> bookings = bookingRepository.loadAll();
        bookings.sort(Comparator.comparing(Booking::getAppointmentDate)
                .thenComparing(Booking::getAppointmentTime));
        return bookings;
    }

    public Booking findBookingById(String id) {
        AuthService.requireLogin();
        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByDate(LocalDate date) {
        AuthService.requireLogin();
        List<Booking> bookings = bookingRepository.findByDate(date);
        bookings.sort(Comparator.comparing(Booking::getAppointmentTime));
        return bookings;
    }

    /** A short text description of everything in the booking, used by the order details screen. */
    public String getBookingDetails(String bookingId) {
        AuthService.requireLogin();
        Booking booking = requireBooking(bookingId);
        StringBuilder text = new StringBuilder();
        text.append("Booking ").append(booking.getId()).append('\n');
        text.append("Customer: ").append(customerNameOf(booking)).append('\n');
        text.append("Vehicle: ").append(vehicleLabelOf(booking)).append('\n');
        text.append("Packages: ").append(packageNames(booking)).append('\n');
        text.append("Assigned employee: ").append(employeeNameOf(booking)).append('\n');
        text.append("Appointment: ").append(booking.getAppointmentDate()).append(" at ")
                .append(booking.getAppointmentTime()).append('\n');
        text.append("Expected duration: ").append(getTotalDuration(booking)).append(" minutes\n");
        text.append("Status: ").append(booking.getStatus().label()).append('\n');
        text.append("Total cost: ").append(String.format("%.2f", booking.getTotalCost())).append(" EGP\n");
        double paid = 0;
        for (model.Payment payment : paymentRepository.findByBooking(bookingId)) {
            paid += payment.getAmount();
        }
        text.append("Paid: ").append(String.format("%.2f", paid)).append(" EGP\n");
        text.append("Remaining: ").append(String.format("%.2f", booking.getTotalCost() - paid)).append(" EGP");
        return text.toString();
    }

    public List<WashPackage> getPackagesOf(Booking booking) {
        List<WashPackage> packages = new ArrayList<>();
        for (String packageId : booking.getPackageIdList()) {
            WashPackage pkg = packageRepository.findById(packageId);
            if (pkg != null) {
                packages.add(pkg);
            }
        }
        return packages;
    }

    public String packageNames(Booking booking) {
        List<String> names = new ArrayList<>();
        for (WashPackage pkg : getPackagesOf(booking)) {
            names.add(pkg.getName());
        }
        return names.isEmpty() ? "-" : String.join(", ", names);
    }

    public String customerNameOf(Booking booking) {
        Customer customer = customerRepository.findById(booking.getCustomerId());
        return customer == null ? booking.getCustomerId() : customer.getName();
    }

    public String vehicleLabelOf(Booking booking) {
        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId());
        return vehicle == null ? booking.getVehicleId()
                : vehicle.getPlateNumber() + " - " + vehicle.getModel();
    }

    public String employeeNameOf(Booking booking) {
        if (booking.getEmployeeId() == null || booking.getEmployeeId().trim().isEmpty()) {
            return "Not assigned yet";
        }
        Employee employee = employeeRepository.findById(booking.getEmployeeId());
        return employee == null ? booking.getEmployeeId() : employee.getName();
    }

    private Booking requireBooking(String id) {
        Booking booking = bookingRepository.findById(id);
        if (booking == null) {
            throw new ValidationException("Booking " + id + " was not found.");
        }
        return booking;
    }

    private List<String> splitIds(String packageIds) {
        List<String> ids = new ArrayList<>();
        if (packageIds == null) {
            return ids;
        }
        for (String part : packageIds.split(";")) {
            if (!part.trim().isEmpty()) {
                ids.add(part.trim());
            }
        }
        return ids;
    }

    private int parseMinutes(String time) {
        if (time == null || time.trim().isEmpty()) {
            throw new ValidationException("Choose the appointment time.");
        }
        try {
            String[] parts = time.trim().split(":");
            int hours = Integer.parseInt(parts[0].trim());
            int minutes = Integer.parseInt(parts[1].trim());
            if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
                throw new NumberFormatException("out of range");
            }
            return hours * 60 + minutes;
        } catch (RuntimeException e) {
            throw new ValidationException("The appointment time must look like 09:30.");
        }
    }

    private String formatMinutes(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }
}
