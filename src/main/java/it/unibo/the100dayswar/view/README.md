<p align="center">
  <img src="../../../../../../../docs/images/banners/view.svg" alt="View: everything the player sees" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../model/README.md"><img src="../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <a href="../controller/README.md"><img src="../../../../../../../docs/images/buttons/controller.svg" alt="Controller" width="160"></a>
  <br>
  <a href="README.md"><img src="../../../../../../../docs/images/buttons/view-current.svg" alt="View (this page)" width="160"></a>
  <a href="../commons/README.md"><img src="../../../../../../../docs/images/buttons/commons.svg" alt="Commons" width="160"></a>
  <a href="../../../../../resources/README.md"><img src="../../../../../../../docs/images/buttons/resources.svg" alt="Resources" width="160"></a>
  <a href="../../../../../../test/README.md"><img src="../../../../../../../docs/images/buttons/test.svg" alt="Tests" width="160"></a>
</p>

# `view`

Everything the player sees, built with Swing. The view shows the match and reports the clicks to the [controllers](../controller/README.md): it never changes the match by itself.

## <img src="../../../../../../../docs/images/icons/window.svg" alt="" width="32" align="absmiddle"> The windows of the game

<p align="center">
  <img src="../../../../../../../docs/images/diagrams/windows.svg" alt="The windows of the game: from the start menu to the username and to the rules, from the game to the pause menu and to the end of the match" width="100%">
</p>

## <img src="../../../../../../../docs/images/icons/map.svg" alt="" width="32" align="absmiddle"> The game window

<p align="center">
  <img src="../../../../../../../docs/images/gameplay.png" alt="The game window: the map on the left, statistics and buttons on the right" width="100%">
</p>

| Area | Class | What it shows |
|:--|:--|:--|
| Left | [MapView](map/MapView.java) | The map. A click selects a cell, and a message shows the result of the fights |
| Top right | [StatisticsView](statistics/StatisticsView.java) | The day, then soldiers, towers, territory and coins of both players |
| Bottom right | [JoystickView](joystick/JoystickView.java) | Three groups of buttons: [Movement](joystick/MovementView.java), [Shop](joystick/ShopView.java) and [Control](joystick/ControlView.java) |

The three areas are put together by [GameView](gameview/GameView.java). What every button does is explained in the README of the [controllers](../controller/README.md).

## <img src="../../../../../../../docs/images/icons/brush.svg" alt="" width="32" align="absmiddle"> The other windows

<table>
  <tr>
    <td align="center" width="50%"><img src="../../../../../../../docs/images/screens/start-menu.jpg" alt="Start menu with the buttons START, RESUME, RULES and EXIT over a castle"><br><b>Start menu</b><br><a href="startmenu/StartMenuView.java">StartMenuView</a></td>
    <td align="center" width="50%"><img src="../../../../../../../docs/images/screens/victory.jpg" alt="Victory: a golden castle and the button Return to Main Menu"><br><b>Victory</b><br><a href="gameover/GameWinView.java">GameWinView</a></td>
  </tr>
  <tr>
    <td align="center"><img src="../../../../../../../docs/images/screens/username.jpg" alt="Window that asks the name of the player, with a knight in the background"><br><b>Name of the player</b><br><a href="startmenu/NameWindow.java">NameWindow</a></td>
    <td align="center"><img src="../../../../../../../docs/images/screens/pause.jpg" alt="Pause menu with the buttons RESUME, MENU and EXIT inside a dungeon"><br><b>Pause</b><br><a href="pausemenu/PauseMenu.java">PauseMenu</a></td>
  </tr>
  <tr>
    <td align="center"><img src="../../../../../../../docs/images/screens/rules.jpg" alt="Rules of the game over a dark parchment"><br><b>Rules</b><br><a href="rules/RulesViewer.java">RulesViewer</a></td>
    <td align="center"><img src="../../../../../../../docs/images/screens/defeat.jpg" alt="Defeat: a dark castle in ruins and the button Return to Main Menu"><br><b>Defeat</b><br><a href="gameover/GameLoseView.java">GameLoseView</a></td>
  </tr>
</table>

## <img src="../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Package | Classes | Role |
|:--|:--|:--|
| [`startmenu`](startmenu) | [StartMenuView](startmenu/StartMenuView.java), [NameWindow](startmenu/NameWindow.java), [NoOldGameFoundWindow](startmenu/NoOldGameFoundWindow.java) | From the first click to the beginning of the match |
| [`gameview`](gameview) | [GameView](gameview/GameView.java) | The main window |
| [`map`](map) | [MapView](map/MapView.java), [CellView](map/CellView.java) | The map, one picture for each cell |
| [`statistics`](statistics) | [StatisticsView](statistics/StatisticsView.java) | The numbers of the two players |
| [`joystick`](joystick) | [JoystickView](joystick/JoystickView.java), [MovementView](joystick/MovementView.java), [ShopView](joystick/ShopView.java), [ControlView](joystick/ControlView.java), [ButtonFactory](joystick/ButtonFactory.java) | The buttons and the way they look |
| [`pausemenu`](pausemenu) | [PauseMenu](pausemenu/PauseMenu.java), [SaveWindow](pausemenu/SaveWindow.java) | Pause and the question about saving |
| [`rules`](rules) | [RulesViewer](rules/RulesViewer.java) | The manual, whose text grows with the window |
| [`gameover`](gameover) | [AbstractGameOverView](gameover/AbstractGameOverView.java), [GameWinView](gameover/GameWinView.java), [GameLoseView](gameover/GameLoseView.java) | The end of the war |
| [`quit`](quit) | [ExitWindow](quit/ExitWindow.java), [ExitWindowFromPauseMenu](quit/ExitWindowFromPauseMenu.java) | "Are you sure?" |
| [`backgroundpanel`](backgroundpanel) | [BackgroundPanel](backgroundpanel/BackgroundPanel.java) | A panel with a picture behind it |

## <img src="../../../../../../../docs/images/icons/bell.svg" alt="" width="32" align="absmiddle"> How the screen stays up to date

Map and statistics subscribe to the [event bus](../controller/README.md). At every [GameUpdateEvent](../controller/events/GameUpdateEvent.java) they ask the controllers for the new situation and repaint themselves, always on the Swing thread. No window polls the model.

The pictures of the units are chosen by the [map controller](../controller/mapcontroller/impl/MapControllerImpl.java) and live in the [resources](../../../../../resources/README.md).

<p align="center">
  <img src="../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../controller/README.md"><img src="../../../../../../../docs/images/buttons/controller-previous.svg" alt="Previous page: Controller" width="160"></a>
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../commons/README.md"><img src="../../../../../../../docs/images/buttons/commons-next.svg" alt="Next page: Commons" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
