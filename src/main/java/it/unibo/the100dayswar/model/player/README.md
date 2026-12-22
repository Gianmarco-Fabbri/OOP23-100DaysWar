<p align="center">
  <img src="../../../../../../../../docs/images/banners/player.svg" alt="Economy: every coin has to be well spent" width="100%">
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
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot.svg" alt="Bot" width="160"></a>
  <a href="README.md"><img src="../../../../../../../../docs/images/buttons/player-current.svg" alt="Economy (this page)" width="160"></a>
  <a href="../savedata/README.md"><img src="../../../../../../../../docs/images/buttons/savedata.svg" alt="Saves" width="160"></a>
</p>

# `player`, `playeraction` and `bankaccount`

Who plays, what they can do and how much they can spend.

## <img src="../../../../../../../../docs/images/icons/player.svg" alt="" width="32" align="absmiddle"> The economy

<p align="center">
  <img src="../../../../../../../../docs/images/diagrams/economy.svg" alt="Where the coins come and go: fifty a day and one hundred for each bonus cell, spent on soldiers, towers and upgrades" width="100%">
</p>

Both players start with 250 coins. They earn 50 coins a day, and 100 more for every bonus cell they reach first.

<table>
  <thead>
    <tr>
      <th align="center">Unit</th>
      <th align="right">Level 1</th>
      <th align="right">Level 2</th>
      <th align="right">Level 3</th>
      <th align="right">Total</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><img src="../../../../../../../../docs/images/units/soldier1.svg" alt="Soldier" width="72"><br><a href="../soldier/README.md">Soldier</a></td>
      <td align="right">100</td>
      <td align="right">75</td>
      <td align="right">150</td>
      <td align="right"><b>325</b></td>
    </tr>
    <tr>
      <td align="center"><img src="../../../../../../../../docs/images/units/human_basic1.svg" alt="Basic tower" width="72"><br><a href="../tower/README.md">Basic tower</a></td>
      <td align="right">50</td>
      <td align="right">50</td>
      <td align="right">100</td>
      <td align="right"><b>200</b></td>
    </tr>
    <tr>
      <td align="center"><img src="../../../../../../../../docs/images/units/human_advanced1.svg" alt="Advanced tower" width="72"><br><a href="../tower/README.md">Advanced tower</a></td>
      <td align="right">100</td>
      <td align="right">100</td>
      <td align="right">200</td>
      <td align="right"><b>400</b></td>
    </tr>
  </tbody>
</table>

The price of an upgrade grows with the level: base price of the upgrade × current level.

## <img src="../../../../../../../../docs/images/icons/gear.svg" alt="" width="32" align="absmiddle"> Three commands

Whatever a player does with its units goes through a command, which checks that the action is allowed before doing it.

| Command | What it does | When it refuses |
|:--|:--|:--|
| [PurchaseUnitCommand](../playeraction/impl/PurchaseUnitCommand.java) | Pays the unit and gives it to the player | There are not enough coins |
| [UpgradeUnitCommand](../playeraction/impl/UpgradeUnitCommand.java) | Pays the upgrade and raises the level | The unit belongs to somebody else, is already at level 3 or costs too much |
| [MovementUnitCommand](../playeraction/impl/MovementUnitCommand.java) | Asks the map to move the soldier | The soldier belongs to somebody else |

A refused command throws an exception and costs nothing.

## <img src="../../../../../../../../docs/images/icons/team.svg" alt="" width="32" align="absmiddle"> The players

You and the bot are the same kind of player: the only difference is who decides.

```mermaid
classDiagram
    direction LR
    class Player {
        <<interface>>
        +buyUnit(Unit)
        +upgradeUnit(Buyable)
        +moveUnit(Movable, Cell)
        +earnResources(int)
        +spendResources(int)
    }
    class HumanPlayer {
        <<interface>>
    }
    class BotPlayer {
        <<interface>>
        +makeMove()
    }
    class BankAccount {
        <<interface>>
        +getBalance()
        +earn(int)
        +purchase(int)
    }
    Player <|-- HumanPlayer
    Player <|-- BotPlayer
    Player <|.. PlayerImpl
    PlayerImpl <|-- HumanPlayerImpl
    PlayerImpl <|-- SimpleBot
    HumanPlayer <|.. HumanPlayerImpl
    BotPlayer <|.. SimpleBot
    PlayerImpl --> BankAccount
```

## <img src="../../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Class | Role |
|:--|:--|
| [Player](api/Player.java) → [PlayerImpl](impl/PlayerImpl.java) | Name, spawn, units and coins of a player |
| [HumanPlayer](api/HumanPlayer.java) → [HumanPlayerImpl](impl/HumanPlayerImpl.java) | You |
| [BotPlayer](../bot/api/BotPlayer.java) → [SimpleBot](../bot/impl/SimpleBot.java) | The [bot](../bot/README.md) |
| [BankAccount](../bankaccount/api/BankAccount.java) → [BankAccountImpl](../bankaccount/impl/BankAccountImpl.java) | The coins. It never goes below zero |
| [GenericPlayerCommand](../playeraction/api/GenericPlayerCommand.java) | The interface shared by the three commands |

Covered by [PlayerTest](../../../../../../../test/java/it/unibo/the100dayswar/model/player/PlayerTest.java) and [ShopControllerImplTest](../../../../../../../test/java/it/unibo/the100dayswar/controller/ShopControllerImplTest.java).

> **To change the economy:** the initial coins are in [BankAccountImpl](../bankaccount/impl/BankAccountImpl.java), the daily ones in [GameDayImpl](../turn/impl/GameDayImpl.java), the prize of the bonus cells in [BonusCellImpl](../cell/impl/BonusCellImpl.java).

<p align="center">
  <img src="../../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot-previous.svg" alt="Previous page: Bot" width="160"></a>
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../savedata/README.md"><img src="../../../../../../../../docs/images/buttons/savedata-next.svg" alt="Next page: Saves" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
