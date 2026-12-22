package it.unibo.the100dayswar.view.map;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;

import javax.swing.Icon;

import it.unibo.the100dayswar.view.style.PixelPictures;

/**
 * Utility class that draws the grass of the map in squares, with the colours of the original image.
 */
final class GroundPainter {
    private static final String IMAGE_PATH = "/map/map.png";
    private static final int SEED = 100;
    private static final int ZONES = 34;
    private static final int TONES = 12;
    private static final int[] NOISE = {-9, 0, 0, 0, 0, 8};
    private static final int AREA_OF_A_TUFT = 110;
    private static final int TUFT_SHADE = -34;
    private static final int TUFT_LIGHT = 24;
    private static final int MARGIN = 3;

    /**
     * Private constructor to hide the implicit public one.
     */
    private GroundPainter() {
    }

    /**
     * Draws the grass.
     *
     * @param width the width, in squares
     * @param height the height, in squares
     * @return the image, in which each pixel is a square
     */
    static BufferedImage draw(final int width, final int height) {
        final BufferedImage ground = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final Icon reduced = PixelPictures.picture(IMAGE_PATH, ZONES);
        final BufferedImage zones =
            new BufferedImage(reduced.getIconWidth(), reduced.getIconHeight(), BufferedImage.TYPE_INT_RGB);
        reduced.paintIcon(null, zones.getGraphics(), 0, 0);
        final Graphics2D graphics = ground.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(zones, 0, 0, width, height, null);
        graphics.dispose();
        final Random random = new Random(SEED);
        addNoise(ground, random);
        addTufts(ground, random);
        return ground;
    }

    private static void addNoise(final BufferedImage ground, final Random random) {
        for (int y = 0; y < ground.getHeight(); y++) {
            for (int x = 0; x < ground.getWidth(); x++) {
                ground.setRGB(x, y, change(ground.getRGB(x, y), NOISE[random.nextInt(NOISE.length)]));
            }
        }
    }

    private static void addTufts(final BufferedImage ground, final Random random) {
        for (int i = 0; i < ground.getWidth() * ground.getHeight() / AREA_OF_A_TUFT; i++) {
            final int x = 1 + random.nextInt(Math.max(1, ground.getWidth() - MARGIN));
            final int y = 1 + random.nextInt(Math.max(1, ground.getHeight() - MARGIN));
            final int grass = ground.getRGB(x, y);
            ground.setRGB(x - 1, y - 1, change(grass, TUFT_SHADE));
            ground.setRGB(x, y, change(grass, TUFT_SHADE));
            ground.setRGB(x + 1, y - 1, change(grass, TUFT_LIGHT));
        }
    }

    /**
     * Rounds a color to one of the few tones of the map and makes it lighter or darker.
     *
     * @param rgb the color
     * @param light how much it becomes lighter, negative to make it darker
     * @return the changed color
     */
    private static int change(final int rgb, final int light) {
        final Color color = new Color(rgb);
        return new Color(
            change(color.getRed(), light, TONES),
            change(color.getGreen(), light, TONES),
            change(color.getBlue(), light, TONES)).getRGB();
    }

    private static int change(final int channel, final int light, final int tones) {
        return Math.max(0, Math.min(Color.WHITE.getRed(), (channel + tones / 2) / tones * tones + light));
    }
}
