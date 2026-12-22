<p align="center">
  <img src="../../../../../../../../docs/images/banners/map.svg" alt="Map: 100 cells, always a way through" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../README.md"><img src="../../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <br>
  <a href="README.md"><img src="../../../../../../../../docs/images/buttons/map-current.svg" alt="Map (this page)" width="160"></a>
  <a href="../soldier/README.md"><img src="../../../../../../../../docs/images/buttons/soldier.svg" alt="Soldiers" width="160"></a>
  <a href="../tower/README.md"><img src="../../../../../../../../docs/images/buttons/tower.svg" alt="Towers" width="160"></a>
  <a href="../fight/README.md"><img src="../../../../../../../../docs/images/buttons/fight.svg" alt="Combat" width="160"></a>
  <br>
  <a href="../turn/README.md"><img src="../../../../../../../../docs/images/buttons/turn.svg" alt="Turns" width="160"></a>
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot.svg" alt="Bot" width="160"></a>
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player.svg" alt="Economy" width="160"></a>
  <a href="../savedata/README.md"><img src="../../../../../../../../docs/images/buttons/savedata.svg" alt="Saves" width="160"></a>
</p>

# `map` and `cell`

The battlefield: 100 cells, built again for every match, and the class that knows what happens on each of them.

## <img src="../../../../../../../../docs/images/icons/map.svg" alt="" width="32" align="absmiddle"> How a map is born

<p align="center">
  <img src="../../../../../../../../docs/images/diagrams/map.svg" alt="How a map is born: first the cells, then the spawns, the bonus cells, the obstacles and the check of the path" width="100%">
</p>

[GameMapBuilder](api/GameMapBuilder.java) builds the map one step at a time, and [MapManagerImpl](impl/MapManagerImpl.java) decides the recipe:

```java
return builder
        .initializeBuildableCells()
        .addSpawnCells()
        .addBonusCell(8)
        .addObstacles(10)
        .build();
```

1. **Cells.** A grid of free cells.
2. **Spawns.** One in the first column for the bot, one in the last column for you. The row is random.
3. **Bonus cells.** Eight ordinary cells become bonus cells. The game does not show them on the map.
4. **Obstacles.** Ten rocks. After each of them a breadth-first search looks for a way between the two spawns: if there is none, the rock is removed and another place is tried.

A soldier can therefore always reach the other side of a new map.

## <img src="../../../../../../../../docs/images/icons/puzzle.svg" alt="" width="32" align="absmiddle"> The cells

<table>
  <thead>
    <tr>
      <th align="center"></th>
      <th align="left">Cell</th>
      <th align="left">What it does</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/spawn.svg" alt="Your spawn, with an orange roof" width="72"></td>
      <td><b>Your spawn</b></td>
      <td>Your soldiers appear here. If a soldier of the bot reaches it, the war is lost</td>
    </tr>
    <tr>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy_spawn.svg" alt="Enemy spawn, with a dark red roof" width="72"></td>
      <td><b>Enemy spawn</b></td>
      <td>The soldiers of the bot appear here. Reach it with one of yours and you win</td>
    </tr>
    <tr>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/bonus.svg" alt="Bonus cell" width="72"></td>
      <td><b>Bonus cell</b></td>
      <td>Gives 100 coins to the first player who moves a soldier onto it, then it becomes a cell like the others</td>
    </tr>
    <tr>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/obstacle.svg" alt="Obstacle" width="72"></td>
      <td><b>Obstacle</b></td>
      <td>Nobody can enter or build here, and towers cannot see through it</td>
    </tr>
  </tbody>
</table>

Everything else is grass: free to cross, conquer and build on. A cell hosts one unit at a time.

## <img src="../../../../../../../../docs/images/icons/flag.svg" alt="" width="32" align="absmiddle"> Territory

A cell belongs to the last player who placed a unit on it, and it stays theirs after the unit has left. The map colours the territories, blue for you and red for the bot, and the statistics show how much of the map each side owns. On day 100 the territory decides the winner.

## <img src="../../../../../../../../docs/images/icons/gear.svg" alt="" width="32" align="absmiddle"> Inside the map manager

Every unit reports to [MapManagerImpl](impl/MapManagerImpl.java) by sending itself and a cell. The method `update` understands what the message means:

| The message | What it means | What happens |
|:--|:--|:--|
| A soldier and another cell | The soldier wants to move | It moves by one cell, if the cell is free, and conquers it |
| A new soldier and its spawn | The soldier has been bought | It takes the spawn, if it is free |
| A tower and its free cell | The tower has been bought | It takes the cell, if it is not an obstacle |
| Anything else | The health of the unit has changed | With no health left, the unit leaves the map and its owner loses it |

An impossible request, such as entering an occupied cell, ends with an `IllegalStateException` and leaves the map as it was.

## <img src="../../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Class | Role |
|:--|:--|
| [GameMapBuilder](api/GameMapBuilder.java) → [GameMapBuilderImpl](impl/GameMapBuilderImpl.java) | Builds the grid and checks the path |
| [GameMap](api/GameMap.java) → [GameMapImpl](impl/GameMapImpl.java) | The finished grid |
| [MapManager](api/MapManager.java) → [MapManagerImpl](impl/MapManagerImpl.java) | Moves the units and assigns the territory |
| [Cell](../cell/api/Cell.java) → [CellImpl](../cell/impl/CellImpl.java) | Position, unit on it, spawn or not, buildable or not |
| [BonusCell](../cell/api/BonusCell.java) → [BonusCellImpl](../cell/impl/BonusCellImpl.java) | A cell that pays once |

Covered by [GameMapTest](../../../../../../../test/java/it/unibo/the100dayswar/model/map/GameMapTest.java), [MapMangerTest](../../../../../../../test/java/it/unibo/the100dayswar/model/map/MapMangerTest.java), [CellTest](../../../../../../../test/java/it/unibo/the100dayswar/model/cell/CellTest.java) and [BonusCellTest](../../../../../../../test/java/it/unibo/the100dayswar/model/cell/BonusCellTest.java).

> **To change the recipe:** the size of the map is `DEFAULT_MAP_SIZE` in [ModelImpl](../ModelImpl.java) (the map is a square), the number of bonus cells and obstacles is in `createMap()`, the prize is `BONUS` in [BonusCellImpl](../cell/impl/BonusCellImpl.java).

<p align="center">
  <img src="../../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../README.md"><img src="../../../../../../../../docs/images/buttons/model-previous.svg" alt="Previous page: Model" width="160"></a>
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../soldier/README.md"><img src="../../../../../../../../docs/images/buttons/soldier-next.svg" alt="Next page: Soldiers" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
