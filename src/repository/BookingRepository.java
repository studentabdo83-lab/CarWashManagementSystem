package repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Booking;
import model.BookingStatus;

/**
 * Reads and writes data/bookings.txt
 * (id|customerId|vehicleId|packageIds|employeeId|appointmentDate|appointmentTime|status|totalCost).
 */
public class BookingRepository extends TextRepository<Booking> {

    public BookingRepository() {
        super("bookings.txt");
    }

    @Override
    protected Booking fromLine(String line) {
        String[] f = fields(line);
        Booking booking = new Booking();
        booking.setId(value(f, 0));
        booking.setCustomerId(value(f, 1));
        booking.setVehicleId(value(f, 2));
        booking.setPackageIds(value(f, 3));
        booking.setEmployeeId(value(f, 4));
        booking.setAppointmentDate(LocalDate.parse(value(f, 5).trim()));
        booking.setAppointmentTime(value(f, 6));
        booking.setStatus(BookingStatus.valueOf(value(f, 7).trim()));
        booking.setTotalCost(money(f, 8));
        return booking;
    }

    @Override
    protected String toLine(Booking booking) {
        return String.join("|", booking.getId(), booking.getCustomerId(), booking.getVehicleId(),
                booking.getPackageIds(), booking.getEmployeeId() == null ? "" : booking.getEmployeeId(),
                booking.getAppointmentDate().toString(), booking.getAppointmentTime(),
                booking.getStatus().name(), String.valueOf(booking.getTotalCost()));
    }

    @Override
    protected String getIdOf(Booking booking) {
        return booking.getId();
    }

    public List<Booking> findByDate(LocalDate date) {
        List<Booking> found = new ArrayList<>();
        for (Booking booking : loadAll()) {
            if (booking.getAppointmentDate() != null && booking.getAppointmentDate().equals(date)) {
                found.add(booking);
            }
        }
        return found;
    }

    public List<Booking> findByCustomer(String customerId) {
        List<Booking> found = new ArrayList<>();
        for (Booking booking : loadAll()) {
            if (booking.getCustomerId().equalsIgnoreCase(customerId)) {
                found.add(booking);
            }
        }
        return found;
    }

    public List<Booking> findByVehicle(String vehicleId) {
        List<Booking> found = new ArrayList<>();
        for (Booking booking : loadAll()) {
            if (booking.getVehicleId().equalsIgnoreCase(vehicleId)) {
                found.add(booking);
            }
        }
        return found;
    }

    public List<Booking> findByEmployee(String employeeId) {
        List<Booking> found = new ArrayList<>();
        for (Booking booking : loadAll()) {
            if (booking.getEmployeeId() != null && booking.getEmployeeId().equalsIgnoreCase(employeeId)) {
                found.add(booking);
            }
        }
        return found;
    }

    public boolean isPackageUsed(String packageId) {
        for (Booking booking : loadAll()) {
            if (booking.getPackageIdList().contains(packageId)) {
                return true;
            }
        }
        return false;
    }
}
