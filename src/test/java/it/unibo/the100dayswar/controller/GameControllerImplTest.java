package it.unibo.the100dayswar.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.reactivex.rxjava3.observers.TestObserver;
import it.unibo.the100dayswar.controller.events.BattleResultEvent;
import it.unibo.the100dayswar.controller.events.GameOverEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.soldier.impl.SoldierImpl;

/**
 * Test suite for GameControllerImpl.
 */
class GameControllerImplTest {
    private static final String PLAYER_NAME = "TestPlayer";
    private static final int INITIAL_SOLDIER_HEALTH = 200;

    private MainController mainController;
    private Player human;
    private Player bot;
    private Cell attackerCell;
    private Cell defenderCell;

    /**
     * Set up the game and choose two free cells next to each other.
     */
    @BeforeEach
    void setUp() {
        mainController = new MainControllerImpl();
        mainController.startNewGame(PLAYER_NAME);
        mainController.getGameInstance().stopTimer();
        human = mainController.getGameInstance().getHumanPlayer();
        bot = mainController.getGameInstance().getBotPlayer();
        attackerCell = mainController.getGameInstance().getMapStream()
                .filter(cell -> cell.isFree() && findFreeNeighbor(cell).isPresent())
                .findFirst()
                .orElseThrow();
        defenderCell = findFreeNeighbor(attackerCell).orElseThrow();
    }

    /**
     * Test that a soldier of the human player can attack a soldier of the bot.
     */
    @Test
    void testAttackEnemySoldier() {
        final Soldier attacker = placeSoldier(human, attackerCell);
        final Soldier defender = placeSoldier(bot, defenderCell);
        attackFromSelectedCell();
        assertTrue(attacker.currentHealth() == 0 || defender.currentHealth() == 0,
                "At least one of the soldiers should be defeated.");
    }

    /**
     * Test that a soldier of the human player does not attack the units of its owner.
     */
    @Test
    void testCannotAttackOwnSoldier() {
        final Soldier attacker = placeSoldier(human, attackerCell);
        final Soldier defender = placeSoldier(human, defenderCell);
        attackFromSelectedCell();
        verifyNotDamaged(attacker);
        verifyNotDamaged(defender);
    }

    /**
     * Test that the human player can not attack with the soldiers of the bot.
     */
    @Test
    void testCannotAttackWithEnemySoldier() {
        final Soldier attacker = placeSoldier(bot, attackerCell);
        final Soldier defender = placeSoldier(human, defenderCell);
        attackFromSelectedCell();
        verifyNotDamaged(attacker);
        verifyNotDamaged(defender);
    }

    /**
     * Test that the views receive the dice of both the soldiers.
     */
    @Test
    void testBattleResult() {
        final Soldier attacker = placeSoldier(human, attackerCell);
        final Soldier defender = placeSoldier(bot, defenderCell);
        attacker.upgrade();
        final TestObserver<BattleResultEvent> subscriber = mainController.getEventBus().on(BattleResultEvent.class).test();
        attackFromSelectedCell();
        subscriber.assertValueCount(1);
        final BattleResultEvent result = subscriber.values().get(0);
        assertEquals(2, result.attackerDice().size(), "The attacker should roll a die for each level.");
        assertEquals(1, result.defenderDice().size(), "The defender should roll a die for each level.");
        assertEquals(result.attackerRoll() > result.defenderRoll(), attacker.currentHealth() > 0,
                "The attacker should survive only if its roll is the highest.");
        assertEquals(result.defenderRoll() > result.attackerRoll(), defender.currentHealth() > 0,
                "The defender should survive only if its roll is the highest.");
    }

    /**
     * Test that the end of the game is signaled only once, with the right winner.
     */
    @Test
    void testGameOver() {
        final TestObserver<GameOverEvent> subscriber = mainController.getEventBus().on(GameOverEvent.class).test();
        mainController.getGameController().checkGameOver();
        subscriber.assertNoValues();
        placeSoldier(human, bot.getSpawnPoint());
        mainController.getGameController().checkGameOver();
        mainController.getGameController().checkGameOver();
        subscriber.assertValues(new GameOverEvent(true));
    }

    /**
     * Test that the human player loses if the bot reaches its spawn.
     */
    @Test
    void testDefeat() {
        final TestObserver<GameOverEvent> subscriber = mainController.getEventBus().on(GameOverEvent.class).test();
        placeSoldier(bot, human.getSpawnPoint());
        mainController.getGameController().checkGameOver();
        subscriber.assertValues(new GameOverEvent(false));
    }

    /**
     * Finds a free cell next to the given one.
     *
     * @param cell the cell to start from
     * @return the free cell if it is present
     */
    private Optional<Cell> findFreeNeighbor(final Cell cell) {
        return mainController.getMapController().getAdjacentCells(cell).stream()
                .filter(Cell::isFree)
                .findFirst();
    }

    /**
     * Selects the cell of the attacker and starts the attack.
     */
    private void attackFromSelectedCell() {
        mainController.getMapController().setSelectedCell(attackerCell);
        mainController.getGameController().attack();
    }

    /**
     * Verifies that the soldier did not fight.
     *
     * @param soldier the soldier to verify
     */
    private void verifyNotDamaged(final Soldier soldier) {
        assertEquals(INITIAL_SOLDIER_HEALTH, soldier.currentHealth(), "The soldier should not be damaged.");
    }

    /**
     * Places a new soldier on the given cell.
     *
     * @param owner the owner of the soldier
     * @param cell the cell in which the soldier is placed
     * @return the soldier
     */
    private Soldier placeSoldier(final Player owner, final Cell cell) {
        final Soldier soldier = new SoldierImpl(owner);
        owner.addUnit(soldier);
        soldier.move(cell);
        cell.setOccupation(Optional.of(soldier));
        return soldier;
    }
}
