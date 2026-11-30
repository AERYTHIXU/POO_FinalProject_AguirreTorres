package ui;

import data.CsvExporter;
import data.CsvImporter;
import data.DataPersistence;
import domain.BeverageItem;
import domain.Bill;
import domain.BillItem;
import domain.FoodItem;
import domain.MenuItem;
import domain.PermanentTable;
import domain.Restaurant;
import domain.Table;
import domain.TemporaryTable;
import java.time.LocalDate;
import java.util.List;
import util.InputReader;

// Console user interface with index selection, back navigation, and auto-save.
public class ConsoleUI {

    private final Restaurant restaurant;
    private final InputReader reader;

    public ConsoleUI(Restaurant restaurant) {
        if (restaurant == null) {
            throw new IllegalArgumentException("Restaurant cannot be null.");
        }
        this.restaurant = restaurant;
        this.reader = new InputReader();
    }

    // Starts the main console loop.
    public void start() {
        boolean running = true;
        while (running) {
            showMainMenu();
            String option = reader.readString("Seleccione una opcion: ");
            switch (option) {
                case "1":
                    menuSection();
                    break;
                case "2":
                    tableSection();
                    break;
                case "3":
                    orderSection();
                    break;
                case "4":
                    searchAndReportSection();
                    break;
                case "5":
                    decisionSupportSection();
                    break;
                case "0":
                    autoSaveAndExport();
                    IO.println("Datos guardados y exportados automaticamente.");
                    running = false;
                    break;
                default:
                    IO.println("Opcion invalida.");
                    break;
            }
        }
    }

    private void showMainMenu() {
        IO.println("\n=== " + restaurant.getName() + " ===");
        IO.println("1. Gestion de Menu");
        IO.println("2. Gestion de Mesas");
        IO.println("3. Gestion de Pedidos y Cuentas");
        IO.println("4. Busquedas y Reportes");
        IO.println("5. Apoyo a Decisiones (Pedidos Demorados)");
        IO.println("0. Guardar y salir");
    }

    private void menuSection() {
        while (true) {
            IO.println("\n--- MENU ---");
            IO.println("1. Agregar plato");
            IO.println("2. Agregar bebida");
            IO.println("3. Listar todos los productos");
            IO.println("4. Listar productos disponibles");
            IO.println("5. Buscar producto por nombre parcial");
            IO.println("6. Actualizar producto");
            IO.println("7. Cambiar estado (Disponible / Agotado)");
            IO.println("8. Eliminar producto");
            IO.println("0. Volver");
            String option = reader.readString("Opcion: ");

            if (option.equals("0")) {
                return;
            }

            try {
                switch (option) {
                    case "1": {
                        String name = reader.readString("Nombre (0 para cancelar): ");
                        if (name.equals("0")) {
                            IO.println("Operacion cancelada.");
                            break;
                        }
                        String description = reader.readString("Descripcion: ");
                        double price = reader.readDouble("Precio: ");
                        int nextItemNumber = restaurant.getNextAvailableMenuItemNumber(FoodItem.PREFIX);
                        FoodItem item = restaurant.addFoodItem(nextItemNumber, name, description, price);
                        autoSaveAndExport();
                        IO.println("Agregado: " + item.getItemDetails());
                        break;
                    }
                    case "2": {
                        String name = reader.readString("Nombre (0 para cancelar): ");
                        if (name.equals("0")) {
                            IO.println("Operacion cancelada.");
                            break;
                        }
                        String description = reader.readString("Descripcion: ");
                        double price = reader.readDouble("Precio: ");
                        boolean alcohol = reader.readYesNo("Contiene alcohol (si/no)?: ");
                        double volume = reader.readDouble("Volumen (ml): ");
                        int nextItemNumber = restaurant.getNextAvailableMenuItemNumber(BeverageItem.PREFIX);
                        BeverageItem item = restaurant.addBeverageItem(nextItemNumber, name, description, price, alcohol, volume);
                        autoSaveAndExport();
                        IO.println("Agregado: " + item.getItemDetails());
                        break;
                    }
                    case "3":
                        printMenuItems(restaurant.getMenuItems());
                        break;
                    case "4":
                        printMenuItems(restaurant.getAvailableMenuItems());
                        break;
                    case "5": {
                        String query = reader.readString("Texto a buscar (0 para volver): ");
                        if (query.equals("0")) {
                            break;
                        }
                        printMenuItems(restaurant.searchMenuItemsByName(query));
                        break;
                    }
                    case "6": {
                        MenuItem item = selectMenuItem(restaurant.getMenuItems(), "Seleccione el producto a actualizar");
                        if (item == null) {
                            break;
                        }
                        String name = reader.readString("Nuevo nombre: ");
                        String description = reader.readString("Nueva descripcion: ");
                        double price = reader.readDouble("Nuevo precio: ");
                        boolean available = reader.readYesNo("Esta disponible (si = disponible / no = agotado)?: ");
                        if (item instanceof BeverageItem) {
                            BeverageItem beverageItem = (BeverageItem) item;
                            boolean alcohol = reader.readYesNo("Contiene alcohol (si/no)?: ");
                            double volume = reader.readDouble("Nuevo volumen (ml): ");
                            beverageItem.updateBeverageDetails(name, description, price, available, alcohol, volume);
                        } else {
                            item.updateDetails(name, description, price, available);
                        }
                        autoSaveAndExport();
                        IO.println("Actualizado: " + item.getItemDetails());
                        break;
                    }
                    case "7": {
                        MenuItem item = selectMenuItem(restaurant.getMenuItems(), "Seleccione el producto para cambiar estado");
                        if (item == null) {
                            break;
                        }
                        boolean available = reader.readYesNo("Marcar como disponible (si = disponible / no = agotado)?: ");
                        restaurant.setMenuItemAvailability(item.getId(), available);
                        autoSaveAndExport();
                        if (available) {
                            IO.println("Producto marcado como DISPONIBLE.");
                        } else {
                            IO.println("Producto marcado como AGOTADO.");
                        }
                        break;
                    }
                    case "8": {
                        MenuItem item = selectMenuItem(restaurant.getMenuItems(), "Seleccione el producto a eliminar");
                        if (item == null) {
                            break;
                        }
                        boolean deleted = restaurant.removeMenuItemById(item.getId());
                        autoSaveAndExport();
                        if (deleted) {
                            IO.println("Producto eliminado.");
                        } else {
                            IO.println("El producto estaba en una cuenta; se marco como AGOTADO.");
                        }
                        break;
                    }
                    default:
                        IO.println("Opcion invalida.");
                        break;
                }
            } catch (Exception e) {
                IO.println("Error: " + e.getMessage());
            }
        }
    }

