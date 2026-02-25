package com.trx.survivalwar.combat;

import com.trx.survivalwar.SurvivalWar;
import com.trx.survivalwar.game.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class CombatListener implements Listener {

    private final SurvivalWar plugin;

    public CombatListener(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (plugin.getDataManager().getGameState() != GameState.RUNNING) return;

        // Resolve attacker
        Player attacker = null;
        if (event.getDamager() instanceof Player p) {
            attacker = p;
        } else if (event.getDamager() instanceof org.bukkit.entity.Projectile proj) {
            if (proj.getShooter() instanceof Player p) {
                attacker = p;
            }
        }

        if (!(event.getEntity() instanceof Player victim)) return;
        if (attacker == null || attacker.equals(victim)) return;

        plugin.getCombatManager().enterCombat(attacker, victim);
    }
}
