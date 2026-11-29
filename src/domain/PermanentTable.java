package domain;

// Represents a permanent table in the restaurant.
public class PermanentTable extends Table {

    private static final long serialVersionUID = 1L;

    public PermanentTable(int numericIdentifier, int seatingCapacity) {
        super(numericIdentifier, seatingCapacity);
    }

    @Override
    public String getPrefix() {
        return "P_TAB";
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