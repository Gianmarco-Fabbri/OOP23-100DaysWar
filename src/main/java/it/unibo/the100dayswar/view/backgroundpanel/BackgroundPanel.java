package it.unibo.the100dayswar.view.backgroundpanel;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.commons.utilities.impl.IconLoader;

/**
 * Class that models a panel with an image as background.
 * The image covers the whole panel keeping its proportions, what is left over is cut.
 */
@SuppressFBWarnings(value = "SE_TRANSIENT_FIELD_NOT_RESTORED", justification = "The views are never serialized")
public class BackgroundPanel extends JPanel {
    /** The anchor that keeps visible the top of the image. */
    public static final double TOP = 0;

    /** The anchor that keeps visible the center of the image. */
    public static final double CENTER = 0.5;

    private static final long serialVersionUID = 1L;
    private static final Color NO_SHADE = new Color(0, 0, 0, 0);

    private final transient ImageIcon backgroundImage;
    private final double anchor;
    private final Color shade;
    private transient BufferedImage picture;

    /**
     * Constructor of a panel that keeps visible the center of the image.
     *
     * @param imagePath the path of the image
     */
    public BackgroundPanel(final String imagePath) {
        this(imagePath, CENTER);
    }

    /**
     * Constructor of a panel that keeps visible a part of the image.
     *
     * @param imagePath the path of the image
     * @param anchor the part that stays visible, from 0 for the top to 1 for the bottom
     */
    public BackgroundPanel(final String imagePath, final double anchor) {
        this(imagePath, anchor, NO_SHADE);
    }

    /**
     * Constructor of a panel whose image is covered by a color.
     *
     * @param imagePath the path of the image
     * @param anchor the part that stays visible, from 0 for the top to 1 for the bottom
     * @param shade the color, not opaque
     */
    public BackgroundPanel(final String imagePath, final double anchor, final Color shade) {
        this.backgroundImage = (ImageIcon) IconLoader.loadIcon(imagePath);
        this.anchor = anchor;
        this.shade = shade;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(final Graphics graphics) {
        super.paintComponent(graphics);
        final double scale = ((Graphics2D) graphics).getTransform().getScaleX();
        final int width = (int) Math.ceil(getWidth() * scale);
        final int height = (int) Math.ceil(getHeight() * scale);
        // The image is resized only when the size of the panel changes
        if (picture == null || picture.getWidth() != width || picture.getHeight() != height) {
            picture = drawPicture(Math.max(1, width), Math.max(1, height));
        }
        graphics.drawImage(picture, 0, 0, getWidth(), getHeight(), this);
    }

    private BufferedImage drawPicture(final int width, final int height) {
        final BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final Graphics2D graphics = result.createGraphics();
        if (backgroundImage.getIconWidth() > 0) {
            final double scale = Math.max(
                (double) width / backgroundImage.getIconWidth(),
                (double) height / backgroundImage.getIconHeight());
            final int imageWidth = (int) Math.ceil(backgroundImage.getIconWidth() * scale);
            final int imageHeight = (int) Math.ceil(backgroundImage.getIconHeight() * scale);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(backgroundImage.getImage(),
                (width - imageWidth) / 2, (int) ((height - imageHeight) * anchor), imageWidth, imageHeight, null);
        }
        graphics.setColor(shade);
        graphics.fillRect(0, 0, width, height);
        graphics.dispose();
        return result;
    }
}
