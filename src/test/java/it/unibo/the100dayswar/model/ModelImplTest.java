package it.unibo.the100dayswar.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import java.util.function.Predicate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.tower.api.TowerType;

/**
 * Test suite for ModelImpl.
 */
class ModelImplTest {
    private static final String PLAYER_NAME = "TestPlayer";

    private Model game;

    /**
     * Set up the game without the timer.
     */
    @BeforeEach
    void setUp() {
        game = new ModelImpl(PLAYER_NAME);
        game.stopTimer();
    }

    /**
     * Test that a soldier is neither bought nor paid if the spawn is occupied.
     */
    @Test
    void testCannotBuySoldierWithOccupiedSpawn() {
        game.buySoldier();
        verifyFailedPurchase(game::buySoldier);
    }

    /**
     * Test that a tower is neither bought nor paid if its cell is occupied by a unit or by an obstacle.
     */
    @Test
    void testCannotBuyTowerOnOccupiedCell() {
        game.buySoldier();
        final Cell occupiedCell = findCell(cell -> cell.getUnit().isPresent()).orElseThrow();
        final Cell obstacle = findCell(cell -> !cell.isBuildable()).orElseThrow();
        verifyFailedPurchase(() -> game.buyTower(TowerType.BASIC, occupiedCell));
        verifyFailedPurchase(() -> game.buyTower(TowerType.BASIC, obstacle));
    }

    /**
     * Helper method that verify that a purchase fails without changing the human player.
     *
     * @param purchase the purchase to verify
     */
    private void verifyFailedPurchase(final Executable purchase) {
        final Player human = game.getHumanPlayer();
        final int balance = human.getBankAccount().getBalance();
        final int units = human.getUnits().size();
        assertThrows(IllegalStateException.class, purchase, "The purchase should fail.");
        assertEquals(balance, human.getBankAccount().getBalance(), "The player should not pay for the unit.");
        assertEquals(units, human.getUnits().size(), "The player should not own the unit.");
    }

    /**
     * Finds a cell of the map.
     *
     * @param condition the condition that the cell must satisfy
     * @return the cell if it is present
     */
    private Optional<Cell> findCell(final Predicate<Cell> condition) {
        return game.getMapStream().filter(condition).findFirst();
    }
}
