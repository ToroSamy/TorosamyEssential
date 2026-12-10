package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class DropCommand {
    @Command(value = "drop clean")
    @Permission("essentials.drop.clean")
    @CommandDescription("手动清理一遍所有掉落物")
    public void clearItemsInChunk(CommandSender sender) {
        int amount = EssentialAPI.cleanDrops();

        String message = ConfigUtil.langConfig.cleanDropFinish
                .replace("%amount%", String.valueOf(amount));

        sender.sendMessage(MessageUtil.component(message));
    }
}
