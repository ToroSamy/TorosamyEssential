package net.torosamy.torosamyEssential.commands;


import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

import java.util.HashMap;

public class WorthCommand {
    private HashMap<Material, Double> itemsWorth = new HashMap<>();

    @Command(value = "sell hand", requiredSender = Player.class)
    @Permission("essentials.sell")
    @CommandDescription("出售手上物品")
    public void sellHand(CommandSender sender) {
        Player player = (Player) sender;

        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (!TorosamyCoreAPI.isCustomItem(itemInHand)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.worthNotSet));
            return;
        }


        Material material = itemInHand.getType();

        if (!itemsWorth.containsKey(material)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.worthNotSet));
            return;
        }

        Double singleWorth = itemsWorth.get(material);

        int amount = itemInHand.getAmount();

        
        double worth = singleWorth * amount;

        CommandUtil.ITEM_COMMAND.clearItem(sender, player, material.name(), amount);
        CommandUtil.ECONOMY_COMMAND.giveEconomy(sender, player.getName(), worth, true, true);
    }


    @Command(value = "sell all", requiredSender = Player.class)
    @Permission("essentials.all")
    @CommandDescription("出售背包里所有手上对应物品")
    public void sellBag(CommandSender sender) {
        Player player = (Player) sender;

        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (!TorosamyCoreAPI.isCustomItem(itemInHand)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.worthNotSet));
            return;
        }


        Material material = itemInHand.getType();
        
        if (!itemsWorth.containsKey(material)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.worthNotSet));
            return;
        }
        
        int amount = 0;
        
        ItemStack[] contents = player.getInventory().getContents();

        for (ItemStack item : contents) {
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }
            
            if (item.getType() != material) {
                continue;
            }
            
            if (!TorosamyCoreAPI.isCustomItem(item)) {
                continue;
            }
            
            amount += item.getAmount();
        }

        double worth = itemsWorth.get(material) * amount;
        
        CommandUtil.ITEM_COMMAND.clearItem(sender, player, material.name(), amount);
        CommandUtil.ECONOMY_COMMAND.giveEconomy(sender, player.getName(), worth, true, true);
    }
    
    public void load() {
        itemsWorth.clear();
        
        if (!ConfigUtil.mainConfig.worthSystemEnable) {
            return;
        }

        YamlConfiguration yaml = new ConfigFile(TorosamyEssential.instance, "worth.yml").getConfig();

        for (String materialName : yaml.getKeys(false)) {
            double worth = yaml.getDouble(materialName, -1);

            if (worth < 0) {
                continue;
            }
            itemsWorth.put(Material.getMaterial(materialName.toUpperCase()), worth);
        }
    }
}
