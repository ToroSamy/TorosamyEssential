package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.*;

public class FlyCommand {
    @Command(value = "fly")
    @Permission("essentials.fly")
    @CommandDescription("切换自己的飞行模式")
    public void flySelf(Player commandSender) {
        flyOther(commandSender, commandSender);
    }


    @Command(value = "fly <player>")
    @Permission("essentials.fly.other")
    @CommandDescription("切换目标玩家的飞行模式")
    public void flyOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        boolean newState = !target.getAllowFlight();

        if (newState) {
            flyOn(commandSender, target, true);
            return;
        }

        flyOff(commandSender, target, true);
    }

    @Command(value = "fly <player> on [message]")
    @Permission("essentials.fly.other")
    @CommandDescription("开启玩家的飞行模式")
    public void flyOn(CommandSender commandSender, @Argument("player") Player target, @Argument("message")@Default("true") Boolean message) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        target.setAllowFlight(true);

        if (!message) {
            return;
        }

        String info = ConfigUtil.langConfig.flyEnable.replace("%player_name%", target.getName());

        InfoUtil.sendSameMessage(commandSender, target, info);
    }

    @Command(value = "fly <player> off [message]")
    @Permission("essentials.fly.other")
    @CommandDescription("关闭玩家的飞行模式")
    public void flyOff(CommandSender commandSender, @Argument("player") Player target, @Argument("message")@Default("true") Boolean message) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        target.setAllowFlight(false);
        target.setFlying(false);

        if (!message) {
            return;
        }

        String info = ConfigUtil.langConfig.flyDisable.replace("%player_name%", target.getName());

        InfoUtil.sendSameMessage(commandSender, target, info);
    }
}
