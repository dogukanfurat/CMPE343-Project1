package com.shop.util;

import java.util.List;

/**
 * Colored console output helpers. Colors are disabled when the NO_COLOR
 * environment variable is set.
 */
public final class ConsoleUtil {

    private static final boolean COLOR = System.getenv("NO_COLOR") == null;

    public static final String RESET = code("\u001B[0m");
    public static final String BOLD = code("\u001B[1m");
    public static final String RED = code("\u001B[31m");
    public static final String GREEN = code("\u001B[32m");
    public static final String YELLOW = code("\u001B[33m");
    public static final String BLUE = code("\u001B[34m");
    public static final String CYAN = code("\u001B[36m");

    private ConsoleUtil() {
    }

    private static String code(String ansi) {
        return COLOR ? ansi : "";
    }

    /** Clears the screen (no effect when colors are disabled). */
    public static void clear() {
        if (COLOR) {
            System.out.print("\u001B[H\u001B[2J");
            System.out.flush();
        }
    }

    /** Waits for Enter, so a message stays readable before the screen is cleared. */
    public static void pause() {
        InputHelper.readLine("Press Enter to continue...");
    }

    /** Prints a green success message. */
    public static void success(String message) {
        System.out.println(GREEN + "✔ " + message + RESET);
    }

    /** Prints a red error message. */
    public static void error(String message) {
        System.out.println(RED + "✘ " + message + RESET);
    }

    /** Prints a yellow warning message. */
    public static void warning(String message) {
        System.out.println(YELLOW + "! " + message + RESET);
    }

    /** Prints a cyan information message. */
    public static void info(String message) {
        System.out.println(CYAN + message + RESET);
    }

    /** Prints a bold blue section header between two lines. */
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
