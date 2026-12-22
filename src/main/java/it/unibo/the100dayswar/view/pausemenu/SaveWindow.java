package it.unibo.the100dayswar.view.pausemenu;

import javax.swing.SwingUtilities;

import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.window.PixelDialog;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Utility class for the messages about the saving of the game.
 */
public final class SaveWindow {
    private static final String SAVING_PATH = null;    // The SAVING_PATH is 'null' by default.
    private static final String TITLE = "SAVE";

    /**
     * Private constructor to hide the implicit public one.
     */
    private SaveWindow() {
    }

    /**
     * Asks whether to save the game before leaving it.
     * If the game cannot be saved, or the question is closed without an answer, the game is not left.
     *
     * @param screens the manager of the screens
     * @param mainController the main controller of the application
     * @param onLeave how to leave the game
     */
    public static void askToSave(final ScreenManager screens, final MainController mainController, final Runnable onLeave) {
        PixelDialog.askQuestion(screens, TITLE, "Do you want to\nsave the game?",
            () -> save(screens, mainController, onLeave), onLeave);
    }

    private static void save(final ScreenManager screens, final MainController mainController, final Runnable onLeave) {
        mainController.saveGame(SAVING_PATH).thenAccept(success -> SwingUtilities.invokeLater(() -> {
            if (success) {
                PixelDialog.showMessage(screens, TITLE, "Game saved!", onLeave);
            } else {
                PixelDialog.showMessage(screens, TITLE, "The game was not saved.\nPlease try again.", () -> { });
            }
        }));
    }
}
