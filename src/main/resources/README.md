<p align="center">
  <img src="../../../docs/images/banners/resources.svg" alt="Resources: pictures, font and rules of the game" width="100%">
</p>

<p align="center">
  <a href="../../../README.md"><img src="../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../java/it/unibo/the100dayswar/README.md"><img src="../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../java/it/unibo/the100dayswar/model/README.md"><img src="../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <a href="../java/it/unibo/the100dayswar/controller/README.md"><img src="../../../docs/images/buttons/controller.svg" alt="Controller" width="160"></a>
  <br>
  <a href="../java/it/unibo/the100dayswar/view/README.md"><img src="../../../docs/images/buttons/view.svg" alt="View" width="160"></a>
  <a href="../java/it/unibo/the100dayswar/commons/README.md"><img src="../../../docs/images/buttons/commons.svg" alt="Commons" width="160"></a>
  <a href="README.md"><img src="../../../docs/images/buttons/resources-current.svg" alt="Resources (this page)" width="160"></a>
  <a href="../../test/README.md"><img src="../../../docs/images/buttons/test.svg" alt="Tests" width="160"></a>
</p>

# `resources`

The chest of the project: the pictures, the font and the rules loaded by the game.

## <img src="../../../docs/images/icons/resources.svg" alt="" width="32" align="absmiddle"> What is inside

