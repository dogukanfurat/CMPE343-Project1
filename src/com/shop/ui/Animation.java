package com.shop.ui;

import com.shop.util.ConsoleUtil;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Plays the ASCII animations shown when the application starts and when it exits.
 *
 * <p>The startup animation shows an online shop in ASCII art: the mouse clicks a product,
 * which jumps into a passing shopping cart. Then it types out the application title letter
 * by letter, shows a spinner and fills a progress bar.
 * The shutdown animation empties a progress bar and prints a goodbye message.
 * Colors come from {@link ConsoleUtil}, so they are switched off automatically
 * when the {@code NO_COLOR} environment variable is set.</p>
 */
public final class Animation {

    /** The frames of the shop scene, a text file next to this class; frames are split by ~~~. */
    private static final String SCENE_FILE = "startup-animation.txt";

    /** The characters of the spinner; they are shown one after another. */
    private static final String[] SPINNER_FRAMES = {"|", "/", "-", "\\"};

    private static final String TITLE = "CMPE 343 E-Commerce";

    /** The cursor can only be moved when colors/ANSI codes are enabled. */
    private static final boolean ANSI_ENABLED = System.getenv("NO_COLOR") == null;

    private static final int FRAME_DELAY_MS = 170;
    /** The frame shown alone when ANSI codes are disabled: the product is in the cart. */
    private static final int STILL_FRAME = 12;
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
     * Clears the screen, plays the shop scene, types the title, shows a spinner and
     * fills a progress bar. Call this once, when the application starts.
     */
    public static void playStartup() {
        ConsoleUtil.clear();
        playScene();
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
     * Draws the frames of the shop scene on top of each other. When colors are disabled,
     * one frame is printed without color codes instead.
     */
    private static void playScene() {
        String[] frames = loadFrames();
        if (!ANSI_ENABLED) {
            if (frames.length > STILL_FRAME) {
                System.out.print(frames[STILL_FRAME].replaceAll("\u001B\\[[0-9;]*m", ""));
            }
            return;
        }
        for (String frame : frames) {
            // Move the cursor home and erase, so the frame replaces the previous one.
            System.out.print("\u001B[H\u001B[J" + frame);
            System.out.flush();
            pause(FRAME_DELAY_MS);
        }
    }

    /**
     * Reads the frames of the shop scene. A missing or unreadable file only means that
     * there is no scene; it never stops the application.
     *
     * @return the frames, empty if they cannot be read
     */
    private static String[] loadFrames() {
        try (InputStream in = Animation.class.getResourceAsStream(SCENE_FILE)) {
            if (in == null) {
                return new String[0];
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).split("~~~\\R");
        } catch (IOException e) {
            return new String[0];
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
