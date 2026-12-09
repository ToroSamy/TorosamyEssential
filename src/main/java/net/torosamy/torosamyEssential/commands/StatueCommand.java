package net.torosamy.torosamyEssential.commands;

import net.milkbowl.vault.economy.EconomyResponse;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.api.TorosamyEconomy;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.incendo.cloud.annotations.*;

public class StatueCommand {
    @Command(value = "suicide")
    @Permission("essentials.suicide")
    @CommandDescription("自杀")
    public void suicide(Player player) {
        if (!ConfigUtil.mainConfig.suicide.economy.enable ||
                player.hasPermission(ConfigUtil.mainConfig.suicide.economy.bypassPermission)) {
            EssentialAPI.DeathMessage.put(player.getName(), MessageUtil.format(player, ConfigUtil.langConfig.suicideSuccessful));
            
            player.setHealth(0);
            
            return;
        }
        TorosamyEconomy economy = TorosamyEssential.economy;


        double costAmount = ConfigUtil.mainConfig.suicide.economy.amount;


        if (!economy.has(player.getName(), costAmount)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.economyDeficiency));
            return;
        }

        EconomyResponse response = economy.withdrawPlayer(player.getName(), costAmount);
        if (response.type == EconomyResponse.ResponseType.FAILURE) {
            player.sendMessage(TorosamyEconomy.getMessage(response.errorMessage, player, costAmount));
            return;
        }

        EssentialAPI.DeathMessage.put(player.getName(), MessageUtil.format(player, ConfigUtil.langConfig.suicideSuccessful));
        player.setHealth(0);
    }


    @Command(value = "feed")
    @Permission("essentials.feed")
    @CommandDescription("为自己恢复饥饿度")
    public void feedSelf(Player commandSender) {
        feedOther(commandSender, commandSender, 20, 20);
    }


    @Command(value = "add-feed <player> [food] [saturation]")
    @Permission("essentials.feed.add")
    @CommandDescription("为玩家增加饥饿度")
    public void addFoodLevel(CommandSender commandSender, @Argument("player") Player target, @Argument("food")@Default("20") Integer food, @Argument("saturation")@Default("20") Integer saturation) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        addFoodLevel(target, food);
        addSaturation(target, saturation);

        sendMessage(commandSender, target, ConfigUtil.langConfig.addFeedSuccess
                .replace("%player_name%", target.getName())
                .replace("%food%", String.valueOf(food))
                .replace("%saturation%", String.valueOf(saturation)));
    }
    
    private void addFoodLevel(Player player, int value) {
        if (value < 1) {
            return;
        }
        
        int result = player.getSaturatedRegenRate() + value;

        if (result > 20) {
            player.setFoodLevel(20);
            return;
        }

        player.setFoodLevel(result);
    }

    private void addSaturation(Player player, int value) {
        if (value < 1) {
            return;
        }

        int result = player.getFoodLevel() + value;

        if (result > 20) {
            player.setSaturation(20);
            return;
        }

        player.setSaturation(result);
    }
    
    @Command(value = "feed <player> [food] [saturation]")
    @Permission("essentials.feed.other")
    @CommandDescription("为玩家恢复饥饿度")
    public void feedOther(CommandSender commandSender, @Argument("player") Player target, @Argument("food")@Default("20") Integer food, @Argument("saturation")@Default("20") Integer saturation) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }


        if (!ConfigUtil.mainConfig.feed.economy.enable ||
                commandSender.isOp() ||
                commandSender.hasPermission(ConfigUtil.mainConfig.feed.economy.bypassPermission)) {
            
            target.setFoodLevel(food);
            target.setSaturation(saturation);

            sendMessage(commandSender, target, ConfigUtil.langConfig.feedSuccess
                    .replace("%player_name%", target.getName())
                    .replace("%food%", String.valueOf(food))
                    .replace("%saturation%", String.valueOf(saturation)));
            return;
        }
        TorosamyEconomy economy = TorosamyEssential.economy;


        double costAmount = ConfigUtil.mainConfig.feed.economy.amount;


        if (!economy.has(commandSender.getName(), costAmount)) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.economyDeficiency));
            return;
        }

        EconomyResponse response = economy.withdrawPlayer(commandSender.getName(), costAmount);
        if (response.type == EconomyResponse.ResponseType.FAILURE) {
            commandSender.sendMessage(TorosamyEconomy.getMessage(response.errorMessage, (Player) commandSender, costAmount));
            return;
        }

        target.setFoodLevel(20);
        target.setSaturation(20.0f);

        sendMessage(commandSender, target, ConfigUtil.langConfig.feedSuccess
                .replace("%player_name%", target.getName())
                .replace("%food%", "20")
                .replace("%saturation%", "20"));
        commandSender.sendMessage(TorosamyEconomy.getMessage(
                ConfigUtil.langConfig.economyCost.replace("%cost%", economy.format(costAmount)),
                commandSender.getName(),
                costAmount
        ));
    }
    
    @Command(value = "heal")
    @Permission("essentials.heal")
    @CommandDescription("为自己恢复生命值、饥饿度并清除药水效果")
    public void healSelf(Player commandSender) {
        healOther(commandSender, commandSender);
    }
    
    @Command(value = "heal <player>")
    @Permission("essentials.heal.other")
    @CommandDescription("为玩家恢复生命值、饥饿度并清除药水效果")
    public void healOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (!ConfigUtil.mainConfig.heal.economy.enable ||
                commandSender.isOp() ||
                commandSender.hasPermission(ConfigUtil.mainConfig.heal.economy.bypassPermission)) {

            target.setHealth(target.getMaxHealth());
            target.setFireTicks(0);
            target.setFoodLevel(20);
            target.setSaturation(20.0f);

            for (PotionEffect effect : target.getActivePotionEffects()) {
                target.removePotionEffect(effect.getType());
            }

            sendMessage(commandSender, target, ConfigUtil.langConfig.healSuccess
                    .replace("%player_name%", target.getName()));
            return;
        }
        TorosamyEconomy economy = TorosamyEssential.economy;


        double costAmount = ConfigUtil.mainConfig.heal.economy.amount;


        if (!economy.has(commandSender.getName(), costAmount)) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.economyDeficiency));
            return;
        }

        EconomyResponse response = economy.withdrawPlayer(commandSender.getName(), costAmount);
        if (response.type == EconomyResponse.ResponseType.FAILURE) {
            commandSender.sendMessage(TorosamyEconomy.getMessage(response.errorMessage, (Player) commandSender, costAmount));
            return;
        }
        
        
        target.setHealth(target.getMaxHealth());
        target.setFireTicks(0);
        target.setFoodLevel(20);
        target.setSaturation(20.0f);       
        
        for (PotionEffect effect : target.getActivePotionEffects()) {
            target.removePotionEffect(effect.getType());
        }

        sendMessage(commandSender, target, ConfigUtil.langConfig.healSuccess
                .replace("%player_name%", target.getName()));
        commandSender.sendMessage(TorosamyEconomy.getMessage(
                ConfigUtil.langConfig.economyCost.replace("%cost%", economy.format(costAmount)),
                commandSender.getName(),
                costAmount
        ));
    }

    private void sendMessage(CommandSender sender, Player target, String message) {
        sender.sendMessage(MessageUtil.format(message));
        if (!sender.getName().equals(target.getName())) {
            target.sendMessage(MessageUtil.format(message));
        }
    }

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
        
        if (!commandSender.getName().equals(target.getName())) {
            commandSender.sendMessage(MessageUtil.component(target, ConfigUtil.langConfig.flyEnable));
        }
        target.sendMessage(MessageUtil.component(ConfigUtil.langConfig.flySetEnable));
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
        
        if (!commandSender.getName().equals(target.getName())) {
            commandSender.sendMessage(MessageUtil.component(target, ConfigUtil.langConfig.flyDisable));
        }
        
        target.sendMessage(MessageUtil.component(ConfigUtil.langConfig.flySetDisable));
    }
}
