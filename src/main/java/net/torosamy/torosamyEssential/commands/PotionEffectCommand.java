package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PotionEffectCommand {
    @Command(value = "effect give <player> <type> <seconds> [level] [ambient] [particles] [icon] [message]")
    @Permission("essentials.effect.give")
    @CommandDescription("给予玩家药水效果")
    public void applyEffect(
        CommandSender sender, 
        @Argument("player") Player player, 
        @Argument(value = "type", suggestions = "type") String type, 
        @Argument("seconds")@Default("-1") Integer seconds,
        @Argument("level")@Default("1") Integer level,
        @Argument("ambient")@Default("true") Boolean ambient,
        @Argument("particles")@Default("true") Boolean particles,
        @Argument("icon")@Default("true") Boolean icon,
        @Argument("message")@Default("true") Boolean message) {
        
        if (player == null || !player.isOnline()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        
        PotionEffectType effectType = PotionEffectType.getByName(type);
        
        if (effectType == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.effectNotFound));
            return;
        }
        
        if (level < 1) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        if (seconds < 1) {
            seconds = PotionEffect.INFINITE_DURATION;
        }

        PotionEffect potionEffect = new PotionEffect(effectType, seconds * 20, level - 1, ambient, particles, icon);
        
        player.addPotionEffect(potionEffect);
        
        if (message) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.effectGive
                    .replaceAll("%player_name%", player.getName())
                    .replaceAll("%type%", type)
            ));
        }
    }

    @Command(value = "effect clear <player> [type] [message]")
    @Permission("essentials.effect.clear")
    @CommandDescription("清除玩家药水效果")
    public void clearEffect(
            CommandSender sender,
            @Argument("player") Player player,
            @Argument(value = "type", suggestions = "type")@Default("all") String type,
            @Argument("message")@Default("true") Boolean message) {

        if (player == null || !player.isOnline()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if ("all".equals(type)) {
            player.clearActivePotionEffects();
            if (message) {
                sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.effectClear
                        .replaceAll("%player_name%", player.getName())
                        .replaceAll("%type%", type)
                ));
            }
            
            return;
        }
        
        PotionEffectType effectType = PotionEffectType.getByName(type);

        if (effectType == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.effectNotFound));
            return;
        }
        
        player.removePotionEffect(effectType);

        if (message) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.effectClear
                    .replaceAll("%player_name%", player.getName())
                    .replaceAll("%type%", type)
            ));
        }
    }

    @Suggestions("type")
    public List<String> type(CommandContext<CommandSender> context, CommandInput input) {
        List<String> result = new ArrayList<>();
        
        Arrays.stream(PotionEffectType.values()).forEach(
                it->result.add(it.getKey().getKey())
        );
        
        return result;
    }
}
