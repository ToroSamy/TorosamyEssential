package net.torosamy.torosamyEssential.listener;

import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class ProtectionListener implements Listener {
    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        Entity victim = event.getEntity();
        if (!(victim instanceof Player victimPlayer)) {
            return; 
        }

        Location spawn = ConfigUtil.mainConfig.spawn;

        if (spawn == null) {
            return;
        }

        World world = spawn.getWorld();

        if (world == null) {
            return;
        }

        if (!victimPlayer.getWorld().getName().equals(world.getName())) {
            return;
        }

        Location location = victimPlayer.getLocation();

        if (!location.getWorld().equals(ConfigUtil.mainConfig.spawn.getWorld())) {
            return;
        }

        if (location.distanceSquared(spawn) > ConfigUtil.mainConfig.spawnProtectRadius * ConfigUtil.mainConfig.spawnProtectRadius) {
            return;
        }


        event.setCancelled(true);
    }
}
