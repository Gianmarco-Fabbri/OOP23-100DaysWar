package it.unibo.the100dayswar.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.controller.shopcontroller.api.ShopController;
import it.unibo.the100dayswar.model.Model;

/**
 * Test suite for ShopControllerImpl.
 */
class ShopControllerImplTest {
    private static final String PLAYER_NAME = "TestPlayer";

    private Model model;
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
     * Helper method that verify that only the first purchase succeeded.
     */
    private void verifyPurchases() {
        assertEquals(1, model.getHumanPlayer().getUnits().size(), "The player should own only the first soldier.");
        assertEquals(1, endedTurns.get(), "Only the first purchase should end the turn.");
    }
}
