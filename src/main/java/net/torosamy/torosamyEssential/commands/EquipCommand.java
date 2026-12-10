package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.parser.Parser;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.List;

public class EquipCommand {
    private final List<String> SLOTS = List.of(
            EquipmentSlot.HEAD.name(),
            EquipmentSlot.CHEST.name(),
            EquipmentSlot.LEGS.name(),
            EquipmentSlot.FEET.name()
    );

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
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.forceEquipError));
            return;
        }

        ItemStack equipItem = inventory.getItem(slot);

        inventory.setItem(slot, handItem);

        inventory.setItemInMainHand(equipItem);

        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.forceEquipSuccessful));
    }

    @Command(value = "hat")
    @Permission("essentials.hat")
    @CommandDescription("将手中的物品戴在头上")
    public void hat(Player player) {
        equipItem(player, player, EquipmentSlot.HEAD);
    }

    @Suggestions("slot")
    public List<String> suggestionSlot(CommandContext<CommandSender> context, CommandInput input) {
        return SLOTS;
    }


    @Parser(name = "slot")
    public EquipmentSlot parserSlot(CommandContext<CommandSender> context, CommandInput input) {
        String slot = input.readString().toUpperCase();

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
