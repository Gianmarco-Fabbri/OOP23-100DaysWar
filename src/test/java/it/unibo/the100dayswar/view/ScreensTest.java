package it.unibo.the100dayswar.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Container;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import javax.swing.AbstractButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.controller.events.BattleResultEvent;
import it.unibo.the100dayswar.controller.events.GameOverEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.controller.shopcontroller.api.ShopStatus;
import it.unibo.the100dayswar.view.gameover.GameLoseView;
import it.unibo.the100dayswar.view.gameover.GameWinView;
import it.unibo.the100dayswar.view.gameview.GameView;
import it.unibo.the100dayswar.view.startmenu.NoOldGameFoundWindow;
import it.unibo.the100dayswar.view.startmenu.StartMenuView;
import it.unibo.the100dayswar.view.window.ScreenPane;

/**
 * Test suite for the screens and for the panels that open over them, drawn without any window.
 */
class ScreensTest {
    private static final String PLAYER_NAME = "Player";
    private static final String START = "START";
    private static final String EXIT = "EXIT";
    private static final String NO = "NO";
    private static final String PAUSE = "PAUSE";
    private static final String MENU = "MENU";
    private static final int WIDTH = 1040;
    private static final int HEIGHT = 672;
    private static final int TIMEOUT = 5000;

    private final MissingPictures missingPictures = new MissingPictures();
    private MainController mainController;
    private AtomicBoolean closed;
    private ScreenPane screens;

    /**
     * Set up the start menu.
     */
    @BeforeEach
    void setUp() throws InterruptedException, InvocationTargetException {
        missingPictures.start();
        mainController = new MainControllerImpl();
        closed = new AtomicBoolean();
        SwingUtilities.invokeAndWait(() -> {
            screens = new ScreenPane(() -> closed.set(true));
            screens.setSize(WIDTH, HEIGHT);
            screens.showScreen(new StartMenuView(screens, mainController));
        });
    }

    /**
     * Stops the days of the last game.
     */
    @AfterEach
    void tearDown() {
        missingPictures.close();
        if (mainController.getGameInstance() != null) {
            mainController.getGameInstance().stopTimer();
        }
    }

    /**
     * Test that the menu and its panels are drawn with all their pictures.
     */
    @Test
    void testMenuIsDrawn() throws InterruptedException, InvocationTargetException {
        verifyDrawn();
        for (final String button : List.of(START, "RULES", EXIT)) {
            press(button);
            verifyPanels(1);
            verifyDrawn();
            SwingUtilities.invokeAndWait(screens::closePanel);
        }
        SwingUtilities.invokeAndWait(() -> NoOldGameFoundWindow.show(screens));
        verifyDrawn();
    }

    /**
     * Test that the game and its panels are drawn with all their pictures.
     */
    @Test
    void testGameIsDrawn() throws InterruptedException, InvocationTargetException {
        startGame();
        verifyDrawn();
        for (int i = 0; i < 3; i++) {
            final int dice = i + 1;
            mainController.getEventBus().publish(new BattleResultEvent(
                    Stream.iterate(1, face -> face + 1).limit(dice).toList(),
                    Stream.iterate(4, face -> face + 1).limit(dice).toList()));
            verifyDrawn();
        }
        press(PAUSE);
        verifyDrawn();
        press(MENU);
        verifyDrawn();
        SwingUtilities.invokeAndWait(() -> screens.showScreen(new GameWinView(screens, mainController)));
        verifyDrawn();
        SwingUtilities.invokeAndWait(() -> screens.showScreen(new GameLoseView(screens, mainController)));
        verifyDrawn();
    }

    /**
     * Test that a game starts only with a valid name.
     */
    @Test
    void testStartOfAGame() throws InterruptedException, InvocationTargetException {
        press(START);
        for (final String name : List.of("", "   ", "TooLongName")) {
            writeName(name);
            press("OK");
            verifyPanels(1);
            assertNull(mainController.getGameInstance(), "The game should not start with the name: " + name);
        }
        writeName(" " + PLAYER_NAME + " ");
        press("OK");
        verifyPanels(0);
        assertInstanceOf(GameView.class, screens.getComponent(0));
        assertEquals(PLAYER_NAME, mainController.getGameInstance().getHumanPlayer().getUsername());
    }

    /**
     * Test that the player can leave the menu even if no game has been started.
     */
    @Test
    void testExitWithoutAGame() throws InterruptedException, InvocationTargetException {
        press(EXIT);
        press(NO);
        verifyPanels(0);
        assertFalse(closed.get());
        press(EXIT);
        press("YES");
        assertTrue(closed.get());
    }

