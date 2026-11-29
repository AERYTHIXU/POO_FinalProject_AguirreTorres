package domain;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import util.IdManager;

// Represents a customer bill/order associated with a table.
public class Bill implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String PREFIX = "BLL";
    private static final List<String> REGISTERED_IDENTIFIERS = new ArrayList<>();

    public enum OrderStatus {
        OPEN,
        CLOSED,
    }

    private String id;
    private Table table;
    private final List<BillItem> items;
    private LocalDateTime createdAt;
    private LocalDateTime closedAt;
    private OrderStatus status;

    public Bill(int numericId, Table table) {
        this.items = new ArrayList<>();
        setId(numericId);
        setTable(table);
        setCreatedAt(LocalDateTime.now());
        setClosedAt(null);
        setStatus(OrderStatus.OPEN);
    }

    public String getId() {
        return id;
    }

    public void setId(int numericId) {
        if (numericId <= 0) {
            throw new IllegalArgumentException("Bill numeric ID must be positive.");
        }
        this.id = IdManager.generateAndRegisterId(numericId, PREFIX, this.id, REGISTERED_IDENTIFIERS);
    }

    public static void unregisterId(String id) {
        if (id != null) {
            REGISTERED_IDENTIFIERS.remove(id);
        }
    }

    // Ensures a loaded ID is tracked in the static registry after deserialization.
    public static void registerLoadedId(String id) {
        if (id != null && !id.isBlank() && !REGISTERED_IDENTIFIERS.contains(id)) {
            REGISTERED_IDENTIFIERS.add(id);
        }
    }

    public Table getTable() {
        return table;
    }

    public void setTable(Table table) {
        if (table == null) {
            throw new IllegalArgumentException("Table cannot be null.");
        }
        this.table = table;
    }

    public List<BillItem> getItems() {
        return new ArrayList<>(items);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        if (createdAt == null) {
            throw new IllegalArgumentException("Creation date cannot be null.");
        }
        this.createdAt = createdAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Bill status cannot be null.");
        }
        this.status = status;
    }

    public void addItem(MenuItem item, int quantity) {
        if (status == OrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot modify a closed bill.");
        }
        if (item == null) {
            throw new IllegalArgumentException("Menu item cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        for (int index = 0; index < items.size(); index++) {
            BillItem currentLine = items.get(index);
            if (currentLine.getMenuItem().getId().equalsIgnoreCase(item.getId())) {
                currentLine.setQuantity(currentLine.getQuantity() + quantity);
                return;
            }
        }
        items.add(new BillItem(item, quantity));
    }

    public void updateItemQuantity(String itemId, int quantity) {
        if (status == OrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot modify a closed bill.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        for (int index = 0; index < items.size(); index++) {
            BillItem currentLine = items.get(index);
            if (currentLine.getMenuItem().getId().equalsIgnoreCase(itemId)) {
                if (quantity == 0) {
                    items.remove(index);
                } else {
                    currentLine.setQuantity(quantity);
                }
                return;
            }
        }
        throw new IllegalArgumentException("Item not found in bill.");
    }

    public void removeItem(String itemId) {
        if (status == OrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot modify a closed bill.");
        }
        for (int index = 0; index < items.size(); index++) {
            if (items.get(index).getMenuItem().getId().equalsIgnoreCase(itemId)) {
                items.remove(index);
                return;
            }
        }
        throw new IllegalArgumentException("Item not found in bill.");
    }

    public double calculateTotal() {
        double total = 0;
        for (int index = 0; index < items.size(); index++) {
            total += items.get(index).getSubtotal();
        }
        return total;
    }

    public long getElapsedMinutes() {
        LocalDateTime endTime = (closedAt != null) ? getClosedAt() : LocalDateTime.now();
        long elapsedMinutes = Duration.between(createdAt, endTime).toMinutes();
        return elapsedMinutes < 0 ? 0 : elapsedMinutes;
    }

    public double closeBill() {
        if (status == OrderStatus.CLOSED) {
            throw new IllegalStateException("Bill is already closed.");
        }
        setStatus(OrderStatus.CLOSED);
        setClosedAt(LocalDateTime.now());
        return calculateTotal();
    }
}