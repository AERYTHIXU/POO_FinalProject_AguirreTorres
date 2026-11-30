package domain;

// Prepared dish item on the restaurant menu.
public class FoodItem extends MenuItem {

    private static final long serialVersionUID = 1L;
    public static final String PREFIX = "FI";

    public FoodItem(int numericIdentifier, String itemName, String itemDescription, double itemPrice) {
        super(numericIdentifier, itemName, itemDescription, itemPrice);
    }

    public String getPrefix() {
        return PREFIX;
    }
    @Override
    public String getItemDetails() {
        String availabilityStatus = isAvailable() ? "Disponible" : "Agotado";
        return "[" + getId() + "] Plato - " + getName()
                + " | $" + String.format("%.2f", getPrice())
                + " | " + availabilityStatus
                + " | " + getDescription();
    }
}