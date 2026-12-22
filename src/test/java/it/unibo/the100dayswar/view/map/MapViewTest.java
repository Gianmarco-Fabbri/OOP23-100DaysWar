package it.unibo.the100dayswar.view.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.MouseEvent;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.controller.mapcontroller.api.MapController;
import it.unibo.the100dayswar.view.style.PixelPainter;

/**
 * Test suite for MapView.
 */
class MapViewTest {
    private static final String PLAYER_NAME = "TestPlayer";
    private static final int SMALLEST_SPACE = 300;
    private static final int LARGEST_SPACE = 1500;
    private static final int STEP = 50;
    private static final int FRAME = PixelPainter.frameThickness(4);
    private static final int TIMEOUT = 5000;

    private MapController mapController;
    private MapView view;

    /**
     * Set up the view of a new game.
     */
    @BeforeEach
    void setUp() {
        final MainController mainController = new MainControllerImpl();
        mainController.startNewGame(PLAYER_NAME);
        mainController.getGameInstance().stopTimer();
        mapController = mainController.getMapController();
        view = new MapView(mainController);
    }

    /**
     * Test that the map fits the available space with cells whose side is a multiple of the squares of the drawing.
     */
    @Test
    void testFitSide() {
        for (int space = SMALLEST_SPACE; space <= LARGEST_SPACE; space += STEP) {
            final int side = view.fitSide(space);
            assertTrue(side <= space, "The map should not be larger than the space: " + space);
            assertEquals(0, (side - 2 * FRAME) % (4 * mapController.getMapWidth()), "The cells should be regular.");
        }
    }

    /**
     * Test that a click selects the cell under the pointer, whatever the size of the map is.
     */
    @Test
    void testClick() {
        for (int space = SMALLEST_SPACE; space <= LARGEST_SPACE; space += STEP) {
            final int side = view.fitSide(space);
            final int cell = (side - 2 * FRAME) / mapController.getMapWidth();
            view.setSize(side, side);
            mapController.clearSelectedCell();
            click(FRAME - 1, FRAME - 1);
            assertNull(mapController.getSelectedCell().getSecond(), "The frame should not select any cell.");
            for (int i = 0; i < mapController.getMapWidth(); i++) {
                final int lastRow = mapController.getMapHeight() - 1;
                click(FRAME + i * cell, FRAME);
                assertEquals(new PositionImpl(i, 0), mapController.getSelectedCell().getSecond().getPosition());
                click(FRAME + (i + 1) * cell - 1, side - FRAME - 1);
                assertEquals(new PositionImpl(i, lastRow), mapController.getSelectedCell().getSecond().getPosition());
            }
        }
    }

    /**
     * Test that what waits for the end of the animations is done even if nothing is moving.
     *
     * @throws InterruptedException if the wait is interrupted
     */
    @Test
    void testWhenStill() throws InterruptedException {
        final AtomicBoolean done = new AtomicBoolean();
        view.whenStill(() -> done.set(true));
        final long start = System.currentTimeMillis();
        while (!done.get() && System.currentTimeMillis() - start < TIMEOUT) {
            Thread.sleep(10);
        }
        assertTrue(done.get(), "The action should have been done.");
    }

    private void click(final int x, final int y) {
        view.dispatchEvent(new MouseEvent(view, MouseEvent.MOUSE_PRESSED, 0, 0, x, y, 1, false, MouseEvent.BUTTON1));
    }
}