| Folder | Content | Used by |
|:--|:--|:--|
| [`units/soldier`](units/soldier) | Soldiers of the player and of the bot, one picture for each level | [MapControllerImpl](../java/it/unibo/the100dayswar/controller/mapcontroller/impl/MapControllerImpl.java) |
| [`units/towers`](units/towers) | Basic and advanced towers of the player and of the bot, one picture for each level | [MapControllerImpl](../java/it/unibo/the100dayswar/controller/mapcontroller/impl/MapControllerImpl.java) |
| [`map`](map) | The grass, the spawns of the two players and the obstacle | [GroundPainter](../java/it/unibo/the100dayswar/view/map/GroundPainter.java), [Terrain](../java/it/unibo/the100dayswar/view/map/Terrain.java) |
| [`icons`](icons) | The small icons of panels and buttons, the faces of the dice, the sword used as pointer and the icon of the window | [PixelPictures](../java/it/unibo/the100dayswar/view/style/PixelPictures.java), [MapView](../java/it/unibo/the100dayswar/view/map/MapView.java), [GameWindow](../java/it/unibo/the100dayswar/view/window/GameWindow.java) |
| [`startmenu`](startmenu) | The logo and the castle of the start menu, the knight, the stone wall behind the match and the landscape behind the last question | [StartMenuView](../java/it/unibo/the100dayswar/view/startmenu/StartMenuView.java), [NameWindow](../java/it/unibo/the100dayswar/view/startmenu/NameWindow.java), [GameView](../java/it/unibo/the100dayswar/view/gameview/GameView.java), [ExitWindow](../java/it/unibo/the100dayswar/view/quit/ExitWindow.java) |
| [`pausemenu`](pausemenu), [`gameover`](gameover) | Backgrounds of the pause and of the end of the match | [PauseMenu](../java/it/unibo/the100dayswar/view/pausemenu/PauseMenu.java), [GameWinView](../java/it/unibo/the100dayswar/view/gameover/GameWinView.java), [GameLoseView](../java/it/unibo/the100dayswar/view/gameover/GameLoseView.java) |
| [`rules`](rules) | The text of the rules and its background | [RulesViewer](../java/it/unibo/the100dayswar/view/rules/RulesViewer.java) |
| [`fonts`](fonts) | [Press Start 2P](https://fonts.google.com/specimen/Press+Start+2P), released under the SIL Open Font License | [LoadPixelFont](../java/it/unibo/the100dayswar/commons/utilities/impl/LoadPixelFont.java) |
| [`dice`](dice), [`gameview`](gameview), [`joystick`](joystick), [`statistic`](statistic) | Pictures of earlier versions, not used by the game at the moment | — |

## <img src="../../../docs/images/icons/soldier.svg" alt="" width="32" align="absmiddle"> The army

<table>
  <thead>
    <tr>
      <th align="left"></th>
      <th align="center">&nbsp;&nbsp;Level&nbsp;1&nbsp;&nbsp;</th>
      <th align="center">&nbsp;&nbsp;Level&nbsp;2&nbsp;&nbsp;</th>
      <th align="center">&nbsp;&nbsp;Level&nbsp;3&nbsp;&nbsp;</th>
      <th align="left">File</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>Soldier</td>
      <td align="center" width="100"><img src="../../../docs/images/units/soldier1.svg" alt="Soldier, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/soldier2.svg" alt="Soldier, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/soldier3.svg" alt="Soldier, level 3" width="72"></td>
      <td><code>soldier1.png</code> … <code>soldier3.png</code></td>
    </tr>
    <tr>
      <td>Bot soldier</td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy1.svg" alt="Bot soldier, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy2.svg" alt="Bot soldier, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy3.svg" alt="Bot soldier, level 3" width="72"></td>
      <td><code>enemy1.png</code> … <code>enemy3.png</code></td>
    </tr>
    <tr>
      <td>Basic tower</td>
      <td align="center" width="100"><img src="../../../docs/images/units/human_basic1.svg" alt="Basic tower, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/human_basic2.svg" alt="Basic tower, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/human_basic3.svg" alt="Basic tower, level 3" width="72"></td>
      <td><code>human_basic1.png</code> …</td>
    </tr>
    <tr>
      <td>Advanced tower</td>
      <td align="center" width="100"><img src="../../../docs/images/units/human_advanced1.svg" alt="Advanced tower, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/human_advanced2.svg" alt="Advanced tower, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/human_advanced3.svg" alt="Advanced tower, level 3" width="72"></td>
      <td><code>human_advanced1.png</code> …</td>
    </tr>
    <tr>
      <td>Bot basic tower</td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy_basic1.svg" alt="Bot basic tower, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy_basic2.svg" alt="Bot basic tower, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy_basic3.svg" alt="Bot basic tower, level 3" width="72"></td>
      <td><code>enemy_basic1.png</code> …</td>
    </tr>
    <tr>
      <td>Bot advanced tower</td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy_advanced1.svg" alt="Bot advanced tower, level 1" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy_advanced2.svg" alt="Bot advanced tower, level 2" width="72"></td>
      <td align="center" width="100"><img src="../../../docs/images/units/enemy_advanced3.svg" alt="Bot advanced tower, level 3" width="72"></td>
      <td><code>enemy_advanced1.png</code> …</td>
    </tr>
  </tbody>
</table>

## <img src="../../../docs/images/icons/brush.svg" alt="" width="32" align="absmiddle"> How to change something

- **A picture.** Replace the file and keep its name and format. The pictures of the units are square PNG files of 500 × 500 pixels with a transparent background; the game reduces them to the size of the cells, which depends on the window.
- **An icon.** The icons are PNG files of 16 × 16 pixels with a transparent background, usually shown at twice their size. Only the pointer and the icon of the window are larger.
- **A new level.** The name of the picture is built from the type of the unit and its level, so a unit of level 4 looks for `soldier4.png`, `human_basic4.png` and so on.
- **The rules.** Edit [`rules/rules.txt`](rules/rules.txt). A line that starts at the margin is a title; among the others, the ones that start with a number are subtitles and the ones that start with `•` are the elements of a list.

Mind upper and lower case in the names: inside the JAR `Map.png` and `map.png` are two different files.

This README stays in the repository: the build leaves it out of the JAR.

<p align="center">
  <img src="../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../java/it/unibo/the100dayswar/commons/README.md"><img src="../../../docs/images/buttons/commons-previous.svg" alt="Previous page: Commons" width="160"></a>
  <a href="../../../README.md"><img src="../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../test/README.md"><img src="../../../docs/images/buttons/test-next.svg" alt="Next page: Tests" width="160"></a>
</p>

<p align="center">
  <a href="../../../README.md"><img src="../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
