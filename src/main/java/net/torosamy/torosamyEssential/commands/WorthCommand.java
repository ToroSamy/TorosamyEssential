package net.torosamy.torosamyEssential.commands;


import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.EconomyResponse;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class WorthCommand {
    private final HashMap<Material, Double> itemsWorth = new HashMap<>();

    @Command(value = "sell hand")
    @Permission("essentials.sell.hand")
    @CommandDescription("出售手上物品")
    public void sellHand(Player player) {
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (TorosamyCoreAPI.isCustomItem(itemInHand)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.worthNotSet));
            return;
        }

        Material material = itemInHand.getType();

        Double singleWorth = itemsWorth.get(material);

        if (singleWorth == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.worthNotSet));
            return;
        }

        if (!handleAddMoney(player, singleWorth * itemInHand.getAmount())) {
            return;
        }

        itemInHand.setAmount(0);
    }


    @Command(value = "sell all")
    @Permission("essentials.sell.all")
    @CommandDescription("出售背包里所有手上对应物品")
    public void sellBag(Player player) {
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (TorosamyCoreAPI.isCustomItem(itemInHand)) {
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
        List<ItemStack> items = new ArrayList<>();

        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < 36; i++) {
            ItemStack item = contents[i];

            if (item == null || item.getType() == Material.AIR) {
                continue;
            }

            if (item.getType() != material) {
                continue;
            }

            if (TorosamyCoreAPI.isCustomItem(item)) {
                continue;
            }

            amount += item.getAmount();
            items.add(item);
        }

        if (!handleAddMoney(player, singleWorth * amount)) {
            return;
        }

        for (ItemStack item : items) {
            item.setAmount(0);
        }
    }

    private boolean handleAddMoney(Player player, double worth) {
        EconomyResponse response = TorosamyEssential.economy.depositPlayer(player.getName(), worth);

        Component component = InfoUtil.economyMessage(response.errorMessage, player, worth);

        player.sendMessage(component);
        Bukkit.getConsoleSender().sendMessage(component);

        return response.type == EconomyResponse.ResponseType.SUCCESS;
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

            Material material = Material.getMaterial(materialName.toUpperCase());
            if (material == null) {
                continue;
            }

            itemsWorth.put(material, worth);
        }
    }
}
