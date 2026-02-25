package com.trx.survivalwar;

import com.trx.survivalwar.combat.CombatListener;
import com.trx.survivalwar.combat.CombatManager;
import com.trx.survivalwar.command.GameContinueCommand;
import com.trx.survivalwar.command.GameStartCommand;
import com.trx.survivalwar.game.*;
import com.trx.survivalwar.listener.GameStateListener;
import org.bukkit.plugin.java.JavaPlugin;

public class SurvivalWar extends JavaPlugin {

    private DataManager dataManager;
    private TimeManager timeManager;
    private FreezeManager freezeManager;
    private BorderManager borderManager;
    private ScoreboardManager scoreboardManager;
    private GameManager gameManager;
    private FinalBattleManager finalBattleManager;
    private CombatManager combatManager;

    @Override
    public void onEnable() {
        // Initialize managers
        dataManager = new DataManager(this);
        timeManager = new TimeManager(this);
        freezeManager = new FreezeManager(this);
        borderManager = new BorderManager(this);
        scoreboardManager = new ScoreboardManager(this);
        gameManager = new GameManager(this);
        finalBattleManager = new FinalBattleManager(this);
        combatManager = new CombatManager(this);

        // Register commands
        getCommand("gamestart").setExecutor(new GameStartCommand(this));
        getCommand("gamecontinue").setExecutor(new GameContinueCommand(this));

        // Register listeners
        getServer().getPluginManager().registerEvents(new GameStateListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);

        // Restore state if game was RUNNING before restart
        GameState savedState = dataManager.getGameState();
        if (savedState == GameState.RUNNING) {
            getLogger().info("Restoring RUNNING game state - use /gamecontinue to resume.");
            // Set to WAITING on startup - admin must use /gamecontinue
            dataManager.setGameState(GameState.WAITING);
            freezeManager.freezeAll();
        } else if (savedState == GameState.WAITING) {
            freezeManager.freezeAll();
        }

        getLogger().info("SurvivalWar has been enabled!");
    }

    @Override
    public void onDisable() {
        // Save state
        if (dataManager.getGameState() == GameState.RUNNING) {
            dataManager.setGameState(GameState.WAITING);
        }
        if (timeManager != null) {
            timeManager.saveNow();
        }
        if (combatManager != null) {
            combatManager.stopAll();
        }
        getLogger().info("SurvivalWar has been disabled.");
    }

    // ─── Getters ────────────────────────────────────────────────────────

    public DataManager getDataManager() { return dataManager; }
    public TimeManager getTimeManager() { return timeManager; }
    public FreezeManager getFreezeManager() { return freezeManager; }
    public BorderManager getBorderManager() { return borderManager; }
    public ScoreboardManager getScoreboardManager() { return scoreboardManager; }
    public GameManager getGameManager() { return gameManager; }
    public FinalBattleManager getFinalBattleManager() { return finalBattleManager; }
    public CombatManager getCombatManager() { return combatManager; }
}
