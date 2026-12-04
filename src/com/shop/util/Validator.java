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
    private static final int MIN_PASSWORD_LENGTH = 6;

    /**
     * Not used: this class only has static methods.
     */
    private Validator() {
    }

    /**
     * Checks a user name.
     *
     * @param s the user name to check
     * @return true for 3-30 characters made of letters, digits and underscores
     */
    public static boolean isValidUsername(String s) {
        return s != null && USERNAME.matcher(s).matches();
    }

    /**
     * Checks a first or last name. Turkish letters are allowed.
     *
     * @param s the name to check
     * @return true for a person name of 2-50 characters (letters, spaces, hyphens, apostrophes)
     */
    public static boolean isValidName(String s) {
        return s != null && NAME.matcher(s.trim()).matches();
    }

    /**
     * Rule for new passwords: at least {@link #minPasswordLength()} characters and at least one letter.
     * The rule is only checked at registration, so older accounts with shorter passwords can still log in.
     *
     * @param s the password to check
     * @return true if the password follows the rule
     */
    public static boolean isValidPassword(String s) {
        return s != null && s.length() >= MIN_PASSWORD_LENGTH && s.chars().anyMatch(Character::isLetter);
    }

    /**
     * Describes the password rule.
     *
     * @return a one-line description of the password rule, for prompts and error messages
     */
    public static String passwordRule() {
        return "at least " + MIN_PASSWORD_LENGTH + " characters, including at least one letter";
    }

    /**
     * Checks an e-mail address.
     *
     * @param s the address to check
     * @return true for a well-formed e-mail address
     */
    public static boolean isValidEmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    /**
     * Checks a price typed as text. A comma is accepted as the decimal separator.
     *
     * @param s the text to check
     * @return true if the text is a non-negative decimal number
     */
    public static boolean isValidPrice(String s) {
        try {
            return s != null && new BigDecimal(s.trim().replace(',', '.')).signum() >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Returns the minimum password length.
     *
     * @return the minimum password length, for use in prompts
     */
    public static int minPasswordLength() {
        return MIN_PASSWORD_LENGTH;
    }
}
