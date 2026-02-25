package com.trx.survivalwar.game;

import com.trx.survivalwar.SurvivalWar;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;

public class BorderManager {

    private final SurvivalWar plugin;

    // Initial border size
    private static final double INITIAL_SIZE = 500.0;

    // Final border size at game end
    private static final double FINAL_SIZE = 50.0;

    // Time to shrink from initial to final in seconds (real time: remaining days from 14 to gameend)
    // We'll calculate this dynamically

    private boolean shrinking = false;

    public BorderManager(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    /** Setup border at game start */
    public void setupBorder(Location center) {
        World world = Bukkit.getWorld("world");
        if (world == null) return;

        WorldBorder border = world.getWorldBorder();
        border.setCenter(center);
        border.setSize(INITIAL_SIZE);
        border.setWarningDistance(10);
        border.setWarningTime(5);
        border.setDamageBuffer(5.0);
        border.setDamageAmount(0.2);

        // Save center
        plugin.getDataManager().setBorderCenter(center.getX(), center.getZ());
    }

    /** Restore border from saved data (on gamecontinue) */
    public void restoreBorder() {
        World world = Bukkit.getWorld("world");
        if (world == null) return;

        double cx = plugin.getDataManager().getBorderCenterX();
        double cz = plugin.getDataManager().getBorderCenterZ();

        WorldBorder border = world.getWorldBorder();
        border.setCenter(cx, cz);
        border.setWarningDistance(10);
        border.setWarningTime(5);
        border.setDamageBuffer(5.0);
        border.setDamageAmount(0.2);
    }

    /** Start shrinking border - called when 14 real days have passed */
    public void startShrinking() {
        if (shrinking) return;
        shrinking = true;

        World world = Bukkit.getWorld("world");
        if (world == null) return;

        WorldBorder border = world.getWorldBorder();
        double currentSize = border.getSize();

        // Calculate remaining real time until game's 100 days are up
        // We'll shrink over the remaining real time (could be days)
        // For simplicity: shrink from current size to FINAL_SIZE over
        // remaining session time. We recalculate each session.
        // Actually: shrink over a very long duration (the rest of the game)
        // Estimate: remaining ticks / 20 = seconds
        long remainingTicks = TimeManager.TOTAL_GAME_TICKS - plugin.getTimeManager().getTotalElapsedTicks();
        if (remainingTicks <= 0) remainingTicks = 1;
        long remainingSeconds = remainingTicks / 20;

        border.setSize(FINAL_SIZE, remainingSeconds);

        plugin.getLogger().info("World border is now shrinking from " + currentSize + " to " + FINAL_SIZE + " over " + remainingSeconds + " seconds.");
    }

    public void stopShrinking() {
        World world = Bukkit.getWorld("world");
        if (world == null) return;
        WorldBorder border = world.getWorldBorder();
        // Set size to current size to stop movement
        border.setSize(border.getSize());
        shrinking = false;
    }

    public boolean isShrinking() {
        return shrinking;
    }

    public void setShrinking(boolean shrinking) {
        this.shrinking = shrinking;
    }

    /** Set border size for final battle area */
    public void setFinalBattleBorder() {
        World world = Bukkit.getWorld("world");
        if (world == null) return;
        WorldBorder border = world.getWorldBorder();
        border.setSize(40.0, 60); // shrink to 40x40 over 60 seconds
    }

    public Location getBorderCenter() {
        World world = Bukkit.getWorld("world");
        if (world == null) return null;
        WorldBorder border = world.getWorldBorder();
        return border.getCenter();
    }
}
