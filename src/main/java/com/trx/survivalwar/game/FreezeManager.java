package com.trx.survivalwar.game;

import com.trx.survivalwar.SurvivalWar;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class FreezeManager {

    private final SurvivalWar plugin;

    public FreezeManager(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    /**
     * 월드 관련 요소 전체 정지.
     * 플레이어 이동/점프/데미지는 GameStateListener에서 event.setCancelled(true)로 처리.
     */
    public void freezeAll() {
        for (World world : Bukkit.getWorlds()) {
            world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            world.setGameRule(GameRule.RANDOM_TICK_SPEED, 0);

            for (Entity entity : world.getEntities()) {
                if (entity instanceof LivingEntity le && !(entity instanceof Player)) {
                    le.setAI(false);
                    le.setGravity(false);
                }
                if (entity instanceof org.bukkit.entity.Projectile proj) {
                    proj.setVelocity(new org.bukkit.util.Vector(0, 0, 0));
                    proj.setGravity(false);
                }
            }
        }
    }

    /** 플레이어 개별 접속 시 호출 - 월드 gamerule은 이미 적용돼 있으므로 추가 처리 불필요 */
    public void freezePlayer(Player player) {
        // 이동/점프/데미지는 GameStateListener의 이벤트 캔슬로 처리됨
    }

    /** 월드 전체 해제 */
    public void unfreezeAll() {
        for (World world : Bukkit.getWorlds()) {
            world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
            world.setGameRule(GameRule.DO_WEATHER_CYCLE, true);
            world.setGameRule(GameRule.DO_MOB_SPAWNING, true);
            world.setGameRule(GameRule.RANDOM_TICK_SPEED, 3);

            for (Entity entity : world.getEntities()) {
                if (entity instanceof LivingEntity le && !(entity instanceof Player)) {
                    le.setAI(true);
                    le.setGravity(true);
                }
                if (entity instanceof org.bukkit.entity.Projectile proj) {
                    proj.setGravity(true);
                }
            }
        }
    }

    public void unfreezePlayer(Player player) {
        // 이벤트 캔슬 방식이므로 별도 해제 처리 불필요
    }
}
