package it.unibo.the100dayswar.view.style;

import java.awt.Graphics;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Class that models a sheet of parchment inside a wooden frame, with an optional title on a plate.
 */
public class PixelPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int FRAME = 4;
    private static final int PLATE_HEIGHT = 32;
    private static final int PLATE_PADDING = 16;
    private static final int PADDING = 18;
    private static final int TITLE_GAP = 10;

    private final String title;

    /**
     * Constructor of a panel without a title.
     */
    public PixelPanel() {
        this("");
    }

    /**
     * Constructor of a panel with a title.
     *
     * @param title the title
     */
    public PixelPanel(final String title) {
        this.title = title;
        super.setOpaque(false);
        super.setBorder(BorderFactory.createEmptyBorder(
            title.isEmpty() ? PADDING : PLATE_HEIGHT + TITLE_GAP, PADDING, PADDING, PADDING));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(final Graphics graphics) {
        final int top = title.isEmpty() ? 0 : PLATE_HEIGHT / 2;
        PixelPainter.parchment(graphics, 0, top, getWidth(), getHeight() - top, FRAME);
        if (!title.isEmpty()) {
            final int textWidth = PixelPainter.textWidth(graphics, title, 2);
            final int x = (getWidth() - textWidth) / 2;
            PixelPainter.wood(graphics, x - PLATE_PADDING, 0, textWidth + 2 * PLATE_PADDING, PLATE_HEIGHT,
                PixelPainter.Look.NORMAL);
            PixelPainter.shadowedText(graphics, title, x, PLATE_HEIGHT / 4 + 1, 2, PixelStyle.GOLD);
        }
    }
}
