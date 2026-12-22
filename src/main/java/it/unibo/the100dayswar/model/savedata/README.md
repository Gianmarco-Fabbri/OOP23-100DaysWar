<p align="center">
  <img src="../../../../../../../../docs/images/banners/savedata.svg" alt="Saves: the war can wait until tomorrow" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../README.md"><img src="../../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <br>
  <a href="../map/README.md"><img src="../../../../../../../../docs/images/buttons/map.svg" alt="Map" width="160"></a>
  <a href="../soldier/README.md"><img src="../../../../../../../../docs/images/buttons/soldier.svg" alt="Soldiers" width="160"></a>
  <a href="../tower/README.md"><img src="../../../../../../../../docs/images/buttons/tower.svg" alt="Towers" width="160"></a>
  <a href="../fight/README.md"><img src="../../../../../../../../docs/images/buttons/fight.svg" alt="Combat" width="160"></a>
  <br>
  <a href="../turn/README.md"><img src="../../../../../../../../docs/images/buttons/turn.svg" alt="Turns" width="160"></a>
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot.svg" alt="Bot" width="160"></a>
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player.svg" alt="Economy" width="160"></a>
  <a href="README.md"><img src="../../../../../../../../docs/images/buttons/savedata-current.svg" alt="Saves (this page)" width="160"></a>
</p>

# `savedata`, `loaddata` and `gamedata`

A match can be stopped and continued later. These three packages write it to a file and read it back.

## <img src="../../../../../../../../docs/images/icons/savedata.svg" alt="" width="32" align="absmiddle"> How it works

<p align="center">
  <img src="../../../../../../../../docs/images/diagrams/save.svg" alt="From the pause to the chest: saving writes the players, the map and the turns in one file, loading reads them back and builds again what was left out" width="100%">
</p>

| | Saving | Loading |
|:--|:--|:--|
| **From** | The pause menu, when you go back to the main menu or leave the game | The RESUME button of the start menu |
| **Class** | [GameSaverImpl](impl/GameSaverImpl.java) | [GameLoaderImpl](../loaddata/impl/GameLoaderImpl.java) |
| **File** | `saved_game.ser` in your home folder | The same file |
| **If it goes wrong** | A message, and the pause menu stays open | A message, and the start menu stays open |

There is one saved match at a time: a new one replaces the previous one. The pause menu asks whether to save before leaving: with NO nothing is written, and the match saved before stays where it is. The QUIT button of the match closes the game without saving.

## <img src="../../../../../../../../docs/images/icons/resources.svg" alt="" width="32" align="absmiddle"> What is inside

[GameDataImpl](../gamedata/impl/GameDataImpl.java) holds everything needed to continue the match, written with the standard Java serialization:

| Saved | Built again after loading |
|:--|:--|
| Both players, with their units and their coins | The timer of the days |
| The map, with the territory and the bonus cells still to be found | The callbacks towards the controller |
| The current day and the current turn | The statistics |

The four parts are saved together because they know each other: the units on the map are the same objects owned by the players, and they have to be the same after loading too.

The work is done in the background with a `CompletableFuture`, so the game never freezes while the file is written or read.

## <img src="../../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Class | Role |
|:--|:--|
| [GameData](../gamedata/api/GameData.java) → [GameDataImpl](../gamedata/impl/GameDataImpl.java) | The content of a saved match |
| [GameSaver](api/GameSaver.java) → [GameSaverImpl](impl/GameSaverImpl.java) | Writes it, in the default file or in another one |
| [GameLoader](../loaddata/api/GameLoader.java) → [GameLoaderImpl](../loaddata/impl/GameLoaderImpl.java) | Reads it. A missing or damaged file gives an empty `Optional` |

Covered by [GameSaverTest](../../../../../../../test/java/it/unibo/the100dayswar/model/savedata/GameSaverTest.java), [GameLoaderTest](../../../../../../../test/java/it/unibo/the100dayswar/model/loaddata/GameLoaderTest.java), [GameDataTest](../../../../../../../test/java/it/unibo/the100dayswar/model/savedata/GameDataTest.java) and [ModelImplLoadTest](../../../../../../../test/java/it/unibo/the100dayswar/model/ModelImplLoadTest.java).

> **When you add a field** to a class that is saved, remember that the matches saved before do not contain it. If it cannot be serialized, mark it `transient` and build it again after loading.

<p align="center">
  <img src="../../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player-previous.svg" alt="Previous page: Economy" width="160"></a>
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../controller/README.md"><img src="../../../../../../../../docs/images/buttons/controller-next.svg" alt="Next page: Controller" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
