<p align="center">
  <img src="../../../../../../../../docs/images/banners/soldier.svg" alt="Soldiers: march, fight, conquer" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../README.md"><img src="../../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <br>
  <a href="../map/README.md"><img src="../../../../../../../../docs/images/buttons/map.svg" alt="Map" width="160"></a>
  <a href="README.md"><img src="../../../../../../../../docs/images/buttons/soldier-current.svg" alt="Soldiers (this page)" width="160"></a>
  <a href="../tower/README.md"><img src="../../../../../../../../docs/images/buttons/tower.svg" alt="Towers" width="160"></a>
  <a href="../fight/README.md"><img src="../../../../../../../../docs/images/buttons/fight.svg" alt="Combat" width="160"></a>
  <br>
  <a href="../turn/README.md"><img src="../../../../../../../../docs/images/buttons/turn.svg" alt="Turns" width="160"></a>
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot.svg" alt="Bot" width="160"></a>
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player.svg" alt="Economy" width="160"></a>
  <a href="../savedata/README.md"><img src="../../../../../../../../docs/images/buttons/savedata.svg" alt="Saves" width="160"></a>
</p>

# `soldier`

The only units that move, and the only ones that can win the war before day 100.

## <img src="../../../../../../../../docs/images/icons/star.svg" alt="" width="32" align="absmiddle"> Levels

<table>
  <thead>
    <tr>
      <th align="center">Level</th>
      <th align="center">Your&nbsp;soldier</th>
      <th align="center">Bot&nbsp;soldier</th>
      <th align="center">Health</th>
      <th align="center">Dice</th>
      <th align="center">Damage to towers</th>
      <th align="left">Price</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">1</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/soldier1.svg" alt="Soldier, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy1.svg" alt="Bot soldier, level 1" width="72"></td>
      <td align="center">200</td>
      <td align="center">1</td>
      <td align="center">30</td>
      <td>100 coins</td>
    </tr>
    <tr>
      <td align="center">2</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/soldier2.svg" alt="Soldier, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy2.svg" alt="Bot soldier, level 2" width="72"></td>
      <td align="center">250</td>
      <td align="center">2</td>
      <td align="center">60</td>
      <td>75 more</td>
    </tr>
    <tr>
      <td align="center">3</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/soldier3.svg" alt="Soldier, level 3" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy3.svg" alt="Bot soldier, level 3" width="72"></td>
      <td align="center">350</td>
      <td align="center">3</td>
      <td align="center">90</td>
      <td>150 more</td>
    </tr>
  </tbody>
</table>

An upgrade adds 50 health points at level 2 and 100 at level 3. They are added to the health the soldier has left, so an upgrade also helps a wounded one. A soldier of level 3 costs 325 coins in total.

## <img src="../../../../../../../../docs/images/icons/boots.svg" alt="" width="32" align="absmiddle"> What a soldier can do

<p align="center">
  <img src="../../../../../../../../docs/images/diagrams/soldier.svg" alt="What a soldier can do: move by one cell up, down, left or right, attack the four cells around it, conquer the cells it crosses" width="100%">
</p>

- **Move** by one cell, up, down, left or right. Rocks and cells with another unit are closed.
- **Attack** the enemies in the four cells around it. How it ends is told in the README of the [combat](../fight/README.md).
- **Conquer** every cell it enters, and collect the coins of the bonus cells.

A new soldier appears on the spawn of its owner. If the spawn is occupied, nobody can be hired: move the soldier that is there first.

## <img src="../../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Class | Role |
|:--|:--|
| [Soldier](api/Soldier.java) → [SoldierImpl](impl/SoldierImpl.java) | Movement, attack and upgrade of a soldier |
| [Unit](../unit/api/Unit.java) → [UnitImpl](../unit/impl/UnitImpl.java) | What it shares with the towers: health, level, prices, owner and observers |
| [Movable](../unit/api/Movable.java) | What makes a unit able to move |
| [UnitFactory](../unit/api/UnitFactory.java) → [UnitFactoryImpl](../unit/impl/UnitFactoryImpl.java) | Creates soldiers and towers |

A soldier does not move by itself: `movementRequest` asks the observers, and the [map manager](../map/README.md) calls `move` only if the cell is free and next to it.

Covered by [SoldierTest](../../../../../../../test/java/it/unibo/the100dayswar/model/soldier/SoldierTest.java).

> **To change the numbers:** the price is `DEFAULT_COST` in [Soldier](api/Soldier.java); health, upgrades and maximum level are the constants of [SoldierImpl](impl/SoldierImpl.java).

<p align="center">
  <img src="../../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../map/README.md"><img src="../../../../../../../../docs/images/buttons/map-previous.svg" alt="Previous page: Map" width="160"></a>
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../tower/README.md"><img src="../../../../../../../../docs/images/buttons/tower-next.svg" alt="Next page: Towers" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
