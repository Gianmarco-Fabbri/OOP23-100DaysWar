package it.unibo.the100dayswar.view.statistics;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.controller.events.GameUpdateEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.statisticscontoller.api.StatisticController;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.view.style.PixelPainter;
import it.unibo.the100dayswar.view.style.PixelPictures;
import it.unibo.the100dayswar.view.style.PixelStyle;
import it.unibo.the100dayswar.view.style.Side;

/**
 * Class that models the panel with the data of the two players: the human on the left and the bot on the right.
 */
@SuppressFBWarnings(
    value = {"SE_TRANSIENT_FIELD_NOT_RESTORED", "RV_RETURN_VALUE_IGNORED", "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR"},
    justification = "The views are never serialized and they listen to the events that follow their construction")
public class StatisticsView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 400;
    private static final int SMALLEST_HEIGHT = 212;
    private static final int NORMAL_HEIGHT = 232;
    private static final int LARGEST_HEIGHT = 276;
    private static final int FRAME = 4;
    private static final int PADDING = 18;
    private static final int GAP = 6;
    private static final int GAPS = 4;
    private static final int PLATE = 24;
    private static final int PORTRAIT = 72;
    private static final int UNIT = 64;
    private static final int ICON = 2 * PixelPictures.ICON_SIDE;
    private static final int LETTER = 16;
    private static final int NUMBER_X = 124;
    private static final int COLUMN_X = 82;
    private static final int BAR_X = 58;
    private static final int BAR_HEIGHT = 20;
    private static final int FULL = 100;
    private static final Color GRASS = new Color(0x8EC858);
    private static final Map<Side, String> PORTRAITS = Map.of(
        Side.HUMAN, "/units/soldier/soldier3.png",
        Side.BOT, "/units/soldier/enemy3.png");

    private final transient MainController mainController;
    private final transient Map<Side, Data> players;

    /**
     * Record that represents the data of a player.
     *
     * @param name the username
     * @param soldiers the number of soldiers
     * @param towers the number of towers
     * @param balance the coins
     * @param territory the percentage of the cells
     */
    private record Data(String name, int soldiers, int towers, int balance, double territory) {
    }

    /**
     * Constructor of the view.
     *
     * @param mainController the main controller of the game
     */
    public StatisticsView(final MainController mainController) {
        this.mainController = mainController;
        this.players = new EnumMap<>(Side.class);
        super.setOpaque(false);
        super.setMinimumSize(new Dimension(WIDTH, SMALLEST_HEIGHT));
        super.setPreferredSize(new Dimension(WIDTH, NORMAL_HEIGHT));
        super.setMaximumSize(new Dimension(WIDTH, LARGEST_HEIGHT));
        updatePlayers();
        mainController.getEventBus().on(GameUpdateEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(this::updateStatisticView));
    }

    /**
     * Shows the current data of the players.
     */
    public final void updateStatisticView() {
        updatePlayers();
        repaint();
    }

    private void updatePlayers() {
        mainController.getStatisticController().updateStatistics();
        players.put(Side.HUMAN, getData(mainController.getGameInstance().getHumanPlayer()));
        players.put(Side.BOT, getData(mainController.getGameInstance().getBotPlayer()));
    }

    /**
     * Returns where the coins of a player are.
     *
     * @param side the side of the player
     * @return the bounds of the coin next to the balance
     */
    public Rectangle getBalanceBounds(final Side side) {
        return new Rectangle(getColumn(side) + 2, getPortraitTop() + PORTRAIT + getGap(), ICON, ICON);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(final Graphics graphics) {
        super.paintComponent(graphics);
        PixelPainter.parchment(graphics, 0, 0, getWidth(), getHeight(), FRAME);
        players.forEach((side, data) -> paintPlayer(graphics, side, data));
        paintTerritories(graphics);
    }

    private Data getData(final Player player) {
        final StatisticController statistics = mainController.getStatisticController();
        return new Data(
            player.getUsername().toUpperCase(Locale.ROOT),
            statistics.getSoldiers(player),
            statistics.getTowers(player),
            statistics.getBalance(player),
            statistics.getCellsPercentage(player));
    }

    private int getColumn(final Side side) {
        return side == Side.HUMAN ? PADDING : getWidth() / 2 + GAP;
    }

    private int getColumnWidth() {
        return getWidth() / 2 - PADDING - GAP;
    }

    /**
     * Returns the space between the rows, that grows with the panel.
     *
     * @return the space
     */
    private int getGap() {
        return GAP + Math.max(0, getHeight() - SMALLEST_HEIGHT) / GAPS;
    }

    private int getPortraitTop() {
        return PADDING + PLATE + getGap();
    }

    private void paintPlayer(final Graphics graphics, final Side side, final Data data) {
        final int x = getColumn(side);
        final int top = getPortraitTop();
        PixelPainter.bar(graphics, x, PADDING, getColumnWidth(), PLATE, side.getColor());
        PixelPainter.text(graphics, data.name, x + (getColumnWidth() - PixelPainter.textWidth(graphics, data.name, 2)) / 2,
            PADDING + (PLATE - LETTER) / 2 + 1, 2, Color.WHITE);
        PixelPainter.bar(graphics, x, top, PORTRAIT, PORTRAIT, GRASS);
        PixelPictures.picture(PORTRAITS.get(side), UNIT).paintIcon(this, graphics, x + 4, top + 4);
        paintNumber(graphics, "soldier", data.soldiers, x + COLUMN_X, top);
        paintNumber(graphics, "tower", data.towers, x + COLUMN_X, top + PORTRAIT - ICON);
        final Rectangle balance = getBalanceBounds(side);
        paintNumber(graphics, "coin", data.balance, balance.x, balance.y);
    }

    private void paintNumber(final Graphics graphics, final String icon, final int number, final int x, final int y) {
        PixelPictures.icon(icon, 2).paintIcon(this, graphics, x, y);
        PixelPainter.text(graphics, String.valueOf(number), x + NUMBER_X - COLUMN_X, y + (ICON - LETTER) / 2 + 1, 2,
            PixelStyle.INK);
    }

    private void paintTerritories(final Graphics graphics) {
        final int y = getPortraitTop() + PORTRAIT + ICON + 2 * getGap();
        final int width = getWidth() - 2 * BAR_X;
        final int border = PixelStyle.SQUARE;
        final int inside = width - 2 * border;
        final double human = players.get(Side.HUMAN).territory;
        final double bot = players.get(Side.BOT).territory;
        final int blue = (int) (inside * human / FULL);
        final int red = (int) (inside * bot / FULL);
        PixelPainter.bar(graphics, BAR_X, y, width, BAR_HEIGHT, Side.NONE.getMapColor());
        graphics.setColor(Side.HUMAN.getColor());
        graphics.fillRect(BAR_X + border, y + border, blue, BAR_HEIGHT - 2 * border);
        graphics.setColor(Side.BOT.getColor());
        graphics.fillRect(BAR_X + border + inside - red, y + border, red, BAR_HEIGHT - 2 * border);
        PixelPictures.icon("flag", 2).paintIcon(this, graphics, PADDING, y - GAP / 2);
        final int textY = y + BAR_HEIGHT + 4;
        final String title = "TERRITORY";
        final String right = Math.round(bot) + "%";
        PixelPainter.text(graphics, Math.round(human) + "%", BAR_X, textY, 1, PixelStyle.INK);
        PixelPainter.text(graphics, title, (getWidth() - PixelPainter.textWidth(graphics, title, 1)) / 2, textY, 1,
            PixelStyle.INK);
        PixelPainter.text(graphics, right, BAR_X + width - PixelPainter.textWidth(graphics, right, 1), textY, 1,
            PixelStyle.INK);
    }
}