    private void tableSection() {
        while (true) {
            IO.println("\n--- MESAS ---");
            IO.println("1. Crear mesa permanente");
            IO.println("2. Crear mesa temporal");
            IO.println("3. Listar todas las mesas");
            IO.println("4. Listar mesas disponibles");
            IO.println("5. Listar mesas ocupadas");
            IO.println("6. Eliminar mesa");
            IO.println("0. Volver");
            String option = reader.readString("Opcion: ");

            if (option.equals("0")) {
                return;
            }

            try {
                switch (option) {
                    case "1": {
                        int capacity = reader.readInt("Capacidad (0 para cancelar): ");
                        if (capacity <= 0) {
                            IO.println("Operacion cancelada.");
                            break;
                        }
                        int nextTableNumber = restaurant.getNextAvailableTableNumber(PermanentTable.PREFIX);
                        Table table = restaurant.createPermanentTable(nextTableNumber, capacity);
                        autoSaveAndExport();
                        IO.println("Creada: " + table.getTableDetails());
                        
                        break;
                    }
                    case "2": {
                        int capacity = reader.readInt("Capacidad (0 para cancelar): ");
                        if (capacity <= 0) {
                            IO.println("Operacion cancelada.");
                            break;
                        }
                        String note = reader.readString("Nota: ");
                        int nextTableNumber = restaurant.getNextAvailableTableNumber(TemporaryTable.PREFIX);
                        Table table = restaurant.createTemporaryTable(nextTableNumber, capacity, note);
                        autoSaveAndExport();
                        IO.println("Creada: " + table.getTableDetails());
                        break;
                    }
                    case "3":
                        printTables(restaurant.getTables());
                        break;
                    case "4":
                        printTables(restaurant.getAvailableTables());
                        break;
                    case "5":
                        printTables(restaurant.getOccupiedTables());
                        break;
                    case "6": {
                        Table table = selectTable(restaurant.getTables(), "Seleccione la mesa a eliminar");
                        if (table == null) {
                            break;
                        }
                        restaurant.removeTableById(table.getId());
                        autoSaveAndExport();
                        IO.println("Mesa eliminada.");
                        break;
                    }
                    default:
                        IO.println("Opcion invalida.");
                        break;
                }
            } catch (Exception e) {
                IO.println("Error: " + e.getMessage());
            }
        }
    }

