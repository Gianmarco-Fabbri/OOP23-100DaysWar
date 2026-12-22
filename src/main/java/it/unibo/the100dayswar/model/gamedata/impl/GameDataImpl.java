package it.unibo.the100dayswar.model.gamedata.impl;

import it.unibo.the100dayswar.model.bot.api.BotPlayer;
import it.unibo.the100dayswar.model.gamedata.api.GameData;
import it.unibo.the100dayswar.model.map.api.MapManager;
import it.unibo.the100dayswar.model.player.api.HumanPlayer;
import it.unibo.the100dayswar.model.turn.api.GameTurnManager;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Class that saves all the data that need to be serialized.
 */
@SuppressFBWarnings(value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"}, justification = "Intentional")
public class GameDataImpl implements GameData {
    private static final long serialVersionUID = 1L;

    private final HumanPlayer humanData;
    private final BotPlayer botData;
    private final MapManager mapManager;
    private final GameTurnManager gameTurnManager;

    /**
     * Constructor of GameDataImpl, initializes the object
     * with the given params.
     * The params are not copied, otherwise the players and the map of the loaded
     * game would not be the ones used by its turn manager.
     *
     * @param human the human player to save
     * @param bot the bot player to save
     * @param mapManager the mapManager of the current game
     * @param gameTurnManager the game turn manager of the current game
     */
    public GameDataImpl(
            final HumanPlayer human,
            final BotPlayer bot,
            final MapManager mapManager, 
            final GameTurnManager gameTurnManager
            ) {
        this.humanData = human;
        this.botData = bot;
        this.mapManager = mapManager;
        this.gameTurnManager = gameTurnManager;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public HumanPlayer getHumanData() {
        return humanData;
    }

     /**
     * {@inheritDoc}
     */
    @Override
    public BotPlayer getBotData() {
        return botData;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public MapManager getMapManager() {
        return mapManager;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameTurnManager getGameTurnManager() {
        return gameTurnManager;
    }
}