    /**
     * Test that the player can leave a game without saving it.
     */
    @Test
    void testLeaveWithoutSaving() throws InterruptedException, InvocationTargetException {
        startGame();
        press(PAUSE);
        press(MENU);
        verifyPanels(2);
        press(NO);
        assertInstanceOf(StartMenuView.class, screens.getComponent(0));

        startGame();
        press(PAUSE);
        press(EXIT);
        press("YES");
        assertFalse(closed.get(), "The game should not be closed before the last question.");
        press(NO);
        assertTrue(closed.get());
    }

    /**
     * Test that the buttons of the shop explain why they cannot be used.
     */
    @Test
    void testShop() throws InterruptedException, InvocationTargetException {
        startGame();
        final AbstractButton soldier = findButton(screens, "SOLDIER").orElseThrow();
        final AbstractButton tower = findButton(screens, "BASIC TOWER").orElseThrow();
        assertTrue(soldier.isEnabled());
        assertNull(soldier.getToolTipText());
        assertFalse(tower.isEnabled());
        assertEquals(ShopStatus.CELL_NOT_SELECTED.getMessage(), tower.getToolTipText());
        press("SOLDIER");
        assertFalse(soldier.isEnabled());
        assertEquals(ShopStatus.SPAWN_OCCUPIED.getMessage(), soldier.getToolTipText());
    }

    /**
     * Test that the end of the game is shown in place of the map.
     */
    @Test
    void testGameOver() throws InterruptedException, InvocationTargetException {
        startGame();
        mainController.getEventBus().publish(new GameOverEvent(true));
        final long start = System.currentTimeMillis();
        while (screens.getComponent(0) instanceof GameView && System.currentTimeMillis() - start < TIMEOUT) {
            Thread.sleep(10);
        }
        assertInstanceOf(GameWinView.class, screens.getComponent(0));
        press("MAIN MENU");
        assertInstanceOf(StartMenuView.class, screens.getComponent(0));
    }

    /**
     * Starts a game from the menu and stops its days.
     */
    private void startGame() throws InterruptedException, InvocationTargetException {
        press(START);
        writeName(PLAYER_NAME);
        press("OK");
        mainController.getGameInstance().stopTimer();
    }

    private void writeName(final String name) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> find(screens, JTextField.class).findFirst().orElseThrow().setText(name));
    }

    /**
     * Presses a button of the last opened panel, or of the screen if there are no panels, and waits for its effects.
     *
     * @param text the text of the button
     */
    private void press(final String text) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> findButton((Container) screens.getComponent(0), text).orElseThrow().doClick(0));
        // The views are updated by the events that follow the click
        SwingUtilities.invokeAndWait(() -> { });
        SwingUtilities.invokeAndWait(() -> { });
    }

    /**
     * Verifies how many panels are open over the screen.
     *
     * @param panels the expected number of panels
     */
    private void verifyPanels(final int panels) {
        assertEquals(panels, screens.getComponentCount() - 1, "Wrong number of panels.");
    }

    /**
     * Draws what is shown and verifies that no picture is missing.
     */
    private void verifyDrawn() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> { });
        SwingUtilities.invokeAndWait(() -> {
            layOut(screens);
            final BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            final Graphics graphics = image.createGraphics();
            screens.paint(graphics);
            graphics.dispose();
            assertTrue(image.getRaster().getPixels(0, 0, WIDTH, HEIGHT, (int[]) null).length > 0);
        });
        assertEquals(List.of(), missingPictures.getMessages(), "Some pictures are missing.");
    }

    private void layOut(final Container container) {
        container.doLayout();
        find(container, Container.class).forEach(Container::doLayout);
    }

    private Optional<AbstractButton> findButton(final Container container, final String text) {
        return find(container, AbstractButton.class).filter(button -> text.equals(button.getText())).findFirst();
    }

    /**
     * Finds the components of a type.
     *
     * @param container the container in which they are
     * @param type the type
     * @param <T> the type
     * @return the components, from the outermost to the innermost
     */
    private <T> Stream<T> find(final Container container, final Class<T> type) {
        return Stream.of(container.getComponents()).flatMap(component -> Stream.concat(
                Stream.of(component).filter(type::isInstance).map(type::cast),
                component instanceof Container ? find((Container) component, type) : Stream.empty()));
    }
}
