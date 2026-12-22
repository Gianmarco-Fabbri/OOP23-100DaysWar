<p align="center">
  <img src="../../../../../../../../docs/images/banners/tower.svg" alt="Towers: they never move, they never miss" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../README.md"><img src="../../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <br>
  <a href="../map/README.md"><img src="../../../../../../../../docs/images/buttons/map.svg" alt="Map" width="160"></a>
  <a href="../soldier/README.md"><img src="../../../../../../../../docs/images/buttons/soldier.svg" alt="Soldiers" width="160"></a>
  <a href="README.md"><img src="../../../../../../../../docs/images/buttons/tower-current.svg" alt="Towers (this page)" width="160"></a>
  <a href="../fight/README.md"><img src="../../../../../../../../docs/images/buttons/fight.svg" alt="Combat" width="160"></a>
  <br>
  <a href="../turn/README.md"><img src="../../../../../../../../docs/images/buttons/turn.svg" alt="Turns" width="160"></a>
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot.svg" alt="Bot" width="160"></a>
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player.svg" alt="Economy" width="160"></a>
  <a href="../savedata/README.md"><img src="../../../../../../../../docs/images/buttons/savedata.svg" alt="Saves" width="160"></a>
</p>

# `tower`

Towers stay where they are built, conquer their cell and fire by themselves. There are two types, each with three levels.

## <img src="../../../../../../../../docs/images/icons/tower.svg" alt="" width="32" align="absmiddle"> Basic tower

<table>
  <thead>
    <tr>
      <th align="center">Level</th>
      <th align="center">Your&nbsp;tower</th>
      <th align="center">Bot&nbsp;tower</th>
      <th align="center">Health</th>
      <th align="center">Damage</th>
      <th align="left">Price</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">1</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/human_basic1.svg" alt="Basic tower, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy_basic1.svg" alt="Bot basic tower, level 1" width="72"></td>
      <td align="center">75</td>
      <td align="center">25</td>
      <td>50 coins</td>
    </tr>
    <tr>
      <td align="center">2</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/human_basic2.svg" alt="Basic tower, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy_basic2.svg" alt="Bot basic tower, level 2" width="72"></td>
      <td align="center">150</td>
      <td align="center">50</td>
      <td>50 more</td>
    </tr>
    <tr>
      <td align="center">3</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/human_basic3.svg" alt="Basic tower, level 3" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy_basic3.svg" alt="Bot basic tower, level 3" width="72"></td>
      <td align="center">300</td>
      <td align="center">100</td>
      <td>100 more</td>
    </tr>
  </tbody>
</table>

## <img src="../../../../../../../../docs/images/icons/trophy.svg" alt="" width="32" align="absmiddle"> Advanced tower

<table>
  <thead>
    <tr>
      <th align="center">Level</th>
      <th align="center">Your&nbsp;tower</th>
      <th align="center">Bot&nbsp;tower</th>
      <th align="center">Health</th>
      <th align="center">Damage</th>
      <th align="left">Price</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">1</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/human_advanced1.svg" alt="Advanced tower, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy_advanced1.svg" alt="Bot advanced tower, level 1" width="72"></td>
      <td align="center">200</td>
      <td align="center">37</td>
      <td>100 coins</td>
    </tr>
    <tr>
      <td align="center">2</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/human_advanced2.svg" alt="Advanced tower, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy_advanced2.svg" alt="Bot advanced tower, level 2" width="72"></td>
      <td align="center">400</td>
      <td align="center">74</td>
      <td>100 more</td>
    </tr>
    <tr>
      <td align="center">3</td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/human_advanced3.svg" alt="Advanced tower, level 3" width="72"></td>
      <td align="center" width="100"><img src="../../../../../../../../docs/images/units/enemy_advanced3.svg" alt="Bot advanced tower, level 3" width="72"></td>
      <td align="center">800</td>
      <td align="center">148</td>
      <td>200 more</td>
    </tr>
  </tbody>
</table>

An upgrade doubles the damage and the health the tower has left. For the same coins, basic towers hit harder and advanced ones last longer. The bot only buys basic towers.

## <img src="../../../../../../../../docs/images/icons/fight.svg" alt="" width="32" align="absmiddle"> What a tower can hit

<p align="center">
  <img src="../../../../../../../../docs/images/diagrams/tower.svg" alt="What a tower can hit: enemies in the five by five area around it, unless a rock is in the way" width="100%">
</p>

- **When:** at the start of every turn of its owner.
- **Who:** all the enemy soldiers within two cells in every direction, diagonals included.
- **Unless:** a rock stands on the straight line between them. The line is traced with [Bresenham's algorithm](https://en.wikipedia.org/wiki/Bresenham%27s_line_algorithm).

Towers never fire at other towers.

### Shots needed to eliminate a soldier

| Tower | Soldier level 1 | Soldier level 2 | Soldier level 3 |
|:--|:--:|:--:|:--:|
| Basic, level 1 / 2 / 3 | 8 / 4 / 2 | 10 / 5 / 3 | 14 / 7 / 4 |
| Advanced, level 1 / 2 / 3 | 6 / 3 / 2 | 7 / 4 / 2 | 10 / 5 / 3 |

### Attacks needed to destroy a tower

| Tower | Soldier level 1 | Soldier level 2 | Soldier level 3 |
|:--|:--:|:--:|:--:|
| Basic, level 1 / 2 / 3 | 3 / 5 / 10 | 2 / 3 / 5 | 1 / 2 / 4 |
| Advanced, level 1 / 2 / 3 | 7 / 14 / 27 | 4 / 7 / 14 | 3 / 5 / 9 |

Both tables count units that start with full health.

## <img src="../../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Class | Role |
|:--|:--|
| [TowerType](api/TowerType.java) | The types of tower and their price |
| [Tower](api/Tower.java) → [AbstractNormalTower](impl/AbstractNormalTower.java) | What the two types share: cell, damage and attack |
| [BasicTower](api/BasicTower.java) → [BasicTowerImpl](impl/BasicTowerImpl.java) | The basic tower and its upgrades |
| [AdvancedTower](api/AdvancedTower.java) → [AdvancedTowerImpl](impl/AdvancedTowerImpl.java) | The advanced tower and its upgrades |
| [TowerFactory](api/TowerFactory.java) → [TowerFactoryImpl](impl/TowerFactoryImpl.java) | Creates a tower from its type |

Covered by [BasicTowerTest](../../../../../../../test/java/it/unibo/the100dayswar/model/tower/BasicTowerTest.java), [AdvancedTowerTest](../../../../../../../test/java/it/unibo/the100dayswar/model/tower/AdvancedTowerTest.java) and [TowerFactoryTest](../../../../../../../test/java/it/unibo/the100dayswar/model/tower/TowerFactoryTest.java).

> **To add a new type of tower:** add its price to [TowerType](api/TowerType.java), extend [AbstractNormalTower](impl/AbstractNormalTower.java), register the constructor in [TowerFactoryImpl](impl/TowerFactoryImpl.java), choose its pictures in [MapControllerImpl](../../controller/mapcontroller/impl/MapControllerImpl.java) and give it a button in [ShopView](../../view/joystick/ShopView.java) and in the [shop controller](../../controller/shopcontroller/impl/ShopControllerImpl.java). Health, damage and price of the upgrades are computed from the price of the type.

<p align="center">
  <img src="../../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../soldier/README.md"><img src="../../../../../../../../docs/images/buttons/soldier-previous.svg" alt="Previous page: Soldiers" width="160"></a>
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../fight/README.md"><img src="../../../../../../../../docs/images/buttons/fight-next.svg" alt="Next page: Combat" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
