package model;

/**
 * A wash package the customer can buy, for example Basic Wash.
 * The class is called WashPackage (not Service) so it never clashes with the service layer.
 */
public class WashPackage {

    private String id;
    private String name;
    private String description;
    private double price;
    private int durationMinutes;

    public WashPackage() {
    }

    public WashPackage(String id, String name, String description, double price, int durationMinutes) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.durationMinutes = durationMinutes;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String toString() {
        return name + " - " + String.format("%.2f", price) + " EGP";
    }
}
