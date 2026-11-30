package domain;

// Represents a permanent table in the restaurant.
public class PermanentTable extends Table {

    private static final long serialVersionUID = 1L;
    public static final String PREFIX = "P_TAB";

    public PermanentTable(int numericId, int capacity) {
        super(numericId, capacity);
    }

    @Override
    public String getPrefix() {
        return PREFIX;
    }

    @Override
    public String getTableType() {
        return "PERMANENT";
    }

    @Override
    public String getTableDetails() {
        return getId() + " [Permanente] | Capacidad: " + getCapacity() + " | Estado: " + getStatus();
    }
}