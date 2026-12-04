package com.shop.util;

import java.io.Console;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Reads user input from the console. Every method keeps asking until the
 * input is valid, so invalid input never crashes the application.
 *
 * <p>If the input stream is closed (Ctrl+D), the methods throw
 * {@link java.util.NoSuchElementException}; the caller should end the program cleanly.</p>
 */
public final class InputHelper {

    private static final Scanner SCANNER = new Scanner(System.in, StandardCharsets.UTF_8);

    /**
     * A plain decimal number. Scientific notation is rejected on purpose: a huge
     * exponent would make later calculations fail.
     */
    private static final Pattern PLAIN_DECIMAL = Pattern.compile("-?\\d{1,15}(\\.\\d{1,10})?");

    /** Not used: this class only has static methods. */
    private InputHelper() {
    }

    /**
     * Reads one line of text (may be empty). A real terminal is read through
     * {@link Console}, which knows the encoding of the terminal (important for Turkish
     * letters on Windows). Redirected input is read as UTF-8.
     *
     * @param prompt text shown before the cursor
     * @return the trimmed line
     */
    public static String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        Console console = System.console();
        if (console == null) {
            return SCANNER.nextLine().trim();
        }
        String line = console.readLine();
        if (line == null) {
            throw new java.util.NoSuchElementException("Input closed");
        }
        return line.trim();
    }

    /**
     * Reads a line that must not be empty.
     *
     * @param prompt text shown before the cursor
     * @return the accepted, non-empty line
     */
    public static String readNonEmpty(String prompt) {
        return readMatching(prompt, s -> !s.isEmpty(), "Input cannot be empty.");
    }

    /**
     * Reads a line that satisfies a rule.
     *
     * @param prompt       text shown before the cursor
     * @param rule         returns true for acceptable input
     * @param errorMessage shown when the rule fails
     * @return the accepted line
     */
    public static String readMatching(String prompt, Predicate<String> rule, String errorMessage) {
        while (true) {
            String line = readLine(prompt);
            if (rule.test(line)) {
                return line;
            }
            ConsoleUtil.error(errorMessage);
        }
    }

    /**
     * Reads an integer within a range.
     *
     * @param prompt text shown before the cursor
     * @param min    smallest accepted value
     * @param max    largest accepted value
     * @return the accepted number
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // falls through to the error message
            }
            ConsoleUtil.error("Please enter a whole number between " + min + " and " + max + ".");
        }
    }

    /**
     * Reads a plain decimal number that is not below a minimum, or nothing.
     * A comma is accepted as the decimal separator.
     *
     * @param prompt text shown before the cursor
     * @param min    smallest accepted value
     * @return the accepted number, or {@code null} if the user pressed Enter to cancel
     */
    public static BigDecimal readOptionalDecimal(String prompt, BigDecimal min) {
        while (true) {
            String line = readLine(prompt).replace(',', '.');
            if (line.isEmpty()) {
                return null;
            }
            if (PLAIN_DECIMAL.matcher(line).matches()) {
                BigDecimal value = new BigDecimal(line);
                if (value.compareTo(min) >= 0) {
                    return value;
                }
            }
            ConsoleUtil.error("Please enter a plain number that is at least " + min
                    + " (for example 149.90), or press Enter to cancel.");
        }
    }

    /**
     * Reads an integer within a range, or nothing.
     *
     * @param prompt text shown before the cursor
     * @param min    smallest accepted value
     * @param max    largest accepted value
     * @return the accepted number, or {@code null} if the user pressed Enter to cancel
     */
    public static Integer readOptionalInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return null;
            }
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // falls through to the error message
            }
            ConsoleUtil.error("Please enter a whole number between " + min + " and " + max
                    + ", or press Enter to cancel.");
        }
    }

    /**
     * Asks a yes/no question; accepts y/yes/n/no (case-insensitive).
     *
     * @param prompt the question, without the "(y/n)" part
     * @return {@code true} for yes, {@code false} for no
     */
    public static boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt + " (y/n): ").toLowerCase();
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            ConsoleUtil.error("Please answer y or n.");
        }
    }

    /**
     * Reads a password. The typed characters are hidden when a real terminal is available.
     *
     * @param prompt text shown before the cursor
     * @return the typed password
     */
    public static String readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword(prompt);
            if (chars == null) {
                throw new java.util.NoSuchElementException("Input closed");
            }
            return new String(chars);
        }
        return readLine(prompt);
    }
}
