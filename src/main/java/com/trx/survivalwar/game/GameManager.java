package com.trx.survivalwar.game;

import com.trx.survivalwar.SurvivalWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Random;

public class GameManager {

    private final SurvivalWar plugin;
    private BukkitTask gameTickTask;
    private final Random random = new Random();

    public GameManager(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    // ─────────────────────────────────────────────────────────────
    // GAME START
    // ─────────────────────────────────────────────────────────────

    /** Full fresh start: find portal, set border, scatter players, start timer */
    public void startGame(org.bukkit.command.CommandSender sender) {
        sender.sendMessage("§e[SurvivalWar] §f강홀드 및 엔더 포탈을 탐색 중...");

        World overworld = Bukkit.getWorld("world");
        if (overworld == null) {
            sender.sendMessage("§c오버월드(world)를 찾을 수 없습니다!");
            return;
        }

        // locateNearestStructure는 반드시 메인 스레드에서 실행해야 함
        Location portalCenter = PortalFinder.findEndPortalCenter(overworld);
        if (portalCenter == null) {
            sender.sendMessage("§c엔더 포탈 프레임을 찾을 수 없습니다! 기본 중심(0,0)을 사용합니다.");
            continueStart(sender, new Location(overworld, 0, 64, 0), overworld);
        } else {
            sender.sendMessage("§a엔더 포탈 발견: " + (int) portalCenter.getX() + ", " + (int) portalCenter.getZ());
            continueStart(sender, portalCenter, overworld);
        }
    }

    private void continueStart(org.bukkit.command.CommandSender sender, Location center, World overworld) {
        // Setup world border
        plugin.getBorderManager().setupBorder(center);
        sender.sendMessage("§a월드보더 설정 완료 (500x500, 중심: " + (int) center.getX() + ", " + (int) center.getZ() + ")");

        // Set real world start time if not set
        if (plugin.getTimeManager().getRealWorldStartTime() == 0) {
            plugin.getTimeManager().setRealWorldStartTime(System.currentTimeMillis());
        }

        // Reset session timer
        plugin.getTimeManager().resetSession();

        // Scatter players inside border
        scatterPlayers(center, overworld, 200);

        // Unfreeze everything
        plugin.getFreezeManager().unfreezeAll();

        // Set state to RUNNING
        plugin.getDataManager().setGameState(GameState.RUNNING);

        // Start scoreboard
        plugin.getScoreboardManager().setup();

        // Start game tick
        startTickTask();

        sender.sendMessage("§a[SurvivalWar] 게임이 시작되었습니다!");
        Bukkit.broadcastMessage("§6§l[SurvivalWar] §f게임이 시작되었습니다! 살아남으세요!");
    }

    // ─────────────────────────────────────────────────────────────
    // GAME CONTINUE
    // ─────────────────────────────────────────────────────────────

    public void continueGame(org.bukkit.command.CommandSender sender) {
        if (plugin.getDataManager().getGameState() == GameState.ENDED) {
            sender.sendMessage("§c게임이 이미 종료되었습니다.");
            return;
        }

        // Restore border
        plugin.getBorderManager().restoreBorder();

        // Reset session timer
        plugin.getTimeManager().resetSession();

        // Unfreeze everything
        plugin.getFreezeManager().unfreezeAll();

        // Set state to RUNNING
        plugin.getDataManager().setGameState(GameState.RUNNING);

        // Start scoreboard
        plugin.getScoreboardManager().setup();

        // Start tick task
        startTickTask();

        sender.sendMessage("§a[SurvivalWar] 게임이 재개되었습니다!");
        Bukkit.broadcastMessage("§6§l[SurvivalWar] §f게임이 재개되었습니다!");
    }

    // ─────────────────────────────────────────────────────────────
    // STOP GAME (session end / game over)
    // ─────────────────────────────────────────────────────────────

    public void stopGame() {
        if (gameTickTask != null) {
            gameTickTask.cancel();
            gameTickTask = null;
        }
        plugin.getTimeManager().saveNow();
        plugin.getDataManager().setGameState(GameState.WAITING);
        plugin.getFreezeManager().freezeAll();
        plugin.getBorderManager().stopShrinking();
    }

    // ─────────────────────────────────────────────────────────────
    // TICK TASK
    // ─────────────────────────────────────────────────────────────

    private void startTickTask() {
        if (gameTickTask != null) {
            gameTickTask.cancel();
        }

        gameTickTask = new BukkitRunnable() {
            private int tickCounter = 0;

            @Override
            public void run() {
                if (plugin.getDataManager().getGameState() != GameState.RUNNING) {
                    cancel();
                    return;
                }

                plugin.getTimeManager().tick();
                tickCounter++;

                // Update action bar every second (20 ticks)
                if (tickCounter % 20 == 0) {
                    updateActionBar();
                    plugin.getScoreboardManager().update();
                }

                // Check border shrink condition
                if (!plugin.getBorderManager().isShrinking() && plugin.getTimeManager().shouldBorderShrink()) {
                    plugin.getBorderManager().startShrinking();
                    Bukkit.broadcastMessage("§c[SurvivalWar] §f월드보더가 줄어들기 시작합니다!");
                }

                // Check final battle (100 MC days)
                if (!plugin.getDataManager().isFinalBattle() && plugin.getTimeManager().isTotalGameOver()) {
                    plugin.getFinalBattleManager().startCountdown();
                }

                // Check session expired (2 hours)
                if (plugin.getTimeManager().isSessionExpired()) {
                    Bukkit.broadcastMessage("§e[SurvivalWar] §f세션이 종료되었습니다. 서버가 정지 상태로 전환됩니다.");
                    stopGame();
                    plugin.getDataManager().setGameState(GameState.WAITING);
                    cancel();
                    return;
                }

                // Check living player count for winner
                checkWinner();
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private void updateActionBar() {
        long remainingDays = plugin.getTimeManager().getRemainingDays();
        Component msg = Component.text("남은 일수: ", NamedTextColor.WHITE)
                .append(Component.text(remainingDays + "/100", NamedTextColor.YELLOW));

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getGameMode() != GameMode.SPECTATOR) {
                p.sendActionBar(msg);
            }
        }
    }

    private void checkWinner() {
        if (!plugin.getDataManager().isFinalBattle()) return;
        if (plugin.getDataManager().getGameState() == GameState.ENDED) return;

        long alive = Bukkit.getOnlinePlayers().stream()
                .filter(p -> p.getGameMode() != GameMode.SPECTATOR)
                .count();

        if (alive == 1) {
            Player winner = Bukkit.getOnlinePlayers().stream()
                    .filter(p -> p.getGameMode() != GameMode.SPECTATOR)
                    .findFirst()
                    .orElse(null);
            if (winner != null) {
                plugin.getFinalBattleManager().declareWinner(winner);
            }
        }
    }

    /** Scatter all online players randomly within radius around center, on surface */
    private void scatterPlayers(Location center, World world, int radius) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            double angle = random.nextDouble() * 2 * Math.PI;
            double dist = random.nextDouble() * radius;
            double x = center.getX() + Math.cos(angle) * dist;
            double z = center.getZ() + Math.sin(angle) * dist;
            int y = world.getHighestBlockYAt((int) x, (int) z);
            player.teleport(new Location(world, x + 0.5, y + 1, z + 0.5));
        }
    }

    public boolean isRunning() {
        return gameTickTask != null;
    }
}
