package service;

import java.util.ArrayList;
import java.util.List;

import model.Customer;
import repository.BookingRepository;
import repository.CustomerRepository;
import repository.VehicleRepository;

/** Registering and looking up customers. Employees and admins may both use it. */
public class CustomerService {

    private final CustomerRepository customerRepository = new CustomerRepository();
    private final VehicleRepository vehicleRepository = new VehicleRepository();
    private final BookingRepository bookingRepository = new BookingRepository();

    public void addCustomer(Customer customer) {
        AuthService.requireLogin();
        validate(customer);
        if (customerRepository.existsById(customer.getId())) {
            throw new ValidationException("A customer with the id " + customer.getId() + " already exists.");
        }
        customerRepository.insert(customer);
    }

    public void updateCustomer(Customer customer) {
        AuthService.requireLogin();
        if (customerRepository.findById(customer.getId()) == null) {
            throw new ValidationException("Customer " + customer.getId() + " was not found.");
        }
        validate(customer);
        customerRepository.update(customer);
    }

    /** A customer who still has vehicles or bookings cannot be deleted. */
    public void deleteCustomer(String id) {
        AuthService.requireLogin();
        if (customerRepository.findById(id) == null) {
            throw new ValidationException("Customer " + id + " was not found.");
        }
        if (!vehicleRepository.loadAll().isEmpty()) {
            for (model.Vehicle vehicle : vehicleRepository.loadAll()) {
                if (vehicle.getOwnerId().equalsIgnoreCase(id)) {
                    throw new ValidationException("This customer still owns vehicle "
                            + vehicle.getPlateNumber() + ", so the record cannot be deleted.");
                }
            }
        }
        if (!bookingRepository.findByCustomer(id).isEmpty()) {
            throw new ValidationException("This customer has bookings, so the record cannot be deleted.");
        }
        customerRepository.deleteById(id);
    }

    public List<Customer> getAllCustomers() {
        AuthService.requireLogin();
        return customerRepository.loadAll();
    }

    public Customer findCustomerById(String id) {
        AuthService.requireLogin();
        return customerRepository.findById(id);
    }

    public List<Customer> searchCustomers(String keyword) {
        AuthService.requireLogin();
        List<Customer> found = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return customerRepository.loadAll();
        }
        String key = keyword.trim().toLowerCase();
        for (Customer customer : customerRepository.loadAll()) {
            if (customer.getId().toLowerCase().contains(key)
                    || customer.getName().toLowerCase().contains(key)
                    || customer.getPhone().toLowerCase().contains(key)) {
                found.add(customer);
            }
        }
        return found;
    }

    private void validate(Customer customer) {
        if (customer.getId() == null || customer.getId().trim().isEmpty()) {
            throw new ValidationException("The customer id is required.");
        }
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            throw new ValidationException("The customer name is required.");
        }
        if (customer.getPhone() == null || customer.getPhone().trim().isEmpty()) {
            throw new ValidationException("The customer phone is required.");
        }
    }

    /** The next free customer id, for example C004. */
    public String nextCustomerId() {
        AuthService.requireLogin();
        return customerRepository.nextId("C", 3);
    }
}
