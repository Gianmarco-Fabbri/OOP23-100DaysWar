package it.unibo.the100dayswar.model.savedata;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.model.map.api.MapManager;
import it.unibo.the100dayswar.model.player.api.Player;
import java.util.stream.Collectors;

/**
 * Test suite for GameDataImpl class.
 */
class GameDataTest extends AbstractGameTest {

    /**
     * Test to verify the constructor initializes the fields correctly.
     */
    @Test
    void testConstructorInitializesFields() {
        assertNotNull(getMockGameData().getHumanData());
        assertNotNull(getMockGameData().getBotData());
        assertNotNull(getMockGameData().getMapManager());
        assertNotNull(getMockGameData().getGameTurnManager());
    }

    /**
     * Test to verify getHumanData returns the same instance.
     */
    @Test
    void testGetHumanDataReturnsSameInstance() {
        final Player human = getMockGameData().getHumanData();
        assertSame(human, getMockGameData().getHumanData());

        assertEquals(getMockHumanPlayer().getBankAccount(), human.getBankAccount());
        assertEquals(getMockHumanPlayer().getSoldiers(), human.getSoldiers());
        assertEquals(getMockHumanPlayer().getSpawnPoint(), human.getSpawnPoint());
        assertEquals(getMockHumanPlayer().getTowers(), human.getTowers());
        assertEquals(getMockHumanPlayer().getUnits(), human.getUnits());
        assertEquals(getMockHumanPlayer().getUsername(), human.getUsername());
    }

    /**
     * Test to verify getBotData returns the same instance.
     */
    @Test
    void testGetBotDataReturnsSameInstance() {
        final Player bot = getMockGameData().getBotData();

        assertSame(bot, getMockGameData().getBotData());

        assertEquals(getMockBotPlayer().getBankAccount(), bot.getBankAccount());
        assertEquals(getMockBotPlayer().getSoldiers(), bot.getSoldiers());
        assertEquals(getMockBotPlayer().getSpawnPoint(), bot.getSpawnPoint());
        assertEquals(getMockBotPlayer().getTowers(), bot.getTowers());
        assertEquals(getMockBotPlayer().getUnits(), bot.getUnits());
        assertEquals(getMockBotPlayer().getUsername(), bot.getUsername());
    }

    /**
     * Test to verify getMapManager returns the same instance.
     */
    @Test
    void testGetMapManagerReturnsSameInstance() {
        final MapManager mapManager = getMockGameData().getMapManager();

        assertSame(mapManager, getMockGameData().getMapManager());

        assertEquals(
            getMockGameMapManager().getMapAsAStream().collect(Collectors.toList()),
            mapManager.getMapAsAStream().collect(Collectors.toList())
        );

        assertEquals(getMockGameMapManager().getPlayersCells(), mapManager.getPlayersCells());
    }

    /**
     * Test to verify getGameTurnManager returns the same instance.
     */
    @Test
    void testGetGameTurnManagerReturnsSameInstance() {
        assertSame(getMockGameTurnManager(), getMockGameData().getGameTurnManager());
    }
}
