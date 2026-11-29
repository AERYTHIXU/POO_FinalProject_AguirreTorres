package domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Manages the collection of food and beverage items offered by the restaurant.
public class Menu implements Serializable {

    private static final long serialVersionUID = 1L;
    private final List<MenuItem> menuItems;

    public Menu() {
        this.menuItems = new ArrayList<>();
    }

    public void addItem(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("The item cannot be null.");
        }
        menuItems.add(item);
    }

    public MenuItem searchItemById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (MenuItem currentItem : menuItems) {
            if (currentItem.getId() != null && currentItem.getId().equalsIgnoreCase(id.trim())) {
                return currentItem;
            }
        }
        return null;
    }

    // Finds menu items matching a partial name.
    public List<MenuItem> searchItemsByName(String query) {
        List<MenuItem> matchingItems = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return matchingItems;
        }
        String normalizedQuery = query.trim().toLowerCase();
        for (MenuItem currentItem : menuItems) {
            if (currentItem.getName().toLowerCase().contains(normalizedQuery)) {
                matchingItems.add(currentItem);
            }
        }
        return matchingItems;
    }

    public List<MenuItem> getAvailableItems() {
        List<MenuItem> availableItems = new ArrayList<>();
        for (MenuItem currentItem : menuItems) {
            if (currentItem.isAvailable()) {
                availableItems.add(currentItem);
            }
        }
        return availableItems;
    }

    public List<MenuItem> getAllItems() {
        return new ArrayList<>(menuItems);
    }

    public void deactivateItem(String id) {
        MenuItem targetItem = searchItemById(id);
        if (targetItem == null) {
            throw new IllegalArgumentException("There is no item with this ID.");
        }
        targetItem.setAvailable(false);
    }

    public void removeItem(String id) {
        MenuItem targetItem = searchItemById(id);
        if (targetItem == null) {
            throw new IllegalArgumentException("There is no item with this ID.");
        }
        MenuItem.unregisterId(targetItem.getId());
        menuItems.remove(targetItem);
    }
}