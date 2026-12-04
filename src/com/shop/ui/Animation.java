package com.shop.ui;

import com.shop.util.ConsoleUtil;

/**
 * Plays the ASCII animations shown when the application starts and when it exits.
 *
 * <p>The startup animation draws a rainbow-colored logo line by line and makes the colors
 * shimmer across it, types out the application title letter by letter, shows a spinner
 * and then fills a progress bar.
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

    /** One color per logo line, so the logo looks like a rainbow. */
    private static final String[] LOGO_COLORS = {
        ConsoleUtil.BLUE,
        ConsoleUtil.YELLOW,
        ConsoleUtil.GREEN,
        ConsoleUtil.CYAN,
        ConsoleUtil.RED
    };

    /** The characters of the spinner; they are shown one after another. */
    private static final String[] SPINNER_FRAMES = {"|", "/", "-", "\\"};

    private static final String TITLE = "CMPE 343 E-Commerce";

    /** The cursor can only be moved up when colors/ANSI codes are enabled. */
    private static final boolean ANSI_ENABLED = System.getenv("NO_COLOR") == null;

    private static final int LINE_DELAY_MS = 100;
    private static final int SHIMMER_FRAMES = 10;
    private static final int SHIMMER_DELAY_MS = 90;
    private static final int TYPING_DELAY_MS = 35;
    private static final int SPINNER_DELAY_MS = 100;
    private static final int SPINNER_ROUNDS = 8;
    private static final int BAR_STEP_DELAY_MS = 30;
    /** Number of characters inside the progress bar; kept short so the line fits narrow terminals. */
    private static final int BAR_WIDTH = 20;

    /**
     * Not used: this class only has static methods.
     */
    private Animation() {
    }

    /**
     * Clears the screen, draws the rainbow logo and makes its colors shimmer, types the
     * title, shows a spinner and fills a progress bar.
     * Call this once, when the application starts.
     */
    public static void playStartup() {
        ConsoleUtil.clear();
        for (int i = 0; i < LOGO.length; i++) {
            printLogoLine(i, 0);
            pause(LINE_DELAY_MS);
        }
        playShimmer();
        System.out.println();
        typeText("  " + TITLE);
        System.out.println();
        playSpinner("Opening the shop");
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
     * Prints one logo line in a rainbow color. The shift moves the colors down the logo,
     * so the same line gets a different color in every shimmer frame.
     *
     * @param line  index of the logo line to print
     * @param shift how many colors the rainbow is moved
     */
    private static void printLogoLine(int line, int shift) {
        String color = LOGO_COLORS[(line + shift) % LOGO_COLORS.length];
        System.out.println(color + ConsoleUtil.BOLD + LOGO[line] + ConsoleUtil.RESET);
    }

    /**
     * Redraws the finished logo several times, each time with the colors moved by one line,
     * so the rainbow seems to flow down the logo. Skipped when colors are disabled.
     */
    private static void playShimmer() {
        if (!ANSI_ENABLED) {
            return;
        }
        for (int frame = 1; frame <= SHIMMER_FRAMES; frame++) {
            // Move the cursor up to the first logo line, then draw the logo again.
            System.out.print("\u001B[" + LOGO.length + "A");
            for (int i = 0; i < LOGO.length; i++) {
                printLogoLine(i, frame);
            }
            System.out.flush();
            pause(SHIMMER_DELAY_MS);
        }
    }

    /**
     * Prints a text one character at a time, like a typewriter, and ends the line.
     *
     * @param text the text to type
     */
    private static void typeText(String text) {
        System.out.print(ConsoleUtil.CYAN + ConsoleUtil.BOLD);
        for (int i = 0; i < text.length(); i++) {
            System.out.print(text.charAt(i));
            System.out.flush();
            pause(TYPING_DELAY_MS);
        }
        System.out.println(ConsoleUtil.RESET);
    }

    /**
     * Shows a small rotating symbol (| / - \) next to a label for a short time,
     * then replaces the line with a green check mark.
     *
     * @param label text shown next to the spinner
     */
    private static void playSpinner(String label) {
        for (int round = 0; round < SPINNER_ROUNDS; round++) {
            String frame = SPINNER_FRAMES[round % SPINNER_FRAMES.length];
            System.out.print("\r" + ConsoleUtil.YELLOW + label + " " + frame + ConsoleUtil.RESET);
            System.out.flush();
            pause(SPINNER_DELAY_MS);
        }
        // The finished line is longer than the spinner line, so no old characters stay.
        System.out.println("\r" + ConsoleUtil.GREEN + "✔ " + label + " done" + ConsoleUtil.RESET);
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
