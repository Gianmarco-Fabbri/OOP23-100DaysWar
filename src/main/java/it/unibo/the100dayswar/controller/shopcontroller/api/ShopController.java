package it.unibo.the100dayswar.controller.shopcontroller.api;

import java.util.Optional;

import it.unibo.the100dayswar.model.tower.api.TowerType;

/**
 * Interface that represents the controller of the shop.
 */
public interface ShopController {
    /**
     * Method that allows the player to buy a soldier.
     */
    void buySoldier();

    /**
     * Method that allows the player to buy a tower.
     */
    void buyBasicTower();

    /**
     * Method that allows the player to buy a tower.
     */
    void buyAdvancedTower();

    /**
     * Method that allows the player to upgrade a unit.
     */
    void upgradeUnit();

    /**
     * Checks if the player can buy a soldier.
     *
     * @return the status of the soldier
     */
    ShopStatus getSoldierStatus();

    /**
     * Checks if the player can buy a tower on the selected cell.
     *
     * @param type the type of the tower
     * @return the status of the tower
     */
    ShopStatus getTowerStatus(TowerType type);

    /**
     * Checks if the player can upgrade the selected unit.
     *
     * @return the status of the upgrade
     */
    ShopStatus getUpgradeStatus();

    /**
     * Returns the price of the upgrade of the selected unit.
     *
     * @return the price, empty if the selected unit cannot be upgraded
     */
    Optional<Integer> getUpgradePrice();
}
