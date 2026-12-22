package it.unibo.the100dayswar.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.controller.mapcontroller.api.MapController;
import it.unibo.the100dayswar.controller.shopcontroller.api.ShopController;
import it.unibo.the100dayswar.model.Model;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.model.unit.api.Unit;

/**
 * Test suite for ShopControllerImpl.
 */
class ShopControllerImplTest {
    private static final String PLAYER_NAME = "TestPlayer";

    private Model model;
    private MapController mapController;
    private ShopController shopController;
    private AtomicInteger endedTurns;

    /**
     * Set up the game without the timer and count the turns that end.
     */
    @BeforeEach
    void setUp() {
        final MainController mainController = new MainControllerImpl();
        mainController.startNewGame(PLAYER_NAME);
        model = mainController.getGameInstance();
        model.stopTimer();
        mapController = mainController.getMapController();
        shopController = mainController.getShopController();
        endedTurns = new AtomicInteger();
        model.setUpdateCallback(endedTurns::incrementAndGet);
    }

    /**
     * Test that the turn ends only if the purchase succeeds.
     */
    @Test
    void testFailedPurchaseDoesNotEndTheTurn() {
        shopController.buySoldier();
        verifyPurchases();
        // The soldier just bought occupies both the spawn and the selected cell
        shopController.buySoldier();
        verifyPurchases();
        shopController.buyBasicTower();
        verifyPurchases();
        shopController.buyAdvancedTower();
        verifyPurchases();
    }

    /**
     * Test that a tower is not bought if there is not any selected cell.
     */
    @Test
    void testCannotBuyTowerWithoutSelectedCell() {
        shopController.buyBasicTower();
        shopController.buyAdvancedTower();
        assertTrue(model.getHumanPlayer().getUnits().isEmpty(), "The player should not own any tower.");
        assertEquals(0, endedTurns.get(), "The failed purchases should not end the turn.");
    }

    /**
     * Test that a unit at the maximum level and a unit of the enemy are not upgraded.
     */
    @Test
    void testFailedUpgradeDoesNotEndTheTurn() {
        shopController.buySoldier();
        final Unit soldier = model.getHumanPlayer().getUnits().stream().findFirst().orElseThrow();
        while (soldier.canUpgrade()) {
            soldier.upgrade();
        }
        verifyFailedUpgrade(soldier);

        while (model.getBotPlayer().getUnits().isEmpty()) {
            model.skipTurn();
        }
        verifyFailedUpgrade(model.getBotPlayer().getUnits().stream().findFirst().orElseThrow());
    }

    /**
     * Helper method that verify that the upgrade of a unit fails without changing the game.
     *
     * @param unit the unit to upgrade
     */
    private void verifyFailedUpgrade(final Unit unit) {
        final Player human = model.getHumanPlayer();
        human.earnResources(unit.getUpgradeCost());
        final int balance = human.getBankAccount().getBalance();
        final int level = unit.getLevel();
        final int turns = endedTurns.get();

        final Position position = unit.getPosition().getPosition();
        mapController.onCellClick(position.getX(), position.getY());
        shopController.upgradeUnit();
        assertEquals(balance, human.getBankAccount().getBalance(), "The player should not pay for the upgrade.");
        assertEquals(level, unit.getLevel(), "The unit should not be upgraded.");
        assertEquals(turns, endedTurns.get(), "The failed upgrade should not end the turn.");
    }

    /**
     * Helper method that verify that only the first purchase succeeded.
     */
    private void verifyPurchases() {
        assertEquals(1, model.getHumanPlayer().getUnits().size(), "The player should own only the first soldier.");
        assertEquals(1, endedTurns.get(), "Only the first purchase should end the turn.");
    }
}
