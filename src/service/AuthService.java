package service;

import model.Role;
import model.User;
import repository.UserRepository;

/**
 * Keeps the user who is signed in and answers the permission questions.
 * The service layer uses it to check the role, so hiding a button in the
 * interface is never the only protection.
 */
public class AuthService {

    private static User currentUser;

    private AuthService() {
    }

    /** Returns true when the username and password match an account, and signs that user in. */
    public static boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        User user = new UserRepository().findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            return false;
        }
        currentUser = user;
        return true;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean hasRole(Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }

    public static void requireLogin() {
        if (currentUser == null) {
            throw new AccessDeniedException("Please sign in first.");
        }
    }

    public static void requireRole(Role role) {
        requireLogin();
        if (currentUser.getRole() != role) {
            throw new AccessDeniedException("Access denied: this action is only allowed for the "
                    + role.label() + " role.");
        }
    }

    public static void requireAdmin() {
        requireRole(Role.ADMIN);
    }

    /** Refresh the stored copy of the signed in user after the profile was changed. */
    public static void refreshCurrentUser() {
        if (currentUser != null) {
            User fresh = new UserRepository().findById(currentUser.getId());
            if (fresh != null) {
                currentUser = fresh;
            }
        }
    }
}
