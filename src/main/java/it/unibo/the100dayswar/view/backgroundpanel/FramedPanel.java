package it.unibo.the100dayswar.view.backgroundpanel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;

import javax.swing.BorderFactory;

import it.unibo.the100dayswar.view.style.PixelPainter;

/**
 * Class that models an image inside a wooden frame, on which a small panel can be placed.
 */
public class FramedPanel extends BackgroundPanel {
    private static final long serialVersionUID = 1L;
    private static final Dimension SIZE = new Dimension(500, 600);
    private static final int FRAME = 5;
    private static final int SIDE = 44;
    private static final int BOTTOM = 40;

    /**
     * Constructor of the panel.
     *
     * @param imagePath the path of the image
     */
    public FramedPanel(final String imagePath) {
        super(imagePath);
        super.setPreferredSize(SIZE);
        super.setLayout(new BorderLayout());
        super.setBorder(BorderFactory.createEmptyBorder(SIDE, SIDE, BOTTOM, SIDE));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(final Graphics graphics) {
        super.paintComponent(graphics);
        PixelPainter.frame(graphics, 0, 0, getWidth(), getHeight(), FRAME);
    }
}
