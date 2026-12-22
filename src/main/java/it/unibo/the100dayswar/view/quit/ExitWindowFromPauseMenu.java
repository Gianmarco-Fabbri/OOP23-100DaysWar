package it.unibo.the100dayswar.view.quit;

import it.unibo.the100dayswar.view.window.PixelDialog;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Utility class for the confirmation asked by the pause menu before closing the game.
 */
public final class ExitWindowFromPauseMenu {
    /**
     * Private constructor to hide the implicit public one.
     */
    private ExitWindowFromPauseMenu() {
    }

    /**
     * Asks whether to close the game.
     *
     * @param screens the manager of the screens
     * @param onExit what to do if the answer is yes
     */
    public static void askToExit(final ScreenManager screens, final Runnable onExit) {
        PixelDialog.askQuestion(screens, "QUIT", "Do you want to\nleave the battlefield?", onExit, () -> { });
    }
}
