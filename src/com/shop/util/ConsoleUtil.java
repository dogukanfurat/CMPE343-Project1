package com.shop.util;

import java.util.List;

/**
 * Colored console output helpers. Colors are disabled when the NO_COLOR
 * environment variable is set.
 */
public final class ConsoleUtil {

    private static final boolean COLOR = System.getenv("NO_COLOR") == null;

    /** Turns all colors and styles off again. */
    public static final String RESET = code("\u001B[0m");
    /** Bold text. */
    public static final String BOLD = code("\u001B[1m");
    /** Red text, used for errors. */
    public static final String RED = code("\u001B[31m");
    /** Green text, used for success messages. */
    public static final String GREEN = code("\u001B[32m");
    /** Yellow text, used for warnings. */
    public static final String YELLOW = code("\u001B[33m");
    /** Blue text, used for headers. */
    public static final String BLUE = code("\u001B[34m");
    /** Cyan text, used for information. */
    public static final String CYAN = code("\u001B[36m");

    /**
     * Not used: this class only has static methods.
     */
    private ConsoleUtil() {
    }

    /**
     * Returns the escape code, or an empty text when colors are disabled.
     *
     * @param ansi the ANSI escape code
     * @return the code, or "" if colors are off
     */
    private static String code(String ansi) {
        return COLOR ? ansi : "";
    }

    /**
     * Clears the screen and the scroll-back history, so old output cannot be
     * scrolled into view (no effect when colors are disabled).
     */
    public static void clear() {
        if (COLOR) {
            System.out.print("\u001B[H\u001B[2J\u001B[3J");
            System.out.flush();
        }
    }

    /** Waits for Enter, so a message stays readable before the screen is cleared. */
    public static void pause() {
        InputHelper.readLine("Press Enter to continue...");
    }

    /**
     * Prints a green success message.
     *
     * @param message the text to show
     */
    public static void success(String message) {
        System.out.println(GREEN + "✔ " + message + RESET);
    }

    /**
     * Prints a red error message.
     *
     * @param message the text to show
     */
    public static void error(String message) {
        System.out.println(RED + "✘ " + message + RESET);
    }

    /**
     * Prints a yellow warning message.
     *
     * @param message the text to show
     */
    public static void warning(String message) {
        System.out.println(YELLOW + "! " + message + RESET);
    }

    /**
     * Prints a cyan information message.
     *
     * @param message the text to show
     */
    public static void info(String message) {
        System.out.println(CYAN + message + RESET);
    }

    /**
     * Prints a bold blue section header between two lines.
     *
     * @param title the header text
     */
    public static void header(String title) {
        String line = "═".repeat(Math.max(title.length() + 4, 40));
        System.out.println(BLUE + BOLD + line + RESET);
        System.out.println(BLUE + BOLD + "  " + title + RESET);
        System.out.println(BLUE + BOLD + line + RESET);
    }

    /**
     * Prints a simple left-aligned table.
     *
     * @param headers column titles
     * @param rows    table rows; each row has one cell per column
     */
    public static void printTable(String[] headers, List<String[]> rows) {
        int[] width = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            width[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                width[i] = Math.max(width[i], row[i].length());
            }
        }
        System.out.println(BOLD + formatRow(headers, width) + RESET);
        System.out.println("-".repeat(formatRow(headers, width).length()));
        for (String[] row : rows) {
            System.out.println(formatRow(row, width));
        }
    }

    /**
     * Builds one table row with every cell padded to its column width.
     *
     * @param cells the cells of the row
     * @param width the width of each column
     * @return the formatted row
     */
    private static String formatRow(String[] cells, int[] width) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            sb.append(String.format("%-" + width[i] + "s", cells[i]));
            if (i < cells.length - 1) {
                sb.append(" | ");
            }
        }
        return sb.toString();
    }
}
