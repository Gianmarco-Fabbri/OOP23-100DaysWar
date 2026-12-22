package it.unibo.the100dayswar.controller.shopcontroller.api;

/**
 * Enum that models whether something can be bought, with the reason when it cannot.
 */
public enum ShopStatus {
    /** It can be bought. */
    AVAILABLE(""),

    /** The player cannot afford it. */
    NOT_ENOUGH_COINS("NOT ENOUGH COINS"),

    /** Another unit occupies the cell in which the soldiers appear. */
    SPAWN_OCCUPIED("YOUR SPAWN IS OCCUPIED"),

    /** No cell is selected. */
    CELL_NOT_SELECTED("SELECT A FREE CELL FIRST"),

    /** Nothing can be built on the selected cell. */
    CELL_NOT_FREE("THIS CELL IS NOT FREE"),

    /** No unit of the player is selected. */
    UNIT_NOT_SELECTED("SELECT ONE OF YOUR UNITS"),

    /** The selected unit cannot be upgraded any more. */
    MAX_LEVEL("ALREADY AT THE HIGHEST LEVEL");

    private final String message;

    /**
     * Constructor of the status.
     *
     * @param message the message for the player
     */
    ShopStatus(final String message) {
        this.message = message;
    }

    /**
     * Returns the reason for which it cannot be bought.
     *
     * @return the message for the player, empty if it can be bought
     */
    public String getMessage() {
        return this.message;
    }
}
