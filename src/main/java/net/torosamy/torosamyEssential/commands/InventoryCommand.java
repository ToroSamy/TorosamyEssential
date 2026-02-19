package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class InventoryCommand {

    @Command(value = "ec", requiredSender = Player.class)
    @Permission("essentials.enderchest")
    @CommandDescription("打开玩家自己的末影箱")
    public void openEnderChest(CommandSender commandSender) {
        Player player = (Player) commandSender;

        player.openInventory(player.getEnderChest());
    }


    @Command(value = "ec <player>", requiredSender = Player.class)
    @Permission("essentials.enderchest.other")
    @CommandDescription("打开指定玩家的末影箱")
    public void openOtherEnderChest(CommandSender commandSender, @Argument("player") Player target) {
        Player sender = (Player) commandSender;

        if (target == null || !target.isOnline()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        sender.openInventory(target.getEnderChest());
    }


    @Command(value = "inv <player>", requiredSender = Player.class)
    @Permission("essentials.inventory.other")
    @CommandDescription("打开并查看指定玩家的背包")
    public void openOtherInventory(CommandSender commandSender, @Argument("player") Player target) {
        Player sender = (Player) commandSender;


        if (target == null || !target.isOnline()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (sender.getName().equals(target.getName())) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.selfError));
            return;
        }
        
        sender.openInventory(target.getInventory());
    }
    
    @Command(value = "trash", requiredSender = Player.class)
    @Permission("essentials.trash")
    @CommandDescription("打开一个临时的垃圾桶容器")
    public void openTrash(CommandSender commandSender) {
        Player player = (Player) commandSender;
        
        Inventory trashInventory = Bukkit.createInventory(null, 54, MessageUtil.format(ConfigUtil.langConfig.trashTitle));
        
        player.openInventory(trashInventory);
    }

    
    @Command(value = "wb", requiredSender = Player.class)
    @Permission("essentials.workbench")
    @CommandDescription("为自己打开一个工作台")
    public void openWorkbenchSelf(CommandSender commandSender) {
        openWorkbench(commandSender, (Player) commandSender);
    }

    @Command(value = "wb <player>")
    @Permission("essentials.workbench.other")
    @CommandDescription("为玩家打开一个工作台")
    public void openWorkbench(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        target.openWorkbench(target.getLocation(), true);
    }

    @Command(value = "anvil", requiredSender = Player.class)
    @Permission("essentials.anvil")
    @CommandDescription("为自己打开一个铁砧")
    public void openAnvilhSelf(CommandSender commandSender) {
        openAnvil(commandSender, (Player) commandSender);
    }

    @Command(value = "anvil <player>")
    @Permission("essentials.anvil.other")
    @CommandDescription("为玩家打开一个铁砧")
    public void openAnvil(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        target.openAnvil(target.getLocation(), true);
    }

    @Command(value = "cartographytable", requiredSender = Player.class)
    @Permission("essentials.cartographytable")
    @CommandDescription("为自己打开一个制图台")
    public void openCartographyTableSelf(CommandSender commandSender) {
        // 调用带参数的方法，目标是自己
        openCartographyTableOther(commandSender, (Player) commandSender);
    }

    @Command(value = "cartographytable <player>")
    @Permission("essentials.cartographytable.other")
    @CommandDescription("为玩家打开一个制图台")
    public void openCartographyTableOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openCartographyTable(target.getLocation(), true);
    }

    @Command(value = "grindstone", requiredSender = Player.class)
    @Permission("essentials.grindstone")
    @CommandDescription("为自己打开一个砂轮")
    public void openGrindstoneSelf(CommandSender commandSender) {
        openGrindstoneOther(commandSender, (Player) commandSender);
    }

    @Command(value = "grindstone <player>")
    @Permission("essentials.grindstone.other")
    @CommandDescription("为玩家打开一个砂轮")
    public void openGrindstoneOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openGrindstone(target.getLocation(), true);
    }

    @Command(value = "loom", requiredSender = Player.class)
    @Permission("essentials.loom")
    @CommandDescription("为自己打开一个织布机")
    public void openLoomSelf(CommandSender commandSender) {
        openLoomOther(commandSender, (Player) commandSender);
    }

    @Command(value = "loom <player>")
    @Permission("essentials.loom.other")
    @CommandDescription("为玩家打开一个织布机")
    public void openLoomOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openLoom(target.getLocation(), true);
    }

    @Command(value = "smithingtable", requiredSender = Player.class)
    @Permission("essentials.smithingtable")
    @CommandDescription("为自己打开一个锻造台")
    public void openSmithingTableSelf(CommandSender commandSender) {
        openSmithingTableOther(commandSender, (Player) commandSender);
    }

    @Command(value = "smithingtable <player>")
    @Permission("essentials.smithingtable.other")
    @CommandDescription("为玩家打开一个锻造台")
    public void openSmithingTableOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openSmithingTable(target.getLocation(), true);
    }

    @Command(value = "stonecutter", requiredSender = Player.class)
    @Permission("essentials.stonecutter")
    @CommandDescription("为自己打开一个切石机")
    public void openStonecutterSelf(CommandSender commandSender) {
        openStonecutterOther(commandSender, (Player) commandSender);
    }

    @Command(value = "stonecutter <player>")
    @Permission("essentials.stonecutter.other")
    @CommandDescription("为玩家打开一个切石机")
    public void openStonecutterOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openStonecutter(target.getLocation(), true);
    }
}
