package com.trx.survivalwar.command;

import com.trx.survivalwar.SurvivalWar;
import com.trx.survivalwar.game.GameState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class GameStartCommand implements CommandExecutor {

    private final SurvivalWar plugin;

    public GameStartCommand(SurvivalWar plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("survivalwar.admin")) {
            sender.sendMessage("§c권한이 없습니다.");
            return true;
        }

        GameState currentState = plugin.getDataManager().getGameState();
        if (currentState == GameState.RUNNING) {
            sender.sendMessage("§c게임이 이미 진행 중입니다. /gamecontinue 를 사용하세요.");
            return true;
        }
        if (currentState == GameState.ENDED) {
            sender.sendMessage("§c게임이 이미 종료된 상태입니다. 새로운 게임을 위해 서버를 초기화하세요.");
            return true;
        }

        sender.sendMessage("§e[SurvivalWar] 게임 시작 중...");
        plugin.getGameManager().startGame(sender);
        return true;
    }
}
