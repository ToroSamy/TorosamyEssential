package net.torosamy.torosamyEssential.commands;

import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.EconomyResponse;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.data.EconomyTop;
import net.torosamy.torosamyEssential.api.TorosamyEconomy;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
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

        long during = ConfigUtil.mainConfig.economy.balanceTopDuring * 1000L;

        if (System.currentTimeMillis() - EconomyTop.getUpdateTime() < during) {
            displayBalanceTop(sender, pageNumber);
            return;
        }

        if (!EconomyTop.tryStartUpdate()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.balanceTopUpdating));
            return;
        }

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.balanceTopUpdating));

        Bukkit.getScheduler().runTaskAsynchronously(TorosamyEssential.getInstance(), () -> {
            try {
                EconomyTop.updateTopList();
            } finally {
                EconomyTop.endUpdate();
            }
            // 消息必须回到主线程发送
            Bukkit.getScheduler().runTask(TorosamyEssential.getInstance(), () -> displayBalanceTop(sender, pageNumber));
        });
    }

    private void displayBalanceTop(CommandSender sender, Integer pageNumber) {
        List<EconomyTop> topList = EconomyTop.getTopList();
        if (topList.isEmpty()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.balanceTopEmpty));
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
                sender.sendMessage(InfoUtil.balanceTopMessage(it, totalPage, pageNumber, nextPage))
        );
        
        for (int i = startIndex; i < endIndex; i++) {
            if (i >= topList.size()) {
                break;
            }
            
            EconomyTop top = topList.get(i);

            String message = ConfigUtil.langConfig.balanceTopEntry
                    .replace("%rank%", String.valueOf(i + 1))
                    .replace("%player_name%", top.getName())
                    .replace("%amount%", TorosamyEssential.getEconomy().format(top.getMoney()));

            sender.sendMessage(MessageUtil.component(message));
        }



        ConfigUtil.langConfig.balanceTopFooter.forEach(it->
            sender.sendMessage(InfoUtil.balanceTopMessage(it, totalPage, pageNumber, nextPage))
        );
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

        double balance = TorosamyEssential.getEconomy().getBalance(playerName);
        
        sender.sendMessage(InfoUtil.economyMessage(ConfigUtil.langConfig.economyBal, playerName, balance));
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

        sender.sendMessage(InfoUtil.economyMessage(ConfigUtil.langConfig.economySet, playerName, amount));

        InfoUtil.sendSameMessage(sender, Bukkit.getPlayer(playerName), InfoUtil.economyMessage(ConfigUtil.langConfig.economySet, playerName, amount));
    }


    @Command(value = "eco give <player> <amount> [message] [log]")
    @Permission("essentials.economy.give")
    @CommandDescription("给予玩家一定经济")
    public void giveEconomy(CommandSender sender, @Argument(value = "player", suggestions = "userdata") String playerName, @Argument("amount") double amount, @Argument("message")@Default("true") boolean message, @Argument("log")@Default("true") boolean log) {
        EconomyResponse response = TorosamyEssential.getEconomy().depositPlayer(playerName, amount);

        if (message) {
            Component component = InfoUtil.economyMessage(response.errorMessage, playerName, amount);
            InfoUtil.sendSameMessage(sender, Bukkit.getPlayer(playerName), component);
        }

        if (!log) {
            return;
        }

        if (message && (sender instanceof ConsoleCommandSender)) {
            return;
        }

        Bukkit.getConsoleSender().sendMessage(InfoUtil.economyMessage(response.errorMessage, playerName, amount));
    }

    @Command(value = "eco take <player> <amount> [message] [log]")
    @Permission("essentials.economy.take")
    @CommandDescription("取走玩家一定经济")
    public void takeEconomy(CommandSender sender, @Argument(value = "player", suggestions = "userdata") String playerName, @Argument("amount") double amount, @Argument("message")@Default("true") boolean message, @Argument("log")@Default("true") boolean log) {
        EconomyResponse response = TorosamyEssential.getEconomy().withdrawPlayer(playerName, amount);

        if (message) {
            Component component = InfoUtil.economyMessage(response.errorMessage, playerName, amount);
            InfoUtil.sendSameMessage(sender, Bukkit.getPlayer(playerName), component);
        }

        if (!log) {
            return;
        }
        
        if (message && (sender instanceof ConsoleCommandSender)) {
            return;
        }

        Bukkit.getConsoleSender().sendMessage(InfoUtil.economyMessage(response.errorMessage, playerName, amount));
    }


    @Command(value = "pay <player> <amount>")
    @Permission("essentials.economy.pay")
    @CommandDescription("支付玩家一定经济")
    public void payEconomy(Player player, @Argument(value = "player", suggestions = "userdata") String playerName, @Argument("amount") double amount) {
        if (player.getName().equals(playerName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }


        TorosamyEconomy economy = TorosamyEssential.getEconomy();


        if (!economy.has(player.getName(), amount)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.economyDeficiency));
            return;
        }
        
        if (!economy.hasAccount(playerName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        // 收款人允许离线, 只有在线时才需要单独发提示
        Player receiver = Bukkit.getPlayer(playerName);
        
        // 用 BigDecimal 精确比较, 避免 double 相加在边界值上误判
        BigDecimal receiverBalance = EssentialAPI.getUserdata(playerName).getMoney();

        if (receiverBalance.add(BigDecimal.valueOf(amount)).compareTo(economy.getMaxAmount()) > 0) {
            player.sendMessage(InfoUtil.economyMessage(ConfigUtil.langConfig.economyMaxLimit, playerName, amount));
            return;
        }
        
        EconomyResponse withdrawResponse = economy.withdrawPlayer(player.getName(), amount);
        if (withdrawResponse.type == EconomyResponse.ResponseType.FAILURE) {
            player.sendMessage(InfoUtil.economyMessage(withdrawResponse.errorMessage, player, amount));
            return;
        }
        
        EconomyResponse depositResponse = economy.depositPlayer(playerName, amount);
        if (depositResponse.type == EconomyResponse.ResponseType.FAILURE) {
            // 入账失败时把钱退回付款方, 避免金额凭空消失
            economy.depositPlayer(player.getName(), amount);

            player.sendMessage(InfoUtil.economyMessage(depositResponse.errorMessage, player, amount));
            return;
        }

        String payMessage = ConfigUtil.langConfig.economyPay
                .replace("%player_name%", playerName)
                .replace("%amount%", economy.format(amount))
                .replace("%now_amount%", economy.format(economy.getBalance(player.getName())));

        player.sendMessage(MessageUtil.component(payMessage));

        if (receiver == null) {
            return;
        }

        String receiveMessage = ConfigUtil.langConfig.economyReceive
                .replace("%player_name%", player.getName())
                .replace("%amount%", economy.format(amount))
                .replace("%now_amount%", economy.format(economy.getBalance(playerName)));

        receiver.sendMessage(MessageUtil.component(receiveMessage));
    }



    @Suggestions("userdata")
    public List<String> suggestOnlinePlayers(CommandContext<CommandSender> context, CommandInput input) {
        return EssentialAPI.getUserdataNames();
    }
}
