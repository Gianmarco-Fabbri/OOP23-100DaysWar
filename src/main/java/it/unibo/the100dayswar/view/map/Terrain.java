package it.unibo.the100dayswar.view.map;

import java.util.Optional;

/**
 * Enum that models what is drawn on a cell, under the units.
 */
public enum Terrain {
    /** A cell with nothing on it. */
    GRASS(null),

    /** The spawn point of the human player. */
    SPAWN("/map/spawn.png"),

    /** The spawn point of the bot. */
    ENEMY_SPAWN("/map/enemy_spawn.png"),

    /** A cell that cannot be crossed. */
    OBSTACLE("/map/obstacle.png");

    private final String imagePath;

    /**
     * Constructor of the terrain.
     *
     * @param imagePath the path of the image, null if there is nothing to draw
     */
    Terrain(final String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Returns the path of the image of the terrain.
     *
     * @return the path, empty if there is nothing to draw
     */
    public Optional<String> getImagePath() {
        return Optional.ofNullable(this.imagePath);
    }
}
