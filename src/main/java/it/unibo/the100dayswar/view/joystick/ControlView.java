package it.unibo.the100dayswar.view.joystick;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.controller.events.GameUpdateEvent;
import it.unibo.the100dayswar.controller.gamecontroller.api.GameController;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPictures;

/**
 * Class that models the buttons to attack and to skip the turn.
 */
@SuppressFBWarnings(value = "RV_RETURN_VALUE_IGNORED",
    justification = "The view listens to the events of the game until it ends")
public class ControlView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 8;
    private static final Dimension BUTTON = new Dimension(170, 60);

    private final PixelButton attack;
    private final transient MainController mainController;

    /**
     * Constructor of the view.
     *
     * @param mainController the main controller of the game
     */
    public ControlView(final MainController mainController) {
        this.mainController = mainController;
        this.attack = new PixelButton("ATTACK", 2, BUTTON, PixelPictures.icon("swords", 2));
        super.setOpaque(false);
        super.setLayout(new GridLayout(2, 1, 0, GAP));
        addButton(attack, GameController::attack);
        addButton(new PixelButton("SKIP TURN", 1, BUTTON, PixelPictures.icon("hourglass", 2)), GameController::skip);
        updateButtons();
        mainController.getEventBus().on(GameUpdateEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(this::updateButtons));
    }

    private void addButton(final PixelButton button, final Consumer<GameController> action) {
        button.addActionListener(event -> {
            action.accept(mainController.getGameController());
            mainController.getEventBus().publish(new GameUpdateEvent());
        });
        super.add(button);
    }

    /**
     * Leaves the attack usable only if the selected soldier is next to an enemy.
     */
    private void updateButtons() {
        attack.setUsable(mainController.getMapController().getAttackableCells().isEmpty()
            ? "SELECT A SOLDIER NEXT TO AN ENEMY" : "");
    }
}
