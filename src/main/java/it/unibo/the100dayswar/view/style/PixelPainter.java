package it.unibo.the100dayswar.view.style;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Utility class that draws the wood, the parchment and the texts of the game.
 * Each drawing is made of squares and it is prepared only once for each size.
 */
public final class PixelPainter {
    private static final int SQUARE = PixelStyle.SQUARE;
    private static final int MAX_DRAWINGS = 48;
    private static final Map<String, BufferedImage> DRAWINGS = new LinkedHashMap<>(MAX_DRAWINGS, 0.75f, true);

    /** From the top to the bottom of a wooden plate. */
    private static final int[] WOOD = {0x8D5F41, 0x86593C, 0x7A5038, 0x6F4835, 0x684333, 0x5F3F34, 0x5B3D33};
    private static final int[] STAINS = {0xD2C3A0, 0xD8CCAD, 0xE6DEC8, 0xC9B48C};
    private static final int OUTLINE = 0x2A1D18;
    private static final int PARCHMENT = 0xDED4BA;
    private static final int GOLD = 0xDCCB6F;
    private static final int LIGHT_GOLD = 0xE9E3AE;
    private static final int ORANGE = 0xC97C12;
    private static final int DARK_ORANGE = 0xA05F0A;
    private static final int GROOVE = 0x6B4327;
    private static final int LIGHT_WOOD = 0xC8AE85;

    private static final int PLATE_BORDER = 3;
    private static final int GRAIN = 260;
    private static final int SHORTEST_VEIN = 5;
    private static final int FRAME_VEINS = 6;
    private static final int VEIN_LENGTH = 8;
    private static final int LONGEST_VEIN = 14;
    private static final int STAIN_AREA = 90;
    private static final double STAIN_DEPTH = 2.6;
    private static final int FONT_GRID = 8;
    private static final int OPAQUE = 0xFF000000;

    /**
     * Private constructor to hide the implicit public one.
     */
    private PixelPainter() {
    }

    /**
     * Enum that models the looks of a wooden plate.
     */
    public enum Look {
        /** At rest. */
        NORMAL(1, false),

        /** Under the pointer. */
        HOVER(1.18, false),

        /** While it is pressed. */
        PRESSED(0.74, false),

        /** When it cannot be used. */
        DISABLED(1, true);

        private static final int GREY_PARTS = 3;
        private static final double RED_LIGHT = 0.3;
        private static final double GREEN_LIGHT = 0.59;
        private static final double BLUE_LIGHT = 0.11;

        private final double brightness;
        private final boolean grey;

        /**
         * Constructor of the look.
         *
         * @param brightness how much the colours are lightened or darkened
         * @param grey true if the colours are faded
         */
        Look(final double brightness, final boolean grey) {
            this.brightness = brightness;
            this.grey = grey;
        }

        /**
         * Changes a color according to the look.
         *
         * @param rgb the color
         * @return the changed color
         */
        private Color shade(final int rgb) {
            final Color color = new Color(rgb);
            if (grey) {
                final int light = (int) (RED_LIGHT * color.getRed() + GREEN_LIGHT * color.getGreen()
                    + BLUE_LIGHT * color.getBlue());
                return new Color(fade(color.getRed(), light), fade(color.getGreen(), light), fade(color.getBlue(), light));
            }
            return new Color(lighten(color.getRed()), lighten(color.getGreen()), lighten(color.getBlue()));
        }

        private int fade(final int channel, final int light) {
            return (channel + GREY_PARTS * light) / (GREY_PARTS + 1);
        }

        private int lighten(final int channel) {
            return Math.min(Color.WHITE.getRed(), (int) (channel * brightness));
        }
    }

    /**
     * Draws a wooden plate, like the ones of the buttons.
     *
     * @param graphics the graphics
     * @param x the left side
     * @param y the top side
     * @param width the width
     * @param height the height
     * @param look the look
     */
    public static void wood(final Graphics graphics, final int x, final int y, final int width, final int height,
            final Look look) {
        final int w = width / SQUARE;
        final int h = height / SQUARE;
        paint(graphics, "wood" + look + w + "x" + h, x, y, () -> drawWood(w, h, look));
    }

    /**
     * Draws a sheet of parchment inside a wooden frame.
     *
     * @param graphics the graphics
     * @param x the left side
     * @param y the top side
     * @param width the width
     * @param height the height
     * @param border the thickness of the frame, in squares
     */
    public static void parchment(final Graphics graphics, final int x, final int y, final int width, final int height,
            final int border) {
        final int w = width / SQUARE;
        final int h = height / SQUARE;
        paint(graphics, "parchment" + border + "-" + w + "x" + h, x, y, () -> drawParchment(w, h, border));
    }

