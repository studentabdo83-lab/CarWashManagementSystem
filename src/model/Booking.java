package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A service booking: one customer brings one vehicle for one or more packages
 * at a given date and time. totalCost is frozen here when the booking is created,
 * so changing a package price later never changes an old booking.
 */
public class Booking {

    private String id;
    private String customerId;
    private String vehicleId;
    private String packageIds;
    private String employeeId;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private BookingStatus status;
    private double totalCost;

    public Booking() {
        this.status = BookingStatus.WAITING;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getPackageIds() {
        return packageIds;
    }

    public void setPackageIds(String packageIds) {
        this.packageIds = packageIds;
    }

    /** The chosen package ids as a list, for example P001;P003 becomes [P001, P003]. */
    public List<String> getPackageIdList() {
        List<String> ids = new ArrayList<>();
        if (packageIds == null || packageIds.trim().isEmpty()) {
            return ids;
        }
        for (String part : packageIds.split(";")) {
            String id = part.trim();
            if (!id.isEmpty()) {
                ids.add(id);
            }
        }
        return ids;
    }

    public void setPackageIdList(List<String> ids) {
        this.packageIds = String.join(";", ids);
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }
}
