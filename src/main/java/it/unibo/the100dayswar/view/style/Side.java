package it.unibo.the100dayswar.view.style;

import java.awt.Color;

/**
 * Enum that models the side of a cell or of a unit, with the colours that recall it.
 */
public enum Side {
    /** The human player. */
    HUMAN(new Color(0x2F6493), new Color(0x3D7FC4)),

    /** The bot. */
    BOT(new Color(0xA8322A), new Color(0xC23A2E)),

    /** Nobody. */
    NONE(new Color(0x6E5A48), new Color(0x9DBF6B));

    private final Color color;
    private final Color mapColor;

    /**
     * Constructor of the side.
     *
     * @param color the color of the panels
     * @param mapColor the color of the territory on the map
     */
    Side(final Color color, final Color mapColor) {
        this.color = color;
        this.mapColor = mapColor;
    }

    /**
     * Returns the color of the panels.
     *
     * @return the color
     */
    public Color getColor() {
        return this.color;
    }

    /**
     * Returns the color of the territory on the map, lighter than the one of the panels.
     *
     * @return the color
     */
    public Color getMapColor() {
        return this.mapColor;
    }
}
