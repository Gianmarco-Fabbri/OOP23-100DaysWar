<p align="center">
  <img src="../../../../../../../../docs/images/banners/fight.svg" alt="Combat: let the dice decide" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../README.md"><img src="../../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <br>
  <a href="../map/README.md"><img src="../../../../../../../../docs/images/buttons/map.svg" alt="Map" width="160"></a>
  <a href="../soldier/README.md"><img src="../../../../../../../../docs/images/buttons/soldier.svg" alt="Soldiers" width="160"></a>
  <a href="../tower/README.md"><img src="../../../../../../../../docs/images/buttons/tower.svg" alt="Towers" width="160"></a>
  <a href="README.md"><img src="../../../../../../../../docs/images/buttons/fight-current.svg" alt="Combat (this page)" width="160"></a>
  <br>
  <a href="../turn/README.md"><img src="../../../../../../../../docs/images/buttons/turn.svg" alt="Turns" width="160"></a>
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot.svg" alt="Bot" width="160"></a>
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player.svg" alt="Economy" width="160"></a>
  <a href="../savedata/README.md"><img src="../../../../../../../../docs/images/buttons/savedata.svg" alt="Saves" width="160"></a>
</p>

# `fight` and `dice`

What happens when two units meet. Soldiers settle it with the dice, towers with their damage.

<p align="center">
  <img src="../../../../../../../../docs/images/diagrams/fight.svg" alt="Three ways to fight: soldier against soldier with the dice, soldier against tower and tower against soldier with a fixed damage" width="100%">
</p>

| Who attacks | Who defends | What happens |
|:--|:--|:--|
| Soldier | Soldier | Each rolls one die for every level. The highest total wins and the loser is eliminated. A draw eliminates both |
| Soldier | Tower | The tower loses 30 health points for each level of the soldier |
| Tower | Soldier | The soldier loses as many health points as the damage of the tower |

Between two soldiers the health left does not count: a wounded soldier can still win, if its dice are good.

## <img src="../../../../../../../../docs/images/icons/dice.svg" alt="" width="32" align="absmiddle"> The odds

How a fight between two soldiers ends for the first one, in percentage:

| Your level | Against level 1 | Against level 2 | Against level 3 |
|:--:|:--|:--|:--|
| **1** | wins 41.7, draws 16.7, loses 41.7 | wins 9.3, draws 6.9, loses 83.8 | wins 1.2, draws 1.5, loses 97.3 |
| **2** | wins 83.8, draws 6.9, loses 9.3 | wins 44.4, draws 11.3, loses 44.4 | wins 15.2, draws 6.9, loses 77.9 |
| **3** | wins 97.3, draws 1.5, loses 1.2 | wins 77.9, draws 6.9, loses 15.2 | wins 45.4, draws 9.3, loses 45.4 |

One more level is worth more than luck: it wins about four fights out of five.

## <img src="../../../../../../../../docs/images/icons/gear.svg" alt="" width="32" align="absmiddle"> How it works

[GenericBattleCommand](impl/GenericBattleCommand.java) starts a battle between any two units, and [BattleFactory](impl/BattleFactory.java) chooses the right one by looking at who attacks and who defends:

```java
return switch (attacker) {
    case Soldier s when defender instanceof Soldier -> (Battle<T, U>) new BattleSoldierSoldierImpl();
    case Soldier s when defender instanceof Tower   -> (Battle<T, U>) new BattleSoldierTowerImpl();
    case Tower   t when defender instanceof Soldier -> (Battle<T, U>) new BattleTowerSoldierImpl(map);
    default -> throw new IllegalArgumentException("Unsupported combatant types");
};
```

The turn manager gives the factory the map too, so that the towers can check their line of sight.

A battle only changes the health of the units. A unit with no health left is removed by the [map manager](../map/README.md), which is listening to it.

The ATTACK button and the strip that rolls the dice belong to the [controller](../../controller/README.md) and to the [view](../../view/README.md).

## <img src="../../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Class | Role |
|:--|:--|
| [Battle](api/Battle.java) | A battle between two units |
| [BattleSoldierSoldier](api/BattleSoldierSoldier.java) → [BattleSoldierSoldierImpl](impl/BattleSoldierSoldierImpl.java) | Rolls the dice and remembers every face and the two totals |
| [BattleSoldierTower](api/BattleSoldierTower.java) → [BattleSoldierTowerImpl](impl/BattleSoldierTowerImpl.java) | Damages the tower, if the soldier is next to it |
| [BattleTowerSoldier](api/BattleTowerSoldier.java) → [BattleTowerSoldierImpl](impl/BattleTowerSoldierImpl.java) | Checks distance and line of sight, then damages the soldier |
| [BattleCommand](api/BattleCommand.java) → [GenericBattleCommand](impl/GenericBattleCommand.java) | Starts a battle |
| [BattleFactory](impl/BattleFactory.java) | Chooses the kind of battle |
| [Dice](../dice/api/Dice.java) → [DiceImpl](../dice/impl/DiceImpl.java) | A die with six faces |

Covered by [BattleCommandTest](../../../../../../../test/java/it/unibo/the100dayswar/model/fight/BattleCommandTest.java), [BattleSoldierSoldierTest](../../../../../../../test/java/it/unibo/the100dayswar/model/fight/BattleSoldierSoldierTest.java), [DiceTest](../../../../../../../test/java/it/unibo/the100dayswar/model/dice/DiceTest.java) and [GameControllerImplTest](../../../../../../../test/java/it/unibo/the100dayswar/controller/GameControllerImplTest.java).

> **To change the numbers:** the faces of the die are in [DiceImpl](../dice/impl/DiceImpl.java), the damage of the soldiers in [BattleSoldierTowerImpl](impl/BattleSoldierTowerImpl.java), the range of the towers in [BattleTowerSoldierImpl](impl/BattleTowerSoldierImpl.java).

<p align="center">
  <img src="../../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../tower/README.md"><img src="../../../../../../../../docs/images/buttons/tower-previous.svg" alt="Previous page: Towers" width="160"></a>
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../turn/README.md"><img src="../../../../../../../../docs/images/buttons/turn-next.svg" alt="Next page: Turns" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
