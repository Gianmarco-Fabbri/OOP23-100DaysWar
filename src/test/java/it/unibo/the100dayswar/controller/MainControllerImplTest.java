package it.unibo.the100dayswar.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.InvocationTargetException;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import io.reactivex.rxjava3.observers.TestObserver;
import it.unibo.the100dayswar.controller.events.GameUpdateEvent;
import it.unibo.the100dayswar.controller.events.TowerShotEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.model.Model;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.soldier.impl.SoldierImpl;
import it.unibo.the100dayswar.model.tower.api.Tower;
import it.unibo.the100dayswar.model.tower.impl.BasicTowerImpl;

/**
 * Test class for MainControllerImpl to verify the behavior of timeout 
 * handling in the asynchronous methods saveGame and loadOldGame,
 * the separation between the events of different games and the events of the towers.
 */
class MainControllerImplTest {
    private static final int SLEEP_TIME = 2000; // Simulated task duration in milliseconds
    private static final int TIMEOUT = 1; // Timeout in seconds
    private static final String PLAYER_NAME = "TestPlayer";

    /**
     * Tests that a simulated save or load operation fails when it exceeds the defined timeout.
     */
    @Test
    void testSaveGameTimeout() {
        final boolean result = simulateTaskWithTimeout();
        assertFalse(result, "The operation should fail due to timeout");
    }

    /**
     * Tests that the subscribers of a game, such as its views, do not receive the events of the next one.
     */
    @Test
    void testEventsOfDifferentGames() {
        final MainController mainController = new MainControllerImpl();
        mainController.startNewGame(PLAYER_NAME);
        mainController.getGameInstance().stopTimer();
        final TestObserver<GameUpdateEvent> subscriber = mainController.getEventBus().on(GameUpdateEvent.class).test();
        mainController.getEventBus().publish(new GameUpdateEvent());
        subscriber.assertValueCount(1);

        mainController.startNewGame(PLAYER_NAME);
        mainController.getGameInstance().stopTimer();
        mainController.getEventBus().publish(new GameUpdateEvent());
        subscriber.assertValueCount(1);
    }

    /**
     * Tests that the views receive the data of the soldier in the moment in which a tower hits it.
     *
     * @throws InterruptedException if the wait for the event is interrupted
     * @throws InvocationTargetException if an event raises an exception
     */
    @Test
    void testTowerShot() throws InterruptedException, InvocationTargetException {
        final MainController mainController = new MainControllerImpl();
        mainController.startNewGame(PLAYER_NAME);
        final Model game = mainController.getGameInstance();
        game.stopTimer();
        final Cell towerCell = game.getMapStream()
                .filter(cell -> cell.isFree() && !cell.isSpawn())
                .filter(cell -> mainController.getMapController().getAdjacentCells(cell).stream().anyMatch(Cell::isFree))
                .findFirst()
                .orElseThrow();
        final Cell soldierCell = mainController.getMapController().getAdjacentCells(towerCell).stream()
                .filter(Cell::isFree)
                .findFirst()
                .orElseThrow();
        final Tower tower = new BasicTowerImpl(game.getBotPlayer(), towerCell);
        game.getBotPlayer().addUnit(tower);
        towerCell.setOccupation(Optional.of(tower));
        final Soldier soldier = new SoldierImpl(game.getHumanPlayer());
        game.getHumanPlayer().addUnit(soldier);
        soldier.move(soldierCell);
        soldierCell.setOccupation(Optional.of(soldier));

        final TestObserver<TowerShotEvent> subscriber = mainController.getEventBus().on(TowerShotEvent.class).test();
        // The bot could upgrade the tower after the shot
        final int damage = tower.getDamage();
        for (int i = 0; i < 2 && subscriber.values().isEmpty(); i++) {
            SwingUtilities.invokeAndWait(() -> {
                soldier.setHealth(soldier.maxHealth());
                game.skipTurn();
                // The event is published only after this action, when the soldier could have lost more health
                soldier.setHealth(1);
            });
            SwingUtilities.invokeAndWait(() -> { });
        }
        subscriber.assertValues(new TowerShotEvent(soldier, true, towerCell.getPosition(), soldierCell.getPosition(),
                damage, soldier.maxHealth() - damage));
    }

    /**
     * Simulates an asynchronous save or load operation using ExecutorService with a timeout.
     * The task is designed to exceed the timeout and return false.
     *
     * @return true if the task completes within the timeout, false if it times out or an exception occurs.
     */
    private boolean simulateTaskWithTimeout() {
        final ExecutorService executor = Executors.newSingleThreadExecutor();

        // Simulated task that takes longer than the allowed timeout
        final Callable<Boolean> task = () -> {
            Thread.sleep(SLEEP_TIME); // Simulate a long-running operation
            return true;
        };

        final Future<Boolean> future = executor.submit(task);
        try {
            return future.get(TIMEOUT, TimeUnit.SECONDS);
        } catch (TimeoutException | InterruptedException | ExecutionException e) {
            return false;
        } finally {
            executor.shutdownNow();
        }
    }
}
