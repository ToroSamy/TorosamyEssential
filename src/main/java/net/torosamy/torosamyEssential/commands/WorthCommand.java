package net.torosamy.torosamyEssential.commands;


import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

import java.util.HashMap;

public class WorthCommand {
    private final HashMap<Material, Double> itemsWorth = new HashMap<>();

    @Command(value = "sell hand")
    @Permission("essentials.sell.hand")
    @CommandDescription("出售手上物品")
    public void sellHand(Player player) {
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (!TorosamyCoreAPI.isCustomItem(itemInHand)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.worthNotSet));
            return;
        }

        Material material = itemInHand.getType();

        Double singleWorth = itemsWorth.get(material);

        if (singleWorth == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.worthNotSet));
            return;
        }

        int amount = itemInHand.getAmount();

        double worth = singleWorth * amount;

        itemInHand.setAmount(0);
        CommandUtil.ECONOMY_COMMAND.giveEconomy(player, player.getName(), worth, true, true);
    }


    @Command(value = "sell all")
    @Permission("essentials.sell.all")
    @CommandDescription("出售背包里所有手上对应物品")
    public void sellBag(Player player) {
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (!TorosamyCoreAPI.isCustomItem(itemInHand)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.worthNotSet));
            return;
        }


        Material material = itemInHand.getType();

        Double singleWorth = itemsWorth.get(material);

        if (singleWorth == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.worthNotSet));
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
            item.setAmount(0);
        }

        double worth = singleWorth * amount;

        CommandUtil.ECONOMY_COMMAND.giveEconomy(player, player.getName(), worth, true, true);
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