    private void orderSection() {
        while (true) {
            IO.println("\n--- PEDIDOS Y CUENTAS ---");
            IO.println("1. Abrir cuenta para una mesa");
            IO.println("2. Agregar producto a cuenta abierta");
            IO.println("3. Cambiar cantidad de un producto");
            IO.println("4. Quitar producto de cuenta abierta");
            IO.println("5. Listar cuentas abiertas");
            IO.println("6. Cerrar cuenta");
            IO.println("0. Volver");
            String option = reader.readString("Opcion: ");

            if (option.equals("0")) {
                return;
            }

            try {
                switch (option) {
                    case "1": {
                        Table table = selectTable(restaurant.getAvailableTables(), "Seleccione una mesa disponible");
                        if (table == null) {
                            break;
                        }
                        int nextBillNumber = restaurant.getNextAvailableBillNumber();
                        Bill bill = restaurant.createBillForTable(nextBillNumber, table.getId());
                        autoSaveAndExport();
                        IO.println("Cuenta abierta: " + bill.getId() + " en mesa " + table.getId());
                        break;
                    }
                    case "2": {
                        Bill bill = selectBill(restaurant.getOpenBills(), "Seleccione una cuenta abierta");
                        if (bill == null) {
                            break;
                        }
                        MenuItem item = selectMenuItem(restaurant.getAvailableMenuItems(), "Seleccione un producto disponible");
                        if (item == null) {
                            break;
                        }
                        int quantity = reader.readInt("Cantidad (0 para cancelar): ");
                        if (quantity <= 0) {
                            IO.println("Operacion cancelada.");
                            break;
                        }
                        restaurant.addItemToBill(bill.getId(), item.getId(), quantity);
                        autoSaveAndExport();
                        IO.println("Producto agregado.");
                        break;
                    }
                    case "3": {
                        Bill bill = selectBill(restaurant.getOpenBills(), "Seleccione una cuenta abierta");
                        if (bill == null) {
                            break;
                        }
                        BillItem line = selectBillItem(bill.getItems(), "Seleccione el producto de la cuenta");
                        if (line == null) {
                            break;
                        }
                        int quantity = reader.readInt("Nueva cantidad (0 para quitar): ");
                        restaurant.updateBillItemQuantity(bill.getId(), line.getMenuItem().getId(), quantity);
                        autoSaveAndExport();
                        IO.println("Cantidad actualizada.");
                        break;
                    }
                    case "4": {
                        Bill bill = selectBill(restaurant.getOpenBills(), "Seleccione una cuenta abierta");
                        if (bill == null) {
                            break;
                        }
                        BillItem line = selectBillItem(bill.getItems(), "Seleccione el producto a quitar");
                        if (line == null) {
                            break;
                        }
                        restaurant.removeItemFromBill(bill.getId(), line.getMenuItem().getId());
                        autoSaveAndExport();
                        IO.println("Producto quitado.");
                        break;
                    }
                    case "5":
                        printBills(restaurant.getOpenBills());
                        break;
                    case "6": {
                        Bill bill = selectBill(restaurant.getOpenBills(), "Seleccione la cuenta a cerrar");
                        if (bill == null) {
                            break;
                        }
                        boolean isTemp = bill.getTable() instanceof TemporaryTable;
                        double total = restaurant.closeBill(bill.getId());
                        autoSaveAndExport();
                        if (isTemp) {
                            IO.println("Cuenta cerrada y mesa temporal eliminada. Total: $" + String.format("%.2f", total));
                        } else {
                            IO.println("Cuenta cerrada y mesa liberada. Total: $" + String.format("%.2f", total));
                        }
                        break;
                    }
                    default:
                        IO.println("Opcion invalida.");
                        break;
                }
            } catch (Exception e) {
                IO.println("Error: " + e.getMessage());
            }
        }
    }

