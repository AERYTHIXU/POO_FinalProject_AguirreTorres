package data;

import domain.Restaurant;
import domain.Table;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// Imports menu items and tables from CSV files into a Restaurant instance.
public class CsvImporter {

    public static final String DEFAULT_MENU_CSV = "data/menu_items.csv";
    public static final String DEFAULT_TABLES_CSV = "data/tables.csv";

    private CsvImporter() {
    }

    public static void importMenuCsv(Restaurant restaurant, String filePath) throws IOException {
        if (restaurant == null) {
            throw new IllegalArgumentException("El restaurante no puede ser nulo.");
        }
        String target = (filePath == null || filePath.isBlank()) ? DEFAULT_MENU_CSV : filePath.trim();
        File file = new File(target);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            if (line == null) {
                return;
            }
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 6) {
                    continue;
                }
                String id = cols.get(0).trim();
                String type = cols.get(1).trim().toUpperCase();
                String name = cols.get(2).trim();
                String description = cols.get(3).trim();
                double price = Double.parseDouble(cols.get(4).trim());
                boolean available = Boolean.parseBoolean(cols.get(5).trim());
                int numericId = extractNumericId(id, restaurant.getNextAvailableMenuItemNumber());

                if (restaurant.searchMenuItemById(id) != null) {
                    continue;
                }

                if (type.equals("BEVERAGE")) {
                    boolean alcoholic = cols.size() > 6 && Boolean.parseBoolean(cols.get(6).trim());
                    double volume = 0.0;
                    if (cols.size() > 7 && !cols.get(7).trim().isEmpty()) {
                        volume = Double.parseDouble(cols.get(7).trim());
                    }
                    var item = restaurant.addBeverageItem(numericId, name, description, price, alcoholic, volume);
                    item.setAvailable(available);
                } else {
                    var item = restaurant.addFoodItem(numericId, name, description, price);
                    item.setAvailable(available);
                }
            }
        }
    }

    public static void importTablesCsv(Restaurant restaurant, String filePath) throws IOException {
        if (restaurant == null) {
            throw new IllegalArgumentException("El restaurante no puede ser nulo.");
        }
        String target = (filePath == null || filePath.isBlank()) ? DEFAULT_TABLES_CSV : filePath.trim();
        File file = new File(target);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            if (line == null) {
                return;
            }
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 3) {
                    continue;
                }
                String id = cols.get(0).trim();
                String type = cols.get(1).trim().toUpperCase();
                int capacity = Integer.parseInt(cols.get(2).trim());
                String statusStr = (cols.size() > 3) ? cols.get(3).trim().toUpperCase() : "AVAILABLE";
                String note = (cols.size() > 4) ? cols.get(4).trim() : "";
                int numericId = extractNumericId(id, restaurant.getNextAvailableTableNumber());

                if (restaurant.searchTableById(id) != null) {
                    continue;
                }

                Table table;
                if (type.equals("TEMPORARY")) {
                    table = restaurant.createTemporaryTable(numericId, capacity, note);
                } else {
                    table = restaurant.createPermanentTable(numericId, capacity);
                }

                if (statusStr.equals("OCCUPIED")) {
                    table.setStatus(Table.TableStatus.OCCUPIED);
                } else {
                    table.setStatus(Table.TableStatus.AVAILABLE);
                }
            }
        }
    }

    private static int extractNumericId(String id, int fallback) {
        if (id == null || id.isEmpty()) {
            return fallback;
        }
        int end = id.length() - 1;
        while (end >= 0 && !Character.isDigit(id.charAt(end))) {
            end--;
        }
        if (end < 0) {
            return fallback;
        }
        int start = end;
        while (start >= 0 && Character.isDigit(id.charAt(start))) {
            start--;
        }
        try {
            int parsed = Integer.parseInt(id.substring(start + 1, end + 1));
            return parsed > 0 ? parsed : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }
}