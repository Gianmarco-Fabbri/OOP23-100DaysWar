package it.unibo.the100dayswar.view.style;

import java.awt.Color;
import java.awt.Font;

import it.unibo.the100dayswar.commons.utilities.impl.LoadPixelFont;

/**
 * Utility class with the colours and the fonts shared by all the views.
 */
public final class PixelStyle {
    /** The side of the squares of which the drawings are made, on the screen. */
    public static final int SQUARE = 2;

    /** The color of the outlines and of the texts. */
    public static final Color INK = new Color(0x2A1D18);

    /** The background of the panels. */
    public static final Color PARCHMENT = new Color(0xDED4BA);

    /** The background of what can be filled in or read inside the panels. */
    public static final Color PAPER = new Color(0xEFE8D6);

    /** The color of the titles and of the golden borders. */
    public static final Color GOLD = new Color(0xDCCB6F);

    /** The color of what is selected or almost full. */
    public static final Color YELLOW = new Color(0xF7C948);

    /** The lower border of the buttons and the bars that fill up. */
    public static final Color ORANGE = new Color(0xC97C12);

    /** The color of what went well. */
    public static final Color GREEN = new Color(0x3F7F38);

    /** The color of what is in danger. */
    public static final Color RED = new Color(0xD84A35);

    /** The font is drawn on a grid of 8x8 squares: it is sharp only at its multiples. */
    private static final int FONT_GRID = 8;

    /**
     * Private constructor to hide the implicit public one.
     */
    private PixelStyle() {
    }

    /**
     * Returns the font of the game.
     *
     * @param times the size, in multiples of 8 pixels
     * @return the font
     */
    public static Font font(final int times) {
        return LoadPixelFont.getFont().deriveFont((float) (FONT_GRID * times));
    }
}
