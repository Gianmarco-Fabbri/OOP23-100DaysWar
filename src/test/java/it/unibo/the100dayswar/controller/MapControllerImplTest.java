package it.unibo.the100dayswar.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.controller.mapcontroller.api.MapController;
import it.unibo.the100dayswar.model.Model;
import it.unibo.the100dayswar.model.cell.api.BonusCell;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.soldier.impl.SoldierImpl;
import it.unibo.the100dayswar.model.tower.impl.AdvancedTowerImpl;
import it.unibo.the100dayswar.model.tower.impl.BasicTowerImpl;
import it.unibo.the100dayswar.model.unit.api.Unit;
import it.unibo.the100dayswar.view.map.CellView;
import it.unibo.the100dayswar.view.map.Terrain;
import it.unibo.the100dayswar.view.map.UnitView;
import it.unibo.the100dayswar.view.style.Side;

/**
 * Test suite for MapControllerImpl.
 */
class MapControllerImplTest {
    private static final String PLAYER_NAME = "TestPlayer";
    private static final int OBSTACLES = 10;
    private static final int DAMAGE = 30;

    private Model model;
    private MapController mapController;
    private Cell center;
    private List<Cell> neighbors;

    /**
     * Set up the game and choose a cell with four free cells around it.
     */
    @BeforeEach
    void setUp() {
        final MainController mainController = new MainControllerImpl();
        mainController.startNewGame(PLAYER_NAME);
        model = mainController.getGameInstance();
        model.stopTimer();
        mapController = mainController.getMapController();
        center = model.getMapStream()
                .filter(cell -> cell.isFree() && mapController.getAdjacentCells(cell).stream().filter(Cell::isFree).count() == 4)
                .findFirst()
                .orElseThrow();
        neighbors = mapController.getAdjacentCells(center);
    }

    /**
     * Test that the terrains of the view are the ones of the map and that the two spawns are different.
     */
    @Test
    void testTerrains() {
        final List<CellView> cells = mapController.getCellsView();
        assertEquals(mapController.getMapWidth() * mapController.getMapHeight(), cells.size());
        assertEquals(List.of(model.getHumanPlayer().getSpawnPoint().getPosition()), getPositions(cells, Terrain.SPAWN));
        assertEquals(List.of(model.getBotPlayer().getSpawnPoint().getPosition()), getPositions(cells, Terrain.ENEMY_SPAWN));
        assertEquals(OBSTACLES, getPositions(cells, Terrain.OBSTACLE).size());
    }

    /**
     * Test that the view of a cell contains the current data of its unit.
     */
    @Test
    void testUnit() {
        final Soldier soldier = placeSoldier(model.getBotPlayer(), center);
        soldier.upgrade();
        final int fullHealth = soldier.currentHealth();
        soldier.takeDamage(DAMAGE);

        final UnitView unit = getView(center).unit().orElseThrow();
        assertEquals(soldier, unit.unit());
        assertTrue(unit.soldier());
        assertEquals(Side.BOT, unit.side());
        assertEquals(2, unit.level());
        assertEquals(fullHealth - DAMAGE, unit.health());
        assertEquals(fullHealth, unit.maxHealth());
        assertTrue(getView(neighbors.get(0)).unit().isEmpty());
    }

    /**
     * Test that each unit has its own picture for each level and player.
     */
    @Test
    void testPicturesOfTheUnits() {
        final Set<String> pictures = new HashSet<>();
        for (final Player player : List.of(model.getHumanPlayer(), model.getBotPlayer())) {
            final List<Unit> units = List.of(
                    new SoldierImpl(player), new BasicTowerImpl(player, center), new AdvancedTowerImpl(player, center));
            for (final Unit unit : units) {
                center.setOccupation(Optional.of(unit));
                for (int level = 1; level <= 3; level++) {
                    final String path = getView(center).unit().orElseThrow().imagePath();
                    assertNotNull(MapControllerImplTest.class.getResource(path), "The picture is missing: " + path);
                    assertTrue(pictures.add(path), "The picture is already used: " + path);
                    unit.upgrade();
                }
            }
        }
    }

    /**
     * Test that the cells belong to the side of the player that conquered them.
     */
    @Test
    void testOwners() {
        assertEquals(Side.NONE, getView(model.getHumanPlayer().getSpawnPoint()).owner());
        model.buySoldier();
        assertEquals(Side.HUMAN, getView(model.getHumanPlayer().getSpawnPoint()).owner());
    }

    /**
     * Test that the view signals the bonuses that have been taken, but not the cells in which they are hidden.
     */
    @Test
    void testBonuses() {
        final BonusCell bonusCell = model.getMapStream()
                .filter(cell -> cell instanceof BonusCell)
                .map(cell -> (BonusCell) cell)
                .findFirst()
                .orElseThrow();
        assertFalse(getView(bonusCell).bonusTaken());
        bonusCell.setBonusActive(false);
        assertTrue(getView(bonusCell).bonusTaken());
    }

    /**
     * Test that a selected soldier can move only to the free cells and attack only the enemies.
     */
    @Test
    void testCellsAroundTheSelectedSoldier() {
        placeSoldier(model.getHumanPlayer(), center);
        placeSoldier(model.getHumanPlayer(), neighbors.get(0));
        placeSoldier(model.getBotPlayer(), neighbors.get(1));
        mapController.setSelectedCell(center);
        assertEquals(neighbors.subList(2, 4), mapController.getReachableCells());
        assertEquals(neighbors.subList(1, 2), mapController.getAttackableCells());
    }

    /**
     * Test that there is nothing to do with an empty cell or with a soldier of the enemy.
     */
    @Test
    void testNothingToDoWithoutASoldierOfThePlayer() {
        verifyNothingToDo();
        mapController.setSelectedCell(center);
        verifyNothingToDo();
        placeSoldier(model.getBotPlayer(), center);
        placeSoldier(model.getHumanPlayer(), neighbors.get(0));
        mapController.setSelectedCell(center);
        verifyNothingToDo();
    }

    /**
     * Helper method that verify that no cell can be reached or attacked.
     */
    private void verifyNothingToDo() {
        assertTrue(mapController.getReachableCells().isEmpty(), "There should not be any cell to reach.");
        assertTrue(mapController.getAttackableCells().isEmpty(), "There should not be any cell to attack.");
    }

    /**
     * Returns the positions of the cells with a terrain.
     *
     * @param cells the cells of the map
     * @param terrain the terrain
     * @return the positions
     */
    private List<Position> getPositions(final List<CellView> cells, final Terrain terrain) {
        return cells.stream()
                .filter(cell -> cell.terrain() == terrain)
                .<Position>map(cell -> new PositionImpl(cell.x(), cell.y()))
                .toList();
    }

    /**
     * Returns the view of a cell.
     *
     * @param cell the cell
     * @return the view
     */
    private CellView getView(final Cell cell) {
        final Position position = cell.getPosition();
        return mapController.getCellsView().stream()
                .filter(view -> view.x() == position.getX() && view.y() == position.getY())
                .findFirst()
                .orElseThrow();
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
