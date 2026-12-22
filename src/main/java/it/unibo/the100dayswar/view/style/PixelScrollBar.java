package it.unibo.the100dayswar.view.style;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Class that draws a scroll bar with the wood of the game.
 */
public class PixelScrollBar extends BasicScrollBarUI {
    private static final Color TRACK = new Color(0xC9AE7C);

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintTrack(final Graphics graphics, final JComponent component, final Rectangle bounds) {
        PixelPainter.bar(graphics, bounds.x, bounds.y, bounds.width, bounds.height, TRACK);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintThumb(final Graphics graphics, final JComponent component, final Rectangle bounds) {
        final PixelPainter.Look look;
        if (isDragging) {
            look = PixelPainter.Look.PRESSED;
        } else {
            look = isThumbRollover() ? PixelPainter.Look.HOVER : PixelPainter.Look.NORMAL;
        }
        PixelPainter.wood(graphics, bounds.x, bounds.y, bounds.width, bounds.height, look);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected JButton createDecreaseButton(final int orientation) {
        return createHiddenButton();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected JButton createIncreaseButton(final int orientation) {
        return createHiddenButton();
    }

    private JButton createHiddenButton() {
        final JButton button = new JButton();
        button.setPreferredSize(new Dimension());
        return button;
    }
}
