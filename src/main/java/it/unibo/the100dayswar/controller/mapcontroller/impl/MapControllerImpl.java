package it.unibo.the100dayswar.controller.mapcontroller.impl;

import it.unibo.the100dayswar.view.map.CellView;
import it.unibo.the100dayswar.view.map.Terrain;
import it.unibo.the100dayswar.view.map.UnitView;
import it.unibo.the100dayswar.view.style.Side;
import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.commons.utilities.impl.Pair;
import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.controller.mapcontroller.api.MapController;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.model.cell.api.BonusCell;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.map.api.GameMap;
import it.unibo.the100dayswar.model.player.api.HumanPlayer;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.tower.api.BasicTower;
import it.unibo.the100dayswar.model.unit.api.Unit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;


/**
 * Implementation of the MapController interface.
 */
public class MapControllerImpl implements MapController {

    private static final String SOLDIER_IMAGE_PATH = "/units/soldier/";
    private static final String TOWER_IMAGE_PATH = "/units/towers/";
    private static final String DEFAULT_FORMAT = ".png";

    private Pair<Unit, Cell> selectedCell;
    private final MainController mainController;
    /**
     * Constructor for the MapControllerImpl.
     * @param mainController the main controller
     */
    public MapControllerImpl(final MainController mainController) {
        this.selectedCell = new Pair<>(null, null);
        this.mainController = mainController;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getMapWidth() {
        return (int) mainController.getGameInstance().getMap().getSize().getWidth();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getMapHeight() {
        return (int) mainController.getGameInstance().getMap().getSize().getHeight();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CellView> getCellsView() {
        final Map<Position, Side> owners = getOwners();
        return getMap().getAllCells()
            .map(cell -> new CellView(
                cell.getPosition().getX(),
                cell.getPosition().getY(),
                getTerrain(cell),
                owners.getOrDefault(cell.getPosition(), Side.NONE),
                cell.getUnit().map(this::createUnitView),
                cell instanceof BonusCell && !((BonusCell) cell).isBonusActive()))
            .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameMap getMap() {
        return mainController.getGameInstance().getMap();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onCellClick(final int cellX, final int cellY) {
         final GameMap map = mainController.getGameInstance().getMap();
         final Cell clickedCell = map.getCell(new PositionImpl(cellX, cellY));
         selectedCell = new Pair<>(clickedCell.getUnit().orElse(null), clickedCell);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Pair<Unit, Cell> getSelectedCell() {
        return new Pair<>(selectedCell.getFirst(), selectedCell.getSecond());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clearSelectedCell() {
        this.selectedCell = new Pair<>(null, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setSelectedCell(final Cell cell) {
        this.selectedCell = new Pair<>(cell.getUnit().orElse(null), cell);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Cell> getAdjacentCells(final Cell cell) {
        final List<Cell> adjacentCells = new ArrayList<>();
        final Position position = cell.getPosition();
        final int x = position.getX();
        final int y = position.getY();

        final List<Position> potentialPositions = List.of(
            new PositionImpl(x - 1, y),
            new PositionImpl(x + 1, y),
            new PositionImpl(x, y - 1),
            new PositionImpl(x, y + 1) 
        );
        for (final Position pos : potentialPositions) {
            if (isWithinBounds(pos)) {
                adjacentCells.add(getCellAt(pos));
            }
        }
        return adjacentCells;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Cell> getReachableCells() {
        return getCellsAroundSoldier(Cell::isFree);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Cell> getAttackableCells() {
        return getCellsAroundSoldier(cell -> cell.getUnit().isPresent() && !isOwnedByHuman(cell.getUnit().get()));
    }

    /**
     * Returns the cells next to the selected soldier that respect the condition.
     *
     * @param condition the condition
     * @return the list of cells, empty if no soldier of the human player is selected
     */
    private List<Cell> getCellsAroundSoldier(final Predicate<Cell> condition) {
        final Unit unit = selectedCell.getFirst();
        if (!(unit instanceof Soldier) || !isOwnedByHuman(unit)) {
            return List.of();
        }
        return getAdjacentCells(selectedCell.getSecond()).stream().filter(condition).toList();
    }

    /**
     * Checks if the unit is owned by the human player.
     *
     * @param unit the unit to check
     * @return true if the unit is owned by the human player
     */
    private boolean isOwnedByHuman(final Unit unit) {
        return mainController.getGameInstance().getHumanPlayer().getUnits().contains(unit);
    }

    /**
     * Returns the side of each owned cell.
     *
     * @return the sides, linked to the positions of the cells
     */
    private Map<Position, Side> getOwners() {
        final Map<Position, Side> owners = new HashMap<>();
        mainController.getGameInstance().getPlayersCells().forEach((player, cells) ->
            cells.forEach(cell -> owners.put(cell.getPosition(), getSide(player))));
        return owners;
    }

    /**
     * Returns the side of a player.
     *
     * @param player the player
     * @return the side
     */
    private Side getSide(final Player player) {
        return player instanceof HumanPlayer ? Side.HUMAN : Side.BOT;
    }

    /**
     * Returns the terrain of a cell.
     *
     * @param cell the cell
     * @return the terrain
     */
    private Terrain getTerrain(final Cell cell) {
        if (cell.isSpawn()) {
            final Cell enemySpawn = mainController.getGameInstance().getBotPlayer().getSpawnPoint();
            return cell.getPosition().equals(enemySpawn.getPosition()) ? Terrain.ENEMY_SPAWN : Terrain.SPAWN;
        }
        return cell.isBuildable() ? Terrain.GRASS : Terrain.OBSTACLE;
    }

    /**
     * Creates the view of a unit.
     *
     * @param unit the unit
     * @return the view with the current data of the unit
     */
    private UnitView createUnitView(final Unit unit) {
        final Side side = getSide(unit.getOwner());
        return new UnitView(
            unit,
            unit instanceof Soldier,
            getImagePath(unit, side),
            side,
            unit.getLevel(),
            Math.max(0, unit.currentHealth()),
            unit.maxHealth());
    }

    /**
     * Returns the path of the image of a unit.
     *
     * @param unit the unit
     * @param side the side of its owner
     * @return the path of the image
     */
    private String getImagePath(final Unit unit, final Side side) {
        final boolean human = side == Side.HUMAN;
        final String name;
        if (unit instanceof Soldier) {
            name = SOLDIER_IMAGE_PATH + (human ? "soldier" : "enemy");
        } else if (unit instanceof BasicTower) {
            name = TOWER_IMAGE_PATH + (human ? "human_basic" : "enemy_basic");
        } else {
            name = TOWER_IMAGE_PATH + (human ? "human_advanced" : "enemy_advanced");
        }
        return name + unit.getLevel() + DEFAULT_FORMAT;
    }

    /**
     * Checks if the specified position is within the bounds of the map.
     *
     * @param position the position to check
     * @return true if the position is within the bounds, false otherwise
     */
    private boolean isWithinBounds(final Position position) {
        return position.getX() >= 0 && position.getX() < getMapWidth()
            && position.getY() >= 0 && position.getY() < getMapHeight();
    }

    /**
     * Returns the cell at the specified position.
     *
     * @param position the position of the cell
     * @return the cell at the specified position
     */
    private Cell getCellAt(final Position position) {
        return getMap().getCell(position);
    }
}
