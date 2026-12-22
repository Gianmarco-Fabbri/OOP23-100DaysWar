package it.unibo.the100dayswar.controller.events;

/**
 * Record used to signal that the game is over.
 * 
 * @param humanWon true if the winner is the human player
 */
public record GameOverEvent(boolean humanWon) {
}
