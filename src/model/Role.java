package model;

/**
 * The two kinds of user account in the system.
 * There is a single User class; the role decides what the account may do.
 */
public enum Role {
    ADMIN,
    EMPLOYEE;

    public String label() {
        return this == ADMIN ? "Admin" : "Employee";
    }
}
