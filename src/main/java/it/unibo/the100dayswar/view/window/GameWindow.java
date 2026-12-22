package it.unibo.the100dayswar.view.window;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.Taskbar;
import java.util.stream.IntStream;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import it.unibo.the100dayswar.commons.utilities.impl.IconLoader;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.startmenu.StartMenuView;

/**
 * Class that models the only window of the game, in which all the screens are shown.
 */
public class GameWindow extends JFrame {
    /** The name of the game. */
    public static final String TITLE = "The 100 Days War";

    private static final long serialVersionUID = 1L;
    private static final String ICON = "/icons/game.png";
    private static final int[] ICON_SIDES = {16, 32, 48, 64, 128, 256};
    private static final Dimension SMALLEST_SIZE = new Dimension(1040, 700);
    private static final Dimension NORMAL_SIZE = new Dimension(1200, 860);

    private final transient MainController mainController;

    /**
     * Constructor of the window.
     *
     * @param mainController the main controller of the game
     */
    public GameWindow(final MainController mainController) {
        super(TITLE);
        this.mainController = mainController;
    }

    /**
     * Shows the window with the start menu.
     */
    public final void initialize() {
        SwingUtilities.invokeLater(() -> {
            final ScreenPane screens = new ScreenPane(this::dispose);
            screens.showScreen(new StartMenuView(screens, mainController));
            setContentPane(screens);
            setIcon();
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setMinimumSize(SMALLEST_SIZE);
            setSize(NORMAL_SIZE);
            setLocationRelativeTo(null);
            setExtendedState(MAXIMIZED_BOTH);
            setVisible(true);
        });
    }

    /**
     * Sets the icon of the window and, where it is separate, the one of the application.
     */
    private void setIcon() {
        final Image icon = ((ImageIcon) IconLoader.loadIcon(ICON)).getImage();
        setIconImages(IntStream.of(ICON_SIDES)
            .mapToObj(side -> new ImageIcon(icon.getScaledInstance(side, side, Image.SCALE_SMOOTH)).getImage())
            .toList());
        if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(icon);
        }
    }
}
