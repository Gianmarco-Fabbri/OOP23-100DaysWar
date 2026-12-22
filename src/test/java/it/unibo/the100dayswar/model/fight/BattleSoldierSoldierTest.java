package it.unibo.the100dayswar.model.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.RepeatedTest;

import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.model.cell.impl.CellImpl;
import it.unibo.the100dayswar.model.fight.impl.BattleSoldierSoldierImpl;
import it.unibo.the100dayswar.model.player.impl.HumanPlayerImpl;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.soldier.impl.SoldierImpl;

/**
 * Test suite for BattleSoldierSoldierImpl.
 */
class BattleSoldierSoldierTest {
    private static final int REPETITIONS = 20;
    private static final int FACES = 6;

    /**
     * Test that the dice of the last fight explain its result.
     */
    @RepeatedTest(REPETITIONS)
    void testDiceOfTheLastFight() {
        final Soldier attacker = createSoldier();
        final Soldier defender = createSoldier();
        attacker.upgrade();
        attacker.upgrade();
        final BattleSoldierSoldierImpl battle = new BattleSoldierSoldierImpl();
        battle.startFight(attacker, defender);

        verifyDice(battle.getLastAttackerDice(), attacker, battle.getLastAttackerRoll());
        verifyDice(battle.getLastDefenderDice(), defender, battle.getLastDefenderRoll());
        assertEquals(battle.getLastAttackerRoll() <= battle.getLastDefenderRoll(), attacker.currentHealth() == 0,
                "The attacker should be defeated only if its roll is not the highest.");
        assertEquals(battle.getLastDefenderRoll() <= battle.getLastAttackerRoll(), defender.currentHealth() == 0,
                "The defender should be defeated only if its roll is not the highest.");
    }

    /**
     * Verifies that a soldier rolled a die for each level.
     *
     * @param dice the faces of the dice
     * @param soldier the soldier
     * @param roll the total roll
     */
    private void verifyDice(final List<Integer> dice, final Soldier soldier, final int roll) {
        assertEquals(soldier.getLevel(), dice.size(), "A soldier should roll a die for each level.");
        assertTrue(dice.stream().allMatch(face -> face >= 1 && face <= FACES), "Each die should have six faces.");
        assertEquals(roll, dice.stream().mapToInt(Integer::intValue).sum(), "The roll should be the sum of the dice.");
    }

    /**
     * Creates a soldier with its own player.
     *
     * @return the soldier
     */
    private Soldier createSoldier() {
        return new SoldierImpl(new HumanPlayerImpl("Player", new CellImpl(new PositionImpl(0, 0), true, true)));
    }
}
