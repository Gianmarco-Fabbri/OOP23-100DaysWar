package it.unibo.the100dayswar.view.startmenu;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.backgroundpanel.BackgroundPanel;
import it.unibo.the100dayswar.view.gameview.GameView;
import it.unibo.the100dayswar.view.quit.ExitWindow;
import it.unibo.the100dayswar.view.rules.RulesViewer;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPictures;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Class that models the start menu screen: the logo and the buttons on the left, to leave the castle visible.
 */
@SuppressFBWarnings(value = "SE_TRANSIENT_FIELD_NOT_RESTORED", justification = "The views are never serialized")
public class StartMenuView extends BackgroundPanel {
    private static final long serialVersionUID = 1L;
    private static final String LOADING_PATH = null;    // The LOADING_PATH is 'null' by default. 
    private static final String BACKGROUND_IMAGE = "/startmenu/background2.jpg";
    private static final String LOGO = "/startmenu/simpleLogo.png";
    private static final int LOGO_SIZE = 370;
    private static final int LEFT = 64;
    private static final int LOGO_GAP = 10;
    private static final int BUTTON_GAP = 5;
    private static final Dimension BUTTON = new Dimension(260, 58);

    private final transient ScreenManager screens;
    private final transient MainController mainController;

    /**
     * Constructor from mainController.
     * 
     * @param screens the manager of the screens
     * @param mainController is the main controller of the game
     */
    public StartMenuView(final ScreenManager screens, final MainController mainController) {
        super(BACKGROUND_IMAGE, TOP);
        this.screens = screens;
        this.mainController = mainController;
        super.setLayout(new GridBagLayout());
        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, LEFT, LOGO_GAP, 0);
        super.add(new JLabel(PixelPictures.picture(LOGO, LOGO_SIZE)), constraints);
        constraints.insets = new Insets(BUTTON_GAP, LEFT + (LOGO_SIZE - BUTTON.width) / 2, BUTTON_GAP, 0);
        super.add(createButton("START", this::startAction), constraints);
        super.add(createButton("RESUME", this::resumeAction), constraints);
        super.add(createButton("RULES", () -> RulesViewer.show(screens, () -> { })), constraints);
        super.add(createButton("EXIT", () -> ExitWindow.show(screens, mainController, () -> { })), constraints);
    }

    /**
     * Handles the start action. 
     * Asks for the username and then shows the game.
     */
    private void startAction() {
        NameWindow.askUsername(screens, name -> {
            mainController.startNewGame(name);
            screens.showScreen(new GameView(screens, mainController));
        });
    }

    /**
     * Handles the resume action. 
     * Allows loading and resuming a saved game.
     */
    private void resumeAction() {
        mainController.loadOldGame(LOADING_PATH).thenAccept(success ->
            SwingUtilities.invokeLater(() -> {
                if (success) {
                    screens.showScreen(new GameView(screens, mainController));
                } else {
                    NoOldGameFoundWindow.show(screens);
                }
            }));
    }

    /**
     * Creates a button of the menu.
     *
     * @param text the text of the button
     * @param action what to do when it is pressed
     * @return the button
     */
    private PixelButton createButton(final String text, final Runnable action) {
        final PixelButton button = new PixelButton(text, 3, BUTTON);
        button.addActionListener(event -> action.run());
        return button;
    }
}
