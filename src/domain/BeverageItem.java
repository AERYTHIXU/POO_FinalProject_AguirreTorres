package domain;

// Represents a beverage item on the restaurant menu.
public class BeverageItem extends MenuItem {

    private static final long serialVersionUID = 1L;
    private static final String PREFIX = "BI";

    private boolean alcoholic;
    private double volumeMl;

    public BeverageItem(
            int numericId,
            String name,
            String description,
            double price,
            boolean alcoholic,
            double volumeMl) {
        super(numericId, name, description, price);
        setAlcoholic(alcoholic);
        setVolumeMl(volumeMl);
    }

    public boolean isAlcoholic() {
        return alcoholic;
    }

    public void setAlcoholic(boolean alcoholic) {
        this.alcoholic = alcoholic;
    }

    public double getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(double volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Beverage volume must be greater than 0.");
        }
        this.volumeMl = volumeMl;
    }

    public void updateBeverageDetails(
            String name,
            String description,
            double price,
            boolean available,
            boolean alcoholic,
            double volumeMl) {
        updateDetails(name, description, price, available);
        setAlcoholic(alcoholic);
        setVolumeMl(volumeMl);
    }

    @Override
    protected String getPrefix() {
        return PREFIX;
    }

    @Override
    public String getItemDetails() {
        String availabilityStatus = isAvailable() ? "Disponible" : "Agotado";
        String alcoholStatus = alcoholic ? "Con alcohol" : "Sin alcohol";
        return "[" + getId() + "] Bebida - " + getName()
                + " | $" + String.format("%.2f", getPrice())
                + " | " + volumeMl + " ml"
                + " | " + alcoholStatus
                + " | " + availabilityStatus
                + " | " + getDescription();
    }
}