package net.torosamy.torosamyEssential.commands;

import net.milkbowl.vault.economy.EconomyResponse;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.TorosamyEconomy;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

import java.util.ArrayList;
import java.util.List;

public class RepairCommand {
    @Command(value = "repair", requiredSender = Player.class)
    @Permission("essentials.repair")
    @CommandDescription("修复玩家手上物品")
    public void repair(CommandSender sender) {
        repairHand(sender);
    }

    @Command(value = "repair hand", requiredSender = Player.class)
    @Permission("essentials.repair")
    @CommandDescription("修复玩家手上物品")
    public void repairHand(CommandSender sender) {
        Player player = (Player) sender;

        PlayerInventory inventory = player.getInventory();

        ItemStack mainHandItem = inventory.getItemInMainHand();

        if (!canRepair(mainHandItem)) {
            sendMessage(player, 0, 0.00);
            return;
        }
        
        if (!ConfigUtil.mainConfig.repair.economy.enable ||
            player.hasPermission(ConfigUtil.mainConfig.repair.economy.bypassPermission)) {
            int amount = 0;
            if (canRepair(mainHandItem)) {
                repair(mainHandItem);
                amount++;
            }

            sendMessage(player, amount, 0.00);
            return;
        }
        TorosamyEconomy economy = TorosamyEssential.economy;
        

        double costAmount = ConfigUtil.mainConfig.repair.economy.amount;

        
        if (!economy.has(player.getName(), costAmount)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.economyDeficiency));
            return;
        }

        EconomyResponse response = economy.withdrawPlayer(player.getName(), costAmount);
        if (response.type == EconomyResponse.ResponseType.FAILURE) {
            player.sendMessage(TorosamyEconomy.getMessage(response.errorMessage, player, costAmount));
            return;
        }
        
        repair(mainHandItem);

        sendMessage(player, 1, costAmount);
    }

    @Command(value = "repair all", requiredSender = Player.class)
    @Permission("essentials.repair")
    @CommandDescription("修复玩家全身物品")
    public void repairAll(CommandSender sender) {
        Player player = (Player) sender;

        PlayerInventory inventory = player.getInventory();
        
        if (!ConfigUtil.mainConfig.repair.economy.enable ||
                player.hasPermission(ConfigUtil.mainConfig.repair.economy.bypassPermission)) {

            int amount = 0;
            for (ItemStack itemStack : inventory.getContents()) {
                if (canRepair(itemStack)) {
                    repair(itemStack);
                    amount++;
                }
            }
            sendMessage(player, amount, 0.00);
            return;
        }


        List<ItemStack> itemStacks = new ArrayList<>();
        for (ItemStack itemStack : inventory.getContents()) {
            if (canRepair(itemStack)) {
                itemStacks.add(itemStack);
            }
        }
        
        double costAmount = itemStacks.size() * ConfigUtil.mainConfig.repair.economy.amount;

        TorosamyEconomy economy = TorosamyEssential.economy;


        if (!economy.has(player.getName(), costAmount)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.economyDeficiency));
            return;
        }

        EconomyResponse response = economy.withdrawPlayer(player.getName(), costAmount);
        if (response.type == EconomyResponse.ResponseType.FAILURE) {
            player.sendMessage(TorosamyEconomy.getMessage(response.errorMessage, player, costAmount));
            return;
        }


        for (ItemStack itemStack : itemStacks) {
            repair(itemStack);
        }

        sendMessage(player, itemStacks.size(), costAmount);
    }
    
    public boolean canRepair(ItemStack item) {
        if (item == null) {
            return false;
        }
        
        if (!item.hasItemMeta()) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (!(meta instanceof Damageable damageable)) {
            return false;
        }

        return damageable.hasDamage();
    }
    
    public void repair(ItemStack item) {
        Damageable damageable = (Damageable) item.getItemMeta();
        damageable.setDamage(0);
        item.setItemMeta(damageable);
    }
    
    public void sendMessage(Player player, int amount, double cost) {
        player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.repairSuccessful
                .replaceAll("%amount%", String.valueOf(amount))
                .replaceAll("%cost%", TorosamyEssential.economy.format(cost))
        ));
    }
}
