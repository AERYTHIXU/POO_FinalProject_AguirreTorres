package util;

import java.util.List;

// Helper class to generate formatted IDs and prevent duplicates in memory.
public class IdManager {

    public static String generateAndRegisterId(int numericId, String prefix, String currentId,
            List<String> classExistingIds) {
        if (numericId < 0) {
            throw new IllegalArgumentException("The ID number cannot be negative.");
        }

        String formattedId = String.format("%s%03d", prefix, numericId);

        if (classExistingIds.contains(formattedId) && !formattedId.equals(currentId)) {
            throw new IllegalArgumentException("The ID " + formattedId + " is already registered.");
        }

        if (currentId != null) {
            classExistingIds.remove(currentId);
        }

        classExistingIds.add(formattedId);
        return formattedId;
    }
}