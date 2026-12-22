package it.unibo.the100dayswar.controller.events;

import java.util.List;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Record representing the result of a battle between two soldiers to be handled by the UI.
 * 
 * @param attackerDice the faces of the dice rolled by the attacker
 * @param defenderDice the faces of the dice rolled by the defender
 */
@SuppressFBWarnings(value = "EI_EXPOSE_REP", justification = "The lists are copies that cannot be modified")
public record BattleResultEvent(List<Integer> attackerDice, List<Integer> defenderDice) {
    /**
     * Constructor of the event.
     * 
     * @param attackerDice the faces of the dice rolled by the attacker
     * @param defenderDice the faces of the dice rolled by the defender
     */
    public BattleResultEvent(final List<Integer> attackerDice, final List<Integer> defenderDice) {
        this.attackerDice = List.copyOf(attackerDice);
        this.defenderDice = List.copyOf(defenderDice);
    }

    /**
     * Gets the total roll of the attacker.
     * 
     * @return the sum of its dice
     */
    public int attackerRoll() {
        return attackerDice.stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Gets the total roll of the defender.
     * 
     * @return the sum of its dice
     */
    public int defenderRoll() {
        return defenderDice.stream().mapToInt(Integer::intValue).sum();
    }
}
