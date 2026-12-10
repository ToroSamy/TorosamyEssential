package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.Arrays;
import java.util.List;

public class EnchantmentCommand {
    @Command(value = "enchant give <player> <enchantment> [level] [message] [custom]")
    @Permission("essentials.enchant.give")
    @CommandDescription("给予玩家手上物品附魔效果")
    public void applyEnchantment(
        CommandSender sender, 
        @Argument("player") Player player, 
        @Argument(value = "enchantment", suggestions = "enchantment") String enchantmentName,
        @Argument("level")@Default("1") Integer level,
        @Argument("message")@Default("true") Boolean message,
        @Argument("custom")@Default("false") Boolean custom) {
        
        if (player == null || !player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        if (level < 1) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        ItemStack item = player.getEquipment().getItemInMainHand();
        
        if (item.getType() == Material.AIR) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentHandEmpty));
            return;
        }
        
        if (!custom && TorosamyCoreAPI.isCustomItem(item)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentCustomItem));
            return;
        }

        Enchantment enchantment = Enchantment.getByName(enchantmentName);
        
        if (enchantment == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentNotFound));
            return;
        }

        ItemMeta meta = item.getItemMeta();
        
        if (meta == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentHandEmpty));
            return;
        }
        
        meta.addEnchant(enchantment, level, true);
        
        item.setItemMeta(meta);


        if (message) {
            sender.sendMessage(InfoUtil.enchantMessage(ConfigUtil.langConfig.enchantmentGive, player.getName(), enchantmentName));
        }
    }

    @Command(value = "enchant clear <player> [enchantment] [message] [custom]")
    @Permission("essentials.enchant.clear")
    @CommandDescription("清除玩家手上物品附魔效果")
    public void clearEnchantment(
            CommandSender sender,
            @Argument("player") Player player,
            @Argument(value = "enchantment", suggestions = "enchantment")@Default("all") String enchantmentName,
            @Argument("message")@Default("true") Boolean message,
            @Argument("custom")@Default("false") Boolean custom) {

        if (player == null || !player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        ItemStack item = player.getEquipment().getItemInMainHand();
        if (item.getType() == Material.AIR) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentHandEmpty));
            return;
        }
        
        if (!custom && TorosamyCoreAPI.isCustomItem(item)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentCustomItem));
            return;
        }
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentHandEmpty));
            return;
        }
        
        if ("all".equals(enchantmentName)) {
            meta.removeEnchantments();

            if (message) {
                sender.sendMessage(InfoUtil.enchantMessage(ConfigUtil.langConfig.enchantmentClear, player.getName(), enchantmentName));
            }
            item.setItemMeta(meta);
            return;
        }

        Enchantment enchantment = Enchantment.getByName(enchantmentName);

        if (enchantment == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentNotFound));
            return;
        }

        meta.removeEnchant(enchantment);
        item.setItemMeta(meta);

        if (message) {
            sender.sendMessage(InfoUtil.enchantMessage(ConfigUtil.langConfig.enchantmentClear, player.getName(), enchantmentName));
        }
    }

    @Suggestions("enchantment")
    public List<String> type(CommandContext<CommandSender> context, CommandInput input) {
        return Arrays.stream(Enchantment.values())
                .map(it -> it.getKey().getKey())
                .toList();
    }
}
