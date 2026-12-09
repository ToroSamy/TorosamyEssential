package net.torosamy.torosamyEssential.commands;

import net.milkbowl.vault.economy.EconomyResponse;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.data.EconomyTop;
import net.torosamy.torosamyEssential.api.TorosamyEconomy;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.math.BigDecimal;
import java.util.*;

public class EconomyCommand {
    @Command(value = "baltop")
    @Permission("essentials.economy.baltop")
    @CommandDescription("进行经济排行")
    public void baltop(CommandSender sender) {
        baltopPage(sender, 1);
    }
    
    @Command(value = "baltop <page>")
    @Permission("essentials.economy.baltop")
    @CommandDescription("进行经济排行")
    public void baltopPage(CommandSender sender, @Argument("page") Integer pageNumber) {
        if (pageNumber < 1) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.pageError));
            return;
        }
        
        if (System.currentTimeMillis() - EconomyTop.getUpdateTime() < ConfigUtil.mainConfig.economy.baltopDuring * 1000) {
            displayBaltop(sender, pageNumber);
            return;
        }
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.balanceTopUpdating));
        Bukkit.getScheduler().runTaskAsynchronously(TorosamyEssential.instance, () -> {
            EconomyTop.updateTopList();
            
            displayBaltop(sender, pageNumber);
        });
    }

    private void displayBaltop(CommandSender sender, Integer pageNumber) {
        List<EconomyTop> topList = EconomyTop.getTopList();
        if (topList.isEmpty()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.balanceTopUpdating));
            return;
        }

        int startIndex = TorosamyCoreAPI.getStartIndex(topList.size(), 8, pageNumber);
        
        int endIndex = TorosamyCoreAPI.getEndIndex(topList.size(), 8, pageNumber);
        
        int totalPage = TorosamyCoreAPI.getTotalPage(topList.size(), 8);
        
        if (pageNumber < 1 || pageNumber > totalPage || startIndex == -1 || endIndex == -1) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.pageError));
            return;
        }
        
        int nextPage = Math.min(pageNumber + 1, totalPage);

        ConfigUtil.langConfig.balanceTopHeader.forEach(it->
            sender.sendMessage(MessageUtil.component(it
                    .replace("%update_time%", MessageUtil.formatTimestamp(EconomyTop.getUpdateTime()))
                    .replace("%now_page%", pageNumber.toString())
                    .replace("%total_page%", Integer.toString(totalPage))
                    .replace("%total_money%", EconomyTop.getTotalMoney())
                    .replace("%next_page%", Integer.toString(nextPage)
            ))
        ));
        
        for (int i = startIndex; i < endIndex; i++) {
            if (i >= topList.size()) {
                break;
            }
            
            EconomyTop top = topList.get(i);
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.balanceTopEntry
                    .replace("%rank%", String.valueOf(i + 1))
                    .replace("%player_name%", top.getName())
                    .replace("%amount%", TorosamyEssential.economy.format(top.getMoney()))));
        }

        ConfigUtil.langConfig.balanceTopFooter.forEach(it->
                sender.sendMessage(MessageUtil.component(it
                        .replace("%update_time%", MessageUtil.formatTimestamp(EconomyTop.getUpdateTime()))
                        .replace("%now_page%", pageNumber.toString())
                        .replace("%total_page%", Integer.toString(totalPage))
                        .replace("%total_money%", EconomyTop.getTotalMoney())
                        .replace("%next_page%", Integer.toString(nextPage)
                    ))
        ));
    }
    
    @Command(value = "bal")
    @Permission("essentials.economy.bal")
    @CommandDescription("查看自己的经济")
    public void balEconomy(Player player) {
        balEconomy(player, player.getName());
    }

    @Command(value = "bal <player>")
    @Permission("essentials.economy.bal.other")
    @CommandDescription("查看玩家的经济")
    public void balEconomy(CommandSender sender, @Argument(value = "player", suggestions = "userdata") String playerName) {
        if (!EssentialAPI.hasUserdata(playerName)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        double balance = TorosamyEssential.economy.getBalance(playerName);
        
        sender.sendMessage(TorosamyEconomy.getMessage(ConfigUtil.langConfig.economyBal, playerName, balance));
    }
    @Command(value = "eco set <player> <amount>")
    @Permission("essentials.economy.set")
    @CommandDescription("设置玩家经济")
    public void setEconomy(CommandSender sender, @Argument(value = "player", suggestions = "userdata") String playerName, @Argument("amount") double amount) {
        if (!EssentialAPI.hasUserdata(playerName)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        Userdata userdata = EssentialAPI.getUserdata(playerName);
        
        if (!userdata.setMoney(BigDecimal.valueOf(amount))) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        sender.sendMessage(TorosamyEconomy.getMessage(ConfigUtil.langConfig.economySet, playerName, amount));
        Player player = Bukkit.getPlayer(playerName);
        if (!sender.getName().equals(playerName) && player != null) {
            player.sendMessage(TorosamyEconomy.getMessage(ConfigUtil.langConfig.economySet, playerName, amount));
        }
    }
    @Command(value = "eco give <player> <amount> [message] [log]")
    @Permission("essentials.economy.give")
    @CommandDescription("给予玩家一定经济")
    public void giveEconomy(CommandSender sender, @Argument(value = "player", suggestions = "userdata") String playerName, @Argument("amount") double amount, @Argument("message")@Default("true") boolean message, @Argument("log")@Default("true") boolean log) {
        EconomyResponse response = TorosamyEssential.economy.depositPlayer(playerName, amount);
 
        if (log) {
            sender.sendMessage(TorosamyEconomy.getMessage(response.errorMessage, playerName, amount));
        }
        
        if (message && !sender.getName().equals(playerName)) {
            Player player = Bukkit.getPlayer(playerName);
            if (player == null) {
                return;
            }
            player.sendMessage(TorosamyEconomy.getMessage(ConfigUtil.langConfig.economyBeenGive, TorosamyEssential.economy.getBalance(playerName), amount));
        }

    }
    @Command(value = "eco take <player> <amount> [message] [log]")
    @Permission("essentials.economy.take")
    @CommandDescription("取走玩家一定经济")
    public void takeEconomy(CommandSender sender, @Argument(value = "player", suggestions = "userdata") String playerName, @Argument("amount") double amount, @Argument("message")@Default("true") boolean message, @Argument("log")@Default("true") boolean log) {
        EconomyResponse response = TorosamyEssential.economy.withdrawPlayer(playerName, amount);
        
        if (log) {
            sender.sendMessage(TorosamyEconomy.getMessage(response.errorMessage, playerName, amount));
        }
        
        if (message && !sender.getName().equals(playerName)) {
            Player player = Bukkit.getPlayer(playerName);
            if (player == null) {
                return;
            }
            player.sendMessage(TorosamyEconomy.getMessage(ConfigUtil.langConfig.economyBeenTake, TorosamyEssential.economy.getBalance(playerName), amount));
        }
    }


    @Command(value = "pay <player> <amount>")
    @Permission("essentials.economy.pay")
    @CommandDescription("支付玩家一定经济")
    public void payEconomy(Player player, @Argument(value = "player", suggestions = "userdata") String playerName, @Argument("amount") double amount) {
        if (player.getName().equals(playerName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }


        TorosamyEconomy economy = TorosamyEssential.economy;


        if (!economy.has(player.getName(), amount)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.economyDeficiency));
            return;
        }
        
        if (!economy.hasAccount(playerName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        Player receiver = Bukkit.getPlayer(playerName);

        if (receiver == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        if (economy.getBalance(playerName) + amount > ConfigUtil.mainConfig.economy.maxAmount) {
            player.sendMessage(TorosamyEconomy.getMessage(ConfigUtil.langConfig.economyMaxLimit, receiver, amount));
            return;
        }
        
        EconomyResponse withdrawResponse = economy.withdrawPlayer(player.getName(), amount);
        if (withdrawResponse.type == EconomyResponse.ResponseType.FAILURE) {
            player.sendMessage(TorosamyEconomy.getMessage(withdrawResponse.errorMessage, player, amount));
            return;
        }
        
        EconomyResponse depositResponse = economy.depositPlayer(playerName, amount);
        if (depositResponse.type == EconomyResponse.ResponseType.FAILURE) {
            player.sendMessage(TorosamyEconomy.getMessage(depositResponse.errorMessage, player, amount));
            return;
        }

        player.sendMessage(TorosamyEconomy.getMessage(ConfigUtil.langConfig.economyPay, receiver, amount));

        receiver.sendMessage(TorosamyEconomy.getMessage(ConfigUtil.langConfig.economyReceive, player, amount));
    }



    @Suggestions("userdata")
    public List<String> suggestOnlinePlayers(CommandContext<CommandSender> context, CommandInput input) {
        return EssentialAPI.getUserdataNames();
    }
}
