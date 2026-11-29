package domain;

// Represents a temporary table with an optional note.
public class TemporaryTable extends Table {

    private static final long serialVersionUID = 1L;

    private String tableNote;

    public TemporaryTable(int numericIdentifier, int seatingCapacity, String tableNote) {
        super(numericIdentifier, seatingCapacity);
        setNote(tableNote);
    }

    public String getNote() {
        return tableNote;
    }

    public void setNote(String tableNote) {
        this.tableNote = (tableNote == null) ? "" : tableNote.trim();
    }

    @Override
    public String getPrefix() {
        return "T_TAB";
    }

    @Override
    public String getTableType() {
        return "TEMPORARY";
    }

    @Override
    public String getTableDetails() {
        String noteDisplay = tableNote.isEmpty() ? "Sin nota" : tableNote;
        return getId() + " [Temporal] | Capacidad: " + getCapacity()
                + " | Estado: " + getStatus() + " | Nota: " + noteDisplay;
    }
}