package data;

import domain.Bill;
import domain.MenuItem;
import domain.Restaurant;
import domain.Table;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// Handles saving and loading the Restaurant state using Java serialization.
public class DataPersistence {

    public static final String DEFAULT_DATA_PATH = "data/restaurant_data.ser";

    private DataPersistence() {
    }

    // Saves the Restaurant object to a binary file.
    public static void saveRestaurant(Restaurant restaurant, String filePath) throws IOException {
        if (restaurant == null) {
            throw new IllegalArgumentException("El restaurante no puede ser nulo.");
        }
        String targetPath = (filePath == null || filePath.isBlank()) ? DEFAULT_DATA_PATH : filePath.trim();
        File file = new File(targetPath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(file);
            ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(restaurant);
        }
    }

    // Loads a serialized Restaurant instance if the file exists.
    public static Restaurant loadRestaurant(String filePath) throws IOException, ClassNotFoundException {
        String targetPath = (filePath == null || filePath.isBlank()) ? DEFAULT_DATA_PATH : filePath.trim();
        File file = new File(targetPath);
        if (!file.exists()) {
            return null;
        }

        try (FileInputStream fis = new FileInputStream(file);
            ObjectInputStream ois = new ObjectInputStream(fis)) {
            Object loaded = ois.readObject();
            if (loaded instanceof Restaurant) {
                Restaurant restaurant = (Restaurant) loaded;
                syncRegisteredIds(restaurant);
                return restaurant;
            }
            throw new IOException("El archivo no contiene un objeto Restaurant valido.");
        }
    }

    private static void syncRegisteredIds(Restaurant restaurant) {
        if (restaurant == null) {
            return;
        }

        for (MenuItem item : restaurant.getMenuItems()) {
            MenuItem.registerLoadedId(item.getId());
        }

        for (Table table : restaurant.getTables()) {
            Table.registerLoadedId(table.getId());
        }

        for (Bill bill : restaurant.getBills()) {
            Bill.registerLoadedId(bill.getId());
        }
    }
}