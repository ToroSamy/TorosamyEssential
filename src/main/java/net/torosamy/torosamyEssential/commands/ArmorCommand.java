package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.incendo.cloud.annotations.*;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

public class ArmorCommand {
    private final Map<String, Inventory> playerArmors = new HashMap<>();

    @Command(value = "armor get <player>")
    @Permission("essentials.armor")
    @CommandDescription("夺取一名玩家的装备")
    public void getArmor(Player player, @Argument("player") Player target) {

        if (target == null || !target.isOnline()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        Inventory armorInventory = getArmorInventory(target.getName());

        PlayerInventory inv = target.getInventory();

        ItemStack helmet = inv.getHelmet();
        ItemStack chestplate = inv.getChestplate();
        ItemStack leggings = inv.getLeggings();
        ItemStack boots = inv.getBoots();
        ItemStack offhand = inv.getItemInOffHand();

        if (helmet.getType() != Material.AIR) {
            armorInventory.addItem(helmet);
            inv.setHelmet(null);
        }
        if (chestplate.getType() != Material.AIR) {
            armorInventory.addItem(chestplate);
            inv.setChestplate(null);
        }
        if (leggings.getType() != Material.AIR) {
            armorInventory.addItem(leggings);
            inv.setLeggings(null);
        }
        if (boots.getType() != Material.AIR) {
            armorInventory.addItem(boots);
            inv.setBoots(null);
        }
        if (offhand.getType() != Material.AIR) {
            armorInventory.addItem(offhand);
            inv.setItemInOffHand(null);
        }

        target.updateInventory();
        playerArmors.put(target.getName(), armorInventory);

        player.openInventory(armorInventory);
    }
    @Command(value = "armor open <player>")
    @Permission("essentials.armor")
    @CommandDescription("打开已保存的玩家装备栏")
    public void openArmor(Player player, @Argument("player") Player target) {
        if (!playerArmors.containsKey(target.getName())) {
            getArmor(player, target);
            return;
        }

        Inventory inventory = playerArmors.get(target.getName());
        player.openInventory(inventory);
    }

    private @NonNull Inventory getArmorInventory(@NonNull String playerName) {
        Inventory inventory = playerArmors.get(playerName);

        if (inventory != null) {
            return inventory;
        }

        return Bukkit.createInventory(null, 54, MessageUtil.component(playerName));
    }

    @Command(value = "armor remove <player>")
    @Permission("essentials.armor")
    @CommandDescription("删除已保存的玩家装备栏")
    public void removeArmor(Player player, @Argument("player") String targetName) {
        playerArmors.remove(targetName);
    }
}
