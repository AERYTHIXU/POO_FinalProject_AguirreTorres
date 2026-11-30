package domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import util.IdManager;

// Base entity for any food or beverage item on the menu.
public abstract class MenuItem implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final List<String> REGISTERED_IDENTIFIERS = new ArrayList<>();

    protected String id;
    private String name;
    private String description;
    private double price;
    private boolean available;

    public MenuItem(int numericId, String name, String description, double price) {
        setName(name);
        setDescription(description);
        setPrice(price);
        setAvailable(true);
        setId(numericId);
    }

    public String getId() {
        return id;
    }

    public void setId(int numericId) {
        if (numericId <= 0) {
            throw new IllegalArgumentException("Menu item numeric ID must be positive.");
        }
        this.id = IdManager.generateAndRegisterId(
            numericId, getPrefix(), this.id, REGISTERED_IDENTIFIERS);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Menu item name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Menu item description cannot be empty.");
        }
        this.description = description.trim();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Menu item price must be greater than 0.");
        }
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void updateDetails(String name, String description, double price, boolean available) {
        setName(name);
        setDescription(description);
        setPrice(price);
        setAvailable(available);
    }

    public static void unregisterId(String id) {
        if (id != null) {
            REGISTERED_IDENTIFIERS.remove(id);
        }
    }

    // Ensures a loaded ID is tracked in the static registry after deserialization.
    public static void registerLoadedId(String id) {
        if (id != null
                && !id.isBlank()
                && !REGISTERED_IDENTIFIERS.contains(id)) {
            REGISTERED_IDENTIFIERS.add(id);
        }
    }

    protected  abstract String getPrefix();

    public abstract String getItemDetails();
}