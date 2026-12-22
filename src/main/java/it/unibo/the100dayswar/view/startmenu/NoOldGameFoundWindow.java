package it.unibo.the100dayswar.view.startmenu;

import it.unibo.the100dayswar.view.window.PixelDialog;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Utility class for displaying a message when no previous save file is found.
 */
public final class NoOldGameFoundWindow {
    /**
     * Private constructor to hide the implicit public one.
     */
    private NoOldGameFoundWindow() {
    }

    /**
     * Displays the message over the start menu.
     *
     * @param screens the manager of the screens
     */
    public static void show(final ScreenManager screens) {
        PixelDialog.showMessage(screens, "NO SAVED GAME", "There is no war\nto resume yet.", () -> { });
    }
}
