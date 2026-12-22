<p align="center">
  <img src="../../../../../../../../docs/images/banners/turn.svg" alt="Turns: 100 days, four seconds each" width="100%">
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
  <a href="README.md"><img src="../../../../../../../../docs/images/buttons/turn-current.svg" alt="Turns (this page)" width="160"></a>
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot.svg" alt="Bot" width="160"></a>
  <a href="../player/README.md"><img src="../../../../../../../../docs/images/buttons/player.svg" alt="Economy" width="160"></a>
  <a href="../savedata/README.md"><img src="../../../../../../../../docs/images/buttons/savedata.svg" alt="Saves" width="160"></a>
</p>

# `turn`

Two clocks run in the game. **Days** pass on their own, one every four seconds. **Turns** pass when somebody acts.

## <img src="../../../../../../../../docs/images/icons/turn.svg" alt="" width="32" align="absmiddle"> What happens in a turn

<p align="center">
  <img src="../../../../../../../../docs/images/diagrams/turn.svg" alt="What happens in a turn: your action, the bot towers fire, the bot moves, your towers fire, the screen is updated, then it is your turn again" width="100%">
</p>

Buying, upgrading, moving and skipping end your turn. In [GameTurnManagerImpl](impl/GameTurnManagerImpl.java), `switchTurn()` does the rest: it gives the turn to the other side, makes its towers fire and, if it is the bot, lets it play and gives the turn back to you.

## <img src="../../../../../../../../docs/images/icons/flag.svg" alt="" width="32" align="absmiddle"> What happens in a day

<table>
  <thead>
    <tr>
      <th align="center"></th>
      <th align="left">Rule</th>
      <th align="left">Value</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center" width="60"><img src="../../../../../../../../docs/images/icons/turn.svg" alt="" width="32"></td>
      <td>Length of a day</td>
      <td>4 seconds</td>
    </tr>
    <tr>
      <td align="center" width="60"><img src="../../../../../../../../docs/images/icons/flag.svg" alt="" width="32"></td>
      <td>Length of the war</td>
      <td>100 days</td>
    </tr>
    <tr>
      <td align="center" width="60"><img src="../../../../../../../../docs/images/icons/player.svg" alt="" width="32"></td>
      <td>Coins for both players, every day</td>
      <td>50</td>
    </tr>
    <tr>
      <td align="center" width="60"><img src="../../../../../../../../docs/images/icons/bell.svg" alt="" width="32"></td>
      <td>Days without an action before the turn passes</td>
      <td>4</td>
    </tr>
  </tbody>
</table>

From the first day to the last there are 6 minutes and 36 seconds, without counting the pauses. The days stop while the pause menu, the rules or the question before leaving are open, and they start again when you go back to the game.

## <img src="../../../../../../../../docs/images/icons/source.svg" alt="" width="32" align="absmiddle"> Classes

| Class | Role |
|:--|:--|
| [GameTurnManager](api/GameTurnManager.java) → [GameTurnManagerImpl](impl/GameTurnManagerImpl.java) | Whose turn it is, the timer of the days, the shots of the towers |
| [GameDay](api/GameDay.java) → [GameDayImpl](impl/GameDayImpl.java) | The current day. It is a [ResourceGenerator](../../commons/utilities/api/ResourceGenerator.java): when it changes, both players receive their coins |

The turn manager does not know the user interface. The controller gives it two callbacks: one runs when something has changed, the other when a tower hits a soldier.

The timer and the callbacks are not saved with the match. They are created again when the match is [loaded](../savedata/README.md).

Covered by [GameTurnManagerTest](../../../../../../../test/java/it/unibo/the100dayswar/model/turn/GameTurnManagerTest.java) and [GameDayImplTest](../../../../../../../test/java/it/unibo/the100dayswar/model/turn/GameDayImplTest.java).

> **To change the pace:** `PERIOD` and `DELAY` in [GameTurnManagerImpl](impl/GameTurnManagerImpl.java) are the length of a day in milliseconds, `MAX_TURN_WITH_NO_MOVE` the patience of the game. The coins of a day are in [GameDayImpl](impl/GameDayImpl.java). The number of days is written in two places, [GameDayImpl](impl/GameDayImpl.java) and [ModelImpl](../ModelImpl.java): change both.

<p align="center">
  <img src="../../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../fight/README.md"><img src="../../../../../../../../docs/images/buttons/fight-previous.svg" alt="Previous page: Combat" width="160"></a>
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../bot/README.md"><img src="../../../../../../../../docs/images/buttons/bot-next.svg" alt="Next page: Bot" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../../README.md"><img src="../../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
