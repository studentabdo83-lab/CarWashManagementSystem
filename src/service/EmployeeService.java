package service;

import java.util.List;

import model.Booking;
import model.Employee;
import repository.BookingRepository;
import repository.EmployeeRepository;
import repository.UserRepository;

/** Employee records and assigning an employee to a booking. */
public class EmployeeService {

    private final EmployeeRepository employeeRepository = new EmployeeRepository();
    private final UserRepository userRepository = new UserRepository();
    private final BookingRepository bookingRepository = new BookingRepository();
    private final BookingService bookingService = new BookingService();

    public void addEmployee(Employee employee) {
        AuthService.requireAdmin();
        validate(employee);
        if (employeeRepository.existsById(employee.getId())) {
            throw new ValidationException("An employee with the id " + employee.getId() + " already exists.");
        }
        if (employeeRepository.findByUserId(employee.getUserId()) != null) {
            throw new ValidationException("That login account is already linked to another employee.");
        }
        employeeRepository.insert(employee);
    }

    public void updateEmployee(Employee employee) {
        AuthService.requireAdmin();
        if (employeeRepository.findById(employee.getId()) == null) {
            throw new ValidationException("Employee " + employee.getId() + " was not found.");
        }
        validate(employee);
        Employee linked = employeeRepository.findByUserId(employee.getUserId());
        if (linked != null && !linked.getId().equalsIgnoreCase(employee.getId())) {
            throw new ValidationException("That login account is already linked to another employee.");
        }
        employeeRepository.update(employee);
    }

    public void deleteEmployee(String id) {
        AuthService.requireAdmin();
        if (employeeRepository.findById(id) == null) {
            throw new ValidationException("Employee " + id + " was not found.");
        }
        if (!bookingRepository.findByEmployee(id).isEmpty()) {
            throw new ValidationException("This employee is assigned to a booking, so the record cannot be deleted.");
        }
        employeeRepository.deleteById(id);
    }

    public List<Employee> getAllEmployees() {
        AuthService.requireLogin();
        return employeeRepository.loadAll();
    }

    public Employee findEmployeeById(String id) {
        AuthService.requireLogin();
        return employeeRepository.findById(id);
    }

    /** The employee record of the signed in account, or null when the account has none. */
    public Employee findEmployeeOfCurrentUser() {
        AuthService.requireLogin();
        return employeeRepository.findByUserId(AuthService.getCurrentUser().getId());
    }

    /** Give a booking to another employee, checking that the employee is free at that time. */
    public void assignEmployeeToBooking(String employeeId, String bookingId) {
        AuthService.requireLogin();
        Employee employee = employeeRepository.findById(employeeId);
        if (employee == null) {
            throw new ValidationException("Choose an employee first.");
        }
        Booking booking = bookingRepository.findById(bookingId);
        if (booking == null) {
            throw new ValidationException("Booking " + bookingId + " was not found.");
        }
        if (booking.getStatus() == model.BookingStatus.COMPLETED
                || booking.getStatus() == model.BookingStatus.CANCELLED) {
            throw new ValidationException("A " + booking.getStatus().label().toLowerCase()
                    + " booking can no longer be changed.");
        }
        if (bookingService.isEmployeeBusy(employeeId, booking.getAppointmentDate(),
                booking.getAppointmentTime(), bookingService.getTotalDuration(booking), booking.getId())) {
            throw new ValidationException(employee.getName()
                    + " already has a booking that overlaps " + booking.getAppointmentDate()
                    + " at " + booking.getAppointmentTime() + ".");
        }
        booking.setEmployeeId(employeeId);
        bookingRepository.update(booking);
    }

    private void validate(Employee employee) {
        if (employee.getId() == null || employee.getId().trim().isEmpty()) {
            throw new ValidationException("The employee id is required.");
        }
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            throw new ValidationException("The employee name is required.");
        }
        if (employee.getPhone() == null || employee.getPhone().trim().isEmpty()) {
            throw new ValidationException("The employee phone is required.");
        }
        if (employee.getUserId() == null || employee.getUserId().trim().isEmpty()) {
            throw new ValidationException("Choose the login account of this employee.");
        }
        if (userRepository.findById(employee.getUserId()) == null) {
            throw new ValidationException("The login account " + employee.getUserId() + " does not exist.");
        }
    }

    /** The next free employee id, for example E003. */
    public String nextEmployeeId() {
        AuthService.requireAdmin();
        return employeeRepository.nextId("E", 3);
    }
}
