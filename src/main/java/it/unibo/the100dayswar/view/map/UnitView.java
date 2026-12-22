package it.unibo.the100dayswar.view.map;

import it.unibo.the100dayswar.view.style.Side;

/**
 * Record that represents the view of a unit of the map.
 *
 * @param unit the unit, needed to recognize it when it moves
 * @param soldier true if the unit is a soldier, false if it is a tower
 * @param imagePath the path of its image
 * @param side the side of its owner
 * @param level the level
 * @param health the current health
 * @param maxHealth the health of the unit when it has not been hit
 */
public record UnitView(
    Object unit,
    boolean soldier,
    String imagePath,
    Side side,
    int level,
    int health,
    int maxHealth
) {
    /**
     * Returns the same view with another health.
     *
     * @param newHealth the health
     * @return the view with the new health
     */
    public UnitView withHealth(final int newHealth) {
        return new UnitView(unit, soldier, imagePath, side, level, newHealth, maxHealth);
    }
}
