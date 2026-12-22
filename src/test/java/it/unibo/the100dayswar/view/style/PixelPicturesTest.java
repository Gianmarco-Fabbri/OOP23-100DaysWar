package it.unibo.the100dayswar.view.style;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.Icon;

import org.junit.jupiter.api.Test;

/**
 * Test suite for PixelPictures.
 */
class PixelPicturesTest {
    private static final String SOLDIER = "/units/soldier/soldier1.png";
    private static final int SIDE = 48;
    private static final double[] ZOOMS = {1, 1.25, 1.5, 2};

    /**
     * Test that a picture fills its space with every zoom of the screen, also when it is mirrored.
     */
    @Test
    void testPictureWithEveryZoom() {
        final Icon soldier = PixelPictures.picture(SOLDIER, SIDE);
        assertEquals(SIDE, soldier.getIconWidth());
        for (final double zoom : ZOOMS) {
            assertNotEquals(0, countPixels(soldier, zoom, false), "The picture should be drawn with the zoom " + zoom);
            assertEquals(countPixels(soldier, zoom, false), countPixels(soldier, zoom, true),
                    "The mirrored picture should be the same with the zoom " + zoom);
        }
    }

    /**
     * Test that an icon is enlarged a whole number of times.
     */
    @Test
    void testIcon() {
        for (int times = 1; times <= 3; times++) {
            final Icon coin = PixelPictures.icon("coin", times);
            assertEquals(times * PixelPictures.ICON_SIDE, coin.getIconWidth());
            assertEquals(times * PixelPictures.ICON_SIDE, coin.getIconHeight());
        }
    }

    /**
     * Test that the views can also be drawn without a picture.
     */
    @Test
    void testMissingPicture() {
        assertEquals(0, countPixels(PixelPictures.picture("/missing.png", SIDE), 1, false));
    }

    /**
     * Draws a picture on a transparent image.
     *
     * @param picture the picture
     * @param zoom the zoom of the screen
     * @param mirrored true to draw the picture from right to left
     * @return the number of pixels that are not transparent
     */
    private long countPixels(final Icon picture, final double zoom, final boolean mirrored) {
        final int side = (int) Math.ceil(SIDE * zoom);
        final BufferedImage image = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);
        final Graphics2D graphics = image.createGraphics();
        graphics.scale(zoom, zoom);
        if (mirrored) {
            graphics.translate(SIDE, 0);
            graphics.scale(-1, 1);
        }
        picture.paintIcon(null, graphics, 0, 0);
        graphics.dispose();
        long pixels = 0;
        for (int i = 0; i < side * side; i++) {
            pixels += image.getRGB(i % side, i / side) == 0 ? 0 : 1;
        }
        return pixels;
    }
}
