<p align="center">
  <img src="../../../../../../../docs/images/banners/model.svg" alt="Model: the rules of the war" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="README.md"><img src="../../../../../../../docs/images/buttons/model-current.svg" alt="Model (this page)" width="160"></a>
  <a href="../controller/README.md"><img src="../../../../../../../docs/images/buttons/controller.svg" alt="Controller" width="160"></a>
  <br>
  <a href="../view/README.md"><img src="../../../../../../../docs/images/buttons/view.svg" alt="View" width="160"></a>
  <a href="../commons/README.md"><img src="../../../../../../../docs/images/buttons/commons.svg" alt="Commons" width="160"></a>
  <a href="../../../../../resources/README.md"><img src="../../../../../../../docs/images/buttons/resources.svg" alt="Resources" width="160"></a>
  <a href="../../../../../../test/README.md"><img src="../../../../../../../docs/images/buttons/test.svg" alt="Tests" width="160"></a>
</p>

# `model`

The rules of the war. The rest of the project talks to a single interface, [Model](Model.java). Its implementation, [ModelImpl](ModelImpl.java), creates a match or loads a saved one, and keeps together the map, the players, the turns and the statistics.

## <img src="../../../../../../../docs/images/icons/play.svg" alt="" width="32" align="absmiddle"> How a match begins

1. The map is built: 10 × 10 cells, two spawns, eight bonus cells and ten obstacles.
2. The two players take their spawns, the bot on the left and you on the right.
3. The turn manager starts listening to the map, to know when a unit is eliminated.
4. The bonus cells sign up both players, ready to pay the first who arrives.
5. The first statistics are computed and the clock starts.

## <img src="../../../../../../../docs/images/icons/puzzle.svg" alt="" width="32" align="absmiddle"> The packages

<table>
  <thead>
    <tr>
      <th align="center"></th>
      <th align="left">What you will find</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center" width="188"><a href="map/README.md"><img src="../../../../../../../docs/images/buttons/map.svg" alt="Map" width="160"></a></td>
      <td><a href="map"><code>map</code></a>, <a href="cell"><code>cell</code></a><br>Build the map and know who owns every cell</td>
    </tr>
    <tr>
      <td align="center" width="188"><a href="soldier/README.md"><img src="../../../../../../../docs/images/buttons/soldier.svg" alt="Soldiers" width="160"></a></td>
      <td><a href="soldier"><code>soldier</code></a><br>The units that march, fight and conquer</td>
    </tr>
    <tr>
      <td align="center" width="188"><a href="tower/README.md"><img src="../../../../../../../docs/images/buttons/tower.svg" alt="Towers" width="160"></a></td>
      <td><a href="tower"><code>tower</code></a><br>The units that stay and fire</td>
    </tr>
    <tr>
      <td align="center" width="188"><a href="fight/README.md"><img src="../../../../../../../docs/images/buttons/fight.svg" alt="Combat" width="160"></a></td>
      <td><a href="fight"><code>fight</code></a>, <a href="dice"><code>dice</code></a><br>Decide what happens when two units meet</td>
    </tr>
    <tr>
      <td align="center" width="188"><a href="turn/README.md"><img src="../../../../../../../docs/images/buttons/turn.svg" alt="Turns" width="160"></a></td>
      <td><a href="turn"><code>turn</code></a><br>Days, turns and the clock</td>
    </tr>
    <tr>
      <td align="center" width="188"><a href="bot/README.md"><img src="../../../../../../../docs/images/buttons/bot.svg" alt="Bot" width="160"></a></td>
      <td><a href="bot"><code>bot</code></a>, <a href="pathfinder"><code>pathfinder</code></a><br>The opponent and the way it finds its road</td>
    </tr>
    <tr>
      <td align="center" width="188"><a href="player/README.md"><img src="../../../../../../../docs/images/buttons/player.svg" alt="Economy" width="160"></a></td>
      <td><a href="player"><code>player</code></a>, <a href="playeraction"><code>playeraction</code></a>, <a href="bankaccount"><code>bankaccount</code></a><br>The players, what they can do and what they can afford</td>
    </tr>
    <tr>
      <td align="center" width="188"><a href="savedata/README.md"><img src="../../../../../../../docs/images/buttons/savedata.svg" alt="Saves" width="160"></a></td>
      <td><a href="savedata"><code>savedata</code></a>, <a href="loaddata"><code>loaddata</code></a>, <a href="gamedata"><code>gamedata</code></a><br>Write a match to a file and read it back</td>
    </tr>
  </tbody>
