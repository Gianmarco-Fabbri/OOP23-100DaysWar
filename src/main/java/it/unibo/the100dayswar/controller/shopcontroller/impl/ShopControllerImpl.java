package it.unibo.the100dayswar.controller.shopcontroller.impl;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.commons.utilities.impl.Pair;
import it.unibo.the100dayswar.controller.shopcontroller.api.ShopController;
import it.unibo.the100dayswar.controller.shopcontroller.api.ShopStatus;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.tower.api.TowerType;
import it.unibo.the100dayswar.model.unit.api.Unit;

/**
 * Class that implements the ShopController interface.
 */
public class ShopControllerImpl implements ShopController {
    private static final Logger LOGGER = Logger.getLogger(ShopController.class.getName());
    private final MainController mainController;

    /**
     * Constructor.
     * @param mainController the main controller
     */
    public ShopControllerImpl(final MainController mainController) {
        this.mainController = mainController;
    }
    /** 
     * {@inheritDoc}
     */
    @Override
    public void buySoldier() {
        try {
            mainController.getGameInstance().buySoldier();
            final Cell spawn = mainController.getGameInstance().getHumanPlayer().getSpawnPoint();
            final Cell newCell = mainController.getMapController().getMap().getCell(spawn.getPosition());
            mainController.getMapController().setSelectedCell(newCell);
            mainController.getGameController().skip();
        } catch (IllegalStateException e) {
            LOGGER.log(Level.INFO, "Unable to buy soldier: " + e.getMessage());
        }
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public void buyBasicTower() {
        buyTower(TowerType.BASIC);
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public void buyAdvancedTower() {
        buyTower(TowerType.ADVANCED);
    }

    /**
     * Buys a tower of the given type on the selected cell.
     *
     * @param type the type of the tower
     */
    private void buyTower(final TowerType type) {
        final Pair<Unit, Cell> selectedCell = mainController.getMapController().getSelectedCell();
        if (selectedCell.getSecond() == null) {
            LOGGER.log(Level.INFO, "Position is not valid");
            return;
        }
        try {
            mainController.getGameInstance().buyTower(type, selectedCell.getSecond());
            final Cell newCell = mainController.getMapController().getMap().getCell(selectedCell.getSecond().getPosition());
            mainController.getMapController().setSelectedCell(newCell);
            mainController.getGameController().skip();
        } catch (IllegalStateException e) {
            LOGGER.log(Level.INFO, "Unable to buy tower: " + e.getMessage());
        }
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public void upgradeUnit() {
        final Pair<Unit, Cell> selectedCell = mainController.getMapController().getSelectedCell();
        final Unit unit = selectedCell.getFirst();
        if (unit == null) {
           LOGGER.log(Level.INFO, "Position is not valid");
           return;
        }
        try {
            mainController.getGameInstance().upgradeUnit(unit);
            final Cell newCell = mainController.getMapController().getMap().getCell(selectedCell.getSecond().getPosition());
            mainController.getMapController().setSelectedCell(newCell);
            mainController.getGameController().skip();
        } catch (IllegalStateException | IllegalArgumentException e) {
            LOGGER.log(Level.INFO, "Unable to upgrade unit: " + e.getMessage());
        }
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public ShopStatus getSoldierStatus() {
        if (!canAfford(Soldier.DEFAULT_COST)) {
            return ShopStatus.NOT_ENOUGH_COINS;
        }
        final Position spawn = getPlayer().getSpawnPoint().getPosition();
        return isFree(spawn) ? ShopStatus.AVAILABLE : ShopStatus.SPAWN_OCCUPIED;
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public ShopStatus getTowerStatus(final TowerType type) {
        if (!canAfford(type.getPrice())) {
            return ShopStatus.NOT_ENOUGH_COINS;
        }
        final Cell cell = mainController.getMapController().getSelectedCell().getSecond();
        if (cell == null) {
            return ShopStatus.CELL_NOT_SELECTED;
        }
        return isFree(cell.getPosition()) ? ShopStatus.AVAILABLE : ShopStatus.CELL_NOT_FREE;
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public ShopStatus getUpgradeStatus() {
        final Unit unit = mainController.getMapController().getSelectedCell().getFirst();
        if (unit == null || !getPlayer().getUnits().contains(unit)) {
            return ShopStatus.UNIT_NOT_SELECTED;
        } else if (!unit.canUpgrade()) {
            return ShopStatus.MAX_LEVEL;
        }
        return canAfford(unit.getUpgradeCost()) ? ShopStatus.AVAILABLE : ShopStatus.NOT_ENOUGH_COINS;
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public Optional<Integer> getUpgradePrice() {
        return switch (getUpgradeStatus()) {
            case AVAILABLE, NOT_ENOUGH_COINS ->
                Optional.of(mainController.getMapController().getSelectedCell().getFirst().getUpgradeCost());
            default -> Optional.empty();
        };
    }

    /**
     * Returns the player that uses the shop.
     *
     * @return the human player
     */
    private Player getPlayer() {
        return mainController.getGameInstance().getHumanPlayer();
    }

    /**
     * Checks if the player has enough coins.
     *
     * @param price the price to pay
     * @return true if the player can pay it
     */
    private boolean canAfford(final int price) {
        return getPlayer().getBankAccount().getBalance() >= price;
    }

    /**
     * Checks if a unit can be placed on a cell of the map.
     *
     * @param position the position of the cell
     * @return true if the cell is free
     */
    private boolean isFree(final Position position) {
        return mainController.getMapController().getMap().getCell(position).isFree();
    }
}
