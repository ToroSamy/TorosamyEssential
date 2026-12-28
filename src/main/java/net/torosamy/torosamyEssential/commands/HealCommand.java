package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.config.MainConfig;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.incendo.cloud.annotations.*;

public class HealCommand {
    @Command(value = "heal")
    @Permission("essentials.heal")
    @CommandDescription("为自己恢复生命值、饥饿度并清除药水效果")
    public void healSelf(Player player) {
        healOther(player, player, true);
    }
    
    @Command(value = "heal <player> [messaged]")
    @Permission("essentials.heal.other")
    @CommandDescription("为玩家恢复生命值、饥饿度并清除药水效果")
    public void healOther(CommandSender commandSender, @Argument("player") Player target, @Argument("messaged")@Default("true")Boolean messaged) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(MessageUtil.playerNotFound()));
            return;
        }

        MainConfig.CommandEconomy economy = ConfigUtil.mainConfig.heal;

        if (!TorosamyEssential.getEconomy().cost(commandSender, economy.economyBypassPermission, economy.economyEnable, economy.economyAmount)) {
            return;
        }

        target.setHealth(target.getMaxHealth());
        target.setFireTicks(0);
        target.setFoodLevel(20);
        target.setSaturation(20.0f);       
        
        for (PotionEffect effect : target.getActivePotionEffects()) {
            target.removePotionEffect(effect.getType());
        }

        if (messaged) {
            InfoUtil.sendSameMessage(commandSender, target, ConfigUtil.langConfig.healSuccess.replace("%player_name%", target.getName()));
        }
    }
}
