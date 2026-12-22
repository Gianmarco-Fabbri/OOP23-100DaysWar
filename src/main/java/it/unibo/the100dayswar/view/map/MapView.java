package it.unibo.the100dayswar.view.map;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.commons.utilities.impl.IconLoader;
import it.unibo.the100dayswar.controller.events.BattleResultEvent;
import it.unibo.the100dayswar.controller.events.GameUpdateEvent;
import it.unibo.the100dayswar.controller.events.TowerShotEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.mapcontroller.api.MapController;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.view.notice.NoticeView;
import it.unibo.the100dayswar.view.style.FrameTimer;
import it.unibo.the100dayswar.view.style.PixelPainter;
import it.unibo.the100dayswar.view.style.PixelPictures;
import it.unibo.the100dayswar.view.style.PixelStyle;
import it.unibo.the100dayswar.view.style.Side;

/**
 * Class that models the view of the map, whose cells are as large as the available space allows.
 */
@SuppressFBWarnings(
    value = {"SE_TRANSIENT_FIELD_NOT_RESTORED", "RV_RETURN_VALUE_IGNORED", "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR"},
    justification = "The views are never serialized and they listen to the events that follow their construction")
public class MapView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String CURSOR_PATH = "/icons/cursor.png";
    private static final int CELL_SIZE = 72;
    private static final int LARGEST_CELL = 120;
    private static final int GROUND_SQUARE = 4;
    private static final int FRAME = 4;
    private static final int FRAME_SIZE = PixelPainter.frameThickness(FRAME);

    private final transient MainController mainController;
    private final transient MapScene scene;
    private final transient FrameTimer timer;
    private final transient List<TowerShotEvent> shots;
    private final transient List<Runnable> waiting;
    private transient Optional<Position> selected;
    private transient List<Position> reachable;
    private transient List<Position> attackable;
    private transient BiConsumer<Rectangle, Side> bonusListener;
    private transient Consumer<TowerShotEvent> hitListener;
    private transient BufferedImage ground;
    private boolean afterFight;
    private long lastFrame;

    /**
     * Constructor of the view.
     *
     * @param mainController the main controller of the game
     */
    public MapView(final MainController mainController) {
        this.mainController = mainController;
        this.scene = new MapScene(mainController.getMapController().getCellsView());
        this.timer = new FrameTimer(this::nextFrame);
        this.shots = new ArrayList<>();
        this.waiting = new ArrayList<>();
        this.selected = Optional.empty();
        this.reachable = List.of();
        this.attackable = List.of();
        this.bonusListener = (cell, side) -> { };
        this.hitListener = event -> { };
        super.setOpaque(true);
        super.setBackground(PixelStyle.INK);
        super.setCursor(createCursor());
        super.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(final MouseEvent event) {
                handleCellClick(event.getPoint());
            }
        });
        mainController.getEventBus().on(TowerShotEvent.class).subscribe(shots::add);
        mainController.getEventBus().on(BattleResultEvent.class).subscribe(event -> this.afterFight = true);
        mainController.getEventBus().on(GameUpdateEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(this::updateMap));
    }

    /**
     * Returns the side that the map needs to have whole cells.
     *
     * @param space the available space
     * @return the side with the frame
     */
    public int fitSide(final int space) {
        final MapController map = mainController.getMapController();
        final int cells = Math.max(map.getMapWidth(), map.getMapHeight());
        final int cell = Math.min(LARGEST_CELL, (space - 2 * FRAME_SIZE) / cells / GROUND_SQUARE * GROUND_SQUARE);
        return Math.max(GROUND_SQUARE, cell) * cells + 2 * FRAME_SIZE;
    }

    /**
     * Sets who has to know when a bonus is taken.
     *
     * @param listener it receives the bounds of the cell in this view and the side of who took the bonus
     */
    public void setBonusListener(final BiConsumer<Rectangle, Side> listener) {
        this.bonusListener = listener;
    }

    /**
     * Sets who has to know when a shot reaches a soldier.
     *
     * @param listener it receives the event of the shot
     */
    public void setHitListener(final Consumer<TowerShotEvent> listener) {
        this.hitListener = listener;
    }

    /**
     * Does something when all that is moving on the map has stopped.
     *
     * @param action what to do
     */
    public void whenStill(final Runnable action) {
        this.waiting.add(action);
        this.timer.start();
    }

    /**
     * Shows the current state of the map, moving the units that have changed cell.
     */
    public final void updateMap() {
        final MapController map = mainController.getMapController();
        final long now = System.currentTimeMillis();
        scene.update(map.getCellsView(), List.copyOf(shots), now, afterFight ? NoticeView.ROLL_TIME : 0);
        shots.clear();
        afterFight = false;
        selected = Optional.ofNullable(map.getSelectedCell().getSecond()).map(Cell::getPosition);
        reachable = map.getReachableCells().stream().map(Cell::getPosition).toList();
        attackable = map.getAttackableCells().stream().map(Cell::getPosition).toList();
        if (scene.isRunning(now)) {
            timer.start();
        }
        repaint();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Dimension getPreferredSize() {
        final MapController map = mainController.getMapController();
        return new Dimension(
            map.getMapWidth() * CELL_SIZE + 2 * FRAME_SIZE,
            map.getMapHeight() * CELL_SIZE + 2 * FRAME_SIZE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(final Graphics graphics) {
        super.paintComponent(graphics);
        final MapController map = mainController.getMapController();
        final long now = System.currentTimeMillis();
        final Rectangle area = getMapArea();
        final Graphics2D content = (Graphics2D) graphics.create();
        PixelPainter.frame(content, area.x - FRAME_SIZE, area.y - FRAME_SIZE,
            area.width + 2 * FRAME_SIZE, area.height + 2 * FRAME_SIZE, FRAME);
        content.translate(area.x, area.y);
        content.drawImage(getGround(area.getSize()), 0, 0, area.width, area.height, null);
        final MapPainter painter = new MapPainter(content, getCellSize());
        final List<CellView> cells = scene.getCells(now);
        painter.paintTerritories(cells);
        painter.paintGrid(map.getMapWidth(), map.getMapHeight());
        scene.getConquests(now).forEach(conquest -> painter.paintConquest(conquest, now));
        cells.forEach(painter::paintTerrain);
        if (!scene.isActing(now)) {
            reachable.forEach(painter::paintReachable);
            attackable.forEach(position -> painter.paintCorners(position, PixelStyle.RED));
        }
        selected.ifPresent(position -> painter.paintCorners(position, PixelStyle.YELLOW));
        scene.getSprites(now).forEach(painter::paintUnit);
        scene.getShots(now).forEach(shot -> painter.paintShot(shot, now));
        scene.getDamages(now).forEach(damage -> painter.paintDamage(damage, now));
        content.dispose();
    }

    /**
     * Prepares the next frame.
     *
     * @return true if the map is still moving
     */
    private boolean nextFrame() {
        final long now = System.currentTimeMillis();
        scene.getBonuses(lastFrame, now).forEach(cell -> bonusListener.accept(getBounds(cell), cell.owner()));
        scene.getHits(lastFrame, now).forEach(hitListener);
        lastFrame = now;
        repaint();
        if (scene.isRunning(now)) {
            return true;
        }
        final List<Runnable> actions = List.copyOf(waiting);
        waiting.clear();
        actions.forEach(Runnable::run);
        return false;
    }

    private void handleCellClick(final Point point) {
        final Rectangle area = getMapArea();
        if (area.contains(point)) {
            final int cell = getCellSize();
            mainController.getMapController().onCellClick((point.x - area.x) / cell, (point.y - area.y) / cell);
            mainController.getEventBus().publish(new GameUpdateEvent());
        }
    }

    private int getCellSize() {
        final MapController map = mainController.getMapController();
        final int space = Math.min(
            (getWidth() - 2 * FRAME_SIZE) / map.getMapWidth(),
            (getHeight() - 2 * FRAME_SIZE) / map.getMapHeight());
        return Math.max(1, space);
    }

    /**
     * Returns the bounds of the cells, without the frame: the drawing and the clicks must share them.
     *
     * @return the bounds in this view
     */
    private Rectangle getMapArea() {
        final MapController map = mainController.getMapController();
        final int width = getCellSize() * map.getMapWidth();
        final int height = getCellSize() * map.getMapHeight();
        return new Rectangle((getWidth() - width) / 2, (getHeight() - height) / 2, width, height);
    }

    private Rectangle getBounds(final CellView cell) {
        final Rectangle area = getMapArea();
        final int side = getCellSize();
        return new Rectangle(area.x + cell.x() * side, area.y + cell.y() * side, side, side);
    }

    private Image getGround(final Dimension size) {
        final int width = Math.max(1, size.width / GROUND_SQUARE);
        final int height = Math.max(1, size.height / GROUND_SQUARE);
        if (ground == null || ground.getWidth() != width || ground.getHeight() != height) {
            // The images reduced for the previous size are not needed any more
            PixelPictures.clear();
            ground = GroundPainter.draw(width, height);
        }
        return ground;
    }

    private Cursor createCursor() {
        if (GraphicsEnvironment.isHeadless()) {
            return Cursor.getDefaultCursor();
        }
        final Image image = ((ImageIcon) IconLoader.loadIcon(CURSOR_PATH)).getImage();
        return Toolkit.getDefaultToolkit().createCustomCursor(image, new Point(1, 1), "sword");
    }
}
