package it.unibo.the100dayswar.view.notice;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Queue;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.controller.events.BattleResultEvent;
import it.unibo.the100dayswar.controller.events.GameUpdateEvent;
import it.unibo.the100dayswar.controller.events.TowerShotEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.style.FrameTimer;
import it.unibo.the100dayswar.view.style.PixelPainter;
import it.unibo.the100dayswar.view.style.PixelPictures;
import it.unibo.the100dayswar.view.style.PixelStyle;
import it.unibo.the100dayswar.view.style.Side;

/**
 * Class that models the strip over the map, with the current day and what has just happened.
 */
@SuppressFBWarnings(
    value = {"SE_TRANSIENT_FIELD_NOT_RESTORED", "RV_RETURN_VALUE_IGNORED", "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR"},
    justification = "The views are never serialized and they listen to the events that follow their construction")
public class NoticeView extends JPanel {
    /** The height of the strip. */
    public static final int HEIGHT = 72;

    /** How long the dice roll before showing the result of a battle, in milliseconds. */
    public static final int ROLL_TIME = 700;

    private static final long serialVersionUID = 1L;
    private static final int NOTICE_TIME = 3000;
    private static final int SHORT_NOTICE_TIME = 1800;
    private static final int FACE_TIME = 70;
    private static final int FACES = 6;
    private static final int FRAME = 3;
    private static final int SMALLEST_WIDTH = 552;
    private static final int WIDE = 700;
    private static final int WIDER = 860;
    private static final int PADDING = 18;
    private static final int ICON = 2 * PixelPictures.ICON_SIDE;
    private static final int ICON_TOP = (HEIGHT - ICON) / 2;
    private static final int PORTRAIT = 44;
    private static final int PORTRAIT_TOP = (HEIGHT - PORTRAIT) / 2;
    private static final int GAP = 8;
    private static final int DIE_STEP = 30;
    private static final int LABEL_TOP = 16;
    private static final int DICE_TOP = 26;
    private static final int TEXT_TOP = 34;
    private static final int LETTER = 16;
    private static final int BAR_HEIGHT = 20;
    private static final int BAR_LIGHT = 6;
    private static final int NOTCHES = 10;
    private static final Color EMPTY_BAR = new Color(0x6E5A48);
    private static final String SOLDIER = "/units/soldier/soldier3.png";
    private static final String ENEMY = "/units/soldier/enemy3.png";
    private static final String TOWER = "/units/towers/human_basic3.png";
    private static final String ENEMY_TOWER = "/units/towers/enemy_basic3.png";

    private final transient MainController mainController;
    private final transient FrameTimer timer;
    private final transient Queue<BattleResultEvent> waiting;
    private final int lastDay;
    private transient Optional<BattleResultEvent> battle;
    private transient Optional<TowerShotEvent> shot;
    private int day;
    private long start;

    /**
     * Constructor of the view.
     *
     * @param mainController the main controller of the game
     */
    public NoticeView(final MainController mainController) {
        this.mainController = mainController;
        this.timer = new FrameTimer(this::nextFrame);
        this.waiting = new ArrayDeque<>();
        this.battle = Optional.empty();
        this.shot = Optional.empty();
        this.lastDay = mainController.getGameInstance().getMaxDay();
        this.day = mainController.getGameInstance().getGameDay();
        super.setOpaque(false);
        super.setPreferredSize(new Dimension(SMALLEST_WIDTH, HEIGHT));
        mainController.getEventBus().on(GameUpdateEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(this::updateDay));
        mainController.getEventBus().on(BattleResultEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(() -> showBattle(event)));
    }

    /**
     * Shows the result of a battle after rolling its dice, or puts it after the ones that are waiting.
     *
     * @param event the result of the battle
     */
    public final void showBattle(final BattleResultEvent event) {
        waiting.add(event);
        if (battle.isEmpty()) {
            nextBattle();
        }
    }

    /**
     * Shows the shot of a tower, if there are no battles to show.
     *
     * @param event the shot
     */
    public final void showShot(final TowerShotEvent event) {
        if (battle.isEmpty()) {
            shot = Optional.of(event);
            restart();
        }
    }

