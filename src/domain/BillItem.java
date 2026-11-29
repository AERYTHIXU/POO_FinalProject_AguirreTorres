package domain;

import java.io.Serializable;

// Represents a line item inside a Bill with quantity and unit price snapshot.
public class BillItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private MenuItem menuItem;
    private int quantity;
    private double unitPrice;

    public BillItem(MenuItem menuItem, int quantity) {
        setMenuItem(menuItem);
        setQuantity(quantity);
        setUnitPrice(menuItem.getPrice());
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public void setMenuItem(MenuItem menuItem) {
        if (menuItem == null) {
            throw new IllegalArgumentException("Menu item cannot be null.");
        }
        this.menuItem = menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }
        this.unitPrice = unitPrice;
    }

    public double getSubtotal() {
        return unitPrice * quantity;
    }

    public double calculateSubtotal() {
        return getSubtotal();
    }

    public String getLineSummary() {
        return menuItem.getName() + " x" + quantity
                + " ($" + String.format("%.2f", unitPrice) + " c/u)"
                + " -> Subtotal: $" + String.format("%.2f", getSubtotal());
    }
}