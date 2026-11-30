package domain;

// Represents a temporary table with an optional note.
public class TemporaryTable extends Table {

    private static final long serialVersionUID = 1L;
    public static final String PREFIX = "T_TAB";

    private String note;

    public TemporaryTable(int numericId, int capacity, String note) {
        super(numericId, capacity);
        setNote(note);
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = (note == null) ? "" : note.trim();
    }

    @Override
    public String getPrefix() {
        return PREFIX;
    }

    @Override
    public String getTableType() {
        return "TEMPORARY";
    }

    @Override
    public String getTableDetails() {
        String noteDisplay = note.isEmpty() ? "Sin nota" : note;
        return getId() + " [Temporal] | Capacidad: " + getCapacity()
                + " | Estado: " + getStatus() + " | Nota: " + noteDisplay;
    }
}