    private void searchAndReportSection() {
        while (true) {
            IO.println("\n--- BUSQUEDAS Y REPORTES ---");
            IO.println("1. Buscar cuentas por mesa");
            IO.println("2. Buscar cuentas por estado");
            IO.println("3. Buscar cuentas por fecha (AAAA-MM-DD)");
            IO.println("4. Reporte de ventas por rango de fechas");
            IO.println("5. Ver historial de cuentas cerradas");
            IO.println("0. Volver");
            String option = reader.readString("Opcion: ");

            if (option.equals("0")) {
                return;
            }

            try {
                switch (option) {
                    case "1": {
                        Table table = selectTable(restaurant.getTables(), "Seleccione una mesa");
                        if (table == null) {
                            break;
                        }
                        printBills(restaurant.getBillsByTable(table.getId()));
                        break;
                    }
                    case "2": {
                        Bill.OrderStatus status = selectOrderStatus();
                        if (status == null) {
                            break;
                        }
                        printBills(restaurant.getBillsByStatus(status));
                        break;
                    }
                    case "3": {
                        String dateStr = reader.readString("Fecha AAAA-MM-DD (0 para cancelar): ");
                        if (dateStr.equals("0")) {
                            break;
                        }
                        LocalDate date = LocalDate.parse(dateStr);
                        printBills(restaurant.getBillsByDate(date));
                        break;
                    }
                    case "4": {
                        String startStr = reader.readString("Fecha inicial AAAA-MM-DD (0 para cancelar): ");
                        if (startStr.equals("0")) {
                            break;
                        }
                        String endStr = reader.readString("Fecha final AAAA-MM-DD (0 para cancelar): ");
                        if (endStr.equals("0")) {
                            break;
                        }
                        LocalDate start = LocalDate.parse(startStr);
                        LocalDate end = LocalDate.parse(endStr);
                        List<Bill> closed = restaurant.getClosedBillsInPeriod(start, end);
                        double total = restaurant.calculateSalesInPeriod(start, end);
                        printBills(closed);
                        IO.println("Total ventas: $" + String.format("%.2f", total));
                        break;
                    }
                    case "5":
                        printBills(restaurant.getClosedBills());
                        IO.println("Ventas totales: $" + String.format("%.2f", restaurant.calculateTotalSales()));
                        break;
                    default:
                        IO.println("Opcion invalida.");
                        break;
                }
            } catch (Exception e) {
                IO.println("Error: " + e.getMessage());
            }
        }
    }

    private void decisionSupportSection() {
        IO.println("\n--- APOYO A DECISIONES: PEDIDOS ABIERTOS POR TIEMPO ---");
        List<Bill> delayed = restaurant.getPrioritizedDelayedOpenBills();
        if (delayed.isEmpty()) {
            IO.println("No hay pedidos abiertos.");
            return;
        }
        for (int billIndex = 0; billIndex < delayed.size(); billIndex++) {
            Bill currentBill = delayed.get(billIndex);
            long elapsedMinutes = currentBill.getElapsedMinutes();
            String alert = "[NORMAL]";
            if (elapsedMinutes >= 30) {
                alert = "[URGENTE]";
            } else if (elapsedMinutes >= 15) {
                alert = "[ATENCION]";
            }
            IO.println((billIndex + 1) + ". " + alert + " " + currentBill.getId()
                    + " | Mesa: " + currentBill.getTable().getId()
                    + " | Estado: " + currentBill.getStatus()
                    + " | Tiempo: " + elapsedMinutes + " min"
                    + " | Total: $" + String.format("%.2f", currentBill.calculateTotal()));
        }
    }

    private MenuItem selectMenuItem(List<MenuItem> items, String title) {
        if (items == null || items.isEmpty()) {
            IO.println("No hay productos disponibles para seleccionar.");
            return null;
        }
        IO.println("\n" + title + ":");
        for (int itemIndex = 0; itemIndex < items.size(); itemIndex++) {
            MenuItem item = items.get(itemIndex);
            String stateLabel = item.isAvailable() ? "[DISPONIBLE]" : "[AGOTADO]";
            IO.println((itemIndex + 1) + ". " + stateLabel + " " + item.getItemDetails());
        }
        IO.println("0. Volver");
        int choice = reader.readInt("Seleccione un numero: ");
        if (choice == 0) {
            return null;
        }
        if (choice < 1 || choice > items.size()) {
            IO.println("Seleccion fuera de rango.");
            return null;
        }
        return items.get(choice - 1);
    }

    private Table selectTable(List<Table> tables, String title) {
        if (tables == null || tables.isEmpty()) {
            IO.println("No hay mesas disponibles para seleccionar.");
            return null;
        }
        IO.println("\n" + title + ":");
        for (int tableIndex = 0; tableIndex < tables.size(); tableIndex++) {
            IO.println((tableIndex + 1) + ". " + tables.get(tableIndex).getTableDetails());
        }
        IO.println("0. Volver");
        int choice = reader.readInt("Seleccione un numero: ");
        if (choice == 0) {
            return null;
        }
        if (choice < 1 || choice > tables.size()) {
            IO.println("Seleccion fuera de rango.");
            return null;
        }
        return tables.get(choice - 1);
    }

