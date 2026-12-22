package it.unibo.the100dayswar.view.gameview;

import java.awt.Color;
import java.awt.Rectangle;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.controller.events.GameOverEvent;
import it.unibo.the100dayswar.controller.events.GameUpdateEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.backgroundpanel.BackgroundPanel;
import it.unibo.the100dayswar.view.gameover.GameLoseView;
import it.unibo.the100dayswar.view.gameover.GameWinView;
import it.unibo.the100dayswar.view.joystick.JoystickView;
import it.unibo.the100dayswar.view.map.MapView;
import it.unibo.the100dayswar.view.notice.NoticeView;
import it.unibo.the100dayswar.view.statistics.StatisticsView;
import it.unibo.the100dayswar.view.style.Side;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Class that models the screen of the game: the map, as large as possible, and the column with the commands.
 */
@SuppressFBWarnings(value = {"SE_TRANSIENT_FIELD_NOT_RESTORED", "RV_RETURN_VALUE_IGNORED"},
    justification = "The views are never serialized and they listen to the events of the game until it ends")
public class GameView extends BackgroundPanel {
    private static final long serialVersionUID = 1L;
    private static final String BACKGROUND = "/startmenu/texture.jpg";
    private static final Color SHADE = new Color(24, 16, 14, 120);
    private static final int MARGIN = 16;
    private static final int GAP = 12;
    private static final int COLUMN = 400;
    private static final int END_PAUSE = 700;
    private static final int COINS_OF_A_DAY = 3;
    private static final int COINS_OF_A_BONUS = 6;

    private final NoticeView notice;
    private final MapView map;
    private final StatisticsView statistics;
    private final JPanel column;
    private final CoinsView coins;
    private final transient ScreenManager screens;
    private final transient MainController mainController;
    private int day;

    /**
     * Constructor of the view.
     *
     * @param screens the manager of the screens
     * @param mainController the main controller of the game
     */
    public GameView(final ScreenManager screens, final MainController mainController) {
        super(BACKGROUND, CENTER, SHADE);
        this.screens = screens;
        this.mainController = mainController;
        this.notice = new NoticeView(mainController);
        this.map = new MapView(mainController);
        this.statistics = new StatisticsView(mainController);
        this.column = new JPanel();
        this.coins = new CoinsView();
        this.day = mainController.getGameInstance().getGameDay();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(statistics);
        column.add(JoystickView.createGap());
        column.add(new JoystickView(screens, mainController));
        super.setLayout(null);
        // The first component is drawn over the others
        super.add(coins);
        super.add(notice);
        super.add(map);
        super.add(column);
        map.setHitListener(notice::showShot);
        map.setBonusListener((cell, side) -> coins.fly(COINS_OF_A_BONUS, getArea(map, cell), getBalanceArea(side)));
        mainController.getEventBus().on(GameUpdateEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(this::earnDailyCoins));
        mainController.getEventBus().on(GameOverEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(() -> endGame(event.humanWon())));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void doLayout() {
        final int side = map.fitSide(Math.min(
            getWidth() - 2 * MARGIN - GAP - COLUMN,
            getHeight() - 2 * MARGIN - GAP - NoticeView.HEIGHT));
        final int left = (getWidth() - side - GAP - COLUMN) / 2;
        final int top = (getHeight() - side - GAP - NoticeView.HEIGHT) / 2;
        notice.setBounds(left, top, side, NoticeView.HEIGHT);
        map.setBounds(left, top + NoticeView.HEIGHT + GAP, side, side);
        column.setBounds(left + side + GAP, top, COLUMN, NoticeView.HEIGHT + GAP + side);
        coins.setBounds(0, 0, getWidth(), getHeight());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isOptimizedDrawingEnabled() {
        // The coins fly over the other components
        return false;
    }

    /**
     * Shows the coins that both the players earn when a day passes.
     */
    private void earnDailyCoins() {
        final int today = mainController.getGameInstance().getGameDay();
        if (today > day) {
            final Rectangle hourglass = getArea(notice, notice.getHourglassBounds());
            coins.fly(COINS_OF_A_DAY, hourglass, getBalanceArea(Side.HUMAN));
            coins.fly(COINS_OF_A_DAY, hourglass, getBalanceArea(Side.BOT));
        }
        day = today;
    }

    /**
     * Shows the end of the game, but only after the last move has been seen.
     *
     * @param humanWon true if the winner is the human player
     */
    private void endGame(final boolean humanWon) {
        coins.blockMouse();
        map.updateMap();
        map.whenStill(() -> {
            final Timer pause = new Timer(END_PAUSE, event -> screens.showScreen(humanWon
                ? new GameWinView(screens, mainController) : new GameLoseView(screens, mainController)));
            pause.setRepeats(false);
            pause.start();
        });
    }

    private Rectangle getBalanceArea(final Side side) {
        return getArea(statistics, statistics.getBalanceBounds(side));
    }

    private Rectangle getArea(final JComponent component, final Rectangle bounds) {
        return SwingUtilities.convertRectangle(component, bounds, coins);
    }
}
