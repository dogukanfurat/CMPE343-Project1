package com.shop.ui;

import com.shop.model.Coupon;
import com.shop.model.Order;
import com.shop.model.User;
import com.shop.service.CouponService;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.sql.SQLException;
import java.util.Random;

/**
 * The wheel of fortune shown after a completed purchase. The customer spins it
 * once per order.
 *
 * <p>The wheel is a round disc of eight colored slices with chasing lights on its rim
 * and a fixed pointer on top. It turns, slows down like a real wheel, stops with the
 * prize under the pointer, blinks and throws confetti. Only spaces, plain ASCII
 * characters and ANSI colors are used, so it looks the same in every console that
 * shows the application's colors. With NO_COLOR set, the cursor cannot be moved either,
 * so only the slices and the prize are listed.</p>
 *
 * <p>The prize is chosen by {@link CouponService#spin()} before the animation starts;
 * the animation only shows it.</p>
 *
 * @author Yağmur Çalkan
 * @version 2.0
 */
public class WheelOfFortune {

    /** Radius of the disc in lines. */
    private static final int RADIUS = 8;
    /** Number of lines one drawing of the wheel takes: pointer, disc, gap, prize box. */
    private static final int WHEEL_LINES = 2 + (2 * RADIUS + 1) + 1 + 3;
    /** Full turns the wheel makes before it stops. */
    private static final int TURNS = 4;
    /** Number of pictures drawn while the wheel turns. */
    private static final int FRAMES = 80;
    /** Wait between two pictures, in milliseconds. */
    private static final int FRAME_MS = 35;
    /** How many times the winning slice blinks at the end. */
    private static final int BLINKS = 5;
    /** Wait between two blinks, in milliseconds. */
    private static final int BLINK_MS = 180;
    /** Width of the prize box under the wheel. */
    private static final int BOX_WIDTH = 24;

    /** ANSI background color of each slice; all eight differ clearly, neighbors most of all. */
    private static final String[] SLICE_BACKGROUNDS = {"41", "106", "43", "44", "101", "42", "103", "45"};
    /** Text color that is easy to read on each slice color: black on light, white on dark. */
    private static final String[] SLICE_TEXT = {"97", "30", "30", "97", "30", "30", "30", "97"};
    /** Background used to light up the winning slice when it blinks. */
    private static final String FLASH_BACKGROUND = "107";
    /** Background of the hub in the middle of the wheel. */
    private static final String HUB_BACKGROUND = "47";
    /** Background of the rim with the lights. */
    private static final String RIM_BACKGROUND = "40";
    /** The two colors of the rim lights; they swap places so the lights seem to run. */
    private static final String[] LIGHT_COLORS = {"93", "97"};
    /** Colors of the confetti pieces. */
    private static final String[] CONFETTI_COLORS = {"91", "92", "93", "94", "95", "96"};
    /** Characters of the confetti pieces. */
    private static final char[] CONFETTI_CHARS = {'*', '+', 'o', '.', '~', '^'};

    /** Coupon rules and the wheel itself. */
    private final CouponService couponService = new CouponService();

    /** Random numbers for the confetti only; the prize comes from the coupon service. */
    private final Random confetti = new Random();

    /**
     * Lets the user spin the wheel for an order and shows the prize.
     * Errors are shown as messages; they never stop the application.
     *
     * @param user  the logged-in user
     * @param order the order that was just completed
     */
    public void play(User user, Order order) {
        System.out.println();
        ConsoleUtil.header("Wheel of Fortune");
        if (!canAnimate()) {
            printLegend();
        }
        System.out.println();
        if (canAnimate()) {
            drawWheel(0, "SPIN", -1, false, 0, "Spin to win a coupon!");
            System.out.println();
        }
        InputHelper.readLine("Press Enter to spin the wheel...");
        try {
            int winner = couponService.spin();
            Coupon coupon = couponService.awardPrize(user, order, winner);
            if (canAnimate()) {
                animate(winner);
                printConfetti();
            } else {
                ConsoleUtil.info("The wheel stops at: " + couponService.getSliceLabel(winner));
            }
            System.out.println();
            ConsoleUtil.success("You won: " + coupon.getDescription()
                    + "! Use it at a later checkout (" + coupon.getRequirement() + ").");
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
            ConsoleUtil.info("If you did not get a coupon, you can spin later from \"My coupons\".");
        }
    }

    /**
     * Turns the wheel on the spot where it was drawn before the prompt, slows it down
     * until the winning slice is under the pointer, and lets that slice blink.
     *
     * @param winner the index of the winning slice
     */
    private void animate(int winner) {
        double sliceAngle = 360.0 / couponService.getSliceCount();
        double target = TURNS * 360.0 + (360.0 - winner * sliceAngle) % 360.0;

        // Go back to the wheel drawn before the prompt (wheel, empty line, prompt line),
        // turn it there, and wipe the prompt line below it.
        System.out.print("\u001B[" + (WHEEL_LINES + 2) + "A\r");
        drawWheel(0, "SPIN", -1, false, 0, couponService.getSliceLabel(0));
        System.out.print(clearLine() + "\n" + clearLine() + "\u001B[1A\r");

        for (int frame = 1; frame <= FRAMES; frame++) {
            double t = (double) frame / FRAMES;
            double eased = 1 - Math.pow(1 - t, 3);
            double rotation = target * eased;
            int underPointer = sliceAt(0, rotation);
            sleep(FRAME_MS);
            redrawWheel(rotation, "", -1, false, frame, couponService.getSliceLabel(underPointer));
        }
        String prize = couponService.getSliceLabel(winner);
        for (int blink = 0; blink < BLINKS; blink++) {
            sleep(BLINK_MS);
            redrawWheel(target, "WIN!", winner, true, blink, prize);
            sleep(BLINK_MS);
            redrawWheel(target, "WIN!", winner, false, blink + 1, prize);
        }
    }

