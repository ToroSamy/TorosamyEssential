package net.torosamy.torosamyEssential.utils;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.TorosamyEconomy;
import net.torosamy.torosamyEssential.data.EconomyTop;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

public class InfoUtil {
    public static Component feedMessage(@NonNull String text, @NonNull String playerName, int food, int saturation) {
        String message = text
                .replace("%player_name%", playerName)
                .replace("%food%", String.valueOf(food))
                .replace("%saturation%", String.valueOf(saturation));

        return MessageUtil.component(message);
    }


    public static Component enchantMessage(@NonNull String text, @NonNull String playerName, @NonNull String type) {
        String message = text.replace("%player_name%", playerName)
                .replace("%type%", type);

        return MessageUtil.component(message);
    }

    public static void sendSameMessage(CommandSender sender, Player target, Component component) {
        sender.sendMessage(component);

        if (!sender.getName().equals(target.getName())) {
            target.sendMessage(component);
        }
    }

    public static Component balanceTopMessage(@NonNull String text, int totalPage, int nowPage, int nextPage) {
        String message = text.replace("%update_time%", MessageUtil.formatTimestamp(EconomyTop.getUpdateTime()))
                .replace("%now_page%", String.valueOf(nowPage))
                .replace("%total_page%", Integer.toString(totalPage))
                .replace("%total_money%", EconomyTop.getTotalMoney())
                .replace("%next_page%", Integer.toString(nextPage));

        return MessageUtil.component(message);
    }

    public static void sendSameMessage(CommandSender sender, Player target, String message) {
        sendSameMessage(sender, target, MessageUtil.component(message));
    }

    public static Component economyMessage(@NonNull String text, double nowAmount, double amount) {
        return economyMessage(text, ConfigUtil.langConfig.economySystemName, nowAmount, amount);
    }

    public static Component economyMessage(@NonNull String text, @NonNull String playerName, double amount) {
        return economyMessage(text, playerName, TorosamyEssential.economy.getBalance(playerName), amount);
    }

    public static Component economyMessage(@NonNull String text, @NonNull Player player, double amount) {
        return economyMessage(text, player.getName(), TorosamyEssential.economy.getBalance(player.getName()), amount);
    }


    public static Component economyMessage(@NonNull String text, @NonNull String playerName, double nowAmount, double amount) {
        TorosamyEconomy economy = TorosamyEssential.economy;

        return MessageUtil.component(text
                .replace("%player_name%",playerName)
                .replace("%min%",economy.format(ConfigUtil.mainConfig.economy.minAmount))
                .replace("%max%",economy.format(ConfigUtil.mainConfig.economy.maxAmount))
                .replace("%amount%",economy.format(amount))
                .replace("%now_amount%",economy.format(nowAmount))
        );
    }
}
