package service;

import java.util.ArrayList;
import java.util.List;

import model.Role;
import model.User;
import repository.EmployeeRepository;
import repository.UserRepository;

/** Managing the login accounts. Only an admin may add, change or remove accounts. */
public class UserService {

    private final UserRepository userRepository = new UserRepository();
    private final EmployeeRepository employeeRepository = new EmployeeRepository();

    public void addUser(User user) {
        AuthService.requireAdmin();
        validate(user);
        if (userRepository.existsById(user.getId())) {
            throw new ValidationException("A user with the id " + user.getId() + " already exists.");
        }
        if (userRepository.findByUsername(user.getUsername()) != null) {
            throw new ValidationException("The username " + user.getUsername() + " is already taken.");
        }
        userRepository.insert(user);
    }

    public void updateUser(User user) {
        AuthService.requireAdmin();
        User existing = userRepository.findById(user.getId());
        if (existing == null) {
            throw new ValidationException("User " + user.getId() + " was not found.");
        }
        validate(user);
        User sameUsername = userRepository.findByUsername(user.getUsername());
        if (sameUsername != null && !sameUsername.getId().equalsIgnoreCase(user.getId())) {
            throw new ValidationException("The username " + user.getUsername() + " is already taken.");
        }
        userRepository.update(user);
        AuthService.refreshCurrentUser();
    }

    public void deleteUser(String id) {
        AuthService.requireAdmin();
        User user = userRepository.findById(id);
        if (user == null) {
            throw new ValidationException("User " + id + " was not found.");
        }
        if (AuthService.getCurrentUser() != null && AuthService.getCurrentUser().getId().equalsIgnoreCase(id)) {
            throw new ValidationException("You cannot delete the account you are signed in with.");
        }
        if (employeeRepository.findByUserId(id) != null) {
            throw new ValidationException("This account is linked to an employee record. Delete the employee first.");
        }
        if (user.getRole() == Role.ADMIN && countAdmins() <= 1) {
            throw new ValidationException("At least one admin account must stay in the system.");
        }
        userRepository.deleteById(id);
    }

    public List<User> getAllUsers() {
        AuthService.requireLogin();
        return userRepository.loadAll();
    }

    public User findUserById(String id) {
        AuthService.requireLogin();
        return userRepository.findById(id);
    }

    public List<User> searchUsers(String keyword) {
        AuthService.requireLogin();
        List<User> found = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return userRepository.loadAll();
        }
        String key = keyword.trim().toLowerCase();
        for (User user : userRepository.loadAll()) {
            if (user.getId().toLowerCase().contains(key)
                    || user.getName().toLowerCase().contains(key)
                    || user.getUsername().toLowerCase().contains(key)) {
                found.add(user);
            }
        }
        return found;
    }

    /** The signed in user may change their own name or password from the profile page. */
    public void updateOwnProfile(String name, String oldPassword, String newPassword, String confirmPassword) {
        AuthService.requireLogin();
        User current = userRepository.findById(AuthService.getCurrentUser().getId());
        if (current == null) {
            throw new ValidationException("Your account was not found.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Your name cannot be empty.");
        }
        boolean wantsNewPassword = newPassword != null && !newPassword.isEmpty();
        if (wantsNewPassword) {
            if (!current.getPassword().equals(oldPassword)) {
                throw new ValidationException("The current password is not correct.");
            }
            if (newPassword.length() < 4) {
                throw new ValidationException("The new password must be at least 4 characters.");
            }
            if (!newPassword.equals(confirmPassword)) {
                throw new ValidationException("The new password and its confirmation do not match.");
            }
            current.setPassword(newPassword);
        }
        current.setName(name.trim());
        userRepository.update(current);
        AuthService.refreshCurrentUser();
    }

    private int countAdmins() {
        int admins = 0;
        for (User user : userRepository.loadAll()) {
            if (user.getRole() == Role.ADMIN) {
                admins++;
            }
        }
        return admins;
    }

    private void validate(User user) {
        if (user.getId() == null || user.getId().trim().isEmpty()) {
            throw new ValidationException("The user id is required.");
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new ValidationException("The name is required.");
        }
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new ValidationException("The username is required.");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new ValidationException("The password is required.");
        }
        if (user.getRole() == null) {
            throw new ValidationException("The role is required.");
        }
    }

    /** The next free user id, for example U004. */
    public String nextUserId() {
        AuthService.requireAdmin();
        return userRepository.nextId("U", 3);
    }
}
