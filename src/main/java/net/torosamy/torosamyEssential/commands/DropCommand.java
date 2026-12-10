package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.incendo.cloud.annotations.*;

public class DropCommand {
    @Command(value = "drop hand <player> [amount]")
    @Permission("essentials.drop.hand")
    @CommandDescription("丢弃玩家指定数量手中物品")
    public void dropItem(CommandSender sender, @Argument("player") Player player, @Argument("amount")@Default("-1") Integer amount) {
        if (player == null || !player.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        ItemStack handItem =  player.getEquipment().getItemInMainHand();

        if (handItem.getType() == Material.AIR) {
            return;
        }

        if (amount == 0 || amount < -1) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        int dropAmount = (amount == -1 || amount > handItem.getAmount()) ?
                handItem.getAmount() : amount;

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
}
