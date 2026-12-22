package it.unibo.the100dayswar.view.joystick;

import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.JPanel;

import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.model.Model;
import it.unibo.the100dayswar.view.pausemenu.PauseMenu;
import it.unibo.the100dayswar.view.quit.ExitWindow;
import it.unibo.the100dayswar.view.rules.RulesViewer;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPictures;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Class that models the buttons that open the panels over the game: the days do not pass until they are closed.
 */
public class MenuView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 8;
    private static final Dimension BUTTON = new Dimension(128, 44);

    /**
     * Constructor of the view.
     *
     * @param screens the manager of the screens
     * @param mainController the main controller of the game
     */
    public MenuView(final ScreenManager screens, final MainController mainController) {
        super.setOpaque(false);
        super.setLayout(new GridLayout(1, 0, GAP, 0));
        addButton("RULES", "book", () -> {
            final Model game = mainController.getGameInstance();
            game.pauseGame();
            RulesViewer.show(screens, game::resumeGame);
        });
        addButton("PAUSE", "pause", () -> PauseMenu.show(screens, mainController));
        addButton("QUIT", "door", () -> {
            final Model game = mainController.getGameInstance();
            game.pauseGame();
            ExitWindow.show(screens, mainController, game::resumeGame);
        });
    }

    private void addButton(final String text, final String icon, final Runnable action) {
        final PixelButton button = new PixelButton(text, 1, BUTTON, PixelPictures.icon(icon, 2));
        button.addActionListener(event -> action.run());
        super.add(button);
    }
}
