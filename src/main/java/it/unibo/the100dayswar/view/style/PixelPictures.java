package it.unibo.the100dayswar.view.style;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.DoubleFunction;

import javax.swing.Icon;
import javax.swing.ImageIcon;

import it.unibo.the100dayswar.commons.utilities.impl.IconLoader;

/**
 * Utility class that prepares the images for the views, only once for each size.
 */
public final class PixelPictures {
    /** The side of the icons, in the squares of the drawing. */
    public static final int ICON_SIDE = 16;

    private static final String ICONS = "/icons/";
    private static final String FORMAT = ".png";
    private static final Map<String, Image> ORIGINALS = new ConcurrentHashMap<>();
    private static final Map<String, Image> REDUCED = new ConcurrentHashMap<>();

    /**
     * Private constructor to hide the implicit public one.
     */
    private PixelPictures() {
    }

    /**
     * Returns an icon of the game, whose squares stay regular.
     *
     * @param name the name of the icon
     * @param times how many times it is enlarged
     * @return the icon
     */
    public static Icon icon(final String name, final int times) {
        final Image original = getOriginal(ICONS + name + FORMAT);
        return new Picture(ICON_SIDE * times, ICON_SIDE * times, zoom -> original);
    }

    /**
     * Returns an image reduced to the given size without losing details, whatever the zoom of the screen is.
     *
     * @param path the path of the image
     * @param width the width of the reduced image, whose proportions do not change
     * @return the reduced image
     */
    public static Icon picture(final String path, final int width) {
        final Image original = getOriginal(path);
        final int height = Math.max(1, width * original.getHeight(null) / original.getWidth(null));
        return new Picture(width, height, zoom -> REDUCED.computeIfAbsent(path + width * zoom, key ->
            reduce(original, (int) Math.ceil(width * zoom), (int) Math.ceil(height * zoom))));
    }

    /**
     * Forgets the images reduced so far, for example because their size is not needed any more.
     */
    public static void clear() {
        REDUCED.clear();
    }

    /**
     * Returns an image with its own size.
     *
     * @param path the path of the image
     * @return the image, transparent if it cannot be loaded
     */
    private static Image getOriginal(final String path) {
        return ORIGINALS.computeIfAbsent(path, key -> Optional.ofNullable(((ImageIcon) IconLoader.loadIcon(key)).getImage())
            .orElseGet(() -> new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)));
    }

    /**
     * Reduces an image.
     *
     * @param image the image
     * @param width the new width
     * @param height the new height
     * @return the reduced image, already loaded
     */
    private static Image reduce(final Image image, final int width, final int height) {
        return new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH)).getImage();
    }

    /**
     * Class that models an image drawn with a fixed size.
     */
    private static final class Picture implements Icon {
        private final int width;
        private final int height;
        private final DoubleFunction<Image> images;

        /**
         * Constructor of the picture.
         *
         * @param width the width with which it is drawn
         * @param height the height with which it is drawn
         * @param images the image to draw for each zoom of the screen
         */
        Picture(final int width, final int height, final DoubleFunction<Image> images) {
            this.width = width;
            this.height = height;
            this.images = images;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void paintIcon(final Component component, final Graphics graphics, final int x, final int y) {
            // The zoom is negative when the image is mirrored
            final double zoom = graphics instanceof Graphics2D screen ? Math.abs(screen.getTransform().getScaleX()) : 1;
            graphics.drawImage(images.apply(zoom), x, y, width, height, null);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int getIconWidth() {
            return this.width;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int getIconHeight() {
            return this.height;
        }
    }
}