    private Bill selectBill(List<Bill> bills, String title) {
        if (bills == null || bills.isEmpty()) {
            IO.println("No hay cuentas disponibles para seleccionar.");
            return null;
        }
        IO.println("\n" + title + ":");
        for (int billIndex = 0; billIndex < bills.size(); billIndex++) {
            Bill currentBill = bills.get(billIndex);
            IO.println((billIndex + 1) + ". " + currentBill.getId()
                    + " | Mesa: " + currentBill.getTable().getId()
                    + " | Estado: " + currentBill.getStatus()
                    + " | Total: $" + String.format("%.2f", currentBill.calculateTotal()));
        }
        IO.println("0. Volver");
        int choice = reader.readInt("Seleccione un numero: ");
        if (choice == 0) {
            return null;
        }
        if (choice < 1 || choice > bills.size()) {
            IO.println("Seleccion fuera de rango.");
            return null;
        }
        return bills.get(choice - 1);
    }

    private BillItem selectBillItem(List<BillItem> lines, String title) {
        if (lines == null || lines.isEmpty()) {
            IO.println("La cuenta no tiene productos.");
            return null;
        }
        IO.println("\n" + title + ":");
        for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
            IO.println((lineIndex + 1) + ". " + lines.get(lineIndex).getLineSummary());
        }
        IO.println("0. Volver");
        int choice = reader.readInt("Seleccione un numero: ");
        if (choice == 0) {
            return null;
        }
        if (choice < 1 || choice > lines.size()) {
            IO.println("Seleccion fuera de rango.");
            return null;
        }
        return lines.get(choice - 1);
    }

    private Bill.OrderStatus selectOrderStatus() {
        IO.println("1. OPEN");
        IO.println("2. CLOSED");
        IO.println("0. Volver");
        String option = reader.readString("Seleccione estado: ");
        switch (option) {
            case "1":
                return Bill.OrderStatus.OPEN;
            case "2":
                return Bill.OrderStatus.CLOSED;
            case "0":
                return null;
            default:
                IO.println("Opcion invalida.");
                return null;
        }
    }

    // Automatically saves serialized state and updates CSV files.
    public void autoSaveAndExport() {
        try {
            DataPersistence.saveRestaurant(restaurant, DataPersistence.DEFAULT_DATA_PATH);
            CsvExporter.exportMenuCsv(restaurant, CsvImporter.DEFAULT_MENU_CSV);
            CsvExporter.exportTablesCsv(restaurant, CsvImporter.DEFAULT_TABLES_CSV);
            CsvExporter.exportSalesReportCsv(
                    restaurant,
                    LocalDate.of(2000, 1, 1),
                    LocalDate.now().plusDays(1),
                    "data/sales_report.csv");
        } catch (Exception e) {
            IO.println("Aviso al guardar/exportar: " + e.getMessage());
        }
    }

    private void printMenuItems(List<MenuItem> items) {
        if (items == null || items.isEmpty()) {
            IO.println("No se encontraron productos.");
            return;
        }
        for (int itemIndex = 0; itemIndex < items.size(); itemIndex++) {
            MenuItem item = items.get(itemIndex);
            String stateLabel = item.isAvailable() ? "[DISPONIBLE]" : "[AGOTADO]";
            IO.println((itemIndex + 1) + ". " + stateLabel + " " + item.getItemDetails());
        }
    }

    private void printTables(List<Table> tables) {
        if (tables == null || tables.isEmpty()) {
            IO.println("No se encontraron mesas.");
            return;
        }
        for (int tableIndex = 0; tableIndex < tables.size(); tableIndex++) {
            IO.println((tableIndex + 1) + ". " + tables.get(tableIndex).getTableDetails());
        }
    }

    private void printBills(List<Bill> bills) {
        if (bills == null || bills.isEmpty()) {
            IO.println("No se encontraron cuentas.");
            return;
        }
        for (int billIndex = 0; billIndex < bills.size(); billIndex++) {
            Bill currentBill = bills.get(billIndex);
            IO.println((billIndex + 1) + ". Cuenta " + currentBill.getId()
                    + " | Mesa: " + currentBill.getTable().getId()
                    + " | Estado: " + currentBill.getStatus()
                    + " | Fecha: " + currentBill.getCreatedAt().toLocalDate()
                    + " | Total: $" + String.format("%.2f", currentBill.calculateTotal()));
            List<BillItem> lines = currentBill.getItems();
            for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
                IO.println("   * " + lines.get(lineIndex).getLineSummary());
            }
        }
    }
}