    /**
     * Moves the cursor back to the first line of the wheel and draws it again.
     *
     * @param rotation how far the wheel has turned, in degrees clockwise
     * @param hub      the text in the middle of the wheel
     * @param flashed  the slice that may be lit up, or -1 for none
     * @param flashOn  whether that slice is lit up now
     * @param phase    a counter that moves the rim lights
     * @param prize    the text shown in the box under the wheel
     */
    private void redrawWheel(double rotation, String hub, int flashed, boolean flashOn,
                             int phase, String prize) {
        System.out.print("\u001B[" + WHEEL_LINES + "A\r");
        drawWheel(rotation, hub, flashed, flashOn, phase, prize);
    }

    /**
     * Draws the pointer, the disc and the prize box.
     * Each line is cleared before it is written, so no old characters stay.
     *
     * @param rotation how far the wheel has turned, in degrees clockwise
     * @param hub      the text in the middle of the wheel
     * @param flashed  the slice that may be lit up, or -1 for none
     * @param flashOn  whether that slice is lit up now
     * @param phase    a counter that moves the rim lights
     * @param prize    the text shown in the box under the wheel
     */
    private void drawWheel(double rotation, String hub, int flashed, boolean flashOn,
                           int phase, String prize) {
        int width = 4 * RADIUS + 1;
        String margin = "  ";
        StringBuilder out = new StringBuilder();

        String pointerColor = esc("1;93");
        out.append(clearLine()).append(margin).append(center(pointerColor + "\\|/" + esc("0"), width, 3)).append('\n');
        out.append(clearLine()).append(margin).append(center(pointerColor + " V " + esc("0"), width, 3)).append('\n');

        int shown = flashed >= 0 ? flashed : sliceAt(0, rotation);
        boolean spinning = !"SPIN".equals(hub);
        int slices = couponService.getSliceCount();
        int legendTop = -(slices / 2);

        for (int row = -RADIUS; row <= RADIUS; row++) {
            out.append(clearLine()).append(margin);
            String current = "";
            for (int col = -2 * RADIUS; col <= 2 * RADIUS; col++) {
                double x = col / 2.0;
                double distance = Math.sqrt(x * x + row * row);
                String style;
                char ch = ' ';
                if (distance > RADIUS + 0.35) {
                    style = "0";
                } else if (distance > RADIUS - 0.65) {
                    int bulb = (int) Math.round(angleOf(x, row) / 12.0);
                    style = RIM_BACKGROUND + ";1;" + LIGHT_COLORS[(bulb + phase) % 2];
                    ch = '*';
                } else if (distance < 2.3) {
                    style = HUB_BACKGROUND + ";30";
                    ch = hubChar(hub, row, col);
                } else {
                    int slice = sliceAt(angleOf(x, row), rotation);
                    style = slice == flashed && flashOn ? FLASH_BACKGROUND : SLICE_BACKGROUNDS[slice];
                }
                if (!style.equals(current)) {
                    out.append(esc("0")).append(esc(style));
                    current = style;
                }
                out.append(ch);
            }
            out.append(esc("0"));
            int legendIndex = row - legendTop;
            if (legendIndex >= 0 && legendIndex < slices) {
                out.append(legendEntry(legendIndex, spinning && legendIndex == shown));
            }
            out.append('\n');
        }

        out.append(clearLine()).append('\n');
        String color = esc(SLICE_TEXT[shown] + ";" + SLICE_BACKGROUNDS[shown]);
        if (flashed >= 0 && flashOn) {
            color = esc("30;" + FLASH_BACKGROUND);
        }
        String border = "+" + "-".repeat(BOX_WIDTH - 2) + "+";
        out.append(clearLine()).append(margin).append(center(border, width, BOX_WIDTH)).append('\n');
        String text = "|" + color + center(prize, BOX_WIDTH - 2, prize.length()) + esc("0") + "|";
        out.append(clearLine()).append(margin).append(center(text, width, BOX_WIDTH)).append('\n');
        out.append(clearLine()).append(margin).append(center(border, width, BOX_WIDTH)).append('\n');

        System.out.print(out);
        System.out.flush();
    }

