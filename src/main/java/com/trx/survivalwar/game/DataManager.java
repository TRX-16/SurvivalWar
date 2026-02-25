package com.trx.survivalwar.game;

import com.trx.survivalwar.SurvivalWar;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DataManager {

    private final SurvivalWar plugin;
    private File dataFile;
    private FileConfiguration dataConfig;

    // Keys
    private static final String KEY_STATE = "state";
    private static final String KEY_START_TIME = "startTime";
    private static final String KEY_ELAPSED_TICKS = "elapsedTicks";
    private static final String KEY_SESSION_ELAPSED = "sessionElapsedTicks";
    private static final String KEY_BORDER_CENTER_X = "borderCenterX";
    private static final String KEY_BORDER_CENTER_Z = "borderCenterZ";
    private static final String KEY_COMBAT_LOGOUT = "combatLogout";
    private static final String KEY_FINAL_BATTLE = "finalBattle";

    public DataManager(SurvivalWar plugin) {
        this.plugin = plugin;
        setupFile();
    }

    private void setupFile() {
        dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create data.yml: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void save() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save data.yml: " + e.getMessage());
        }
    }

    public void reload() {
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    // GameState
    public void setGameState(GameState state) {
        dataConfig.set(KEY_STATE, state.name());
        save();
    }

    public GameState getGameState() {
        String raw = dataConfig.getString(KEY_STATE, GameState.WAITING.name());
        try {
            return GameState.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return GameState.WAITING;
        }
    }

    // Start time (epoch millis)
    public void setStartTime(long time) {
        dataConfig.set(KEY_START_TIME, time);
        save();
    }

    public long getStartTime() {
        return dataConfig.getLong(KEY_START_TIME, 0L);
    }

    // Total elapsed Minecraft ticks (game ticks, not real)
    public void setElapsedTicks(long ticks) {
        dataConfig.set(KEY_ELAPSED_TICKS, ticks);
        save();
    }

    public long getElapsedTicks() {
        return dataConfig.getLong(KEY_ELAPSED_TICKS, 0L);
    }

    // Session elapsed ticks (2-hour timer)
    public void setSessionElapsedTicks(long ticks) {
        dataConfig.set(KEY_SESSION_ELAPSED, ticks);
        save();
    }

    public long getSessionElapsedTicks() {
        return dataConfig.getLong(KEY_SESSION_ELAPSED, 0L);
    }

    // World border center
    public void setBorderCenter(double x, double z) {
        dataConfig.set(KEY_BORDER_CENTER_X, x);
        dataConfig.set(KEY_BORDER_CENTER_Z, z);
        save();
    }

    public double getBorderCenterX() {
        return dataConfig.getDouble(KEY_BORDER_CENTER_X, 0);
    }

    public double getBorderCenterZ() {
        return dataConfig.getDouble(KEY_BORDER_CENTER_Z, 0);
    }

    // Combat logout players
    public void addCombatLogout(UUID uuid) {
        Set<String> list = new HashSet<>(dataConfig.getStringList(KEY_COMBAT_LOGOUT));
        list.add(uuid.toString());
        dataConfig.set(KEY_COMBAT_LOGOUT, list.stream().toList());
        save();
    }

    public void removeCombatLogout(UUID uuid) {
        Set<String> list = new HashSet<>(dataConfig.getStringList(KEY_COMBAT_LOGOUT));
        list.remove(uuid.toString());
        dataConfig.set(KEY_COMBAT_LOGOUT, list.stream().toList());
        save();
    }

    public boolean isCombatLogout(UUID uuid) {
        return dataConfig.getStringList(KEY_COMBAT_LOGOUT).contains(uuid.toString());
    }

    // Final battle started
    public void setFinalBattle(boolean value) {
        dataConfig.set(KEY_FINAL_BATTLE, value);
        save();
    }

    public boolean isFinalBattle() {
        return dataConfig.getBoolean(KEY_FINAL_BATTLE, false);
    }
}
