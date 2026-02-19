package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EnchantmentCommand {
    @Command(value = "enchant give <player> <type> [level] [message] [custom]")
    @Permission("essentials.enchant.give")
    @CommandDescription("给予玩家手上物品附魔效果")
    public void applyEnchantment(
        CommandSender sender, 
        @Argument("player") Player player, 
        @Argument(value = "type", suggestions = "type") String type,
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

        EntityEquipment equipment = player.getEquipment();
        
        if (equipment == null) {
            return;
        }

        ItemStack item = equipment.getItemInMainHand();
        
        if (item.getType() == Material.AIR) {
            return;
        }
        
        if (!custom && TorosamyCoreAPI.isCustomItem(item)) {
            return;
        }

        Enchantment enchantment = Enchantment.getByName(type);
        
        if (enchantment == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentNotFound));
            return;
        }

        ItemMeta meta = item.getItemMeta();
        
        if (meta == null) {
            return;
        }
        
        meta.addEnchant(enchantment, level, true);
        
        item.setItemMeta(meta);

        if (message) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentGive
                    .replaceAll("%player_name%", player.getName())
                    .replaceAll("%type%", type)
            ));
        }
    }

    @Command(value = "enchant clear <player> [type] [message] [custom]")
    @Permission("essentials.enchant.clear")
    @CommandDescription("清除玩家手上物品附魔效果")
    public void clearEnchantment(
            CommandSender sender,
            @Argument("player") Player player,
            @Argument(value = "type", suggestions = "type")@Default("all") String type,
            @Argument("message")@Default("true") Boolean message,
            @Argument("custom")@Default("false") Boolean custom) {

        if (player == null || !player.isOnline()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        EntityEquipment equipment = player.getEquipment();

        if (equipment == null) {
            return;
        }

        ItemStack item = equipment.getItemInMainHand();

        if (item.getType() == Material.AIR) {
            return;
        }
        
        if (!custom && TorosamyCoreAPI.isCustomItem(item)) {
            return;
        }
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }
        
        if ("all".equals(type)) {
            meta.removeEnchantments();
            
            if (message) {
                sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentClear
                        .replaceAll("%player_name%", player.getName())
                        .replaceAll("%type%", type)
                ));
            }
            
            item.setItemMeta(meta);
            
            return;
        }

        Enchantment enchantment = Enchantment.getByName(type);

        if (enchantment == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentNotFound));
            return;
        }



        meta.removeEnchant(enchantment);

        item.setItemMeta(meta);
        
        
        item.removeEnchantment(enchantment);

        if (message) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.enchantmentClear
                    .replaceAll("%player_name%", player.getName())
                    .replaceAll("%type%", type)
            ));
        }
    }

    @Suggestions("type")
    public List<String> type(CommandContext<CommandSender> context, CommandInput input) {
        List<String> result = new ArrayList<>();
        
        Arrays.stream(Enchantment.values()).forEach(
                it->result.add(it.getKey().getKey())
        );
        
        return result;
    }
}
