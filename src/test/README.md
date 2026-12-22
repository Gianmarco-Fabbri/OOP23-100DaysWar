<p align="center">
  <img src="../../docs/images/banners/test.svg" alt="Tests: nobody fights without training" width="100%">
</p>

<p align="center">
  <a href="../../README.md"><img src="../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../main/java/it/unibo/the100dayswar/README.md"><img src="../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../main/java/it/unibo/the100dayswar/model/README.md"><img src="../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <a href="../main/java/it/unibo/the100dayswar/controller/README.md"><img src="../../docs/images/buttons/controller.svg" alt="Controller" width="160"></a>
  <br>
  <a href="../main/java/it/unibo/the100dayswar/view/README.md"><img src="../../docs/images/buttons/view.svg" alt="View" width="160"></a>
  <a href="../main/java/it/unibo/the100dayswar/commons/README.md"><img src="../../docs/images/buttons/commons.svg" alt="Commons" width="160"></a>
  <a href="../main/resources/README.md"><img src="../../docs/images/buttons/resources.svg" alt="Resources" width="160"></a>
  <a href="README.md"><img src="../../docs/images/buttons/test-current.svg" alt="Tests (this page)" width="160"></a>
</p>

# `test`

The training ground. About 150 automated tests check the rules, the bot, the saved matches, the orders of the player and what the screens show, without opening a window.

## <img src="../../docs/images/icons/play.svg" alt="" width="32" align="absmiddle"> How to run them

```bash
# All the tests
./gradlew test

# Only one class
./gradlew test --tests '*BotTest'

# Tests and style checks: Checkstyle, PMD and SpotBugs
./gradlew check
```

The full report is written in `build/reports/tests/test/index.html`.

The tests use their own home folder, `build/test-home`, so they never touch a match you have really saved. The screens are drawn in memory, so the tests also run on a computer without a display.

## <img src="../../docs/images/icons/test.svg" alt="" width="32" align="absmiddle"> What is covered

| Area | Test classes | What they check |
|:--|:--|:--|
| [Controllers](../main/java/it/unibo/the100dayswar/controller/README.md) | [GameControllerImplTest](java/it/unibo/the100dayswar/controller/GameControllerImplTest.java), [MovementControllerImplTest](java/it/unibo/the100dayswar/controller/MovementControllerImplTest.java), [ShopControllerImplTest](java/it/unibo/the100dayswar/controller/ShopControllerImplTest.java), [MapControllerImplTest](java/it/unibo/the100dayswar/controller/MapControllerImplTest.java), [MainControllerImplTest](java/it/unibo/the100dayswar/controller/MainControllerImplTest.java) | You command only your units, a failed order does not end the turn, the shop explains what is missing, two matches do not share events |
| [View](../main/java/it/unibo/the100dayswar/view/README.md) | [ScreensTest](java/it/unibo/the100dayswar/view/ScreensTest.java), [ScreenPaneTest](java/it/unibo/the100dayswar/view/window/ScreenPaneTest.java), [MapViewTest](java/it/unibo/the100dayswar/view/map/MapViewTest.java), [MapSceneTest](java/it/unibo/the100dayswar/view/map/MapSceneTest.java), [NoticeViewTest](java/it/unibo/the100dayswar/view/notice/NoticeViewTest.java), [PixelPicturesTest](java/it/unibo/the100dayswar/view/style/PixelPicturesTest.java) | Every button does what it says, a click reaches the right cell, animations end, no picture is missing |
| [Model](../main/java/it/unibo/the100dayswar/model/README.md) | [ModelImplTest](java/it/unibo/the100dayswar/model/ModelImplTest.java), [ModelImplLoadTest](java/it/unibo/the100dayswar/model/ModelImplLoadTest.java) | Purchases, bonus cells and territory; a loaded match goes on as if it had never stopped |
| [Map](../main/java/it/unibo/the100dayswar/model/map/README.md) | [GameMapTest](java/it/unibo/the100dayswar/model/map/GameMapTest.java), [MapMangerTest](java/it/unibo/the100dayswar/model/map/MapMangerTest.java), [CellTest](java/it/unibo/the100dayswar/model/cell/CellTest.java), [BonusCellTest](java/it/unibo/the100dayswar/model/cell/BonusCellTest.java) | There is always a way between the spawns, cells have one owner, bonus cells pay once |
| [Soldiers](../main/java/it/unibo/the100dayswar/model/soldier/README.md) | [SoldierTest](java/it/unibo/the100dayswar/model/soldier/SoldierTest.java) | Health, upgrades and attacks |
| [Towers](../main/java/it/unibo/the100dayswar/model/tower/README.md) | [BasicTowerTest](java/it/unibo/the100dayswar/model/tower/BasicTowerTest.java), [AdvancedTowerTest](java/it/unibo/the100dayswar/model/tower/AdvancedTowerTest.java), [TowerFactoryTest](java/it/unibo/the100dayswar/model/tower/TowerFactoryTest.java) | Prices, health, damage and maximum level |
| [Combat](../main/java/it/unibo/the100dayswar/model/fight/README.md) | [BattleCommandTest](java/it/unibo/the100dayswar/model/fight/BattleCommandTest.java), [BattleSoldierSoldierTest](java/it/unibo/the100dayswar/model/fight/BattleSoldierSoldierTest.java), [DiceTest](java/it/unibo/the100dayswar/model/dice/DiceTest.java) | The three kinds of battle, and an honest die |
| [Turns](../main/java/it/unibo/the100dayswar/model/turn/README.md) | [GameTurnManagerTest](java/it/unibo/the100dayswar/model/turn/GameTurnManagerTest.java), [GameDayImplTest](java/it/unibo/the100dayswar/model/turn/GameDayImplTest.java) | Days, turns and daily coins |
| [Bot](../main/java/it/unibo/the100dayswar/model/bot/README.md) | [BotTest](java/it/unibo/the100dayswar/model/bot/BotTest.java), [BfsPathFinderTest](java/it/unibo/the100dayswar/model/pathfinder/BfsPathFinderTest.java) | The bot never closes its own road, and always takes the shortest one |
| [Economy](../main/java/it/unibo/the100dayswar/model/player/README.md) | [PlayerTest](java/it/unibo/the100dayswar/model/player/PlayerTest.java) | Coins, purchases and upgrades |
| [Saves](../main/java/it/unibo/the100dayswar/model/savedata/README.md) | [GameSaverTest](java/it/unibo/the100dayswar/model/savedata/GameSaverTest.java), [GameLoaderTest](java/it/unibo/the100dayswar/model/loaddata/GameLoaderTest.java), [GameDataTest](java/it/unibo/the100dayswar/model/savedata/GameDataTest.java) | Files written, read, missing and damaged |

## <img src="../../docs/images/icons/gear.svg" alt="" width="32" align="absmiddle"> On GitHub

The [workflow](../../.github/workflows/ci.yml) builds the game and runs all the tests at every push on `main` and for every pull request.

## <img src="../../docs/images/icons/brush.svg" alt="" width="32" align="absmiddle"> Adding a test

- Put it in the package of the class it checks, and call it like the class followed by `Test`.
- If you need a complete match, extend [AbstractGameTest](java/it/unibo/the100dayswar/model/savedata/AbstractGameTest.java): it prepares the players, the map and the turns.

<p align="center">
  <img src="../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../main/resources/README.md"><img src="../../docs/images/buttons/resources-previous.svg" alt="Previous page: Resources" width="160"></a>
  <a href="../../README.md"><img src="../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
</p>

<p align="center">
  <a href="../../README.md"><img src="../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