    /**
     * Draws only the wooden frame, so that what is inside stays visible.
     *
     * @param graphics the graphics
     * @param x the left side
     * @param y the top side
     * @param width the width
     * @param height the height
     * @param border the thickness of the frame, in squares
     */
    public static void frame(final Graphics graphics, final int x, final int y, final int width, final int height,
            final int border) {
        final int w = width / SQUARE;
        final int h = height / SQUARE;
        paint(graphics, "frame" + border + "-" + w + "x" + h, x, y, () -> drawFrame(w, h, border));
    }

    /**
     * Returns the thickness on the screen of a frame.
     *
     * @param border the thickness of its wood, in squares
     * @return the thickness with the outlines
     */
    public static int frameThickness(final int border) {
        return (border + 4) * SQUARE;
    }

    /**
     * Draws a bar that fills up.
     *
     * @param graphics the graphics
     * @param x the left side
     * @param y the top side
     * @param width the width
     * @param height the height
     * @param empty the color of the empty part
     */
    public static void bar(final Graphics graphics, final int x, final int y, final int width, final int height,
            final Color empty) {
        graphics.setColor(PixelStyle.INK);
        graphics.fillRect(x, y, width, height);
        graphics.setColor(empty);
        graphics.fillRect(x + SQUARE, y + SQUARE, width - 2 * SQUARE, height - 2 * SQUARE);
    }

    /**
     * Writes a text.
     *
     * @param graphics the graphics
     * @param text the text
     * @param x the left side
     * @param y the top side
     * @param times the size of the font, in multiples of 8 pixels
     * @param color the color
     */
    public static void text(final Graphics graphics, final String text, final int x, final int y, final int times,
            final Color color) {
        graphics.setFont(PixelStyle.font(times));
        graphics.setColor(color);
        graphics.drawString(text, x, y + FONT_GRID * times);
    }

    /**
     * Writes a text with its shadow, to be read also on wood and pictures.
     *
     * @param graphics the graphics
     * @param text the text
     * @param x the left side
     * @param y the top side
     * @param times the size of the font, in multiples of 8 pixels
     * @param color the color
     */
    public static void shadowedText(final Graphics graphics, final String text, final int x, final int y, final int times,
            final Color color) {
        text(graphics, text, x + times, y + times, times, PixelStyle.INK);
        text(graphics, text, x, y, times, color);
    }

    /**
     * Returns the width of a text.
     *
     * @param graphics the graphics
     * @param text the text
     * @param times the size of the font, in multiples of 8 pixels
     * @return the width
     */
    public static int textWidth(final Graphics graphics, final String text, final int times) {
        final Font font = PixelStyle.font(times);
        return graphics.getFontMetrics(font).stringWidth(text);
    }

    private static void paint(final Graphics graphics, final String name, final int x, final int y,
            final Supplier<BufferedImage> drawing) {
        final BufferedImage image;
        synchronized (DRAWINGS) {
            image = DRAWINGS.computeIfAbsent(name, key -> drawing.get());
            // Only the least recently used drawings are forgotten
            if (DRAWINGS.size() > MAX_DRAWINGS) {
                DRAWINGS.remove(DRAWINGS.keySet().iterator().next());
            }
        }
        graphics.drawImage(image, x, y, image.getWidth() * SQUARE, image.getHeight() * SQUARE, null);
    }

    private static BufferedImage drawWood(final int width, final int height, final Look look) {
        final BufferedImage image = createImage(width, height);
        final Graphics2D graphics = image.createGraphics();
        final Random random = createRandom(width, height);
        final int body = Math.max(1, height - 2 * PLATE_BORDER);
        fill(graphics, look.shade(OUTLINE), 0, 0, width, height);
        for (int y = 0; y < body; y++) {
            fill(graphics, look.shade(WOOD[y * WOOD.length / body]), 1, PLATE_BORDER + y, width - 2, 1);
        }
        for (int i = 0; i <= width * height / GRAIN + 2; i++) {
            final int y = random.nextInt(body);
            final int length = SHORTEST_VEIN + random.nextInt(Math.max(1, width / 4));
            final int tone = Math.min(WOOD.length - 1, y * WOOD.length / body + 1);
            final int x = 2 + random.nextInt(Math.max(1, width - length - 4));
            fill(graphics, look.shade(WOOD[tone]), x, PLATE_BORDER + y, length, 1);
        }
        fill(graphics, look.shade(LIGHT_GOLD), 1, 1, width - 2, 1);
        fill(graphics, look.shade(GOLD), 1, 2, width - 2, 1);
        fill(graphics, look.shade(GROOVE), 1, PLATE_BORDER, width - 2, 1);
        fill(graphics, look.shade(ORANGE), 1, height - PLATE_BORDER, width - 2, 1);
        fill(graphics, look.shade(DARK_ORANGE), 1, height - 2, width - 2, 1);
        for (int i = 0; i < PLATE_BORDER; i++) {
            final int side = PLATE_BORDER - i;
            fill(graphics, look.shade(ORANGE), 1, height - PLATE_BORDER - 1 - i, side, 1);
            fill(graphics, look.shade(ORANGE), width - 1 - side, height - PLATE_BORDER - 1 - i, side, 1);
        }
        graphics.dispose();
        cutCorners(image);
        return image;
    }

