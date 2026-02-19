package net.torosamy.torosamyEssential.listener;

import net.torosamy.torosamyEssential.utils.CommandUtil;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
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
        Location location = CommandUtil.SPAWN_COMMAND.getLocation();
        
        if (location == null) {
            return;
        }
        
        if (!victimPlayer.getWorld().getName().equals(location.getWorld().getName())) {
            return;
        }
        
        if (!CommandUtil.SPAWN_COMMAND.inLocation(victimPlayer.getLocation())) {
            return;
        }

        event.setCancelled(true);
    }
}
