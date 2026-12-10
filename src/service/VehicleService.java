package service;

import java.util.ArrayList;
import java.util.List;

import model.Vehicle;
import repository.BookingRepository;
import repository.CustomerRepository;
import repository.VehicleRepository;

/** Registering the cars of the customers. */
public class VehicleService {

    private final VehicleRepository vehicleRepository = new VehicleRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();
    private final BookingRepository bookingRepository = new BookingRepository();

    public void addVehicle(Vehicle vehicle) {
        AuthService.requireLogin();
        validate(vehicle);
        if (vehicleRepository.existsById(vehicle.getId())) {
            throw new ValidationException("A vehicle with the id " + vehicle.getId() + " already exists.");
        }
        if (vehicleRepository.findByPlateNumber(vehicle.getPlateNumber()) != null) {
            throw new ValidationException("The plate number " + vehicle.getPlateNumber()
                    + " is already registered to another vehicle.");
        }
        vehicleRepository.insert(vehicle);
    }

    public void updateVehicle(Vehicle vehicle) {
        AuthService.requireLogin();
        if (vehicleRepository.findById(vehicle.getId()) == null) {
            throw new ValidationException("Vehicle " + vehicle.getId() + " was not found.");
        }
        validate(vehicle);
        Vehicle samePlate = vehicleRepository.findByPlateNumber(vehicle.getPlateNumber());
        if (samePlate != null && !samePlate.getId().equalsIgnoreCase(vehicle.getId())) {
            throw new ValidationException("The plate number " + vehicle.getPlateNumber()
                    + " is already registered to another vehicle.");
        }
        vehicleRepository.update(vehicle);
    }

    public void deleteVehicle(String id) {
        AuthService.requireLogin();
        if (vehicleRepository.findById(id) == null) {
            throw new ValidationException("Vehicle " + id + " was not found.");
        }
        if (!bookingRepository.findByVehicle(id).isEmpty()) {
            throw new ValidationException("This vehicle has bookings, so the record cannot be deleted.");
        }
        vehicleRepository.deleteById(id);
    }

    public List<Vehicle> getAllVehicles() {
        AuthService.requireLogin();
        return vehicleRepository.loadAll();
    }

    public List<Vehicle> getVehiclesByOwner(String customerId) {
        AuthService.requireLogin();
        List<Vehicle> vehicles = new ArrayList<>();
        for (Vehicle vehicle : vehicleRepository.loadAll()) {
            if (vehicle.getOwnerId().equalsIgnoreCase(customerId)) {
                vehicles.add(vehicle);
            }
        }
        return vehicles;
    }

    public Vehicle findByPlate(String plateNumber) {
        AuthService.requireLogin();
        return vehicleRepository.findByPlateNumber(plateNumber);
    }

    private void validate(Vehicle vehicle) {
        if (vehicle.getId() == null || vehicle.getId().trim().isEmpty()) {
            throw new ValidationException("The vehicle id is required.");
        }
        if (vehicle.getPlateNumber() == null || vehicle.getPlateNumber().trim().isEmpty()) {
            throw new ValidationException("The plate number is required.");
        }
        if (vehicle.getModel() == null || vehicle.getModel().trim().isEmpty()) {
            throw new ValidationException("The car model is required.");
        }
        if (vehicle.getOwnerId() == null || vehicle.getOwnerId().trim().isEmpty()) {
            throw new ValidationException("Choose the customer who owns this car.");
        }
        if (customerRepository.findById(vehicle.getOwnerId()) == null) {
            throw new ValidationException("The owner " + vehicle.getOwnerId() + " does not exist.");
        }
    }

    /** The next free vehicle id, for example V005. */
    public String nextVehicleId() {
        AuthService.requireLogin();
        return vehicleRepository.nextId("V", 3);
    }
}
