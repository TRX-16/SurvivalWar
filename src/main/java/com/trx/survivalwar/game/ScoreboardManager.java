package com.trx.survivalwar.game;

import com.trx.survivalwar.SurvivalWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

public class ScoreboardManager {

    private final SurvivalWar plugin;
    private Scoreboard scoreboard;
    private Objective objective;

    private static final String OBJECTIVE_NAME = "survivalwar";

    public ScoreboardManager(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    public void setup() {
        org.bukkit.scoreboard.ScoreboardManager manager = Bukkit.getScoreboardManager();
        scoreboard = manager.getNewScoreboard();

        objective = scoreboard.registerNewObjective(
                OBJECTIVE_NAME,
                Criteria.DUMMY,
                Component.text("SurvivalWar", NamedTextColor.GOLD, TextDecoration.BOLD)
        );
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.setScoreboard(scoreboard);
        }
    }

    public void assignToPlayer(Player player) {
        if (scoreboard != null) {
            player.setScoreboard(scoreboard);
        }
    }

    public void update() {
        if (objective == null || scoreboard == null) return;

        GameState state = plugin.getDataManager().getGameState();
        TimeManager tm = plugin.getTimeManager();

        long remainingDays = tm.getRemainingDays();
        String sessionTime = tm.getFormattedSessionTime();
        String statusStr = state == GameState.RUNNING ? "§a진행중" : "§c정지됨";

        // Clear old entries
        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        // Add entries (higher score = higher position)
        setLine("§7─────────────", 5);
        setLine("§f남은 일수: §e" + remainingDays + " §7/ §e100", 4);
        setLine("§f세션 남은시간: §b" + sessionTime, 3);
        setLine("§f상태: " + statusStr, 2);
        setLine("§7─────────────§r", 1);
    }

    private void setLine(String text, int score) {
        Score s = objective.getScore(text);
        s.setScore(score);
    }

    public void remove() {
        if (scoreboard != null) {
            // Reset all players to main scoreboard
            org.bukkit.scoreboard.ScoreboardManager manager = Bukkit.getScoreboardManager();
            Scoreboard main = manager.getMainScoreboard();
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.setScoreboard(main);
            }
            if (objective != null) {
                objective.unregister();
                objective = null;
            }
            scoreboard = null;
        }
    }
}
