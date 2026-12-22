package it.unibo.the100dayswar.controller.events;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.commons.utilities.api.Position;

/**
 * Record representing the shot of a tower that hit a soldier, to be handled by the UI.
 * 
 * @param soldier the soldier that has been hit, needed to recognize it on the map
 * @param ofHuman true if the soldier belongs to the human player
 * @param tower the position of the tower
 * @param target the position in which the soldier has been hit
 * @param damage the damage dealt
 * @param health the health left to the soldier
 */
@SuppressFBWarnings(value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "The positions are copies made only for the event")
public record TowerShotEvent(
    Object soldier,
    boolean ofHuman,
    Position tower,
    Position target,
    int damage,
    int health
) {
}
