package net.torosamy.torosamyEssential.listener;

import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FastOpenChestListener implements Listener {
    private final Map<UUID, Integer> openedSlots = new HashMap<>();   // 只在主线程访问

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

        openedSlots.put(player.getUniqueId(), heldSlot);
        player.openInventory(shulkerBox.getInventory());
        event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!openedSlots.containsKey(player.getUniqueId())) {
            return;
        }

        int topSize = event.getView().getTopInventory().getSize();
        if (event.getRawSlots().stream().anyMatch(slot -> slot >= topSize)) {
            event.setCancelled(true);
        }
    }
    
    private Boolean isShulkerBox(Material material) {
        return material.name().endsWith("_SHULKER_BOX") || material == Material.SHULKER_BOX;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!openedSlots.containsKey(player.getUniqueId())) {
            return;
        }

        Inventory clicked = event.getClickedInventory();
        if (clicked != null && clicked.getType() == InventoryType.PLAYER) {
            event.setCancelled(true);
            return;
        }

        if (event.getClick().isKeyboardClick()) {   // 数字键把物品换进快捷栏
            event.setCancelled(true);
        }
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
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        Integer slot = openedSlots.remove(player.getUniqueId());
        if (slot == null) {
            return;
        }

        ItemStack current = player.getInventory().getItem(slot);
        if (current == null || !isShulkerBox(current.getType())) {
            return;   // 期间物品已被移动/清空，直接放弃写回
        }

        if (!(current.getItemMeta() instanceof BlockStateMeta blockStateMeta)
                || !(blockStateMeta.getBlockState() instanceof ShulkerBox box)) {
            return;
        }

        box.getInventory().setContents(event.getInventory().getContents());
        blockStateMeta.setBlockState(box);
        current.setItemMeta(blockStateMeta);   // 写回当前槽位上的那个对象
    }
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        openedSlots.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        openedSlots.remove(event.getEntity().getUniqueId());
    }
}
