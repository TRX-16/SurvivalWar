package com.trx.survivalwar.listener;

import com.trx.survivalwar.SurvivalWar;
import com.trx.survivalwar.game.GameState;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GameStateListener implements Listener {

    private final SurvivalWar plugin;

    public GameStateListener(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    // ─── WAITING STATE BLOCKS ───────────────────────────────────────────

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (plugin.getDataManager().getGameState() != GameState.WAITING) return;
        // XYZ 전부 차단 (점프 포함), 시야(yaw/pitch)는 허용
        if (event.getFrom().getBlockX() != event.getTo().getBlockX()
                || event.getFrom().getBlockY() != event.getTo().getBlockY()
                || event.getFrom().getBlockZ() != event.getTo().getBlockZ()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (plugin.getDataManager().getGameState() == GameState.WAITING) {
            event.setCancelled(true);
        }
    }

    // ─── PLAYER JOIN ────────────────────────────────────────────────────

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Check combat logout
        plugin.getCombatManager().onPlayerJoin(player);

        // Apply freeze if WAITING
        if (plugin.getDataManager().getGameState() == GameState.WAITING) {
            plugin.getFreezeManager().freezePlayer(player);
        }

        // Assign scoreboard if RUNNING
        if (plugin.getDataManager().getGameState() == GameState.RUNNING) {
            plugin.getScoreboardManager().assignToPlayer(player);
        }
    }

    // ─── PLAYER QUIT ─────────────────────────────────────────────────

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        // CombatManager handles combat-logout internally via the task
        // We don't need to do anything here beyond what CombatManager does
    }

    // ─── PLAYER DEATH (final battle) ────────────────────────────────────

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!plugin.getDataManager().isFinalBattle()) return;
        if (plugin.getDataManager().getGameState() == GameState.ENDED) return;

        plugin.getFinalBattleManager().onPlayerDeath(player);
    }
}
