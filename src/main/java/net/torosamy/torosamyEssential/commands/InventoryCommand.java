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
    @Command(value = "ec|enderchest")
    @Permission("essentials.enderchest")
    @CommandDescription("打开玩家自己的末影箱")
    public void openEnderChest(Player player) {
        player.openInventory(player.getEnderChest());
    }


    @Command(value = "ec|enderchest <player>")
    @Permission("essentials.enderchest.other")
    @CommandDescription("打开指定玩家的末影箱")
    public void openOtherEnderChest(Player sender, @Argument("player") Player target) {
        if (target == null || !target.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        sender.openInventory(target.getEnderChest());
    }


    @Command(value = "inv|inventory <player>")
    @Permission("essentials.inventory.other")
    @CommandDescription("打开并查看指定玩家的背包")
    public void openOtherInventory(Player sender, @Argument("player") Player target) {
        if (target == null || !target.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (sender.getName().equals(target.getName())) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }
        
        sender.openInventory(target.getInventory());
    }
    
    @Command(value = "trash")
    @Permission("essentials.trash")
    @CommandDescription("打开一个临时的垃圾桶容器")
    public void openTrash(Player player) {
        
        Inventory trashInventory = Bukkit.createInventory(null, 54, MessageUtil.component(ConfigUtil.langConfig.trashTitle));
        
        player.openInventory(trashInventory);
    }

    
    @Command(value = "wb|workbench")
    @Permission("essentials.workbench")
    @CommandDescription("为自己打开一个工作台")
    public void openWorkbenchSelf(Player player) {
        openWorkbench(player, player);
    }

    @Command(value = "wb|workbench <player>")
    @Permission("essentials.workbench.other")
    @CommandDescription("为玩家打开一个工作台")
    public void openWorkbench(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        target.openWorkbench(target.getLocation(), true);
    }

    @Command(value = "anvil")
    @Permission("essentials.anvil")
    @CommandDescription("为自己打开一个铁砧")
    public void openAnvilhSelf(Player player) {
        openAnvil(player, player);
    }

    @Command(value = "anvil <player>")
    @Permission("essentials.anvil.other")
    @CommandDescription("为玩家打开一个铁砧")
    public void openAnvil(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        target.openAnvil(target.getLocation(), true);
    }

    @Command(value = "cartographytable")
    @Permission("essentials.cartographytable")
    @CommandDescription("为自己打开一个制图台")
    public void openCartographyTableSelf(Player player) {
        // 调用带参数的方法，目标是自己
        openCartographyTableOther(player, player);
    }

    @Command(value = "cartographytable <player>")
    @Permission("essentials.cartographytable.other")
    @CommandDescription("为玩家打开一个制图台")
    public void openCartographyTableOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openCartographyTable(target.getLocation(), true);
    }

    @Command(value = "grindstone")
    @Permission("essentials.grindstone")
    @CommandDescription("为自己打开一个砂轮")
    public void openGrindstoneSelf(Player player) {
        openGrindstoneOther(player, player);
    }

    @Command(value = "grindstone <player>")
    @Permission("essentials.grindstone.other")
    @CommandDescription("为玩家打开一个砂轮")
    public void openGrindstoneOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openGrindstone(target.getLocation(), true);
    }

    @Command(value = "loom")
    @Permission("essentials.loom")
    @CommandDescription("为自己打开一个织布机")
    public void openLoomSelf(Player player) {
        openLoomOther(player, player);
    }

    @Command(value = "loom <player>")
    @Permission("essentials.loom.other")
    @CommandDescription("为玩家打开一个织布机")
    public void openLoomOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openLoom(target.getLocation(), true);
    }

    @Command(value = "smithingtable")
    @Permission("essentials.smithingtable")
    @CommandDescription("为自己打开一个锻造台")
    public void openSmithingTableSelf(Player player) {
        openSmithingTableOther(player, player);
    }

    @Command(value = "smithingtable <player>")
    @Permission("essentials.smithingtable.other")
    @CommandDescription("为玩家打开一个锻造台")
    public void openSmithingTableOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openSmithingTable(target.getLocation(), true);
    }

    @Command(value = "stonecutter")
    @Permission("essentials.stonecutter")
    @CommandDescription("为自己打开一个切石机")
    public void openStonecutterSelf(Player player) {
        openStonecutterOther(player, player);
    }

    @Command(value = "stonecutter <player>")
    @Permission("essentials.stonecutter.other")
    @CommandDescription("为玩家打开一个切石机")
    public void openStonecutterOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        target.openStonecutter(target.getLocation(), true);
    }
}
