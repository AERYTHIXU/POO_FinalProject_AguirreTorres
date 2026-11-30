package ui;

import data.CsvImporter;
import data.DataPersistence;
import domain.Restaurant;

// Entry point for the restaurant management console application.
public class Main {

    public static void main(String[] args) {
        Restaurant restaurant = new Restaurant("RESTAURANT ORDER MANAGEMENT");

        try {
            Restaurant loadedRestaurant = DataPersistence.loadRestaurant(DataPersistence.DEFAULT_DATA_PATH);
            if (loadedRestaurant != null) {
                restaurant = loadedRestaurant;
            }
        } catch (Exception loadException) {
            IO.println("Aviso al cargar datos guardados: " + loadException.getMessage());
        }

        try {
            CsvImporter.importMenuCsv(restaurant, CsvImporter.DEFAULT_MENU_CSV);
            CsvImporter.importTablesCsv(restaurant, CsvImporter.DEFAULT_TABLES_CSV);
        } catch (Exception importException) {
            IO.println("Aviso al importar CSV: " + importException.getMessage());
        }

        ConsoleUI consoleInterface = new ConsoleUI(restaurant);
        consoleInterface.start();
    }
}