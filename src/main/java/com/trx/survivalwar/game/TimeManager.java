package com.trx.survivalwar.game;

import com.trx.survivalwar.SurvivalWar;

public class TimeManager {

    // 100 Minecraft days = 100 * 24000 ticks
    public static final long TOTAL_GAME_TICKS = 100L * 24000L;

    // 2 hours in ticks (2 * 60 * 60 * 20)
    public static final long SESSION_DURATION_TICKS = 2L * 60L * 60L * 20L;

    // 14 real days in milliseconds
    public static final long BORDER_SHRINK_DELAY_MS = 14L * 24L * 60L * 60L * 1000L;

    private final SurvivalWar plugin;

    // Tracks how many ticks the game has been RUNNING total (persisted)
    private long totalElapsedTicks;

    // Tracks ticks in the current session (resets each session start)
    private long sessionElapsedTicks;

    // Real-world start timestamp (epoch millis, set once on first /gamestart)
    private long realWorldStartTime;

    public TimeManager(SurvivalWar plugin) {
        this.plugin = plugin;
        load();
    }

    private void load() {
        totalElapsedTicks = plugin.getDataManager().getElapsedTicks();
        sessionElapsedTicks = plugin.getDataManager().getSessionElapsedTicks();
        realWorldStartTime = plugin.getDataManager().getStartTime();
    }

    public void resetSession() {
        sessionElapsedTicks = 0;
        plugin.getDataManager().setSessionElapsedTicks(0);
    }

    /** Called every tick when RUNNING */
    public void tick() {
        totalElapsedTicks++;
        sessionElapsedTicks++;

        // Persist periodically (every 100 ticks = 5 seconds)
        if (totalElapsedTicks % 100 == 0) {
            plugin.getDataManager().setElapsedTicks(totalElapsedTicks);
            plugin.getDataManager().setSessionElapsedTicks(sessionElapsedTicks);
        }
    }

    public long getTotalElapsedTicks() {
        return totalElapsedTicks;
    }

    public long getSessionElapsedTicks() {
        return sessionElapsedTicks;
    }

    /** Returns remaining Minecraft days (100 - elapsed days) */
    public long getRemainingDays() {
        long elapsedDays = totalElapsedTicks / 24000L;
        return Math.max(0, 100 - elapsedDays);
    }

    /** Returns remaining session ticks */
    public long getRemainingSessionTicks() {
        return Math.max(0, SESSION_DURATION_TICKS - sessionElapsedTicks);
    }

    /** Formats remaining session time as HH:MM:SS */
    public String getFormattedSessionTime() {
        long remaining = getRemainingSessionTicks() / 20; // convert to seconds
        long hours = remaining / 3600;
        long minutes = (remaining % 3600) / 60;
        long seconds = remaining % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public boolean isSessionExpired() {
        return sessionElapsedTicks >= SESSION_DURATION_TICKS;
    }

    public boolean isTotalGameOver() {
        return totalElapsedTicks >= TOTAL_GAME_TICKS;
    }

    /** Check if 14 real days have passed since game start */
    public boolean shouldBorderShrink() {
        if (realWorldStartTime == 0) return false;
        return (System.currentTimeMillis() - realWorldStartTime) >= BORDER_SHRINK_DELAY_MS;
    }

    public void setRealWorldStartTime(long time) {
        this.realWorldStartTime = time;
        plugin.getDataManager().setStartTime(time);
    }

    public long getRealWorldStartTime() {
        return realWorldStartTime;
    }

    public void saveNow() {
        plugin.getDataManager().setElapsedTicks(totalElapsedTicks);
        plugin.getDataManager().setSessionElapsedTicks(sessionElapsedTicks);
    }
}
