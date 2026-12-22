package it.unibo.the100dayswar.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.controller.mapcontroller.api.MapController;
import it.unibo.the100dayswar.controller.movementcontroller.api.MovementController;
import it.unibo.the100dayswar.model.Model;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.soldier.impl.SoldierImpl;

/**
 * Test suite for MovementControllerImpl.
 */
class MovementControllerImplTest {
    private static final String PLAYER_NAME = "TestPlayer";
    private static final int TURNS = 6; // Turns that the bot needs to buy a soldier

    private MainController mainController;
    private Model model;

    /**
     * Set up the game without the timer and the views.
     */
    @BeforeEach
    void setUp() {
        mainController = new MainControllerImpl();
        mainController.startNewGame(PLAYER_NAME);
        model = mainController.getGameInstance();
        model.stopTimer();
        model.setUpdateCallback(() -> { });
    }

    /**
     * Test that the human player can move his own soldiers.
     */
    @Test
    void testMoveOwnSoldier() {
        model.buySoldier();
        assertTrue(moveSoldier(placeSoldierOf(model.getHumanPlayer())), "The human player should move his soldier.");
    }

    /**
     * Test that the human player can not move the soldiers of the bot.
     */
    @Test
    void testCannotMoveEnemySoldier() {
        IntStream.range(0, TURNS).forEach(turn -> model.skipTurn());
        assertFalse(moveSoldier(placeSoldierOf(model.getBotPlayer())),
                "The human player should not move the soldier of the bot.");
    }

    /**
     * Test that a soldier can not enter the cells of the enemy, which can only be attacked.
     */
    @Test
    void testCannotEnterEnemyCells() {
        model.buySoldier();
        final Soldier soldier = placeSoldierOf(model.getHumanPlayer());
        final Soldier enemy = new SoldierImpl(model.getBotPlayer());
        final int health = enemy.currentHealth();
        mainController.getMapController().getAdjacentCells(soldier.getPosition())
                .forEach(cell -> cell.setOccupation(Optional.of(enemy)));
        assertFalse(moveSoldier(soldier), "The soldier should not enter the cells of the enemy.");
        assertEquals(health, soldier.currentHealth(), "The soldier should not start a battle by moving.");
        assertEquals(health, enemy.currentHealth(), "The enemy should not be attacked by a movement.");
    }

    /**
     * Places a soldier of the given player among free cells, far from the spawns that would end the game.
     *
     * @param owner the owner of the soldier
     * @return the soldier
     */
    private Soldier placeSoldierOf(final Player owner) {
        final Soldier soldier = owner.getSoldiers().stream().findFirst().orElseThrow();
        final MapController mapController = mainController.getMapController();
        final Cell startCell = model.getMapStream()
                .filter(Cell::isFree)
                .filter(cell -> mapController.getAdjacentCells(cell).stream()
                        .allMatch(neighbor -> neighbor.isFree() && !neighbor.isSpawn()))
                .findFirst()
                .orElseThrow();
        soldier.move(startCell);
        startCell.setOccupation(Optional.of(soldier));
        return soldier;
    }

    /**
     * Selects a soldier and tries to move it in all the directions.
     *
     * @param soldier the soldier to move
     * @return true if the soldier has been moved
     */
    private boolean moveSoldier(final Soldier soldier) {
        final Position start = soldier.getPosition().getPosition();
        mainController.getMapController().onCellClick(start.getX(), start.getY());

        final MovementController movement = mainController.getMovementController();
        return Stream.<Runnable>of(movement::moveUp, movement::moveDown, movement::moveLeft, movement::moveRight)
                .anyMatch(move -> {
                    move.run();
                    return !start.equals(soldier.getPosition().getPosition());
                });
    }
}
