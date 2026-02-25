package com.trx.survivalwar.combat;

import com.trx.survivalwar.SurvivalWar;
import com.trx.survivalwar.game.GameState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CombatManager {

    private final SurvivalWar plugin;

    // UUID -> remaining ticks in combat
    private final Map<UUID, Integer> combatTicks = new HashMap<>();
    // UUID -> BukkitTask for countdown
    private final Map<UUID, BukkitTask> combatTasks = new HashMap<>();

    private static final int COMBAT_DURATION_SECONDS = 30;

    public CombatManager(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    /** Called when player A attacks player B */
    public void enterCombat(Player attacker, Player victim) {
        if (plugin.getDataManager().getGameState() != GameState.RUNNING) return;

        tagPlayer(attacker);
        tagPlayer(victim);
    }

    private void tagPlayer(Player player) {
        UUID uuid = player.getUniqueId();

        // Cancel existing task
        BukkitTask existing = combatTasks.remove(uuid);
        if (existing != null) existing.cancel();

        combatTicks.put(uuid, COMBAT_DURATION_SECONDS);

        // Start countdown task (runs every second)
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) {
                // Player logged out mid-combat
                combatTasks.remove(uuid);
                combatTicks.remove(uuid);
                plugin.getDataManager().addCombatLogout(uuid);
                return;
            }

            int remaining = combatTicks.getOrDefault(uuid, 0);
            if (remaining <= 0) {
                combatTasks.remove(uuid);
                combatTicks.remove(uuid);
                BukkitTask t = combatTasks.remove(uuid);
                if (t != null) t.cancel();
                return;
            }

            // Show action bar
            player.sendActionBar(Component.text(
                    "전투 중 나갈 시 사망합니다. (" + remaining + "초 남음)",
                    NamedTextColor.RED
            ));

            combatTicks.put(uuid, remaining - 1);
        }, 0L, 20L);

        combatTasks.put(uuid, task);
    }

    public boolean isInCombat(UUID uuid) {
        return combatTicks.containsKey(uuid) && combatTicks.get(uuid) > 0;
    }

    public void clearCombat(UUID uuid) {
        BukkitTask task = combatTasks.remove(uuid);
        if (task != null) task.cancel();
        combatTicks.remove(uuid);
    }

    /** Called when player reconnects - check if they combat-logged */
    public void onPlayerJoin(Player player) {
        UUID uuid = player.getUniqueId();
        if (plugin.getDataManager().isCombatLogout(uuid)) {
            plugin.getDataManager().removeCombatLogout(uuid);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                player.setHealth(0);
                player.sendMessage(Component.text("전투 중 로그아웃하여 사망했습니다!", NamedTextColor.RED));
            }, 5L);
        }
    }

    public void stopAll() {
        for (BukkitTask task : combatTasks.values()) {
            task.cancel();
        }
        combatTasks.clear();
        combatTicks.clear();
    }
}
