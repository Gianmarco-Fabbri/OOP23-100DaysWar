package it.unibo.the100dayswar.model.statistic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.model.ModelImpl;
import it.unibo.the100dayswar.model.player.api.Player;

class GameStatisticsTest {

    @Test
    void testBalanceUpdatesAfterSpendingAndEarning() {
        final int purchaseCost = 50;
        final int income = 40;
        final ModelImpl game = new ModelImpl("Tester");
        game.stopTimer();
        final Player human = game.getHumanPlayer();
        final Player bot = game.getBotPlayer();
        final int botBalance = bot.getBankAccount().getBalance();

        human.spendResources(purchaseCost);
        bot.earnResources(income);
        game.getGameStatistics().updateAllStatistics();

        final var balances = game.getGameStatistics().getBalances();
        assertEquals(human.getBankAccount().getBalance(),
            balances.getSecond().get(balances.getFirst().indexOf(human)));
        assertEquals(botBalance + income,
            balances.getSecond().get(balances.getFirst().indexOf(bot)));
        assertEquals(2, balances.getFirst().size());
    }
}
