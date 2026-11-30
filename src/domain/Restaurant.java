package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Main domain class managing menu items, tables, and bills.
public class Restaurant implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private final Menu menu;
    private final List<MenuItem> menuItems;
    private final List<Table> tables;
    private final List<Bill> bills;

    public Restaurant(String name) {
        this.menu = new Menu();
        this.menuItems = new ArrayList<>();
        this.tables = new ArrayList<>();
        this.bills = new ArrayList<>();
        setName(name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Restaurant name cannot be empty.");
        }
        this.name = name.trim();
    }

    public Menu getMenu() {
        return menu;
    }

    public List<MenuItem> getMenuItems() {
        return new ArrayList<>(menuItems);
    }

    public List<MenuItem> getAvailableMenuItems() {
        List<MenuItem> availableItems = new ArrayList<>();
        for (int index = 0; index < menuItems.size(); index++) {
            MenuItem currentItem = menuItems.get(index);
            if (currentItem.isAvailable()) {
                availableItems.add(currentItem);
            }
        }
        return availableItems;
    }

    public List<Table> getTables() {
        return new ArrayList<>(tables);
    }

    public List<Table> getAvailableTables() {
        List<Table> availableTables = new ArrayList<>();
        for (int index = 0; index < tables.size(); index++) {
            Table currentTable = tables.get(index);
            if (currentTable.isAvailable()) {
                availableTables.add(currentTable);
            }
        }
        return availableTables;
    }

    public List<Table> getOccupiedTables() {
        List<Table> occupiedTables = new ArrayList<>();
        for (int index = 0; index < tables.size(); index++) {
            Table currentTable = tables.get(index);
            if (currentTable.getStatus() == Table.TableStatus.OCCUPIED) {
                occupiedTables.add(currentTable);
            }
        }
        return occupiedTables;
    }

    public List<Bill> getBills() {
        return new ArrayList<>(bills);
    }

    public List<Bill> getOpenBills() {
        List<Bill> openBills = new ArrayList<>();
        for (int index = 0; index < bills.size(); index++) {
            Bill currentBill = bills.get(index);
            if (currentBill.getStatus() == Bill.OrderStatus.OPEN) {
                openBills.add(currentBill);
            }
        }
        return openBills;
    }

    public List<Bill> getClosedBills() {
        List<Bill> closedBills = new ArrayList<>();
        for (int index = 0; index < bills.size(); index++) {
            Bill currentBill = bills.get(index);
            if (currentBill.getStatus() == Bill.OrderStatus.CLOSED) {
                closedBills.add(currentBill);
            }
        }
        return closedBills;
    }

    // Finds the smallest positive number not used for the given prefix.
    public int getNextAvailableMenuItemNumber(String prefix) {
        int candidateNumber = 1;
        while (isMenuItemNumberUsed(candidateNumber, prefix)) {
            candidateNumber++;
        }
        return candidateNumber;
    }

    public int getNextAvailableMenuItemNumber() {
        return getNextAvailableMenuItemNumber("");
    }

    private boolean isMenuItemNumberUsed(int targetNumber, String prefix) {
        String normalizedPrefix = (prefix == null) ? "" : prefix.trim().toUpperCase();
        if (normalizedPrefix.isEmpty()) {
            return false;
        }
        for (int index = 0; index < menuItems.size(); index++) {
            String currentId = menuItems.get(index).getId();
            if (currentId == null) {
                continue;
            }
            boolean matchesPrefix = currentId.toUpperCase().startsWith(normalizedPrefix);
            if (matchesPrefix && extractTrailingNumber(currentId) == targetNumber) {
                return true;
            }
        }
        return false;
    }

    // Finds the smallest positive number not used for the given table prefix.
    public int getNextAvailableTableNumber(String prefix) {
        int candidateNumber = 1;
        while (isTableNumberUsed(candidateNumber, prefix)) {
            candidateNumber++;
        }
        return candidateNumber;
    }

    public int getNextAvailableTableNumber() {
        return getNextAvailableTableNumber("");
    }

    private boolean isTableNumberUsed(int targetNumber, String prefix) {
        String normalizedPrefix = (prefix == null) ? "" : prefix.trim().toUpperCase();
        if (normalizedPrefix.isEmpty()) {
            return false;
        }
        for (int index = 0; index < tables.size(); index++) {
            String currentId = tables.get(index).getId();
            if (currentId == null) {
                continue;
            }
            boolean matchesPrefix = currentId.toUpperCase().startsWith(normalizedPrefix);
            if (matchesPrefix && extractTrailingNumber(currentId) == targetNumber) {
                return true;
            }
        }
        return false;
    }

    public int getNextAvailableBillNumber() {
        int candidateNumber = 1;
        while (isBillNumberUsed(candidateNumber)) {
            candidateNumber++;
        }
        return candidateNumber;
    }

    private boolean isBillNumberUsed(int targetNumber) {
        for (int index = 0; index < bills.size(); index++) {
            int currentNumber = extractTrailingNumber(bills.get(index).getId());
            if (currentNumber == targetNumber) {
                return true;
            }
        }
        return false;
    }

    private int extractTrailingNumber(String formattedId) {
        if (formattedId == null || formattedId.isEmpty()) {
            return -1;
        }
        int endIndex = formattedId.length() - 1;
        while (endIndex >= 0 && !Character.isDigit(formattedId.charAt(endIndex))) {
            endIndex--;
        }
        if (endIndex < 0) {
            return -1;
        }
        int startIndex = endIndex;
        while (startIndex >= 0 && Character.isDigit(formattedId.charAt(startIndex))) {
            startIndex--;
        }
        try {
            return Integer.parseInt(formattedId.substring(startIndex + 1, endIndex + 1));
        } catch (NumberFormatException parseException) {
            return -1;
        }
    }

    public FoodItem addFoodItem(int numericId, String name, String description, double price) {
        FoodItem item = new FoodItem(numericId, name, description, price);
        menuItems.add(item);
        menu.addItem(item);
        return item;
    }

    public BeverageItem addBeverageItem(
            int numericId,
            String name,
            String description,
            double price,
            boolean alcoholic,
            double volumeMl) {
        BeverageItem item = new BeverageItem(numericId, name, description, price, alcoholic, volumeMl);
        menuItems.add(item);
        menu.addItem(item);
        return item;
    }

    public MenuItem searchMenuItemById(String id) {
        if (id == null) {
            return null;
        }
        for (int index = 0; index < menuItems.size(); index++) {
            MenuItem currentItem = menuItems.get(index);
            if (currentItem.getId() != null
                    && currentItem.getId().equalsIgnoreCase(id.trim())) {
                return currentItem;
            }
        }
        return null;
    }

    public List<MenuItem> searchMenuItemsByName(String query) {
        List<MenuItem> matchingItems = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return matchingItems;
        }
        String normalizedQuery = query.trim().toLowerCase();
        for (int index = 0; index < menuItems.size(); index++) {
            MenuItem currentItem = menuItems.get(index);
            if (currentItem.getName().toLowerCase().contains(normalizedQuery)) {
                matchingItems.add(currentItem);
            }
        }
        return matchingItems;
    }

    public void setMenuItemAvailability(String id, boolean available) {
        MenuItem targetItem = searchMenuItemById(id);
        if (targetItem == null) {
            throw new IllegalArgumentException("Menu item not found.");
        }
        targetItem.setAvailable(available);
    }

    public boolean removeMenuItemById(String id) {
        MenuItem targetItem = searchMenuItemById(id);
        if (targetItem == null) {
            throw new IllegalArgumentException("Menu item not found.");
        }
        if (isMenuItemInAnyBill(targetItem.getId())) {
            targetItem.setAvailable(false);
            return false;
        }
        menuItems.remove(targetItem);
        if (menu.searchItemById(targetItem.getId()) != null) {
            menu.removeItem(targetItem.getId());
        } else {
            MenuItem.unregisterId(targetItem.getId());
        }
        return true;
    }

    private boolean isMenuItemInAnyBill(String itemId) {
        for (int billIndex = 0; billIndex < bills.size(); billIndex++) {
            List<BillItem> billLines = bills.get(billIndex).getItems();
            for (int lineIndex = 0; lineIndex < billLines.size(); lineIndex++) {
                if (billLines.get(lineIndex).getMenuItem().getId().equalsIgnoreCase(itemId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public Table createPermanentTable(int numericId, int capacity) {
        Table table = new PermanentTable(numericId, capacity);
        tables.add(table);
        return table;
    }

    public Table createTemporaryTable(int numericId, int capacity, String note) {
        Table table = new TemporaryTable(numericId, capacity, note);
        tables.add(table);
        return table;
    }

    public Table searchTableById(String id) {
        if (id == null) {
            return null;
        }
        for (int index = 0; index < tables.size(); index++) {
            Table currentTable = tables.get(index);
            if (currentTable.getId() != null
                    && currentTable.getId().equalsIgnoreCase(id.trim())) {
                return currentTable;
            }
        }
        return null;
    }

    public void removeTableById(String id) {
        Table targetTable = searchTableById(id);
        if (targetTable == null) {
            throw new IllegalArgumentException("Table not found.");
        }
        if (targetTable.getStatus() == Table.TableStatus.OCCUPIED) {
            throw new IllegalStateException("Cannot remove an occupied table.");
        }
        tables.remove(targetTable);
    }

    public Bill createBillForTable(int numericId, String tableId) {
        Table targetTable = searchTableById(tableId);
        if (targetTable == null) {
            throw new IllegalArgumentException("Table not found.");
        }
        if (!targetTable.isAvailable()) {
            throw new IllegalStateException("Table is not available.");
        }
        targetTable.setStatus(Table.TableStatus.OCCUPIED);
        Bill bill = new Bill(numericId, targetTable);
        bills.add(bill);
        return bill;
    }

    public Bill searchBillById(String id) {
        if (id == null) {
            return null;
        }
        for (int index = 0; index < bills.size(); index++) {
            Bill currentBill = bills.get(index);
            if (currentBill.getId() != null
                    && currentBill.getId().equalsIgnoreCase(id.trim())) {
                return currentBill;
            }
        }
        return null;
    }

    public void addItemToBill(String billId, String itemId, int quantity) {
        Bill targetBill = requireOpenBill(billId);
        MenuItem targetItem = searchMenuItemById(itemId);
        if (targetItem == null) {
            throw new IllegalArgumentException("Menu item not found.");
        }
        if (!targetItem.isAvailable()) {
            throw new IllegalStateException("Menu item is sold out.");
        }
        targetBill.addItem(targetItem, quantity);
    }

    public void updateBillItemQuantity(String billId, String itemId, int quantity) {
        Bill targetBill = requireOpenBill(billId);
        targetBill.updateItemQuantity(itemId, quantity);
    }

    public void removeItemFromBill(String billId, String itemId) {
        Bill targetBill = requireOpenBill(billId);
        targetBill.removeItem(itemId);
    }

    public double closeBill(String billId) {
        Bill targetBill = requireOpenBill(billId);
        double total = targetBill.closeBill();
        Table associatedTable = targetBill.getTable();
        if (associatedTable instanceof TemporaryTable) {
            tables.remove(associatedTable);
        } else if (associatedTable != null) {
            associatedTable.setStatus(Table.TableStatus.AVAILABLE);
        }
        return total;
    }

    private Bill requireOpenBill(String billId) {
        Bill targetBill = searchBillById(billId);
        if (targetBill == null) {
            throw new IllegalArgumentException("Bill not found.");
        }
        if (targetBill.getStatus() == Bill.OrderStatus.CLOSED) {
            throw new IllegalStateException("Bill is already closed.");
        }
        return targetBill;
    }

    public List<Bill> getBillsByTable(String tableId) {
        List<Bill> matchingBills = new ArrayList<>();
        if (tableId == null) {
            return matchingBills;
        }
        for (int index = 0; index < bills.size(); index++) {
            Bill currentBill = bills.get(index);
            if (currentBill.getTable() != null && currentBill.getTable().getId() != null && currentBill.getTable().getId().equalsIgnoreCase(tableId.trim())) {
                matchingBills.add(currentBill);
            }
        }
        return matchingBills;
    }

    public List<Bill> getBillsByStatus(Bill.OrderStatus status) {
        List<Bill> matchingBills = new ArrayList<>();
        if (status == null) {
            return matchingBills;
        }
        for (int index = 0; index < bills.size(); index++) {
            Bill currentBill = bills.get(index);
            if (currentBill.getStatus() == status) {
                matchingBills.add(currentBill);
            }
        }
        return matchingBills;
    }

    public List<Bill> getBillsByDate(LocalDate date) {
        List<Bill> matchingBills = new ArrayList<>();
        if (date == null) {
            return matchingBills;
        }
        for (int index = 0; index < bills.size(); index++) {
            Bill currentBill = bills.get(index);
            if (currentBill.getCreatedAt() != null
                    && currentBill.getCreatedAt().toLocalDate().equals(date)) {
                matchingBills.add(currentBill);
            }
        }
        return matchingBills;
    }

    public List<Bill> getClosedBillsInPeriod(LocalDate startDate, LocalDate endDate) {
        List<Bill> matchingBills = new ArrayList<>();
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            return matchingBills;
        }
        for (int index = 0; index < bills.size(); index++) {
            Bill currentBill = bills.get(index);
            if (currentBill.getStatus() == Bill.OrderStatus.CLOSED && currentBill.getCreatedAt() != null) {
                LocalDate billDate = currentBill.getCreatedAt().toLocalDate();
                if (!billDate.isBefore(startDate) && !billDate.isAfter(endDate)) {
                    matchingBills.add(currentBill);
                }
            }
        }
        return matchingBills;
    }

    public double calculateSalesInPeriod(LocalDate startDate, LocalDate endDate) {
        List<Bill> closedBillsInPeriod = getClosedBillsInPeriod(startDate, endDate);
        double totalSales = 0.0;
        for (int index = 0; index < closedBillsInPeriod.size(); index++) {
            totalSales += closedBillsInPeriod.get(index).calculateTotal();
        }
        return totalSales;
    }

    public double calculateTotalSales() {
        List<Bill> closedBills = getClosedBills();
        double totalSales = 0;
        for (int index = 0; index < closedBills.size(); index++) {
            totalSales += closedBills.get(index).calculateTotal();
        }
        return totalSales;
    }

    public List<Bill> getPrioritizedDelayedOpenBills() {
        List<Bill> openBills = new ArrayList<>(getOpenBills());
        for (int outerIndex = 0; outerIndex < openBills.size(); outerIndex++) {
            for (int innerIndex = outerIndex + 1; innerIndex < openBills.size(); innerIndex++) {
                if (openBills.get(innerIndex).getElapsedMinutes() > openBills.get(outerIndex).getElapsedMinutes()) {
                    Bill tempBill = openBills.get(outerIndex);
                    openBills.set(outerIndex, openBills.get(innerIndex));
                    openBills.set(innerIndex, tempBill);
                }
            }
        }
        return openBills;
    }
}