    /**
     * Returns the character of the hub at a cell: the hub text sits on the middle line.
     *
     * @param hub the text in the middle of the wheel
     * @param row the line of the cell, 0 is the middle
     * @param col the column of the cell, 0 is the middle
     * @return the character to draw there
     */
    private static char hubChar(String hub, int row, int col) {
        int start = -(hub.length() / 2);
        int index = col - start;
        if (row == 0 && index >= 0 && index < hub.length()) {
            return hub.charAt(index);
        }
        return ' ';
    }

    /**
     * Returns the angle of a point seen from the middle of the wheel:
     * 0 is straight up, and the angle grows clockwise up to 360.
     *
     * @param x   the horizontal distance from the middle (already halved for the font)
     * @param row the line distance from the middle, positive downwards
     * @return the angle in degrees, from 0 (inclusive) to 360 (exclusive)
     */
    private static double angleOf(double x, int row) {
        double degrees = Math.toDegrees(Math.atan2(x, -row));
        return degrees < 0 ? degrees + 360 : degrees;
    }

    /**
     * Returns the slice found at an angle of the screen when the wheel has turned.
     * Slice 0 is centered straight up when the wheel has not turned.
     *
     * @param screenAngle the angle on the screen, 0 is straight up, clockwise
     * @param rotation    how far the wheel has turned, in degrees clockwise
     * @return the index of the slice
     */
    private int sliceAt(double screenAngle, double rotation) {
        int slices = couponService.getSliceCount();
        double sliceAngle = 360.0 / slices;
        double onWheel = (screenAngle - rotation + sliceAngle / 2) % 360.0;
        if (onWheel < 0) {
            onWheel += 360.0;
        }
        return (int) (onWheel / sliceAngle) % slices;
    }

    /**
     * Builds one line of the legend shown to the right of the wheel:
     * the color of a slice, its prize, and an arrow if the pointer is on it.
     *
     * @param index  the slice index
     * @param marked whether the pointer is on this slice now
     * @return the text of the legend line
     */
    private String legendEntry(int index, boolean marked) {
        String label = String.format("%-11s", couponService.getSliceLabel(index));
        String arrow = marked ? esc("1;93") + "<--" + esc("0") : "   ";
        String text = marked ? esc("1") + label + esc("0") : label;
        return "    " + esc(SLICE_BACKGROUNDS[index]) + "  " + esc("0") + " " + text + arrow;
    }

    /**
     * Prints every slice in two lines of four. Used when colors are turned off,
     * because then the wheel itself is not drawn.
     */
    private void printLegend() {
        int slices = couponService.getSliceCount();
        StringBuilder line = new StringBuilder("  ");
        for (int i = 0; i < slices; i++) {
            String label = couponService.getSliceLabel(i);
            line.append(esc(SLICE_BACKGROUNDS[i])).append("  ").append(esc("0"))
                    .append(' ').append(String.format("%-12s", label));
            if (i % 4 == 3) {
                System.out.println(line);
                line = new StringBuilder("  ");
            }
        }
        if (line.length() > 2) {
            System.out.println(line);
        }
    }

    /**
     * Prints two lines of colored confetti under the wheel.
     */
    private void printConfetti() {
        int width = 4 * RADIUS + 1;
        for (int line = 0; line < 2; line++) {
            StringBuilder out = new StringBuilder("  ");
            for (int i = 0; i < width; i++) {
                if (confetti.nextInt(3) == 0) {
                    String color = CONFETTI_COLORS[confetti.nextInt(CONFETTI_COLORS.length)];
                    char piece = CONFETTI_CHARS[confetti.nextInt(CONFETTI_CHARS.length)];
                    out.append(esc("1;" + color)).append(piece).append(esc("0"));
                } else {
                    out.append(' ');
                }
            }
            System.out.println(out);
        }
    }

    /**
     * Tells whether the console understands color and cursor codes.
     * The same switch as the colors is used: NO_COLOR turns both off.
     *
     * @return {@code true} if the wheel can be drawn and animated
     */
    private static boolean canAnimate() {
        return !ConsoleUtil.RESET.isEmpty();
    }

    /**
     * Returns an ANSI color code, or nothing if colors are turned off.
     *
     * @param code the numbers of the code, for example "1;93"
     * @return the escape sequence or an empty text
     */
    private static String esc(String code) {
        return canAnimate() ? "\u001B[" + code + "m" : "";
    }

    /**
     * Returns the code that clears the current console line, or nothing if
     * cursor codes are turned off.
     *
     * @return the clear-line code or an empty text
     */
    private static String clearLine() {
        return canAnimate() ? "\u001B[2K" : "";
    }

    /**
     * Centers a text in a field. The visible length is given separately,
     * because color codes take characters but no room on the screen.
     *
     * @param text          the text, possibly with color codes
     * @param width         the width of the field
     * @param visibleLength the number of characters the text takes on the screen
     * @return the text with spaces on both sides
     */
    private static String center(String text, int width, int visibleLength) {
        int left = Math.max(0, (width - visibleLength) / 2);
        int right = Math.max(0, width - visibleLength - left);
        return " ".repeat(left) + text + " ".repeat(right);
    }

    /**
     * Waits for the given time; an interruption only ends the wait early.
     *
     * @param millis the time to wait in milliseconds
     */
    private static void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Creates a new wheel of fortune.
     */
    public WheelOfFortune() {
    }
}
