package com.trx.survivalwar.game;

import com.trx.survivalwar.SurvivalWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import java.time.Duration;
import java.util.Random;

public class FinalBattleManager {

    private final SurvivalWar plugin;
    private final Random random = new Random();

    public FinalBattleManager(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    /** Called when 100 MC days elapsed - announce then teleport after 30s */
    public void startCountdown() {
        if (plugin.getDataManager().isFinalBattle()) return;
        plugin.getDataManager().setFinalBattle(true);

        // Broadcast announcement
        String msg = "§c§l[SurvivalWar] §e30초 후 오버월드로 강제 텔레포트됩니다! 마지막 배틀이 시작됩니다!";
        Bukkit.broadcastMessage(msg);

        // Schedule teleport after 30 seconds
        Bukkit.getScheduler().runTaskLater(plugin, this::executeFinalBattle, 30L * 20L);
    }

    private void executeFinalBattle() {
        World overworld = Bukkit.getWorld("world");
        if (overworld == null) return;

        Location borderCenter = plugin.getBorderManager().getBorderCenter();
        if (borderCenter == null) borderCenter = new Location(overworld, 0, 64, 0);

        // Set border to final battle size
        plugin.getBorderManager().setFinalBattleBorder();

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getGameMode() == GameMode.SPECTATOR) continue;

            if (player.getWorld().equals(overworld)) {
                // Same x,z, but surface y
                Location current = player.getLocation();
                int surfaceY = overworld.getHighestBlockYAt(current.getBlockX(), current.getBlockZ());
                player.teleport(new Location(overworld, current.getX(), surfaceY + 1, current.getZ(), current.getYaw(), current.getPitch()));
            } else {
                // Other dimensions: scatter in 40x40 around border center
                double offsetX = (random.nextDouble() - 0.5) * 40;
                double offsetZ = (random.nextDouble() - 0.5) * 40;
                double tx = borderCenter.getX() + offsetX;
                double tz = borderCenter.getZ() + offsetZ;
                int ty = overworld.getHighestBlockYAt((int) tx, (int) tz);
                player.teleport(new Location(overworld, tx, ty + 1, tz));
            }
        }

        // Broadcast start of deathmatch
        Bukkit.broadcastMessage("§c§l[마지막 배틀] §f데스매치 시작! 죽으면 관전자 모드로 전환됩니다!");
    }

    /** Called when a player dies during final battle */
    public void onPlayerDeath(Player player) {
        if (!plugin.getDataManager().isFinalBattle()) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage("§c당신은 탈락했습니다. 관전자 모드로 전환됩니다.");
        }, 5L); // small delay for death screen
    }

    /** Called when only 1 player remains alive */
    public void declareWinner(Player winner) {
        // Title announcement
        Title title = Title.title(
                Component.text("🏆 게임 종료!", NamedTextColor.GOLD),
                Component.text(winner.getName() + " 님이 승리했습니다!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofSeconds(1), Duration.ofSeconds(5), Duration.ofSeconds(2))
        );

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.showTitle(title);
        }

        Bukkit.broadcastMessage("§6§l[SurvivalWar] §e" + winner.getName() + "§f 님이 최후의 생존자로 승리했습니다!");

        // Launch 3 fireworks from winner
        launchFireworks(winner, 3);

        // Set game state to ENDED
        plugin.getDataManager().setGameState(GameState.ENDED);
        plugin.getGameManager().stopGame();
    }

    private void launchFireworks(Player player, int count) {
        Location loc = player.getLocation();
        FireworkEffect effect = FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL_LARGE)
                .withColor(Color.SILVER, Color.YELLOW)
                .withFade(Color.WHITE)
                .withTrail()
                .withFlicker()
                .build();

        for (int i = 0; i < count; i++) {
            final int delay = i * 10;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Firework fw = (Firework) loc.getWorld().spawnEntity(loc, EntityType.FIREWORK_ROCKET);
                FireworkMeta meta = fw.getFireworkMeta();
                meta.addEffect(effect);
                meta.setPower(1);
                fw.setFireworkMeta(meta);
            }, delay);
        }
    }
}
