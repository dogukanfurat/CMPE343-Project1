package com.shop.ui;

import com.shop.util.ConsoleUtil;

/**
 * Plays the ASCII animations shown when the application starts and when it exits.
 *
 * <p>The startup animation draws a logo line by line and then fills a progress bar.
 * The shutdown animation empties a progress bar and prints a goodbye message.
 * Colors come from {@link ConsoleUtil}, so they are switched off automatically
 * when the {@code NO_COLOR} environment variable is set.</p>
 */
public final class Animation {

    /** The "SHOP" logo, one array element per line. */
    private static final String[] LOGO = {
        " ____   _   _   ___   ____  ",
        "/ ___| | | | | / _ \\ |  _ \\ ",
        "\\___ \\ | |_| || | | || |_) |",
        " ___) ||  _  || |_| ||  __/ ",
        "|____/ |_| |_| \\___/ |_|    "
    };

    private static final int LINE_DELAY_MS = 120;
    private static final int BAR_STEP_DELAY_MS = 35;
    /** Number of characters inside the progress bar; kept short so the line fits narrow terminals. */
    private static final int BAR_WIDTH = 20;

    private Animation() {
    }

    /**
     * Clears the screen, draws the logo line by line and fills a progress bar.
     * Call this once, when the application starts.
     */
    public static void playStartup() {
        ConsoleUtil.clear();
        for (String line : LOGO) {
            System.out.println(ConsoleUtil.CYAN + ConsoleUtil.BOLD + line + ConsoleUtil.RESET);
            pause(LINE_DELAY_MS);
        }
        System.out.println();
        ConsoleUtil.info("  CMPE 343 E-Commerce");
        System.out.println();
        playProgressBar("Loading", true);
        System.out.println();
        System.out.println();
    }

    /**
     * Empties a progress bar and prints a goodbye message.
     * Call this once, just before the application ends.
     */
    public static void playShutdown() {
        System.out.println();
        playProgressBar("Closing", false);
        System.out.println();
        ConsoleUtil.success("Thank you for shopping with us. Goodbye!");
    }

    /**
     * Draws a progress bar on one line, redrawing it in place with a carriage return.
     *
     * @param label  text shown before the bar
     * @param fillUp {@code true} to fill the bar from empty to full, {@code false} to empty it
     */
    private static void playProgressBar(String label, boolean fillUp) {
        for (int step = 0; step <= BAR_WIDTH; step++) {
            int filled = fillUp ? step : BAR_WIDTH - step;
            int percent = filled * 100 / BAR_WIDTH;
            String bar = "";
            for (int i = 0; i < BAR_WIDTH; i++) {
                bar = bar + (i < filled ? "#" : " ");
            }
            // Pad the percentage to a fixed width so no old characters stay when the text gets shorter.
            String percentText = percent + "%";
            while (percentText.length() < 4) {
                percentText = percentText + " ";
            }
            System.out.print("\r" + ConsoleUtil.YELLOW + label + " [" + bar + "] " + percentText
                    + ConsoleUtil.RESET);
            System.out.flush();
            pause(BAR_STEP_DELAY_MS);
        }
        System.out.println();
    }

    /**
     * Waits for the given time. If the thread is interrupted, the wait ends early
     * and the interrupt flag is restored.
     *
     * @param millis how long to wait, in milliseconds
     */
    private static void pause(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
