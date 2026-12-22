package it.unibo.the100dayswar.view.window;

import javax.swing.JComponent;

/**
 * Interface that models what the views can ask to the only window of the game.
 */
public interface ScreenManager {
    /**
     * Shows a screen in place of the current one, closing the panels over it.
     *
     * @param screen the new screen
     */
    void showScreen(JComponent screen);

    /**
     * Opens a panel over the current screen, that gets darker and cannot be used until the panel is closed.
     *
     * @param panel the panel
     * @param onEscape what to do when the player presses ESC
     */
    void openPanel(JComponent panel, Runnable onEscape);

    /**
     * Closes the last opened panel.
     */
    void closePanel();

    /**
     * Closes the window of the game.
     */
    void quit();
}
