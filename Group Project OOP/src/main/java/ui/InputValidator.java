package ui;

import java.util.regex.Pattern;

public class InputValidator {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9]{3,20}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^.{6,}$");

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }
    
    public static int parseIntSafe(String input, int min, int max) {
        try {
            int val = Integer.parseInt(input);
            if (val >= min && val <= max) return val;
        } catch (NumberFormatException e) {
            return -1;
        }
        return -1;
    }
}