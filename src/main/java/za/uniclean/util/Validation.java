package za.uniclean.util;

/** Thrown when user input breaks a rule. The message is safe to show to the user. */
public class Validation extends RuntimeException {
    public Validation(String message) {
        super(message);
    }

    public static String required(String value, String field, int max) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) throw new Validation(field + " is required.");
        if (v.length() > max) throw new Validation(field + " must be " + max + " characters or fewer.");
        return v;
    }

    public static String optional(String value, int max, String field) {
        String v = value == null ? "" : value.trim();
        if (v.length() > max) throw new Validation(field + " must be " + max + " characters or fewer.");
        return v.isEmpty() ? null : v;
    }

    public static int whole(String value, String field, int min) {
        try {
            int n = Integer.parseInt(value == null ? "" : value.trim());
            if (n < min) throw new Validation(field + " must be at least " + min + ".");
            return n;
        } catch (NumberFormatException e) {
            throw new Validation(field + " must be a whole number.");
        }
    }

    public static String email(String value, boolean required) {
        String v = value == null ? "" : value.trim().toLowerCase();
        if (v.isEmpty()) {
            if (required) throw new Validation("Email is required.");
            return null;
        }
        if (v.length() > 120 || !v.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new Validation("Enter a valid email address.");
        return v;
    }

    public static String phone(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return null;
        if (!v.matches("^[+0-9 ()-]{7,20}$")) throw new Validation("Enter a valid phone number.");
        return v;
    }
}
