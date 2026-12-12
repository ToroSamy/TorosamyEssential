package net.torosamy.torosamyEssential.commands;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ClearCommand {
    @Command(value = "clear")
    @Permission("essentials.clear")
    @CommandDescription("取走玩家原版物品")
    public void clearSelfBag(Player player) {
        clearBag(player, player);
    }
    @Command(value = "clear <player>")
    @Permission("essentials.clear")
    @CommandDescription("取走玩家原版物品")
    public void clearPlayerBag(CommandSender sender, @Argument("player") Player player) {
        clearBag(sender, player);
    }

    public void clearBag(CommandSender sender, Player player) {
        if (!player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        int size = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                size++;
            }
        }

        player.getInventory().clear();

        String message = ConfigUtil.langConfig.clearPlayerBag
                .replace("%player_name%", player.getName())
                .replace("%amount%", String.valueOf(size));

        InfoUtil.sendSameMessage(sender, player, message);
    }

    @Command(value = "clear <player> <item> <amount>")
    @Permission("essentials.clear")
    @CommandDescription("取走玩家原版物品")
    public void clearItem(CommandSender sender, @Argument("player") Player player, @Argument(value = "item",suggestions = "material") String itemName, @Argument("amount") Integer amount) {
        if (!player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (amount <= 0) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        Material material = Material.getMaterial(itemName.toUpperCase());
        if (material == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.itemMaterialUnknown.replace("%item%", itemName)));
            return;
        }

        List<String> scripts = List.of("[item] [take] " + itemName.toUpperCase() + " " + amount);
        if (!TorosamyCoreAPI.runScripts(player, scripts)) {
            Component component = InfoUtil.itemMessage(ConfigUtil.langConfig.itemTakeFailed, player.getName(), material.name(), amount);

            sender.sendMessage(component);
            return;
        }

        Component component = InfoUtil.itemMessage(ConfigUtil.langConfig.clearPlayerItem, player.getName(), material.name(), amount);

        InfoUtil.sendSameMessage(sender, player, component);
    }

    @Command(value = "clear hand <player> [amount]")
    @Permission("essentials.clear")
    @CommandDescription("消耗玩家指定数量手中物品")
    public void clearHandItemOther(CommandSender sender, @Argument("player") Player player, @Argument("amount")@Default("0") Integer amount) {
        clearHandItem(sender, player, amount);
    }

    private void clearHandItem(CommandSender sender, Player player, Integer amount) {
        if (!player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        ItemStack item = player.getEquipment().getItemInMainHand();

        if (item.getType() == Material.AIR) {
            return;
        }

        if (amount < 0 || item.getAmount() < amount) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        if (amount <= 0) {
            item.setAmount(0);
            return;
        }

        item.setAmount(item.getAmount() - amount);
    }
    @Suggestions("material")
    public List<String> suggestMaterial(CommandContext<CommandSender> context, CommandInput input) {
        return Arrays.stream(Material.values())
                .filter(material -> !material.isLegacy())
                .map(material -> material.name().toLowerCase())
                .collect(Collectors.toList());
    }
}
