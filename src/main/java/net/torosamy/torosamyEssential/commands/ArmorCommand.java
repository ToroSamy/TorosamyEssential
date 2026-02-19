package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.parser.Parser;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArmorCommand {
    private Map<String, Inventory> playerArmors = new HashMap<>();
    
    private final List<String> slots = List.of(
            EquipmentSlot.HEAD.name(), 
            EquipmentSlot.CHEST.name(), 
            EquipmentSlot.LEGS.name(), 
            EquipmentSlot.FEET.name()
    );

    @Command(value = "armor get <player>", requiredSender = Player.class)
    @Permission("essentials.armor")
    @CommandDescription("夺取一名玩家的装备")
    public void getArmor(CommandSender commandSender, @Argument("player") Player target) {
        Player player = (Player) commandSender;
        

        if (target == null || !target.isOnline()) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        Inventory armorInventory = playerArmors.containsKey(target.getName()) ?
                playerArmors.get(target.getName()) :
                Bukkit.createInventory(null, 54, target.getName());

        PlayerInventory inv = target.getInventory();

        ItemStack helmet = inv.getHelmet();
        ItemStack chestplate = inv.getChestplate();
        ItemStack leggings = inv.getLeggings();
        ItemStack boots = inv.getBoots();
        ItemStack offhand = inv.getItemInOffHand();

        if (helmet != null && helmet.getType() != Material.AIR) {
            armorInventory.addItem(helmet);
            inv.setHelmet(null);
        }
        if (chestplate != null && chestplate.getType() != Material.AIR) {
            armorInventory.addItem(chestplate);
            inv.setChestplate(null);
        }
        if (leggings != null && leggings.getType() != Material.AIR) {
            armorInventory.addItem(leggings);
            inv.setLeggings(null);
        }
        if (boots != null && boots.getType() != Material.AIR) {
            armorInventory.addItem(boots);
            inv.setBoots(null);
        }
        if (offhand.getType() != Material.AIR) {
            armorInventory.addItem(offhand);
            inv.setItemInOffHand(null);
        }

        playerArmors.put(target.getName(), armorInventory);

        player.openInventory(armorInventory);
    }
    @Command(value = "armor open <player>", requiredSender = Player.class)
    @Permission("essentials.armor")
    @CommandDescription("打开已保存的玩家装备栏")
    public void openArmor(CommandSender commandSender, @Argument("player") Player target) {
        Player player = (Player) commandSender;

        if (!playerArmors.containsKey(target.getName())) {
            getArmor(commandSender, target);
            return;
        }

        Inventory inventory = playerArmors.get(target.getName());
        player.openInventory(inventory);
    }

    @Command(value = "armor remove <player>", requiredSender = Player.class)
    @Permission("essentials.armor")
    @CommandDescription("删除已保存的玩家装备栏")
    public void removeArmor(CommandSender commandSender, @Argument("player") String targetName) {
        playerArmors.remove(targetName);
    }

    @Command(value = "equip <player> [slot]")
    @Permission("essentials.equip")
    @CommandDescription("将手中的物品戴上去")
    public void equipItem(CommandSender commandSender, @Argument("player") Player player, @Argument(value = "slot",suggestions = "slot", parserName = "slot")@Default("HEAD") EquipmentSlot slot) {
        if (player == null || !player.isOnline()) {
            return;
        }
        
        PlayerInventory inventory = player.getInventory();

        ItemStack handItem = inventory.getItemInMainHand();

        if (handItem.getType().isAir()) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.forceEquipError));
            return;
        }
        
        ItemStack equipItem = inventory.getItem(slot);
        
        inventory.setItem(slot, handItem);

        inventory.setItemInMainHand(equipItem);

        commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.forceEquipSuccessful));
    }
    
    @Command(value = "hat")
    @Permission("essentials.hat")
    @CommandDescription("将手中的物品戴在头上")
    public void hat(Player player) {
        equipItem(player, player, EquipmentSlot.HEAD);
    }
    
    @Suggestions("slot")
    public List<String> suggestionSlot(CommandContext<CommandSender> context, CommandInput input) {
        return slots;
    }
    

    @Parser(name = "slot")
    public EquipmentSlot parserSlot(CommandContext<CommandSender> context, CommandInput input) {
        String slot = input.readString();
        
        if (EquipmentSlot.CHEST.name().equals(slot)) {
            return EquipmentSlot.CHEST;
        }

        if (EquipmentSlot.LEGS.name().equals(slot)) {
            return EquipmentSlot.LEGS;
        }

        if (EquipmentSlot.FEET.name().equals(slot)) {
            return EquipmentSlot.FEET;
        }
        
        return EquipmentSlot.HEAD;
    }
}
