<p align="center">
  <img src="../../../../../../docs/images/banners/source.svg" alt="Source: model, view and controller" width="100%">
</p>

<p align="center">
  <a href="../../../../../../README.md"><img src="../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="README.md"><img src="../../../../../../docs/images/buttons/source-current.svg" alt="Source (this page)" width="160"></a>
  <a href="model/README.md"><img src="../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <a href="controller/README.md"><img src="../../../../../../docs/images/buttons/controller.svg" alt="Controller" width="160"></a>
  <br>
  <a href="view/README.md"><img src="../../../../../../docs/images/buttons/view.svg" alt="View" width="160"></a>
  <a href="commons/README.md"><img src="../../../../../../docs/images/buttons/commons.svg" alt="Commons" width="160"></a>
  <a href="../../../../resources/README.md"><img src="../../../../../../docs/images/buttons/resources.svg" alt="Resources" width="160"></a>
  <a href="../../../../../test/README.md"><img src="../../../../../../docs/images/buttons/test.svg" alt="Tests" width="160"></a>
</p>

# `the100dayswar`

The root package, `it.unibo.the100dayswar`: all the code of the game lives here. [The100DaysWar](application/The100DaysWar.java) is the entry point: its `main` creates the main controller, which opens the window with the start menu.

## <img src="../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Packages

| Package | Role | Imports from |
|:--|:--|:--|
| [`application`](application/The100DaysWar.java) | Starts the game | `controller` |
| [`model`](model/README.md) | The rules and the state of a match | `commons` |
| [`controller`](controller/README.md) | Turns clicks into orders for the model and announces what happened | `model`, `view`, `commons` |
| [`view`](view/README.md) | The window of the game, with its screens and panels | `controller`, `model`, `commons` |
| [`commons`](commons/README.md) | The observer pattern and a few utilities | — |

The model never imports the view or the controller. This is why a whole match can be played without opening a window, as the [tests](../../../../../test/README.md) do.

## <img src="../../../../../../docs/images/icons/gear.svg" alt="" width="32" align="absmiddle"> The life of a click

<p align="center">
  <img src="../../../../../../docs/images/diagrams/click.svg" alt="The life of a click: a button is pressed, the movement controller reacts, the soldier moves, the towers fire and the bot replies, the event bus rings and the views are repainted" width="100%">
</p>

What happens when you press UP with a soldier selected:

1. **View.** [MovementView](view/joystick/MovementView.java) calls `moveUp()` on the [movement controller](controller/movementcontroller/impl/MovementControllerImpl.java).
2. **Controller.** It adds the [direction](commons/utilities/impl/Direction.java) to the position of the soldier and asks the player to move it.
3. **Model.** The [movement command](model/playeraction/impl/MovementUnitCommand.java) checks that the soldier belongs to the player. The [map manager](model/map/impl/MapManagerImpl.java) moves it, gives the cell to its new owner and pays the bonus, if there is one.
4. **Turn.** The [turn manager](model/turn/impl/GameTurnManagerImpl.java) switches side: the towers of the bot fire, the bot plays, your towers fire.
5. **Event.** The [main controller](controller/maincontroller/impl/MainControllerImpl.java) updates the statistics and publishes a [GameUpdateEvent](controller/events/GameUpdateEvent.java).
6. **View.** [Map](view/map/MapView.java) and [statistics](view/statistics/StatisticsView.java) are repainted, and the units walk to their new cells. If the war is over, the last screen appears.

## <img src="../../../../../../docs/images/icons/puzzle.svg" alt="" width="32" align="absmiddle"> Design patterns

| Pattern | Where | Why |
|:--|:--|:--|
| Model-View-Controller | The three main packages | Rules, screens and orders can change independently |
| Observer | [Observable](commons/patterns/Observable.java), [Observer](commons/patterns/Observer.java) | Units tell the map what happens to them, days and bonus cells pay the players |
| Publish/subscribe | [EventBus](controller/events/EventBus.java) | An event is announced without knowing which views are listening |
| Builder | [GameMapBuilder](model/map/api/GameMapBuilder.java) | A map is built one step at a time |
| Factory | [UnitFactory](model/unit/api/UnitFactory.java), [TowerFactory](model/tower/api/TowerFactory.java), [BattleFactory](model/fight/impl/BattleFactory.java) | Who needs a unit or a battle does not choose its class |
| Command | [GenericPlayerCommand](model/playeraction/api/GenericPlayerCommand.java), [BattleCommand](model/fight/api/BattleCommand.java) | Buying, upgrading, moving and fighting have their own class and their own checks |
| Strategy | [BotStrategy](model/bot/api/BotStrategy.java) | The bot can learn to think in another way without changing the bot |

## <img src="../../../../../../docs/images/icons/brush.svg" alt="" width="32" align="absmiddle"> Conventions

- Almost every package is split in `api`, with the interfaces, and `impl`, with the classes that implement them.
- Classes and methods are documented with Javadoc.
- `./gradlew check` runs the tests and the style checks: Checkstyle, PMD and SpotBugs.

<p align="center">
  <img src="../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../../../../../../README.md"><img src="../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="model/README.md"><img src="../../../../../../docs/images/buttons/model-next.svg" alt="Next page: Model" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../README.md"><img src="../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
