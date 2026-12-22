package it.unibo.the100dayswar.view.gameover;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.statisticscontoller.api.StatisticController;
import it.unibo.the100dayswar.model.player.api.Player;
import it.unibo.the100dayswar.view.backgroundpanel.BackgroundPanel;
import it.unibo.the100dayswar.view.startmenu.StartMenuView;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPanel;
import it.unibo.the100dayswar.view.style.PixelPictures;
import it.unibo.the100dayswar.view.style.PixelStyle;
import it.unibo.the100dayswar.view.style.Side;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Abstract class for the Game Over views, with the message and the final data of the players.
 */
public abstract class AbstractGameOverView extends BackgroundPanel {
    private static final long serialVersionUID = 1L;
    private static final Dimension BUTTON = new Dimension(240, 56);
    private static final int COLUMNS = 4;
    private static final int COLUMN_GAP = 14;
    private static final int ROW_GAP = 10;
    private static final int TOP = 48;
    private static final int SIDE = 28;
    private static final int BOTTOM = 24;
    private static final int TABLE_GAP = 18;

    /**
     * Constructor for AbstractGameOverView.
     * 
     * @param messageText the message to display
     * @param backgroundImgPath the path to the background image
     * @param screens the manager of the screens
     * @param mainController the main controller of the game
     */
    public AbstractGameOverView(final String messageText, final String backgroundImgPath, final ScreenManager screens,
            final MainController mainController) {
        super(backgroundImgPath, BackgroundPanel.TOP);
        final PixelPanel summary = new PixelPanel(messageText.toUpperCase(Locale.ROOT));
        summary.setBorder(BorderFactory.createEmptyBorder(TOP, SIDE, BOTTOM, SIDE));
        summary.setLayout(new BorderLayout(0, TABLE_GAP));
        summary.add(createTable(mainController), BorderLayout.CENTER);
        final PixelButton menu = new PixelButton("MAIN MENU", 2, BUTTON);
        menu.addActionListener(event -> screens.showScreen(new StartMenuView(screens, mainController)));
        summary.add(center(menu), BorderLayout.SOUTH);
        final JPanel lower = center(summary);
        lower.setBorder(BorderFactory.createEmptyBorder(0, 0, BOTTOM, 0));
        super.setLayout(new BorderLayout());
        super.add(lower, BorderLayout.SOUTH);
    }

    /**
     * Creates the table with the last day and the data of the two players.
     *
     * @param mainController the main controller of the game
     * @return the table
     */
    private JPanel createTable(final MainController mainController) {
        mainController.getStatisticController().updateStatistics();
        final JPanel table = new JPanel(new GridLayout(0, COLUMNS, COLUMN_GAP, ROW_GAP));
        table.setOpaque(false);
        table.add(createLabel("DAY " + mainController.getGameInstance().getGameDay(), PixelStyle.INK));
        for (final String icon : new String[] {"flag", "soldier", "tower"}) {
            table.add(new JLabel(PixelPictures.icon(icon, 2)));
        }
        addPlayer(table, mainController, mainController.getGameInstance().getHumanPlayer(), Side.HUMAN);
        addPlayer(table, mainController, mainController.getGameInstance().getBotPlayer(), Side.BOT);
        return table;
    }

    private void addPlayer(final JPanel table, final MainController mainController, final Player player, final Side side) {
        final StatisticController statistics = mainController.getStatisticController();
        table.add(createLabel(player.getUsername().toUpperCase(Locale.ROOT), side.getColor()));
        table.add(createLabel(Math.round(statistics.getCellsPercentage(player)) + "%", PixelStyle.INK));
        table.add(createLabel(String.valueOf(statistics.getSoldiers(player)), PixelStyle.INK));
        table.add(createLabel(String.valueOf(statistics.getTowers(player)), PixelStyle.INK));
    }

    private JLabel createLabel(final String text, final Color color) {
        final JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(PixelStyle.font(2));
        label.setForeground(color);
        return label;
    }

    private JPanel center(final JComponent component) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        row.setOpaque(false);
        row.add(component);
        return row;
    }
}
