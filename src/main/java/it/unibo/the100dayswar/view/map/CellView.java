package it.unibo.the100dayswar.view.map;

import java.util.Optional;

import it.unibo.the100dayswar.view.style.Side;

/**
 * Record that represents the view of a cell of the map.
 *
 * @param x the x coordinate
 * @param y the y coordinate
 * @param terrain what is drawn on the cell, under the unit
 * @param owner the side that owns the cell
 * @param unit the unit on the cell
 * @param bonusTaken true if the cell had a bonus that has already been taken
 */
public record CellView(
    int x,
    int y,
    Terrain terrain,
    Side owner,
    Optional<UnitView> unit,
    boolean bonusTaken
) {
}
