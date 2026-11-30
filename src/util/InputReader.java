package util;

// Simple console input helper using Java 25 IO.
public class InputReader {

    // Reads a text line.
    public String readString(String prompt) {
        String input = IO.readln(prompt);
        if (input == null) {
            return "";
        }
        return input.trim();
    }

    // Reads an integer number.
    public int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readString(prompt));
            } catch (NumberFormatException e) {
                IO.println("Ingrese un numero entero valido.");
            }
        }
    }

    // Reads a decimal number.
    public double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readString(prompt));
            } catch (NumberFormatException e) {
                IO.println("Ingrese un numero decimal valido.");
            }
        }
    }

    // Reads yes/no and returns true for yes and false for no.
    public boolean readYesNo(String prompt) {
        while (true) {
            String answer = readString(prompt).toLowerCase();
            if (answer.equals("s") || answer.equals("si")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            IO.println("Escriba si o no.");
        }
    }
}