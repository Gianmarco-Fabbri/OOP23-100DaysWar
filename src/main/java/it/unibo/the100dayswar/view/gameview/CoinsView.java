package it.unibo.the100dayswar.view.gameview;

import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.view.style.FrameTimer;
import it.unibo.the100dayswar.view.style.PixelPictures;

/**
 * Class that models a transparent layer over the game, on which the earned coins fly to the balance.
 */
@SuppressFBWarnings(value = "SE_TRANSIENT_FIELD_NOT_RESTORED", justification = "The views are never serialized")
public class CoinsView extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int FLIGHT_TIME = 560;
    private static final int INTERVAL = 70;
    private static final int HEIGHT_OF_THE_ARC = 90;
    private static final int COIN = 2 * PixelPictures.ICON_SIDE;

    private final transient FrameTimer timer;
    private final transient List<Flight> flights;

    /**
     * Record that represents the flight of a coin.
     *
     * @param from from where it starts
     * @param to where it arrives
     * @param start when it starts
     */
    private record Flight(Point from, Point to, long start) {
        private Rectangle getBounds(final long now) {
            final double progress = Math.max(0, Math.min(1, (double) (now - start) / FLIGHT_TIME));
            final double arc = Math.sin(progress * Math.PI) * HEIGHT_OF_THE_ARC;
            return new Rectangle(
                (int) (from.x + (to.x - from.x) * progress),
                (int) (from.y + (to.y - from.y) * progress - arc),
                COIN, COIN);
        }

        private boolean isFlying(final long now) {
            return now >= start && now < start + FLIGHT_TIME;
        }
    }

    /**
     * Constructor of the layer.
     */
    public CoinsView() {
        this.flights = new ArrayList<>();
        this.timer = new FrameTimer(this::nextFrame);
        super.setOpaque(false);
    }

    /**
     * Makes some coins fly.
     *
     * @param coins how many coins
     * @param from from where they start
     * @param to where they arrive
     */
    public void fly(final int coins, final Rectangle from, final Rectangle to) {
        final long now = System.currentTimeMillis();
        for (int i = 0; i < coins; i++) {
            flights.add(new Flight(getCorner(from), getCorner(to), now + (long) i * INTERVAL));
        }
        timer.start();
    }

    /**
     * Stops the mouse before it reaches what is under the layer.
     */
    public void blockMouse() {
        addMouseListener(new MouseAdapter() { });
        addMouseMotionListener(new MouseAdapter() { });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(final Graphics graphics) {
        final long now = System.currentTimeMillis();
        flights.stream().filter(flight -> flight.isFlying(now)).map(flight -> flight.getBounds(now))
            .forEach(bounds -> PixelPictures.icon("coin", 2).paintIcon(this, graphics, bounds.x, bounds.y));
    }

    private boolean nextFrame() {
        final long now = System.currentTimeMillis();
        // Only the strip crossed by the coins is drawn again
        flights.stream()
            .map(flight -> flight.getBounds(flight.start).union(flight.getBounds(flight.start + FLIGHT_TIME)))
            .reduce(Rectangle::union)
            .ifPresent(area -> repaint(area.x, area.y - HEIGHT_OF_THE_ARC, area.width, area.height + HEIGHT_OF_THE_ARC));
        flights.removeIf(flight -> now >= flight.start + FLIGHT_TIME);
        return !flights.isEmpty();
    }

    /**
     * Returns where to draw a coin to have it at the center of the bounds.
     *
     * @param bounds the bounds
     * @return the upper left corner of the coin
     */
    private static Point getCorner(final Rectangle bounds) {
        return new Point((int) bounds.getCenterX() - COIN / 2, (int) bounds.getCenterY() - COIN / 2);
    }
}
