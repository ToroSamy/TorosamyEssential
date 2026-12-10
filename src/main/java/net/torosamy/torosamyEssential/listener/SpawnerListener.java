package net.torosamy.torosamyEssential.listener;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;

public class SpawnerListener implements Listener {
    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item.getType() != Material.SPAWNER) {
            return;
        }

        if (item.getItemMeta() == null || !(item.getItemMeta() instanceof BlockStateMeta blockStateMeta)) {
            return;
        }

        if (!(blockStateMeta.getBlockState() instanceof CreatureSpawner spawner)) {
            return;
        }

        EntityType type = spawner.getSpawnedType();
        if (type == null) {
            return;
        }

        Player player = event.getPlayer();
        if (!player.hasPermission("essentials.spawner." + type.name().toLowerCase())) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.spawnerPlaceDenied));
            event.setCancelled(true);
            return;
        }

        Block placedBlock = event.getBlockPlaced();
        if (placedBlock.getState() instanceof CreatureSpawner worldSpawner) {
            worldSpawner.setSpawnedType(type);
            worldSpawner.update(true, true);
        }
    }
}