    /**
     * Returns where the time passes, from which the coins of each day come.
     *
     * @return the bounds of the hourglass
     */
    public Rectangle getHourglassBounds() {
        return new Rectangle(PADDING, ICON_TOP, ICON, ICON);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(final Graphics graphics) {
        super.paintComponent(graphics);
        PixelPainter.parchment(graphics, 0, 0, getWidth(), HEIGHT, FRAME);
        PixelPictures.icon("hourglass", 2).paintIcon(this, graphics, PADDING, ICON_TOP);
        final String text = (isWide() ? "DAY " : "") + day;
        final int left = PADDING + ICON + GAP;
        PixelPainter.text(graphics, text, left, (HEIGHT - LETTER) / 2 + 1, 2, PixelStyle.INK);
        // The width of the text is the one of the last day, so that the rest never moves
        final int x = left + ((isWide() ? "DAY " : "") + lastDay).length() * LETTER + GAP;
        graphics.setColor(PixelStyle.ORANGE);
        graphics.fillRect(x, LABEL_TOP + 2, PixelStyle.SQUARE, HEIGHT - 2 * (LABEL_TOP + 2));
        final Rectangle space = new Rectangle(x + 2 * GAP, 0, getWidth() - x - 2 * GAP - PADDING, HEIGHT);
        if (battle.isPresent()) {
            paintBattle(graphics, battle.get(), space);
        } else if (shot.isPresent()) {
            paintShot(graphics, shot.get(), space);
        } else {
            paintDays(graphics, space);
        }
    }

    private void updateDay() {
        this.day = mainController.getGameInstance().getGameDay();
        repaint();
    }

    private void nextBattle() {
        battle = Optional.ofNullable(waiting.poll());
        shot = Optional.empty();
        restart();
    }

    private void restart() {
        start = System.currentTimeMillis();
        timer.start();
        repaint();
    }

    /**
     * Prepares the next frame.
     *
     * @return true if there is still something to show
     */
    private boolean nextFrame() {
        final long time = System.currentTimeMillis() - start;
        if (time >= (waiting.isEmpty() ? NOTICE_TIME : SHORT_NOTICE_TIME)) {
            nextBattle();
        } else if (battle.isPresent() && time <= ROLL_TIME + 2 * FACE_TIME) {
            repaint();
        }
        return battle.isPresent() || shot.isPresent();
    }

    private boolean isWide() {
        return getWidth() >= WIDE;
    }

    private void paintDays(final Graphics graphics, final Rectangle space) {
        final int width = space.width - ICON - 2 * GAP;
        final int y = (HEIGHT - BAR_HEIGHT) / 2;
        final int border = PixelStyle.SQUARE;
        final int inside = width - 2 * border;
        final int done = inside * Math.min(day, lastDay) / lastDay;
        PixelPainter.bar(graphics, space.x, y, width, BAR_HEIGHT, EMPTY_BAR);
        graphics.setColor(PixelStyle.ORANGE);
        graphics.fillRect(space.x + border, y + border, done, BAR_HEIGHT - 2 * border);
        graphics.setColor(PixelStyle.YELLOW);
        graphics.fillRect(space.x + border, y + border, done, BAR_LIGHT);
        graphics.setColor(PixelStyle.INK);
        for (int i = 1; i < NOTCHES; i++) {
            final int height = i == NOTCHES / 2 ? BAR_HEIGHT : BAR_HEIGHT / 2;
            graphics.fillRect(space.x + inside * i / NOTCHES, y + BAR_HEIGHT - height, border, height);
        }
        PixelPictures.icon("trophy", 2).paintIcon(this, graphics, space.x + space.width - ICON, ICON_TOP);
    }

    private void paintBattle(final Graphics graphics, final BattleResultEvent event, final Rectangle space) {
        final long time = System.currentTimeMillis() - start;
        final boolean rolling = time < ROLL_TIME;
        final int right = space.x + space.width;
        final int portrait = isWide() ? PORTRAIT + GAP : 0;
        if (isWide()) {
            PixelPictures.picture(SOLDIER, PORTRAIT).paintIcon(this, graphics, space.x, PORTRAIT_TOP);
            PixelPictures.picture(ENEMY, PORTRAIT).paintIcon(this, graphics, right - PORTRAIT, PORTRAIT_TOP);
        }
        final int attackerX = space.x + portrait;
        final int defenderX = right - portrait - event.defenderDice().size() * DIE_STEP;
        paintDice(graphics, event.attackerDice(), attackerX, rolling ? time : 0);
        paintDice(graphics, event.defenderDice(), defenderX, rolling ? time : 0);
        PixelPainter.text(graphics, "YOU", attackerX, LABEL_TOP, 1, Side.HUMAN.getColor());
        final String enemy = "ENEMY";
        PixelPainter.text(graphics, enemy, right - portrait - PixelPainter.textWidth(graphics, enemy, 1), LABEL_TOP, 1,
            Side.BOT.getColor());
        if (rolling) {
            PixelPictures.icon("swords", 2).paintIcon(this, graphics, space.x + (space.width - ICON) / 2, ICON_TOP);
        } else {
            final String attackerRoll = String.valueOf(event.attackerRoll());
            final String defenderRoll = String.valueOf(event.defenderRoll());
            PixelPainter.text(graphics, attackerRoll, attackerX + event.attackerDice().size() * DIE_STEP + GAP / 2, TEXT_TOP, 2,
                Side.HUMAN.getColor());
            PixelPainter.text(graphics, defenderRoll,
                defenderX - GAP / 2 - PixelPainter.textWidth(graphics, defenderRoll, 2), TEXT_TOP, 2, Side.BOT.getColor());
            paintResult(graphics, event, space);
        }
    }

    private void paintResult(final Graphics graphics, final BattleResultEvent event, final Rectangle space) {
        final int difference = Integer.compare(event.attackerRoll(), event.defenderRoll());
        final String result = List.of("DEFEAT", "DRAW", "VICTORY").get(difference + 1);
        final Color color = List.of(Side.BOT.getColor(), PixelStyle.INK, PixelStyle.GREEN).get(difference + 1);
        final int times = getWidth() >= WIDER ? 3 : 2;
        final int x = space.x + (space.width - PixelPainter.textWidth(graphics, result, times)) / 2;
        PixelPainter.text(graphics, result, x, (HEIGHT - times * LETTER / 2) / 2 + 1, times, color);
    }

    /**
     * Draws the dice of a soldier.
     *
     * @param graphics the graphics
     * @param dice the faces of the dice
     * @param x the left side
     * @param time for how long they have been rolling, 0 if they have stopped
     */
    private void paintDice(final Graphics graphics, final List<Integer> dice, final int x, final long time) {
        for (int i = 0; i < dice.size(); i++) {
            final int roll = (int) (time / FACE_TIME);
            // While they roll, each die shows a different face every time
            final int face = time == 0 ? dice.get(i) : (dice.get(i) + (roll + 1) * (i + 1) + roll * roll) % FACES + 1;
            final int hop = time == 0 ? 0 : (roll + i) % 2 * PixelStyle.SQUARE * 2;
            PixelPictures.icon("dice" + face, 2).paintIcon(this, graphics, x + i * DIE_STEP, DICE_TOP - hop);
        }
    }

    private void paintShot(final Graphics graphics, final TowerShotEvent event, final Rectangle space) {
        final String health = String.valueOf(event.health());
        final int healthX = space.x + space.width - PixelPainter.textWidth(graphics, health, 2);
        final int textX = space.x + PORTRAIT + GAP;
        PixelPictures.picture(event.ofHuman() ? ENEMY_TOWER : TOWER, PORTRAIT).paintIcon(this, graphics, space.x, PORTRAIT_TOP);
        PixelPainter.text(graphics, event.ofHuman() ? "THE ENEMY HIT YOUR SOLDIER" : "YOU HIT AN ENEMY SOLDIER",
            textX, LABEL_TOP + 4, 1, PixelStyle.INK);
        PixelPainter.text(graphics, "-" + event.damage(), textX, TEXT_TOP, 2,
            event.ofHuman() ? Side.BOT.getColor() : PixelStyle.GREEN);
        PixelPictures.icon("heart", 2).paintIcon(this, graphics, healthX - ICON - GAP / 2, ICON_TOP);
        PixelPainter.text(graphics, health, healthX, (HEIGHT - LETTER) / 2 + 1, 2, PixelStyle.INK);
    }

    /**
     * Returns the battles that have not been shown yet.
     *
     * @return the battles, in the order in which they will be shown
     */
    List<BattleResultEvent> getWaitingBattles() {
        return List.copyOf(waiting);
    }
}
