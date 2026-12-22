package it.unibo.the100dayswar.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.commons.utilities.impl.Pair;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.tower.api.Tower;

/**
 * Tests that a saved game can be loaded and continued.
 */
class ModelImplLoadTest {
    private static final String PLAYER_NAME = "TestPlayer";
    private static final int TURNS = 10;
    private static final int EARNED_AMOUNT = 1000;
    private static final int DAILY_AMOUNT = 50;
    private static final int TIMEOUT = 10; // Timeout in seconds

    @TempDir
    private Path tempDir;
    private Model savedGame;
    private Model loadedGame;

    /**
     * Plays some turns, saves the game and loads it.
     */
    @BeforeEach
    void setUp() {
        savedGame = new ModelImpl(PLAYER_NAME);
        savedGame.stopTimer();
        savedGame.buySoldier();
        final Soldier soldier = getHumanSoldier(savedGame);
        savedGame.getMapStream()
                .filter(cell -> cell.isFree() && cell.isAdiacent(soldier.getPosition()))
                .findFirst()
                .ifPresent(cell -> savedGame.moveSoldier(new Pair<>(soldier, cell)));
        IntStream.range(0, TURNS).forEach(turn -> savedGame.skipTurn());

        final String savePath = tempDir.resolve("saved_game.ser").toString();
        assertTrue(savedGame.saveGame(savePath), "The game should be saved.");
        loadedGame = new ModelImpl(Optional.of(savePath));
    }

    /**
     * Stops the timer of the loaded game.
     */
    @AfterEach
    void tearDown() {
        loadedGame.stopTimer();
    }

    /**
     * Test loading a game when the file does not exist.
     */
    @Test
    void missingSaveThrowsAnExplicitError() {
        final String missingSave = tempDir.resolve("missing-save.ser").toString();
        assertThrows(IllegalStateException.class, () -> new ModelImpl(Optional.of(missingSave)));
    }

    /**
     * Test that both the players have the same resources and units of the saved game.
     */
    @Test
    void testPlayersKeepTheirState() {
        verifyLoadedPlayer(savedGame.getHumanPlayer(), loadedGame.getHumanPlayer());
        verifyLoadedPlayer(savedGame.getBotPlayer(), loadedGame.getBotPlayer());
    }

    /**
     * Test that both the players have the same cells of the saved game.
     */
    @Test
    void testPlayersKeepTheirCells() {
        savedGame.getGameStatistics().updateAllStatistics();
        assertEquals(savedGame.getGameStatistics().getCellsPercentage().getSecond(),
                loadedGame.getGameStatistics().getCellsPercentage().getSecond(),
                "The players should own the same cells of the saved game.");
    }

    /**
     * Test that the days keep passing in the loaded game and that the players earn their resources.
     */
    @Test
    void testDaysKeepPassing() throws InterruptedException {
        final int day = loadedGame.getGameDay();
        final int humanBalance = loadedGame.getHumanPlayer().getBankAccount().getBalance();
        final int botBalance = loadedGame.getBotPlayer().getBankAccount().getBalance();

        final CountDownLatch dayPassed = new CountDownLatch(1);
        loadedGame.setUpdateCallback(dayPassed::countDown);
        assertTrue(dayPassed.await(TIMEOUT, TimeUnit.SECONDS), "The timer should be running in the loaded game.");
        loadedGame.stopTimer();

        assertEquals(day + 1, loadedGame.getGameDay(), "Only one day should have passed.");
        assertEquals(humanBalance + DAILY_AMOUNT, loadedGame.getHumanPlayer().getBankAccount().getBalance(),
                "The human player should earn the resources of the day.");
        assertEquals(botBalance + DAILY_AMOUNT, loadedGame.getBotPlayer().getBankAccount().getBalance(),
                "The bot player should earn the resources of the day.");
    }

    /**
     * Test that a unit defeated in the loaded game is removed from its owner and from the map.
     */
    @Test
    void testDefeatedUnitIsRemoved() {
        final Soldier soldier = getHumanSoldier(loadedGame);
        final Position position = soldier.getPosition().getPosition();
        soldier.setHealth(0);
        assertFalse(loadedGame.getHumanPlayer().getSoldiers().contains(soldier),
                "The defeated soldier should be removed from its owner.");
        assertTrue(loadedGame.getMap().getCell(position).getUnit().isEmpty(),
                "The defeated soldier should be removed from the map.");
    }

    /**
     * Test that the bot keeps playing on the map of the loaded game.
     */
    @Test
    void testBotKeepsPlaying() {
        final Player bot = loadedGame.getBotPlayer();
        // Without units, the next move of the bot is always to buy a tower
        bot.getUnits().forEach(unit -> unit.setHealth(0));
        bot.earnResources(EARNED_AMOUNT);
        loadedGame.skipTurn();

        final Tower tower = bot.getTowers().stream().findFirst().orElseThrow();
        assertEquals(Optional.of(tower), loadedGame.getMap().getCell(tower.getPosition().getPosition()).getUnit(),
                "The new tower of the bot should be on the map.");
    }

    /**
     * Returns a soldier of the human player.
     *
     * @param game the game in which the soldier is
     * @return a soldier of the human player
     */
    private Soldier getHumanSoldier(final Model game) {
        return game.getHumanPlayer().getSoldiers().stream().findFirst().orElseThrow();
    }

    /**
     * Helper method that verify that the loaded player is the same as the saved (expected) one.
     *
     * @param expected the saved player
     * @param actual the loaded player
     */
    private void verifyLoadedPlayer(final Player expected, final Player actual) {
        assertEquals(expected, actual, "The player does not match");
        assertEquals(expected.getBankAccount(), actual.getBankAccount(), "The balance does not match");
        assertEquals(expected.getSoldiers().size(), actual.getSoldiers().size(), "The soldiers do not match");
        assertEquals(expected.getTowers().size(), actual.getTowers().size(), "The towers do not match");
    }
}
