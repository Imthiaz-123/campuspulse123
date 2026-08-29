package campuspulse.util;

import java.time.LocalDate;

/**
 * Validation helpers for user input in CampusPulse forms.
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    /** Returns null if the value is non-blank, otherwise an error message. */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return fieldName + " is required.";
        }
        return null;
    }

    /** Returns null if the value parses as a non-negative double, otherwise an error message. */
    public static String requireNonNegativeNumber(String value, String fieldName) {
        String req = requireText(value, fieldName);
        if (req != null) {
            return req;
        }
        try {
            double parsed = Double.parseDouble(value.trim());
            if (parsed < 0) {
                return fieldName + " cannot be negative.";
            }
            return null;
        } catch (NumberFormatException e) {
            return fieldName + " must be a valid number.";
        }
    }

    /**
     * Validates a utility reading entry.
     * Returns null on success, or an error message.
     */
    public static String validateReading(String previousText, String currentText, LocalDate date) {
        if (date == null) {
            return "Date is required.";
        }
        String prevErr = requireNonNegativeNumber(previousText, "Previous reading");
        if (prevErr != null) {
            return prevErr;
        }
        String curErr = requireNonNegativeNumber(currentText, "Current reading");
        if (curErr != null) {
            return curErr;
        }
        double prev = Double.parseDouble(previousText.trim());
        double cur = Double.parseDouble(currentText.trim());
        if (cur < prev) {
            return "Current reading cannot be less than previous reading.";
        }
        return null;
    }
}
