package it.unibo.the100dayswar.view.notice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.controller.events.BattleResultEvent;
import it.unibo.the100dayswar.controller.events.TowerShotEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.view.MissingPictures;

/**
 * Test suite for NoticeView.
 */
class NoticeViewTest {
    private static final String PLAYER_NAME = "TestPlayer";
    private static final int WIDTH = 800;

    private NoticeView notice;

    /**
     * Set up the notices of a new game.
     */
    @BeforeEach
    void setUp() {
        final MainController mainController = new MainControllerImpl();
        mainController.startNewGame(PLAYER_NAME);
        mainController.getGameInstance().stopTimer();
        notice = new NoticeView(mainController);
    }

    /**
     * Test that the results of the battles are shown one at a time, in the order in which they arrive.
     */
    @Test
    void testBattlesWait() {
        final List<BattleResultEvent> battles = List.of(
                new BattleResultEvent(List.of(1), List.of(2)),
                new BattleResultEvent(List.of(3), List.of(2)),
                new BattleResultEvent(List.of(4), List.of(4)));
        assertEquals(List.of(), notice.getWaitingBattles());
        battles.forEach(notice::showBattle);
        assertEquals(battles.subList(1, 3), notice.getWaitingBattles(), "Only the first battle should be shown.");
    }

    /**
     * Test that the shots of both the players are drawn with all their pictures.
     */
    @Test
    void testShotsAreDrawn() {
        final MissingPictures missingPictures = new MissingPictures();
        missingPictures.start();
        notice.setSize(WIDTH, NoticeView.HEIGHT);
        for (final boolean ofHuman : new boolean[] {true, false}) {
            notice.showShot(new TowerShotEvent("soldier", ofHuman, new PositionImpl(0, 0), new PositionImpl(1, 0), 1, 1));
            final Graphics graphics = new BufferedImage(WIDTH, NoticeView.HEIGHT, BufferedImage.TYPE_INT_RGB).createGraphics();
            notice.paint(graphics);
            graphics.dispose();
        }
        missingPictures.close();
        assertEquals(List.of(), missingPictures.getMessages(), "Some pictures are missing.");
    }
}
