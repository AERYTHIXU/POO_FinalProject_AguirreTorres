package domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import util.IdManager;

// Base class representing a table in the restaurant.
public abstract class Table implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final List<String> REGISTERED_IDENTIFIERS = new ArrayList<>();

    public enum TableStatus {
        AVAILABLE,
        OCCUPIED
    }

    private String id;
    private int capacity;
    private TableStatus currentStatus;

    public Table(int numericIdentifier, int seatingCapacity) {
        setId(numericIdentifier);
        setCapacity(seatingCapacity);
        setStatus(TableStatus.AVAILABLE);
    }

    public String getId() {
        return id;
    }

    public void setId(int numericIdentifier) {
        if (numericIdentifier <= 0) {
            throw new IllegalArgumentException("Table numeric ID must be positive.");
        }
        this.id = IdManager.generateAndRegisterId(
                numericIdentifier, getPrefix(), this.id, REGISTERED_IDENTIFIERS);
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int seatingCapacity) {
        if (seatingCapacity <= 0) {
            throw new IllegalArgumentException("Table capacity must be positive.");
        }
        this.capacity = seatingCapacity;
    }

    public TableStatus getStatus() {
        return currentStatus;
    }

    public void setStatus(TableStatus tableStatus) {
        if (tableStatus == null) {
            throw new IllegalArgumentException("Table status cannot be null.");
        }
        this.currentStatus = tableStatus;
    }

    public boolean isAvailable() {
        return currentStatus == TableStatus.AVAILABLE;
    }

    public static void unregisterId(String tableIdentifier) {
        if (tableIdentifier != null) {
            REGISTERED_IDENTIFIERS.remove(tableIdentifier);
        }
    }

    // Ensures a loaded ID is tracked in the static registry after deserialization.
    public static void registerLoadedId(String tableIdentifier) {
        if (tableIdentifier != null
                && !tableIdentifier.isBlank()
                && !REGISTERED_IDENTIFIERS.contains(tableIdentifier)) {
            REGISTERED_IDENTIFIERS.add(tableIdentifier);
        }
    }

    public abstract String getPrefix();

    public abstract String getTableType();

    public abstract String getTableDetails();
}