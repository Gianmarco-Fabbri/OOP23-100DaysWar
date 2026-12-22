package it.unibo.the100dayswar.model.fight.impl;

import java.util.List;
import java.util.stream.Stream;

import it.unibo.the100dayswar.model.dice.api.Dice;
import it.unibo.the100dayswar.model.dice.impl.DiceImpl;
import it.unibo.the100dayswar.model.fight.api.BattleSoldierSoldier;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.commons.utilities.impl.Pair;

/**
 * Implementation of the battle between two soldiers.
 */
public class BattleSoldierSoldierImpl implements BattleSoldierSoldier {

    private final Dice dice;
    private List<Integer> lastAttackerDice;
    private List<Integer> lastDefenderDice;

    /** 
     * Constructor for the class BattleSoldierSoldier.
     */
    public BattleSoldierSoldierImpl() {
        this.dice = new DiceImpl();
        this.lastAttackerDice = List.of();
        this.lastDefenderDice = List.of();
    }
    /**
     * start a fight between two soldier.
     */
    @Override
    public boolean startFight(final Soldier attacker, final Soldier defender) {
        final Pair<Soldier, Soldier> result = resolveFight(attacker, defender);
        if (result.getFirst() != null && result.getSecond() != null) {
            result.getSecond().setHealth(0);

        } else {
            attacker.setHealth(0);
            defender.setHealth(0);
        }
        return true;
    }
    /**
     * Resolve the fight between two soldiers.
     * 
     * @param attacker
     * @param defender
     * @return the pair of soldiers, the first is the winner, the second is the loser, both are null in case of draw
      */
    private Pair<Soldier, Soldier> resolveFight(final Soldier attacker, final Soldier defender) {
        lastAttackerDice = rollDiceOfSoldier(attacker);
        lastDefenderDice = rollDiceOfSoldier(defender);

        if (getLastAttackerRoll() > getLastDefenderRoll()) {
            return new Pair<>(attacker, defender);
        } else if (getLastAttackerRoll() < getLastDefenderRoll()) {
            return new Pair<>(defender, attacker);
        } else {
            return new Pair<>(null, null);
        }
    }

    /**
     * Returns the total dice roll of the attacker in the last fight.
     * @return the attacker's roll
     */
    public int getLastAttackerRoll() {
        return calculateTotal(lastAttackerDice);
    }

    /**
     * Returns the total dice roll of the defender in the last fight.
     * @return the defender's roll
     */
    public int getLastDefenderRoll() {
        return calculateTotal(lastDefenderDice);
    }

    /**
     * Returns the faces of the dice rolled by the attacker in the last fight.
     * @return the attacker's dice
     */
    public List<Integer> getLastAttackerDice() {
        return List.copyOf(lastAttackerDice);
    }

    /**
     * Returns the faces of the dice rolled by the defender in the last fight.
     * @return the defender's dice
     */
    public List<Integer> getLastDefenderDice() {
        return List.copyOf(lastDefenderDice);
    }

    /**
     * Roll the dice of a specific soldier, one for each level.
     * 
     * @param soldier
     * @return the faces of the dice
      */
    private List<Integer> rollDiceOfSoldier(final Soldier soldier) {
        return Stream.generate(dice::roll).limit(soldier.getLevel()).toList();
    }

    /**
     * Calculate the total of some dice.
     * 
     * @param faces the faces of the dice
     * @return the total
      */
    private int calculateTotal(final List<Integer> faces) {
        return faces.stream().mapToInt(Integer::intValue).sum();
    }
}
