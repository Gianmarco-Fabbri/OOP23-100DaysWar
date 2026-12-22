package it.unibo.the100dayswar.view.joystick;

import java.awt.Dimension;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.commons.utilities.impl.Direction;
import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.controller.events.GameUpdateEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.mapcontroller.api.MapController;
import it.unibo.the100dayswar.controller.movementcontroller.api.MovementController;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPictures;

/**
 * Class that models the arrows that move the selected soldier, usable only towards the free cells.
 */
@SuppressFBWarnings(
    value = {"SE_TRANSIENT_FIELD_NOT_RESTORED", "RV_RETURN_VALUE_IGNORED", "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR"},
    justification = "The views are never serialized and they listen to the events that follow their construction")
public class MovementView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 174;
    private static final int GAP = 2;
    private static final int LARGEST_ARROW = 64;
    private static final Dimension ARROW = new Dimension(56, 56);

    private final Map<Direction, PixelButton> arrows;
    private final transient MainController mainController;

    /**
     * Constructor of the view.
     *
     * @param mainController the main controller of the game
     */
    public MovementView(final MainController mainController) {
        this.mainController = mainController;
        this.arrows = new EnumMap<>(Direction.class);
        super.setOpaque(false);
        super.setPreferredSize(new Dimension(WIDTH, WIDTH));
        addArrow(Direction.UP, MovementController::moveUp);
        addArrow(Direction.LEFT, MovementController::moveLeft);
        addArrow(Direction.RIGHT, MovementController::moveRight);
        addArrow(Direction.DOWN, MovementController::moveDown);
        updateArrows();
        mainController.getEventBus().on(GameUpdateEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(this::updateArrows));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void doLayout() {
        final int side = Math.min(LARGEST_ARROW, (Math.min(getWidth(), getHeight()) - 2 * GAP) / 3);
        final int left = (getWidth() - 3 * side) / 2 - GAP;
        final int top = (getHeight() - 3 * side) / 2 - GAP;
        arrows.forEach((direction, arrow) -> arrow.setBounds(
            left + (1 + direction.getDeltaX()) * (side + GAP),
            top + (1 + direction.getDeltaY()) * (side + GAP),
            side, side));
    }

    private void addArrow(final Direction direction, final Consumer<MovementController> move) {
        final PixelButton arrow = new PixelButton("", 1, ARROW,
            PixelPictures.icon(direction.name().toLowerCase(Locale.ROOT), 2));
        arrow.addActionListener(event -> {
            move.accept(mainController.getMovementController());
            mainController.getEventBus().publish(new GameUpdateEvent());
        });
        arrows.put(direction, arrow);
        super.add(arrow);
    }

    private void updateArrows() {
        final MapController map = mainController.getMapController();
        final Cell selected = map.getSelectedCell().getSecond();
        final List<Position> free = map.getReachableCells().stream().map(Cell::getPosition).toList();
        arrows.forEach((direction, arrow) -> arrow.setEnabled(selected != null && free.contains(new PositionImpl(
            selected.getPosition().getX() + direction.getDeltaX(),
            selected.getPosition().getY() + direction.getDeltaY()))));
    }
}
