<p align="center">
  <img src="../../../../../../../docs/images/banners/controller.svg" alt="Controller: every click becomes an order" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../model/README.md"><img src="../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <a href="README.md"><img src="../../../../../../../docs/images/buttons/controller-current.svg" alt="Controller (this page)" width="160"></a>
  <br>
  <a href="../view/README.md"><img src="../../../../../../../docs/images/buttons/view.svg" alt="View" width="160"></a>
  <a href="../commons/README.md"><img src="../../../../../../../docs/images/buttons/commons.svg" alt="Commons" width="160"></a>
  <a href="../../../../../resources/README.md"><img src="../../../../../../../docs/images/buttons/resources.svg" alt="Resources" width="160"></a>
  <a href="../../../../../../test/README.md"><img src="../../../../../../../docs/images/buttons/test.svg" alt="Tests" width="160"></a>
</p>

# `controller`

The officers of the army. They receive the clicks of the [view](../view/README.md), give orders to the [model](../model/README.md) and announce what happened. They do not decide the rules, and they do not draw anything.

## <img src="../../../../../../../docs/images/icons/controller.svg" alt="" width="32" align="absmiddle"> The controllers

| Controller | What it does |
|:--|:--|
| [MainController](maincontroller/api/MainController.java) → [MainControllerImpl](maincontroller/impl/MainControllerImpl.java) | Creates the other controllers, holds the current match, starts, saves and loads matches |
| [MapController](mapcontroller/api/MapController.java) → [MapControllerImpl](mapcontroller/impl/MapControllerImpl.java) | Remembers the selected cell, describes every cell to the view and knows where the selected soldier can go and whom it can attack |
| [MovementController](movementcontroller/api/MovementController.java) → [MovementControllerImpl](movementcontroller/impl/MovementControllerImpl.java) | Moves the selected soldier |
| [ShopController](shopcontroller/api/ShopController.java) → [ShopControllerImpl](shopcontroller/impl/ShopControllerImpl.java) | Buys soldiers and towers, upgrades the selected unit and says why something cannot be bought |
| [GameController](gamecontroller/api/GameController.java) → [GameControllerImpl](gamecontroller/impl/GameControllerImpl.java) | Attacks, passes the turn, checks whether the war is over |
| [StatisticController](statisticscontoller/api/StatisticController.java) → [StatisticControllerImpl](statisticscontoller/impl/StatisticControllerImpl.java) | Gives the numbers to the statistics panel |

The view knows only the main controller, and asks it for the others.

## <img src="../../../../../../../docs/images/icons/boots.svg" alt="" width="32" align="absmiddle"> From the button to the model

| Button | Method | What it needs |
|:--|:--|:--|
| The four arrows | `moveUp()`, `moveDown()`, `moveLeft()`, `moveRight()` | One of your soldiers selected |
| SOLDIER | `buySoldier()` | 100 coins and your spawn free |
| BASIC TOWER, ADV. TOWER | `buyBasicTower()`, `buyAdvancedTower()` | A free cell selected and enough coins |
| UPGRADE | `upgradeUnit()` | One of your units selected and enough coins |
| ATTACK | `attack()` | One of your soldiers selected, next to an enemy |
| SKIP TURN | `skip()` | Nothing |

When something is missing the button is grey, and its tooltip shows the reason, such as the message of the [ShopStatus](shopcontroller/api/ShopStatus.java). An order that cannot be carried out anyway leaves the match as it was, and your turn does not end.

## <img src="../../../../../../../docs/images/icons/bell.svg" alt="" width="32" align="absmiddle"> The event bus

[EventBus](events/EventBus.java) is a small wrapper around an RxJava subject. Who publishes an event does not know who is listening:

```java
mainController.getEventBus().on(GameUpdateEvent.class)
        .subscribe(event -> SwingUtilities.invokeLater(this::repaint));
```

| Event | When it is published | Who listens |
|:--|:--|:--|
| [GameUpdateEvent](events/GameUpdateEvent.java) | After every click, every turn and every day | [Map](../view/map/MapView.java), [statistics](../view/statistics/StatisticsView.java), [strip of the day](../view/notice/NoticeView.java) and [buttons](../view/joystick/JoystickView.java) |
| [BattleResultEvent](events/BattleResultEvent.java) | Two soldiers have fought | [Strip of the day](../view/notice/NoticeView.java), which rolls the dice and shows the result for three seconds |
| [TowerShotEvent](events/TowerShotEvent.java) | A tower has hit a soldier | [Map](../view/map/MapView.java), which shows the shot and the damage |
| [GameOverEvent](events/GameOverEvent.java) | Somebody has won | [Screen of the match](../view/gameview/GameView.java), which waits for the last move and then shows the end of the war |

This is what happens when a day passes and nobody has touched a button:

```mermaid
sequenceDiagram
    participant Timer
    participant Turns as GameTurnManager
    participant Main as MainController
    participant Bus as EventBus
    participant Views
    Timer->>Turns: onDayPassed()
    Turns->>Main: update callback
    Main->>Main: updateAllStatistics()
    Main->>Bus: publish(GameUpdateEvent)
    Bus->>Views: repaint
    Main->>Main: checkGameOver()
```

Every match has its own event bus, so the screens of a finished match no longer react to the new one.

## <img src="../../../../../../../docs/images/icons/turn.svg" alt="" width="32" align="absmiddle"> Threads

- The days pass on the thread of a timer. The callback goes back to the Swing thread with `invokeLater` before touching the views.
- Saving and loading run in the background and return a `CompletableFuture<Boolean>`, which says whether everything went well.

Covered by [GameControllerImplTest](../../../../../../test/java/it/unibo/the100dayswar/controller/GameControllerImplTest.java), [MainControllerImplTest](../../../../../../test/java/it/unibo/the100dayswar/controller/MainControllerImplTest.java), [MapControllerImplTest](../../../../../../test/java/it/unibo/the100dayswar/controller/MapControllerImplTest.java), [MovementControllerImplTest](../../../../../../test/java/it/unibo/the100dayswar/controller/MovementControllerImplTest.java) and [ShopControllerImplTest](../../../../../../test/java/it/unibo/the100dayswar/controller/ShopControllerImplTest.java).

<p align="center">
  <img src="../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../model/savedata/README.md"><img src="../../../../../../../docs/images/buttons/savedata-previous.svg" alt="Previous page: Saves" width="160"></a>
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../view/README.md"><img src="../../../../../../../docs/images/buttons/view-next.svg" alt="Next page: View" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