    private static BufferedImage drawFrame(final int width, final int height, final int border) {
        final BufferedImage image = createImage(width, height);
        final Graphics2D graphics = image.createGraphics();
        final Random random = createRandom(width, height);
        fill(graphics, new Color(OUTLINE), 0, 0, width, height);
        fill(graphics, new Color(LIGHT_WOOD), 1, 1, width - 2, height - 2);
        for (int i = 0; i < border; i++) {
            fill(graphics, new Color(WOOD[i * WOOD.length / border]), 2 + i, 2 + i, width - 2 * (2 + i), height - 2 * (2 + i));
        }
        for (int i = 0; i < (width + height) / FRAME_VEINS; i++) {
            final int depth = 2 + random.nextInt(border);
            final int length = PLATE_BORDER + random.nextInt(VEIN_LENGTH);
            final Color tone = new Color(WOOD[random.nextInt(WOOD.length)]);
            final int across = 4 + random.nextInt(Math.max(1, width - LONGEST_VEIN));
            fill(graphics, tone, across, random.nextBoolean() ? depth : height - 1 - depth, length, 1);
            final int down = 4 + random.nextInt(Math.max(1, height - LONGEST_VEIN));
            fill(graphics, tone, random.nextBoolean() ? depth : width - 1 - depth, down, 1, length);
        }
        final int gold = border + 2;
        fill(graphics, new Color(GOLD), gold, gold, width - 2 * gold, height - 2 * gold);
        fill(graphics, new Color(OUTLINE), gold + 1, gold + 1, width - 2 * (gold + 1), height - 2 * (gold + 1));
        final int stud = border + 1;
        for (final int x : new int[] {1, width - 1 - stud}) {
            for (final int y : new int[] {1, height - 1 - stud}) {
                fill(graphics, new Color(OUTLINE), x, y, stud, stud);
                fill(graphics, new Color(GOLD), x + 1, y + 1, stud - 2, stud - 2);
                fill(graphics, new Color(DARK_ORANGE), x + 2, y + 2, stud - PLATE_BORDER, stud - PLATE_BORDER);
            }
        }
        graphics.dispose();
        final int inside = border + 4;
        for (int y = inside; y < height - inside; y++) {
            for (int x = inside; x < width - inside; x++) {
                image.setRGB(x, y, 0);
            }
        }
        return image;
    }

    private static BufferedImage drawParchment(final int width, final int height, final int border) {
        final BufferedImage image = drawFrame(width, height, border);
        final Graphics2D graphics = image.createGraphics();
        final Random random = createRandom(height, width);
        final int inside = border + 4;
        final int w = Math.max(1, width - 2 * inside);
        final int h = Math.max(1, height - 2 * inside);
        fill(graphics, new Color(PARCHMENT), inside, inside, w, h);
        for (int i = 0; i < width * height / STAIN_AREA; i++) {
            // The stains are thicker near the edges
            final double edge = Math.pow(random.nextDouble(), STAIN_DEPTH) / 2;
            final double depth = random.nextBoolean() ? edge : 1 - edge;
            final double along = random.nextDouble();
            final boolean horizontal = random.nextBoolean();
            final int x = inside + (int) ((horizontal ? along : depth) * (w - PLATE_BORDER));
            final int y = inside + (int) ((horizontal ? depth : along) * (h - 2));
            fill(graphics, new Color(STAINS[random.nextInt(STAINS.length)]),
                x, y, 1 + random.nextInt(PLATE_BORDER), 1 + random.nextInt(2));
        }
        graphics.dispose();
        return image;
    }

    /**
     * Creates the numbers for the veins and the stains, that are always the same for drawings of the same size.
     *
     * @param width the width of the drawing
     * @param height the height of the drawing
     * @return the random numbers
     */
    private static Random createRandom(final int width, final int height) {
        return new Random(width * GRAIN + height);
    }

    private static BufferedImage createImage(final int width, final int height) {
        return new BufferedImage(Math.max(1, width), Math.max(1, height), BufferedImage.TYPE_INT_ARGB);
    }

    private static void fill(final Graphics graphics, final Color color, final int x, final int y, final int width,
            final int height) {
        graphics.setColor(color);
        graphics.fillRect(x, y, width, height);
    }

    private static void cutCorners(final BufferedImage image) {
        for (final int x : new int[] {0, image.getWidth() - 1}) {
            for (final int y : new int[] {0, image.getHeight() - 1}) {
                image.setRGB(x, y, image.getRGB(x, y) & ~OPAQUE);
            }
        }
    }
}
