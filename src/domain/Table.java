package domain;

import java.io.Serializable;

// Base class representing a table in the restaurant.
public abstract class Table implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum TableStatus {
        AVAILABLE,
        OCCUPIED
    }

    private String identifier;
    private int seatingCapacity;
    private TableStatus currentStatus;

    public Table(int numericIdentifier, int seatingCapacity) {
        setId(numericIdentifier);
        setCapacity(seatingCapacity);
        setStatus(TableStatus.AVAILABLE);
    }

    public String getId() {
        return identifier;
    }

    public void setId(int numericIdentifier) {
        if (numericIdentifier <= 0) {
            throw new IllegalArgumentException("Table numeric ID must be positive.");
        }
        this.identifier = getPrefix() + "-" + numericIdentifier;
    }

    public int getCapacity() {
        return seatingCapacity;
    }

    public void setCapacity(int seatingCapacity) {
        if (seatingCapacity <= 0) {
            throw new IllegalArgumentException("Table capacity must be positive.");
        }
        this.seatingCapacity = seatingCapacity;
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

    public abstract String getPrefix();

    public abstract String getTableType();

    public abstract String getTableDetails();
}