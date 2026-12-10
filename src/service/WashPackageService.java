package service;

import java.util.List;

import model.WashPackage;
import repository.BookingRepository;
import repository.WashPackageRepository;

/** Managing the wash packages. Only an admin may change them. */
public class WashPackageService {

    private final WashPackageRepository packageRepository = new WashPackageRepository();
    private final BookingRepository bookingRepository = new BookingRepository();

    public void addPackage(WashPackage pkg) {
        AuthService.requireAdmin();
        validate(pkg);
        if (packageRepository.existsById(pkg.getId())) {
            throw new ValidationException("A package with the id " + pkg.getId() + " already exists.");
        }
        packageRepository.insert(pkg);
    }

    public void updatePackage(WashPackage pkg) {
        AuthService.requireAdmin();
        if (packageRepository.findById(pkg.getId()) == null) {
            throw new ValidationException("Package " + pkg.getId() + " was not found.");
        }
        validate(pkg);
        packageRepository.update(pkg);
    }

    public void deletePackage(String id) {
        AuthService.requireAdmin();
        if (packageRepository.findById(id) == null) {
            throw new ValidationException("Package " + id + " was not found.");
        }
        if (bookingRepository.isPackageUsed(id)) {
            throw new ValidationException("This package is used in a booking, so it cannot be deleted.");
        }
        packageRepository.deleteById(id);
    }

    public List<WashPackage> getAllPackages() {
        AuthService.requireLogin();
        return packageRepository.loadAll();
    }

    public WashPackage findPackageById(String id) {
        AuthService.requireLogin();
        return packageRepository.findById(id);
    }

    private void validate(WashPackage pkg) {
        if (pkg.getId() == null || pkg.getId().trim().isEmpty()) {
            throw new ValidationException("The package id is required.");
        }
        if (pkg.getName() == null || pkg.getName().trim().isEmpty()) {
            throw new ValidationException("The package name is required.");
        }
        if (pkg.getPrice() <= 0) {
            throw new ValidationException("The price must be greater than zero.");
        }
        if (pkg.getDurationMinutes() <= 0) {
            throw new ValidationException("The duration must be greater than zero minutes.");
        }
    }

    /** The next free package id, for example P005. */
    public String nextPackageId() {
        AuthService.requireAdmin();
        return packageRepository.nextId("P", 3);
    }
}
