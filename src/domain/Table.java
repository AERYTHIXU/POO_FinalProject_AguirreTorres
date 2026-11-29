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

    public Table(int numericId, int capacity) {
        setId(numericId);
        setCapacity(capacity);
        setStatus(TableStatus.AVAILABLE);
    }

    public String getId() {
        return id;
    }

    public void setId(int numericId) {
        if (numericId <= 0) {
            throw new IllegalArgumentException("Table numeric ID must be positive.");
        }
        this.id = IdManager.generateAndRegisterId(
                numericId, getPrefix(), this.id, REGISTERED_IDENTIFIERS);
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Table capacity must be positive.");
        }
        this.capacity = capacity;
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

    public abstract String getPrefix();

    public abstract String getTableType();

    public abstract String getTableDetails();
}