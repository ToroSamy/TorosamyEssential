package net.torosamy.torosamyEssential.commands;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.config.MainConfig;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.*;

public class FeedCommand {
    @Command(value = "feed")
    @Permission("essentials.feed")
    @CommandDescription("为自己恢复饥饿度")
    public void feed(Player player) {
        feed(player, player, 20, 20);
    }

    @Command(value = "feed add <player> [food] [saturation]")
    @Permission("essentials.feed.add")
    @CommandDescription("为玩家增加饥饿度")
    public void feedAdd(CommandSender commandSender, @Argument("player") Player target, @Argument("food")@Default("20") Integer food, @Argument("saturation")@Default("20") float saturation) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        feed(commandSender, target, food + target.getFoodLevel(), saturation + target.getSaturation());
    }

    @Command(value = "feed set <player> [food] [saturation]")
    @Permission("essentials.feed.other")
    @CommandDescription("为玩家恢复饥饿度")
    public void feedSet(CommandSender commandSender, @Argument("player") Player target, @Argument("food")@Default("20") Integer food, @Argument("saturation")@Default("20") float saturation) {
        feed(commandSender, target, food, saturation);
    }

    private void feed(CommandSender costPlayer, Player target, Integer food, float saturation) {
        if (!target.isOnline()) {
            costPlayer.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        MainConfig.CommandEconomy economy = ConfigUtil.mainConfig.feed;
        if (!TorosamyEssential.getEconomy().cost(costPlayer, economy.economyBypassPermission, economy.economyEnable, economy.economyAmount)) {
            return;
        }

        target.setFoodLevel((int) formatValue(food));
        target.setSaturation(formatValue(saturation));

        Component component = InfoUtil.feedMessage(ConfigUtil.langConfig.feedSuccess, target.getName(), food, saturation);

        InfoUtil.sendSameMessage(costPlayer, target, component);
    }

    private float formatValue(float value) {
        if (value < 0) {
            return 0;
        }

        if (value > 20) {
            return 20;
        }
        return value;
    }
}
