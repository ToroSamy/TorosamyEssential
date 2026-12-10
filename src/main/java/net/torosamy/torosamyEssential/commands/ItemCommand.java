package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.Material;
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

public class ItemCommand {
    @Command(value = "clear")
    @Permission("essentials.clear")
    @CommandDescription("取走玩家原版物品")
    public void clearSelfBag(Player player) {
        clearBag(player, player);
    }
    @Command(value = "clear <player>")
    @Permission("essentials.clear")
    @CommandDescription("取走玩家原版物品")
    public void clearPlayerBag(CommandSender sender, @Argument("player") Player player) {
        clearBag(sender, player);
    }

    public void clearBag(CommandSender sender, Player player) {
        if (!player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        int size = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                size++;
            }
        }

        player.getInventory().clear();

        String message = ConfigUtil.langConfig.clearPlayerBag
                .replace("%player_name%", player.getName())
                .replace("%amount%", String.valueOf(size));

        sender.sendMessage(MessageUtil.component(message));
        if (!player.getName().equals(sender.getName())) {
            player.sendMessage(MessageUtil.component(message));
        }
    }
    @Command(value = "clear <player> <item> <amount>")
    @Permission("essentials.clear")
    @CommandDescription("取走玩家原版物品")
    public void clearItem(CommandSender sender, @Argument("player") Player player, @Argument(value = "item",suggestions = "material") String itemName, @Argument("amount") Integer amount) {
        if (!player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (amount <= 0) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        Material material = Material.getMaterial(itemName.toUpperCase());
        if (material == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.itemMaterialUnknown.replace("%item%", itemName)));
            return;
        }

        List<String> scripts = List.of("[item] [take] " + itemName.toUpperCase() + " " + amount);
        if (!TorosamyCoreAPI.runScripts(player, scripts)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.itemTakeFailed
                    .replace("%item%", material.name())));
            return;
        }

        String message = ConfigUtil.langConfig.clearPlayerItem
                .replace("%player_name%", player.getName())
                .replace("%amount%", String.valueOf(amount))
                .replace("%item%", material.name());

        sender.sendMessage(MessageUtil.component(message));
        if (!player.getName().equals(sender.getName())) {
            player.sendMessage(MessageUtil.component(message));
        }
    }

    @Command(value = "hand drop <player> [amount]")
    @Permission("essentials.hand.drop")
    @CommandDescription("丢弃玩家指定数量手中物品")
    public void dropItem(CommandSender sender, @Argument("player") Player player, @Argument("amount")@Default("-1") Integer amount) {
        if (player == null || !player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (amount <= 0) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        ItemStack handItem =  player.getEquipment().getItemInMainHand();
        
        if (handItem.getType() == Material.AIR) {
            return;
        }
        
        int dropAmount = amount > handItem.getAmount() ? handItem.getAmount() : amount;
        
        ItemStack droppedStack = handItem.clone();
        droppedStack.setAmount(dropAmount);

        Location dropLocation = player.getEyeLocation();

        Item droppedItem = player.getWorld().dropItem(dropLocation, droppedStack);

        Vector direction = player.getLocation().getDirection();

        direction.multiply(0.3).add(new Vector(0, 0.1, 0));
        
        droppedItem.setVelocity(direction);
        
        if (handItem.getAmount() > dropAmount) {
            handItem.setAmount(handItem.getAmount() - dropAmount);
            return;
        }

        player.getInventory().setItemInMainHand(null);
    }
    
    @Command(value = "hand clear <player> [amount]")
    @Permission("essentials.hand.clear")
    @CommandDescription("消耗玩家指定数量手中物品")
    public void clearItemOther(CommandSender sender, @Argument("player") Player player, @Argument("amount")@Default("0") Integer amount) {
        clearItem(sender, player, amount);
    }
    
    private void clearItem(CommandSender sender, Player player, Integer amount) {
        if (!player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        ItemStack item = player.getEquipment().getItemInMainHand();
        
        if (item.getType() == Material.AIR) {
            return;
        }

        if (item.getAmount() < amount) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        
        if (amount <= 0) {
            item.setAmount(0);
            return;
        }
        
        item.setAmount(item.getAmount() - amount);
    }

    @Command(value = "hand give <amount> <player> [message]")
    @Permission("essentials.hand.give")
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
    
    @Command(value = "spawn-drops <item> <player> [amount]")
    @Permission("essentials.spawn-drops")
    @CommandDescription("在玩家地上生成指定物品")
    public void giveItemSelf(CommandSender sender, @Argument(value = "item",suggestions = "material")String item, @Argument("player")Player player, @Argument("amount")@Default("1") Integer amount) {
        if (amount < 1) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        
        
        Material material = Material.matchMaterial(item.toUpperCase());
        
        if (material == null || material == Material.AIR) {
            return;
        }

        ItemStack stack = new ItemStack(material, amount);
        
        player.getWorld().dropItemNaturally(player.getLocation(), stack);
    }
    
    
    @Command(value = "spawner <player> <entity> [amount] [message]")
    @Permission("essentials.spawner")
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

        EntityType type = EntityType.valueOf(typeName.toLowerCase());

        if (!type.isSpawnable()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.entityNotSpawnable
                    .replace("%entity%", typeName)));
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

        int amountGiven = itemToGive.getAmount();

        boolean isSelf = player.getName().equals(sender.getName());

        if (!remaining.isEmpty()) {
            ItemStack leftoverStack = remaining.get(0);

            amountGiven = itemToGive.getAmount() - leftoverStack.getAmount();

            String moreItemMessage = ConfigUtil.langConfig.itemMoreLost;

            if (ConfigUtil.mainConfig.giveMoreItemDropGround) {
                player.getWorld().dropItemNaturally(player.getLocation(), leftoverStack);

                moreItemMessage = ConfigUtil.langConfig.itemMoreDrop;
            }


            moreItemMessage = MessageUtil.format(player, moreItemMessage.replace("%player_name%", player.getName())
                    .replace("%item%", itemToGive.getType().name())
                    .replace("%amount%", String.valueOf(leftoverStack.getAmount())));

            sender.sendMessage(moreItemMessage);

            if (!isSelf) {
                player.sendMessage(moreItemMessage);
            }
        }

        String message = ConfigUtil.langConfig.givePlayerItem
                .replace("%player_name%", player.getName())
                .replace("%amount%", String.valueOf(amountGiven))
                .replace("%item%", itemToGive.getType().name());

        sender.sendMessage(MessageUtil.component(message));
        if (!player.getName().equals(sender.getName()) && successMessage) {
            player.sendMessage(MessageUtil.component(message));
        }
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
