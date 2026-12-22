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

## <img src="../../../../../../../docs/images/icons/window.svg" alt="" width="32" align="absmiddle"> One window, many screens

<p align="center">
  <img src="../../../../../../../docs/images/diagrams/windows.svg" alt="The screens of the game: the start menu, the match and the end of the war. The name of the player, the rules and the pause open over them" width="100%">
</p>

The game never opens a second window. [GameWindow](window/GameWindow.java) creates the only one and [ScreenPane](window/ScreenPane.java) fills it: it shows one screen at a time, and opens the panels over it. Under a panel the screen gets darker and ignores the mouse, and ESC closes the panel. The other views only know the interface [ScreenManager](window/ScreenManager.java).

## <img src="../../../../../../../docs/images/icons/map.svg" alt="" width="32" align="absmiddle"> The match

<p align="center">
  <img src="../../../../../../../docs/images/gameplay.png" alt="The match: the strip of the day over the map, then statistics, shop and orders on the right" width="100%">
</p>

| Area | Class | What it shows |
|:--|:--|:--|
| Over the map | [NoticeView](notice/NoticeView.java) | The day and how much of the war has passed. For three seconds, the dice of a fight or the shot of a tower |
| Map | [MapView](map/MapView.java) | The cells, the units and what the selected soldier can do. A click selects a cell |
| Top right | [StatisticsView](statistics/StatisticsView.java) | Soldiers, towers, coins and territory of both players |
| Shop | [ShopView](joystick/ShopView.java) | What you can buy, with its price |
| Orders | [MovementView](joystick/MovementView.java), [ControlView](joystick/ControlView.java) | The arrows, ATTACK and SKIP TURN |
| Bottom right | [MenuView](joystick/MenuView.java) | RULES, PAUSE and QUIT, which also stop the days |

[GameView](gameview/GameView.java) puts the areas together and gives the map all the space it can. What every button does is explained in the README of the [controllers](../controller/README.md).

### How to read the map

| On the map | What it means |
|:--|:--|
| Blue or red area | Your territory, or the one of the bot |
| Yellow corners | The selected cell |
| Dashed squares | Where the selected soldier can go |
| Red corners | The enemies it can attack |
| Golden squares over a unit | Its level, from one to three |
| Bar under a unit | Its health: green, then yellow, then red |

## <img src="../../../../../../../docs/images/icons/brush.svg" alt="" width="32" align="absmiddle"> The other screens

<table>
  <tr>
    <td align="center" width="50%"><img src="../../../../../../../docs/images/screens/start-menu.jpg" alt="Start menu: the logo of the game and the buttons START, RESUME, RULES and EXIT, in front of a castle"><br><b>Start menu</b><br><a href="startmenu/StartMenuView.java">StartMenuView</a></td>
    <td align="center" width="50%"><img src="../../../../../../../docs/images/screens/victory.jpg" alt="Victory: a golden castle, the final numbers of the two players and the button MAIN MENU"><br><b>Victory</b><br><a href="gameover/GameWinView.java">GameWinView</a></td>
  </tr>
  <tr>
    <td align="center"><img src="../../../../../../../docs/images/screens/username.jpg" alt="Panel that asks the name of the player, with a knight in the background"><br><b>Name of the player</b><br><a href="startmenu/NameWindow.java">NameWindow</a></td>
    <td align="center"><img src="../../../../../../../docs/images/screens/pause.jpg" alt="Pause menu with the buttons RESUME, MENU and EXIT inside a dungeon, over the match"><br><b>Pause</b><br><a href="pausemenu/PauseMenu.java">PauseMenu</a></td>
  </tr>
  <tr>
    <td align="center"><img src="../../../../../../../docs/images/screens/rules.jpg" alt="Rules of the game written on a parchment"><br><b>Rules</b><br><a href="rules/RulesViewer.java">RulesViewer</a></td>
    <td align="center"><img src="../../../../../../../docs/images/screens/defeat.jpg" alt="Defeat: a castle in ruins, the final numbers of the two players and the button MAIN MENU"><br><b>Defeat</b><br><a href="gameover/GameLoseView.java">GameLoseView</a></td>
  </tr>
</table>

