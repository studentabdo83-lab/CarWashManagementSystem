package model;

/**
 * The job record of an employee (name, phone, position).
 * It is linked to a login account through userId.
 */
public class Employee {

    private String id;
    private String name;
    private String phone;
    private String position;
    private String userId;

    public Employee() {
    }

    public Employee(String id, String name, String phone, String position, String userId) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.position = position;
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return name;
    }
}
