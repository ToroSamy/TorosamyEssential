package net.torosamy.torosamyEssential.commands;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.util.Vector;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GiveItemCommand {
    @Command(value = "give hand <amount> <player> [message]")
    @Permission("essentials.give")
    @CommandDescription("给玩家指定数量的手上物品")
    public void giveItemOther(CommandSender sender, @Argument("player")Player player, @Argument("amount")Integer amount, @Argument("message")@Default("true") Boolean message) {
        if (amount <= 0) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        ItemStack needToClone = player.getEquipment().getItemInMainHand();

        if (needToClone.getType() == Material.AIR) {
            return;
        }
        ItemStack itemStack = needToClone.clone();

        itemStack.setAmount(amount);

        giveItem(sender, player, itemStack, message);
    }
    
    @Command(value = "give drop <item> <player> [amount]")
    @Permission("essentials.give")
    @CommandDescription("在玩家地上生成指定物品")
    public void giveItemSelf(CommandSender sender, @Argument(value = "item",suggestions = "material")String item, @Argument("player")Player player, @Argument("amount")@Default("1") Integer amount) {
        if (amount < 1) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        Material material = Material.matchMaterial(item.toUpperCase());
        
        if (material == null || material == Material.AIR) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.itemMaterialUnknown.replace("%item%", item)));
            return;
        }

        ItemStack stack = new ItemStack(material, amount);
        
        player.getWorld().dropItemNaturally(player.getLocation(), stack);
    }
    
    
    @Command(value = "give spawner <player> <entity> [amount] [message]")
    @Permission("essentials.give")
    @CommandDescription("给予玩家指定刷怪笼")
    public void giveSpawner(CommandSender sender, @Argument("player") Player player, @Argument(value = "entity",suggestions = "entity") String typeName, @Argument("amount")@Default("1") Integer amount, @Argument("message")@Default("true") Boolean message) {
        if (amount <= 0) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        
        ItemStack itemStack = new ItemStack(Material.SPAWNER, amount);

        if (itemStack.getItemMeta() == null || !(itemStack.getItemMeta() instanceof BlockStateMeta blockStateMeta)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.spawnerItemError));
            return;
        }

        if (!(blockStateMeta.getBlockState() instanceof CreatureSpawner spawner)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.spawnerItemError));
            return;
        }
        EntityType type = Registry.ENTITY_TYPE.get(NamespacedKey.minecraft(typeName.toLowerCase()));


        if (type == null || !type.isSpawnable()) {
            String text = ConfigUtil.langConfig.entityNotSpawnable.replace("%entity%", typeName);
            sender.sendMessage(MessageUtil.component(text));
            return;
        }

        spawner.setSpawnedType(type);

        blockStateMeta.setBlockState(spawner);
        itemStack.setItemMeta(blockStateMeta);
        
        giveItem(sender, player, itemStack, message);
    }
    @Command(value = "give <player> <item> [amount] [message]")
    @Permission("essentials.give")
    @CommandDescription("给予玩家原版物品")
    public void giveItem(CommandSender sender, @Argument("player") Player player, @Argument(value = "item", suggestions = "material") String itemName, @Argument("amount")@Default("1") Integer amount, @Argument("message")@Default("true") Boolean message) {
        Material material = Material.getMaterial(itemName.toUpperCase());
        if (material == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.itemMaterialUnknown.replace("%item%", itemName)));
            return;
        }

        if (amount <= 0) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        
        ItemStack itemToGive = new ItemStack(material, amount);
        
        giveItem(sender, player, itemToGive, message);
    }
    
    
    private void giveItem(CommandSender sender, Player player, ItemStack itemToGive, boolean successMessage) {
        if (!player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        Map<Integer, ItemStack> remaining = player.getInventory().addItem(itemToGive);

        if (handleRemain(remaining, itemToGive, sender, player)) {
            return;
        }

        Component component = InfoUtil.itemMessage(ConfigUtil.langConfig.givePlayerItem, player.getName(), itemToGive.getType().name(), itemToGive.getAmount());
        InfoUtil.sendSameMessage(sender, player, component);
    }

    // 返回: 是否有剩余的物品
    private boolean handleRemain(Map<Integer, ItemStack> remaining, ItemStack itemToGive, CommandSender sender, Player player) {
        if (remaining.isEmpty()) {
            return false;
        }

        int leftoverAmount = remaining.values().stream().mapToInt(ItemStack::getAmount).sum();

        if (!ConfigUtil.mainConfig.giveMoreItemDropGround) {
            Component component = InfoUtil.itemMessage(ConfigUtil.langConfig.itemMoreLost, player.getName(), itemToGive.getType().name(), leftoverAmount);
            InfoUtil.sendSameMessage(sender, player, component);
            return true;
        }

        remaining.values().forEach(stack -> player.getWorld().dropItemNaturally(player.getLocation(), stack));

        Component component = InfoUtil.itemMessage(ConfigUtil.langConfig.itemMoreDrop, player.getName(), itemToGive.getType().name(), leftoverAmount);
        InfoUtil.sendSameMessage(sender, player, component);
        return true;
    }

    @Suggestions("material")
    public List<String> suggestMaterial(CommandContext<CommandSender> context, CommandInput input) {
        return Arrays.stream(Material.values())
                .filter(material -> !material.isLegacy())
                .map(material -> material.name().toLowerCase())
                .collect(Collectors.toList());
    }

    @Suggestions("entity")
    public List<String> suggestEntity(CommandContext<CommandSender> context, CommandInput input) {
        return Arrays.stream(EntityType.values())
                .filter(EntityType::isSpawnable)
                .map(type -> type.name().toLowerCase())
                .collect(Collectors.toList());
    }
}
