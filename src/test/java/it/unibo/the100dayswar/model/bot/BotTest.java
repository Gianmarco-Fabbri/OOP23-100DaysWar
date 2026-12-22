package it.unibo.the100dayswar.model.bot;

import it.unibo.the100dayswar.commons.utilities.impl.Pair;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.map.api.MapManager;
import it.unibo.the100dayswar.model.map.impl.GameMapBuilderImpl;
import it.unibo.the100dayswar.model.map.impl.MapManagerImpl;
import it.unibo.the100dayswar.model.pathfinder.impl.BfsPathFinder;
import it.unibo.the100dayswar.model.player.api.HumanPlayer;
import it.unibo.the100dayswar.model.player.impl.HumanPlayerImpl;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.soldier.impl.SoldierImpl;
import it.unibo.the100dayswar.model.tower.api.Tower;
import it.unibo.the100dayswar.model.tower.impl.BasicTowerImpl;
import it.unibo.the100dayswar.model.bot.api.BotPlayer;
import it.unibo.the100dayswar.model.bot.api.DecisionMaker;
import it.unibo.the100dayswar.model.bot.impl.ActionType;
import it.unibo.the100dayswar.model.bot.impl.DecisionMakerImpl;
import it.unibo.the100dayswar.model.bot.impl.SimpleBot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BotTest {

    private static final int MAP_SIZE = 30; // Big enough to have always room for the first tower of the bot
    private static final int MOVES = 10;

    private MapManager mapManager;
    private BotPlayer bot;
    private DecisionMaker decisionMaker;

    @BeforeEach
    void setUp() {
        mapManager = new MapManagerImpl(new GameMapBuilderImpl(MAP_SIZE, MAP_SIZE));
        bot = new SimpleBot(mapManager);
        decisionMaker = new DecisionMakerImpl();
    }

    @Test
    void initializationTest() {
        final int initialBalance = 250;
        assertEquals(bot.getUnits(), Set.of(), 
            "The bot should not have any units at the beginning.");
        assertEquals(bot.getSoldiers(), Set.of(),
            "The bot should not have any soldiers at the beginning.");
        assertEquals(bot.getTowers(), Set.of(),
            "The bot should not have any towers at the beginning.");
        assertEquals(bot.getBankAccount().getBalance(), initialBalance,
            "The initial balance of the bot should be 1000.");
        assertEquals(bot.getSpawnPoint(), mapManager.getBotSpawn(),
            "The bot's spawn cell should be the same as the one retrieved from the map manager.");
    }

    @Test
    void evaluationTest() {
        assertEquals(true, bot.getSpawnPoint().isSpawn(),
            "The bot's spawn cell should be marked as spawn.");
        assertEquals(true, bot.getEnemySpawnPoint().isSpawn(),
            "The enemy's spawn cell should be marked as spawn.");

        decisionMaker.evaluateMoves(bot);
        final Optional<ActionType> bestMove = decisionMaker.getBestMoveType();
        assertEquals(bestMove.get(), ActionType.PURCHASE_TOWER,
            "The best move should be to purchase a soldier.");

        bot.makeMove();
        assertEquals(bot.getTowers().size(), 1,
            "The bot should have one soldier after the first purchase.");
        final Optional<Tower> tower = bot.getTowers().stream().findFirst();
        assertTrue(tower.isPresent(),
            "The tower should be positioned correctly.");
    }

    @Test
    void occupiedEnemySpawnTest() {
        final HumanPlayer enemy = new HumanPlayerImpl("Player1", mapManager.getPlayerSpawn());
        mapManager.update(new Pair<>(new SoldierImpl(enemy), mapManager.getPlayerSpawn()));
        assertTrue(bot.getEnemySpawnPoint().getUnit().isPresent(),
            "The enemy's spawn cell should be occupied by the soldier.");

        // Without resources the bot can only move its soldier
        bot.spendResources(bot.getBankAccount().getBalance());
        final Soldier soldier = new SoldierImpl(bot);
        bot.addUnit(soldier);
        mapManager.update(new Pair<>(soldier, mapManager.getBotSpawn()));
        bot.makeMove();
        assertNotEquals(bot.getSpawnPoint().getPosition(), soldier.getPosition().getPosition(),
            "The bot should move its soldier even if the enemy's spawn is occupied.");
    }

    @Test
    void onlyPathTest() {
        // The towers of the enemy leave only one path between the spawn cells
        final HumanPlayer enemy = new HumanPlayerImpl("Player1", mapManager.getPlayerSpawn());
        final List<Cell> path = new BfsPathFinder(bot.getAllCells())
            .findPath(bot.getSpawnPoint(), bot.getEnemySpawnPoint());
        bot.getAllCells().stream()
            .filter(Cell::isFree)
            .filter(cell -> !path.contains(cell))
            .forEach(cell -> cell.setOccupation(Optional.of(new BasicTowerImpl(enemy, cell))));

        IntStream.range(0, MOVES).forEach(move -> bot.makeMove());
        assertEquals(Set.of(), bot.getTowers(),
            "The bot should not close the path of its soldiers with a tower.");
        assertTrue(bot.getSoldiers().stream()
                .anyMatch(soldier -> !soldier.getPosition().getPosition().equals(bot.getSpawnPoint().getPosition())),
            "The bot should move its soldiers along the path.");
    }
}
