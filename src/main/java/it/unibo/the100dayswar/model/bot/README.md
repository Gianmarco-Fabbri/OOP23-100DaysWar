<p align="center">
  <img src="../../../../../../../../docs/images/banners/bot.svg" alt="Bot: the rival on the other side" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../README.md"><img src="../../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <br>
  <a href="../map/README.md"><img src="../../../../../../../../docs/images/buttons/map.svg" alt="Map" width="160"></a>
  <a href="../soldier/README.md"><img src="../../../../../../../../docs/images/buttons/soldier.svg" alt="Soldiers" width="160"></a>
  <a href="../tower/README.md"><img src="../../../../../../../../docs/images/buttons/tower.svg" alt="Towers" width="160"></a>
  <a href="../fight/README.md"><img src="../../../../../../../../docs/images/buttons/fight.svg" alt="Combat" width="160"></a>
  <br>
  <a href="../turn/README.md"><img src="../../../../../../../../docs/images/buttons/turn.svg" alt="Turns" width="160"></a>
  <a href="README.md"><img src="../../../../../../../../docs/images/buttons/bot-current.svg" alt="Bot (this page)" width="160"></a>
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player.svg" alt="Economy" width="160"></a>
  <a href="../savedata/README.md"><img src="../../../../../../../../docs/images/buttons/savedata.svg" alt="Saves" width="160"></a>
</p>

# `bot` and `pathfinder`

Your rival. It pays the same prices as you, follows the same rules and does one thing for each turn.

## <img src="../../../../../../../../docs/images/icons/bot.svg" alt="" width="32" align="absmiddle"> How it chooses

<p align="center">
  <img src="../../../../../../../../docs/images/diagrams/bot.svg" alt="How the bot chooses: every action gets a score and the highest one is performed" width="100%">
</p>

At every turn the bot gives a score to four actions and performs the best one. If two actions have the same score, it chooses the one that comes later in the table.

| Action | When it is possible | Score |
|:--|:--|:--|
| Buy a soldier | At least 100 coins and a free spawn | 6 with no soldiers, 5 with one, 4 with two, then 3 |
| Buy a basic tower | At least 50 coins and a good cell | 10 if it has at most one tower for every two soldiers, otherwise 1 |
| Upgrade a unit | A unit can grow and there are enough coins | 2, then 7 once it has been put off four times |
| Move a soldier | It has at least one | 4 |

- **A good cell for a tower** is two or three steps from its spawn, not next to it and not on the road of its soldiers.
- **The unit to upgrade** is the one with the cheapest upgrade.
- **The soldier to move** is chosen at random, and makes one step on the shortest way to your spawn.

The soldiers of the bot never start a fight: they march. Its towers do the shooting.

## <img src="../../../../../../../../docs/images/icons/map.svg" alt="" width="32" align="absmiddle"> How it finds the way

[BfsPathFinder](../pathfinder/impl/BfsPathFinder.java) looks for the shortest path with a breadth-first search over the four directions. Rocks and occupied cells are closed, except for the destination. This is how the bot keeps marching towards your spawn even when one of your units is standing on it.

## <img src="../../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Class | Role |
|:--|:--|
| [BotPlayer](api/BotPlayer.java) → [SimpleBot](impl/SimpleBot.java) | The bot is a [player](../player/README.md) that can make a move by itself |
| [BotStrategy](api/BotStrategy.java) → [SimpleBotStrategy](impl/SimpleBotStrategy.java) | Evaluates the actions and performs the best one |
| [DecisionMaker](api/DecisionMaker.java) → [DecisionMakerImpl](impl/DecisionMakerImpl.java) | Keeps the scores and finds the highest |
| [ActionType](impl/ActionType.java) | The four actions: for each one, when it is possible, its score and what it does |
| [PathFinder](../pathfinder/api/PathFinder.java) → [BfsPathFinder](../pathfinder/impl/BfsPathFinder.java) | The shortest path between two cells |

Covered by [BotTest](../../../../../../../test/java/it/unibo/the100dayswar/model/bot/BotTest.java) and [BfsPathFinderTest](../../../../../../../test/java/it/unibo/the100dayswar/model/pathfinder/BfsPathFinderTest.java).

> **To teach it something new:** add a constant to [ActionType](impl/ActionType.java) with its `canPerform`, `evaluate` and `execute`. The decision maker goes through all the constants, so there is nothing else to register. For a completely different mind, implement [BotStrategy](api/BotStrategy.java).

<p align="center">
  <img src="../../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../turn/README.md"><img src="../../../../../../../../docs/images/buttons/turn-previous.svg" alt="Previous page: Turns" width="160"></a>
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player-next.svg" alt="Next page: Economy" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
