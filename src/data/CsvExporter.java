package data;

import domain.BeverageItem;
import domain.Bill;
import domain.MenuItem;
import domain.Restaurant;
import domain.Table;
import domain.TemporaryTable;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

// Exports restaurant menu items, tables, and sales reports to CSV files.
public class CsvExporter {

    private CsvExporter() {
    }

    public static void exportMenuCsv(Restaurant restaurant, String filePath) throws IOException {
        if (restaurant == null) {
            throw new IllegalArgumentException("El restaurante no puede ser nulo.");
        }
        File file = prepareFile(filePath, CsvImporter.DEFAULT_MENU_CSV);
        List<MenuItem> items = restaurant.getMenuItems();

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write("id,type,name,description,price,available,alcoholic,volume_ml");
            writer.newLine();

            for (int i = 0; i < items.size(); i++) {
                MenuItem item = items.get(i);
                String type = (item instanceof BeverageItem) ? "BEVERAGE" : "FOOD";
                String alcoholic = "false";
                String volume = "0.0";
                if (item instanceof BeverageItem) {
                    BeverageItem bev = (BeverageItem) item;
                    alcoholic = String.valueOf(bev.isAlcoholic());
                    volume = String.valueOf(bev.getVolumeMl());
                }
                String line = escapeCsv(item.getId()) + ","
                        + escapeCsv(type) + ","
                        + escapeCsv(item.getName()) + ","
                        + escapeCsv(item.getDescription()) + ","
                        + item.getPrice() + ","
                        + item.isAvailable() + ","
                        + alcoholic + ","
                        + volume;
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public static void exportTablesCsv(Restaurant restaurant, String filePath) throws IOException {
        if (restaurant == null) {
            throw new IllegalArgumentException("El restaurante no puede ser nulo.");
        }
        File file = prepareFile(filePath, CsvImporter.DEFAULT_TABLES_CSV);
        List<Table> tables = restaurant.getTables();

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write("id,type,capacity,status,note");
            writer.newLine();

            for (int i = 0; i < tables.size(); i++) {
                Table table = tables.get(i);
                String note = "";
                if (table instanceof TemporaryTable) {
                    note = ((TemporaryTable) table).getNote();
                }
                String line = escapeCsv(table.getId()) + ","
                        + escapeCsv(table.getTableType()) + ","
                        + table.getCapacity() + ","
                        + escapeCsv(table.getStatus().name()) + ","
                        + escapeCsv(note);
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public static void exportSalesReportCsv(
            Restaurant restaurant,
            LocalDate startDate,
            LocalDate endDate,
            String filePath) throws IOException {
        if (restaurant == null) {
            throw new IllegalArgumentException("El restaurante no puede ser nulo.");
        }
        File file = prepareFile(filePath, "data/sales_report.csv");
        List<Bill> closedBills = restaurant.getClosedBillsInPeriod(startDate, endDate);
        double totalSales = restaurant.calculateSalesInPeriod(startDate, endDate);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write("bill_id,table_id,date,status,total");
            writer.newLine();

            for (int i = 0; i < closedBills.size(); i++) {
                Bill bill = closedBills.get(i);
                String tableId = (bill.getTable() != null) ? bill.getTable().getId() : "";
                String line = escapeCsv(bill.getId()) + ","
                        + escapeCsv(tableId) + ","
                        + bill.getCreatedAt().toLocalDate() + ","
                        + escapeCsv(bill.getStatus().name()) + ","
                        + bill.calculateTotal();
                writer.write(line);
                writer.newLine();
            }

            writer.write("TOTAL,,,," + totalSales);
            writer.newLine();
        }
    }

    private static File prepareFile(String filePath, String fallbackPath) {
        String target = (filePath == null || filePath.isBlank()) ? fallbackPath : filePath.trim();
        File file = new File(target);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        return file;
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String cleaned = value.replace("\"", "\"\"");
        if (needsQuotes) {
            return "\"" + cleaned + "\"";
        }
        return cleaned;
    }
}