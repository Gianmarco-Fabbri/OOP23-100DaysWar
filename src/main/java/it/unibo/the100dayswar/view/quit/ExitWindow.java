package it.unibo.the100dayswar.view.quit;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.backgroundpanel.FramedPanel;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPanel;
import it.unibo.the100dayswar.view.style.PixelStyle;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Class that models the panel that asks for a confirmation before closing the application.
 */
@SuppressFBWarnings(value = "SE_TRANSIENT_FIELD_NOT_RESTORED", justification = "The views are never serialized")
public final class ExitWindow extends FramedPanel {
    private static final long serialVersionUID = 1L;
    private static final String BACKGROUND_PATH = "/startmenu/adventure.jpg";
    private static final Dimension BUTTON = new Dimension(152, 56);
    private static final int GAP = 18;

    private final transient ScreenManager screens;
    private final transient MainController mainController;

    /**
     * Constructor of the panel.
     *
     * @param screens the manager of the screens
     * @param mainController the main controller of the game
     * @param onStay what to do if the player does not leave
     */
    private ExitWindow(final ScreenManager screens, final MainController mainController, final Runnable onStay) {
        super(BACKGROUND_PATH);
        this.screens = screens;
        this.mainController = mainController;
        final JLabel question = new JLabel("Are you sure?", SwingConstants.CENTER);
        question.setFont(PixelStyle.font(2));
        question.setForeground(PixelStyle.INK);
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, 0));
        buttons.setOpaque(false);
        buttons.add(createButton("YES", this::exitGame));
        buttons.add(createButton("NO", onStay));
        final PixelPanel sheet = new PixelPanel("QUIT");
        sheet.setLayout(new BorderLayout(0, GAP));
        sheet.add(question, BorderLayout.CENTER);
        sheet.add(buttons, BorderLayout.SOUTH);
        super.add(sheet, BorderLayout.SOUTH);
    }

    /**
     * Shows the panel over the current screen.
     *
     * @param screens the manager of the screens
     * @param mainController the main controller of the game
     * @param onStay what to do if the player does not leave
     */
    public static void show(final ScreenManager screens, final MainController mainController, final Runnable onStay) {
        final Runnable close = () -> {
            screens.closePanel();
            onStay.run();
        };
        screens.openPanel(new ExitWindow(screens, mainController, close), close);
    }

    private static PixelButton createButton(final String text, final Runnable action) {
        final PixelButton button = new PixelButton(text, 2, BUTTON);
        button.setFocusVisible(true);
        button.addActionListener(event -> action.run());
        return button;
    }

    /**
     * Closes the application. There is no game to stop if the player has not started one yet.
     */
    private void exitGame() {
        if (mainController.getGameInstance() != null) {
            mainController.getGameInstance().stopTimer();
        }
        screens.quit();
    }
}
