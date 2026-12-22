package it.unibo.the100dayswar.view.pausemenu;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.backgroundpanel.FramedPanel;
import it.unibo.the100dayswar.view.quit.ExitWindowFromPauseMenu;
import it.unibo.the100dayswar.view.startmenu.StartMenuView;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Class that models the pause menu panel in the game.
 */
@SuppressFBWarnings(value = "SE_TRANSIENT_FIELD_NOT_RESTORED", justification = "The views are never serialized")
public final class PauseMenu extends FramedPanel {
    private static final long serialVersionUID = 1L;
    private static final String BACKGROUND_IMAGE = "/pausemenu/pausebackground.jpg";
    private static final int MARGINS = 14;
    private static final Dimension BUTTON_SIZE = new Dimension(240, 72);

    private final transient ScreenManager screens;
    private final transient MainController mainController;

    /**
     * Constructor of the menu.
     *
     * @param screens the manager of the screens
     * @param mainController the main controller of the application
     */
    private PauseMenu(final ScreenManager screens, final MainController mainController) {
        super(BACKGROUND_IMAGE);
        this.screens = screens;
        this.mainController = mainController;
        super.setLayout(new GridBagLayout());
        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.insets = new Insets(MARGINS, MARGINS, MARGINS, MARGINS);
        super.add(createButton("RESUME", this::resumeGame), constraints);
        super.add(createButton("MENU", this::returnToMainMenu), constraints);
        super.add(createButton("EXIT", this::exitGame), constraints);
    }

    /**
     * Pauses the game and shows the menu over it.
     *
     * @param screens the manager of the screens
     * @param mainController the main controller of the application
     */
    public static void show(final ScreenManager screens, final MainController mainController) {
        final PauseMenu menu = new PauseMenu(screens, mainController);
        mainController.getGameInstance().pauseGame();
        screens.openPanel(menu, menu::resumeGame);
    }

    private PixelButton createButton(final String text, final Runnable action) {
        final PixelButton button = new PixelButton(text, 3, BUTTON_SIZE);
        button.setFocusVisible(true);
        button.addActionListener(event -> action.run());
        return button;
    }

    /**
     * Closes the menu and lets the days pass again.
     */
    private void resumeGame() {
        screens.closePanel();
        mainController.getGameInstance().resumeGame();
    }

    /**
     * Goes back to the main menu, after asking whether to save the game.
     */
    private void returnToMainMenu() {
        SaveWindow.askToSave(screens, mainController,
            () -> screens.showScreen(new StartMenuView(screens, mainController)));
    }

    /**
     * Closes the game, after asking for a confirmation and whether to save it.
     */
    private void exitGame() {
        ExitWindowFromPauseMenu.askToExit(screens,
            () -> SaveWindow.askToSave(screens, mainController, screens::quit));
    }
}