</table>

Two small packages complete the picture: [`unit`](unit), described below, and [`statistic`](statistic), which counts soldiers, towers, coins and percentage of cells of each player.

## <img src="../../../../../../../docs/images/icons/team.svg" alt="" width="32" align="absmiddle"> The family of the units

Everything you can buy is a [Unit](unit/api/Unit.java): it has a price and a level ([Buyable](unit/api/Buyable.java)), it has health and can attack ([Combatant](unit/api/Combatant.java)), and it tells the map what happens to it ([Observable](../commons/patterns/Observable.java)). Soldiers can also move ([Movable](unit/api/Movable.java)).

```mermaid
classDiagram
    direction TB
    class Buyable {
        <<interface>>
        +getBuyCost()
        +getUpgradeCost()
        +upgrade()
    }
    class Combatant {
        <<interface>>
        +currentHealth()
        +maxHealth()
        +takeDamage(int)
        +performAttack(Combatant)
    }
    class Movable {
        <<interface>>
        +movementRequest(Cell)
        +move(Cell)
    }
    class Unit {
        <<interface>>
        +getOwner()
        +getPosition()
    }
    class Soldier {
        <<interface>>
    }
    class Tower {
        <<interface>>
        +getDamage()
    }
    Buyable <|-- Unit
    Combatant <|-- Unit
    Unit <|-- Soldier
    Movable <|-- Soldier
    Unit <|-- Tower
    Tower <|-- BasicTower
    Tower <|-- AdvancedTower
```

What soldiers and towers have in common, such as health, level, owner and observers, is written once in [UnitImpl](unit/impl/UnitImpl.java).

## <img src="../../../../../../../docs/images/icons/bell.svg" alt="" width="32" align="absmiddle"> Who tells whom

The parts of the model talk through observers: who changes something tells those who need to know.

| Who | Tells | When |
|:--|:--|:--|
| [Unit](unit/api/Unit.java) | [MapManager](map/api/MapManager.java) | It is bought, wants to move or loses health |
| [MapManager](map/api/MapManager.java) | [GameTurnManager](turn/api/GameTurnManager.java) | A unit has been eliminated: its owner loses it |
| [GameDay](turn/api/GameDay.java) | Both [players](player/api/Player.java) | A day has passed: 50 coins each |
| [BonusCell](cell/api/BonusCell.java) | One [player](player/api/Player.java) | A soldier has reached it for the first time: 100 coins |
| [ActionType](bot/impl/ActionType.java) | [MapManager](map/api/MapManager.java) | The bot wants to move a soldier |

## <img src="../../../../../../../docs/images/icons/trophy.svg" alt="" width="32" align="absmiddle"> How the war ends

A match is over when a soldier stands on the enemy spawn, or on day 100. A soldier on the enemy spawn wins; otherwise the winner is the player with the most cells.

Covered by [ModelImplTest](../../../../../../test/java/it/unibo/the100dayswar/model/ModelImplTest.java), and by [ModelImplLoadTest](../../../../../../test/java/it/unibo/the100dayswar/model/ModelImplLoadTest.java) for the saved matches.

<p align="center">
  <img src="../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../README.md"><img src="../../../../../../../docs/images/buttons/source-previous.svg" alt="Previous page: Source" width="160"></a>
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="map/README.md"><img src="../../../../../../../docs/images/buttons/map-next.svg" alt="Next page: Map" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
