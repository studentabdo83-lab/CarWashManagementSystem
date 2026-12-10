package repository;

import model.Vehicle;

/** Reads and writes data/vehicles.txt (id|plateNumber|model|color|ownerId). */
public class VehicleRepository extends TextRepository<Vehicle> {

    public VehicleRepository() {
        super("vehicles.txt");
    }

    @Override
    protected Vehicle fromLine(String line) {
        String[] f = fields(line);
        return new Vehicle(value(f, 0), value(f, 1), value(f, 2), value(f, 3), value(f, 4));
    }

    @Override
    protected String toLine(Vehicle vehicle) {
        return String.join("|", vehicle.getId(), vehicle.getPlateNumber(), vehicle.getModel(),
                vehicle.getColor(), vehicle.getOwnerId());
    }

    @Override
    protected String getIdOf(Vehicle vehicle) {
        return vehicle.getId();
    }

    public Vehicle findByPlateNumber(String plateNumber) {
        if (plateNumber == null) {
            return null;
        }
        for (Vehicle vehicle : loadAll()) {
            if (vehicle.getPlateNumber().equalsIgnoreCase(plateNumber.trim())) {
                return vehicle;
            }
        }
        return null;
    }
}
