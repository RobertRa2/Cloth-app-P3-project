package wardrobe.validation;

import wardrobe.model.ClothingCategory;
import wardrobe.model.UserRole;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

// Validates all user inputs before they enter domain models, sockets, or JDBC queries
public class InputValidator {

    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".webp", ".gif", ".bmp"
    );

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.-]{3,24}$");
    private static final Pattern ITEM_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{2,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    // Validates that menu choice is an integer within the allowed range
    public static int validateMenuOption(String rawInput, int min, int max) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu selection cannot be empty.");
        }
        try {
            int val = Integer.parseInt(rawInput.trim());
            if (val < min || val > max) {
                throw new IllegalArgumentException(String.format(
                        "Invalid option '%d'. Please select a number between %d and %d.", val, min, max));
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid input: '" + rawInput.trim() + "' is not a valid number.");
        }
    }

    // Validates non-empty strings with length boundaries and guards against SQL/control tokens
    public static String validateText(String rawInput, String fieldName, int minLen, int maxLen) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty or whitespace.");
        }
        String trimmed = rawInput.trim();
        if (trimmed.length() < minLen) {
            throw new IllegalArgumentException(String.format(
                    "%s must have at least %d characters (provided: %d).", fieldName, minLen, trimmed.length()));
        }
        if (trimmed.length() > maxLen) {
            throw new IllegalArgumentException(String.format(
                    "%s cannot exceed %d characters (provided: %d).", fieldName, maxLen, trimmed.length()));
        }
        rejectUnsafeDatabaseCharacters(trimmed, fieldName);
        return trimmed;
    }

    // Extra safeguard before sending strings toward SQL statements
    public static void rejectUnsafeDatabaseCharacters(String value, String fieldName) {
        if (value.contains(";") || value.contains("--") || value.contains("/*")
                || value.contains("*/") || value.indexOf('\0') >= 0) {
            throw new IllegalArgumentException(fieldName + " contains forbidden characters (';', '--', '/*').");
        }
    }

    public static String validateItemId(String rawInput) {
        String id = validateText(rawInput, "Item ID", 2, 20);
        if (!ITEM_ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException(
                    "Item ID can only contain letters, digits, '-' or '_' (2-20 characters).");
        }
        return id.toUpperCase(Locale.ROOT);
    }

    public static String validateUsername(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        String clean = rawInput.trim();
        if (!USERNAME_PATTERN.matcher(clean).matches()) {
            throw new IllegalArgumentException(
                    "Username must be 3-24 characters using only letters, digits, '.', '_' or '-'.");
        }
        return clean;
    }

    public static String validatePassword(String rawInput) {
        if (rawInput == null || rawInput.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (rawInput.length() < 4 || rawInput.length() > 64) {
            throw new IllegalArgumentException("Password must be between 4 and 64 characters long.");
        }
        if (rawInput.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Password contains invalid control characters.");
        }
        return rawInput;
    }

    public static String validateEmail(String rawInput) {
        String clean = validateText(rawInput, "Email", 5, 80);
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            throw new IllegalArgumentException("Invalid email format: '" + clean + "'.");
        }
        return clean;
    }

    public static UserRole validateRole(String rawInput) {
        return UserRole.fromString(rawInput);
    }

    // Validates clothing category by name or by index (1-5)
    public static ClothingCategory validateCategory(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Category selection cannot be empty.");
        }
        String clean = rawInput.trim().toUpperCase(Locale.ROOT);
        try {
            int num = Integer.parseInt(clean);
            ClothingCategory[] cats = ClothingCategory.values();
            if (num >= 1 && num <= cats.length) {
                return cats[num - 1];
            }
        } catch (NumberFormatException ignored) {
            // Not a number, proceed to check enum name
        }

        try {
            return ClothingCategory.fromString(clean);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid category '" + rawInput +
                    "'. Options: TOP (1), BOTTOM (2), FOOTWEAR (3), OUTERWEAR (4), ACCESSORY (5).");
        }
    }

    // Checks that the photo path ends with a valid image extension and has no path traversal / unsafe tokens
    public static String validateImagePath(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Image path cannot be empty.");
        }
        String path = rawInput.trim();
        rejectUnsafeDatabaseCharacters(path, "Image path");
        if (path.contains("..")) {
            throw new IllegalArgumentException("Image path cannot contain parent directory traversal ('..').");
        }
        String lower = path.toLowerCase(Locale.ROOT);

        boolean hasValidExt = false;
        for (String ext : ALLOWED_IMAGE_EXTENSIONS) {
            if (lower.endsWith(ext)) {
                hasValidExt = true;
                break;
            }
        }

        if (!hasValidExt) {
            throw new IllegalArgumentException(String.format(
                    "Invalid image path '%s'. Image file must end with one of %s",
                    path, ALLOWED_IMAGE_EXTENSIONS));
        }

        return path;
    }

    // Validates avatar height in centimeters (100 to 230 cm)
    public static int validateHeight(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Height cannot be empty.");
        }
        try {
            int height = Integer.parseInt(rawInput.trim());
            if (height < 100 || height > 230) {
                throw new IllegalArgumentException("Height must be a realistic value between 100 and 230 cm.");
            }
            return height;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Height must be an integer number of centimeters (e.g. 175).");
        }
    }

    // Validates TCP socket port range
    public static int validatePort(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Server port cannot be empty.");
        }
        try {
            int port = Integer.parseInt(rawInput.trim());
            if (port < 1024 || port > 65535) {
                throw new IllegalArgumentException("Port must be between 1024 and 65535.");
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid port number: '" + rawInput.trim() + "'.");
        }
    }

    // Validates JDBC connection string before initializing the database driver
    public static String validateJdbcUrl(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("JDBC database URL cannot be empty.");
        }
        String clean = rawInput.trim();
        if (!clean.startsWith("jdbc:")) {
            throw new IllegalArgumentException("Database URL must start with 'jdbc:'.");
        }
        return clean;
    }

    // Validates boolean confirmation inputs (Y/N, YES/NO, 1/0)
    public static boolean validateYesNo(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Confirmation choice cannot be empty. Please answer Y or N.");
        }
        String clean = rawInput.trim().toUpperCase(Locale.ROOT);
        if (clean.equals("Y") || clean.equals("YES") || clean.equals("1")) {
            return true;
        }
        if (clean.equals("N") || clean.equals("NO") || clean.equals("0")) {
            return false;
        }
        throw new IllegalArgumentException("Invalid choice '" + rawInput.trim() + "'. Expected Y/N (or Yes/No).");
    }
}
