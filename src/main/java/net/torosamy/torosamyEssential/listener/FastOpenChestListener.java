package net.torosamy.torosamyEssential.listener;

import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.metadata.FixedMetadataValue;

public class FastOpenChestListener implements Listener {
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        
        if (!player.hasPermission(ConfigUtil.mainConfig.fastOpenShulkerPermission)) {
            return;
        }
        
        if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        ItemStack itemInHand = event.getItem();
        
        if (itemInHand == null) {
            return;
        }
        
        if (!isShulkerBox(itemInHand.getType())) {
            return;
        }

        if (!(itemInHand.getItemMeta() instanceof BlockStateMeta meta)) {
            return;
        }

        if (!(meta.getBlockState() instanceof ShulkerBox shulkerBox)) {
            return;
        }

        int heldSlot = player.getInventory().getHeldItemSlot();
        
        player.openInventory(shulkerBox.getInventory());
        player.setMetadata("open_shulker", new FixedMetadataValue(TorosamyEssential.instance, itemInHand));
        player.setMetadata("open_shulker_slot", new FixedMetadataValue(TorosamyEssential.instance, heldSlot));
        event.setCancelled(true);
    }
    
    private Boolean isShulkerBox(Material material) {
        return material.name().endsWith("_SHULKER_BOX") || material == Material.SHULKER_BOX;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!player.hasMetadata("open_shulker")) {
            return;
        }

        int shulkerSlot = player.getMetadata("open_shulker_slot").getFirst().asInt();
        
        if (event.getSlot() != shulkerSlot) {
            return;
        }
        Inventory inventory = event.getClickedInventory();
        
        if (inventory == null) {
            return;
        }
        
        if (inventory.getType() != InventoryType.PLAYER) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (!player.hasMetadata("open_shulker")) {
            return;
        }

        int shulkerSlot = player.getMetadata("open_shulker_slot").getFirst().asInt();
        
        ItemStack droppedItem = event.getItemDrop().getItemStack();

        ItemStack item = player.getInventory().getItem(shulkerSlot);

        if (item == null) {
            return;
        }

        if (!item.isSimilar(droppedItem)) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        
        if (!player.hasMetadata("open_shulker")) {
            return;
        }

        ItemStack shulkerItem = (ItemStack) player.getMetadata("open_shulker").getFirst().value();
        
        if (shulkerItem != null && shulkerItem.getItemMeta() instanceof BlockStateMeta blockStateMeta) {
            ShulkerBox shulkerBox = (ShulkerBox) blockStateMeta.getBlockState();
            shulkerBox.getInventory().setContents(event.getInventory().getContents());
            blockStateMeta.setBlockState(shulkerBox);
            shulkerItem.setItemMeta(blockStateMeta);
            
            player.removeMetadata("open_shulker", TorosamyEssential.instance);
            player.removeMetadata("open_shulker_slot", TorosamyEssential.instance);
        }
    }
}
