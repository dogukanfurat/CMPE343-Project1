package com.shop.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Input validation rules shared by the whole application.
 * Names accept Turkish and other Unicode letters.
 */
public final class Validator {

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{3,30}$");
    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} '\\-]{0,48}\\p{L}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+$");
    private static final int MIN_PASSWORD_LENGTH = 4;

    private Validator() {
    }

    /** @return true for 3-30 characters made of letters, digits and underscores */
    public static boolean isValidUsername(String s) {
        return s != null && USERNAME.matcher(s).matches();
    }

    /** @return true for a person name of 2-50 characters (letters, spaces, hyphens, apostrophes) */
    public static boolean isValidName(String s) {
        return s != null && NAME.matcher(s.trim()).matches();
    }

    /** @return true if the password is long enough */
    public static boolean isValidPassword(String s) {
        return s != null && s.length() >= MIN_PASSWORD_LENGTH;
    }

    /** @return true for a well-formed e-mail address */
    public static boolean isValidEmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    /** @return true if the text is a non-negative decimal number */
    public static boolean isValidPrice(String s) {
        try {
            return s != null && new BigDecimal(s.trim().replace(',', '.')).signum() >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** @return the minimum password length, for use in prompts */
    public static int minPasswordLength() {
        return MIN_PASSWORD_LENGTH;
    }
}