## <img src="../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Package | Classes | Role |
|:--|:--|:--|
| [`window`](window) | [GameWindow](window/GameWindow.java), [ScreenManager](window/ScreenManager.java), [ScreenPane](window/ScreenPane.java), [PixelDialog](window/PixelDialog.java) | The window, its screens, its panels and the short questions |
| [`startmenu`](startmenu) | [StartMenuView](startmenu/StartMenuView.java), [NameWindow](startmenu/NameWindow.java), [NoOldGameFoundWindow](startmenu/NoOldGameFoundWindow.java) | From the first click to the beginning of the match |
| [`gameview`](gameview) | [GameView](gameview/GameView.java), [CoinsView](gameview/CoinsView.java) | The screen of the match, and the coins that fly over it |
| [`notice`](notice) | [NoticeView](notice/NoticeView.java) | The strip with the day, the dice and the shots |
| [`map`](map) | [MapView](map/MapView.java), [MapScene](map/MapScene.java), [MapPainter](map/MapPainter.java), [GroundPainter](map/GroundPainter.java), [CellView](map/CellView.java), [UnitView](map/UnitView.java), [Terrain](map/Terrain.java) | The map: what is on it, how it moves and how it is drawn |
| [`statistics`](statistics) | [StatisticsView](statistics/StatisticsView.java) | The numbers of the two players |
| [`joystick`](joystick) | [JoystickView](joystick/JoystickView.java), [MovementView](joystick/MovementView.java), [ShopView](joystick/ShopView.java), [ControlView](joystick/ControlView.java), [MenuView](joystick/MenuView.java) | The buttons of the match |
| [`pausemenu`](pausemenu) | [PauseMenu](pausemenu/PauseMenu.java), [SaveWindow](pausemenu/SaveWindow.java) | Pause and the question about saving |
| [`rules`](rules) | [RulesViewer](rules/RulesViewer.java), [RulesStyle](rules/RulesStyle.java) | The manual, and the look of its titles and lists |
| [`gameover`](gameover) | [AbstractGameOverView](gameover/AbstractGameOverView.java), [GameWinView](gameover/GameWinView.java), [GameLoseView](gameover/GameLoseView.java) | The end of the war |
| [`quit`](quit) | [ExitWindow](quit/ExitWindow.java), [ExitWindowFromPauseMenu](quit/ExitWindowFromPauseMenu.java) | "Are you sure?" |
| [`backgroundpanel`](backgroundpanel) | [BackgroundPanel](backgroundpanel/BackgroundPanel.java), [FramedPanel](backgroundpanel/FramedPanel.java) | Panels with a picture behind them |
| [`style`](style) | [PixelStyle](style/PixelStyle.java), [Side](style/Side.java), [PixelPainter](style/PixelPainter.java), [PixelPictures](style/PixelPictures.java), [PixelButton](style/PixelButton.java), [PixelPanel](style/PixelPanel.java), [PixelScrollBar](style/PixelScrollBar.java), [FrameTimer](style/FrameTimer.java) | What the screens share: colours, font, parchment, wooden buttons, pictures and the rhythm of the animations |

## <img src="../../../../../../../docs/images/icons/bell.svg" alt="" width="32" align="absmiddle"> How the screen stays up to date

The views of the match subscribe to the [event bus](../controller/README.md). At every [GameUpdateEvent](../controller/events/GameUpdateEvent.java) they ask the controllers for the new situation and repaint themselves, always on the Swing thread. No view polls the model.

The model changes in one instant, the map shows it a little at a time. [MapScene](map/MapScene.java) compares the new situation with the previous one and finds who has moved, who has been hit, who is gone and which cells have a new owner. Then [MapPainter](map/MapPainter.java) draws one frame after another, until everything is still.

The pictures of the units are chosen by the [map controller](../controller/mapcontroller/impl/MapControllerImpl.java) and live in the [resources](../../../../../resources/README.md).

Covered by [ScreensTest](../../../../../../test/java/it/unibo/the100dayswar/view/ScreensTest.java), [ScreenPaneTest](../../../../../../test/java/it/unibo/the100dayswar/view/window/ScreenPaneTest.java), [MapViewTest](../../../../../../test/java/it/unibo/the100dayswar/view/map/MapViewTest.java), [MapSceneTest](../../../../../../test/java/it/unibo/the100dayswar/view/map/MapSceneTest.java), [NoticeViewTest](../../../../../../test/java/it/unibo/the100dayswar/view/notice/NoticeViewTest.java) and [PixelPicturesTest](../../../../../../test/java/it/unibo/the100dayswar/view/style/PixelPicturesTest.java).

> **To change the look:** colours and font are in [PixelStyle](style/PixelStyle.java), the colours of the two players in [Side](style/Side.java), the length of the animations in the constants of [MapScene](map/MapScene.java).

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
