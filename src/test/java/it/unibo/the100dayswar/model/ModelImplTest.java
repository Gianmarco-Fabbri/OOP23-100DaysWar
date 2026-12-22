package it.unibo.the100dayswar.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import it.unibo.the100dayswar.commons.utilities.impl.Pair;
import it.unibo.the100dayswar.model.cell.api.BonusCell;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.soldier.impl.SoldierImpl;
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
     * Test that the human player earns the resources of a bonus cell.
     */
    @Test
    void testBonusCellOfHuman() {
        verifyBonus(game.getHumanPlayer());
    }

    /**
     * Test that the bot player earns the resources of a bonus cell.
     */
    @Test
    void testBonusCellOfBot() {
        verifyBonus(game.getBotPlayer());
    }

    /**
     * Test that the cell of the first tower counts for the statistics and for the victory, even without soldiers.
     */
    @Test
    void testFirstTowerIsPartOfTheTerritory() {
        game.buyTower(TowerType.BASIC, findCell(cell -> cell.isFree() && !cell.isSpawn()).orElseThrow());
        game.getGameStatistics().updateAllStatistics();
        assertEquals(List.of(1.0, 0.0), game.getGameStatistics().getCellsPercentage().getSecond(),
                "Only the cell of the tower should be owned.");
        assertEquals(game.getHumanPlayer(), game.getWinner(), "The player with the most cells should win.");
    }

    /**
     * Test that a cell crossed by the soldiers of both the players belongs only to the last one.
     */
    @Test
    void testCellsOfThePlayers() {
        final Cell cell = findCell(c -> c.isFree() && !c.isSpawn() && findStartCell(c).isPresent()).orElseThrow();
        final Cell startCell = findStartCell(cell).orElseThrow();
        for (final Player player : List.of(game.getHumanPlayer(), game.getBotPlayer())) {
            final Soldier soldier = new SoldierImpl(player);
            soldier.move(startCell);
            game.moveSoldier(new Pair<>(soldier, cell));
            assertEquals(List.of(player), game.getPlayersCells().entrySet().stream()
                    .filter(entry -> entry.getValue().contains(cell))
                    .map(Map.Entry::getKey)
                    .toList(), "Only the last player should own the cell.");
            game.moveSoldier(new Pair<>(soldier, startCell));
        }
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
     * Helper method that moves a soldier on a bonus cell twice and verify that the bonus is given only once.
     *
     * @param player the owner of the soldier
     */
    private void verifyBonus(final Player player) {
        final BonusCell bonusCell = findCell(cell -> cell instanceof BonusCell && findStartCell(cell).isPresent())
                .map(cell -> (BonusCell) cell)
                .orElseThrow();
        final Cell startCell = findStartCell(bonusCell).orElseThrow();
        final Soldier soldier = new SoldierImpl(player);
        soldier.move(startCell);
        final int expectedBalance = player.getBankAccount().getBalance() + bonusCell.getAmount();

        game.moveSoldier(new Pair<>(soldier, bonusCell));
        assertEquals(expectedBalance, player.getBankAccount().getBalance(), "The player should earn the bonus.");

        game.moveSoldier(new Pair<>(soldier, startCell));
        game.moveSoldier(new Pair<>(soldier, bonusCell));
        assertEquals(expectedBalance, player.getBankAccount().getBalance(), "The bonus should be given only once.");
    }

    /**
     * Finds a free cell without a bonus from which a soldier can reach the given one.
     *
     * @param target the cell to reach
     * @return the cell if it is present
     */
    private Optional<Cell> findStartCell(final Cell target) {
        return findCell(cell -> cell.isFree() && cell.isAdiacent(target) && !(cell instanceof BonusCell));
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
