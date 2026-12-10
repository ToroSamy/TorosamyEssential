package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.config.MainConfig;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class RepairCommand {
    @Command(value = "repair")
    @Permission("essentials.repair")
    @CommandDescription("修复玩家手上物品")
    public void repair(Player sender) {
        repairHand(sender);
    }

    @Command(value = "repair hand")
    @Permission("essentials.repair")
    @CommandDescription("修复玩家手上物品")
    public void repairHand(Player player) {
        ItemStack mainHandItem = player.getInventory().getItemInMainHand();

        if (!canRepair(mainHandItem)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.forceEquipError));
            return;
        }

        MainConfig.CommandEconomy economy = ConfigUtil.mainConfig.repair;
        if (!TorosamyEssential.economy.cost(player, economy.economyBypassPermission, economy.economyEnable, economy.economyAmount)) {
            return;
        }

        repair(mainHandItem);
    }

    @Command(value = "repair all")
    @Permission("essentials.repair")
    @CommandDescription("修复玩家全身物品")
    public void repairAll(Player player) {
        int amount = 0;

        List<ItemStack> itemStacks = new ArrayList<>();
        for (ItemStack itemStack : player.getInventory().getContents()) {
            if (itemStack == null) {
                continue;
            }

            if (canRepair(itemStack)) {
                itemStacks.add(itemStack);
                amount += itemStack.getAmount();
            }
        }
        
        double costAmount = amount * ConfigUtil.mainConfig.repair.economyAmount;

        if (!TorosamyEssential.economy.cost(player, ConfigUtil.mainConfig.repair.economyBypassPermission, ConfigUtil.mainConfig.repair.economyEnable, costAmount)) {
            return;
        }

        for (ItemStack itemStack : itemStacks) {
            repair(itemStack);
        }
    }
    
    private boolean canRepair(@NonNull ItemStack item) {
        if (!item.hasItemMeta()) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (!(meta instanceof Damageable damageable)) {
            return false;
        }

        return damageable.hasDamage();
    }
    
    private void repair(ItemStack item) {
        Damageable damageable = (Damageable) item.getItemMeta();
        damageable.setDamage(0);
        item.setItemMeta(damageable);
    }
}
