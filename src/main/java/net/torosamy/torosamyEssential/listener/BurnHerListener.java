package net.torosamy.torosamyEssential.listener;

import net.torosamy.torosamyEssential.commands.FunnyCommand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;


public class BurnHerListener implements Listener {
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntityType() != EntityType.WITCH) {
            return;
        }

        if (!event.getEntity().getScoreboardTags().contains(FunnyCommand.WITCH_TRIAL_TAG)) {
            return;
        }
        
        event.getDrops().clear();

        event.setDroppedExp(0);

        event.getEntity().removeScoreboardTag(FunnyCommand.WITCH_TRIAL_TAG);
    }

    @EventHandler
    public void onWitchPotionAttempt(EntityPotionEffectEvent event) {
        if (event.getEntityType() != EntityType.WITCH) {
            return;
        }

        if (!event.getEntity().getScoreboardTags().contains(FunnyCommand.WITCH_TRIAL_TAG)) {
            return;
        }

        event.setCancelled(true);
    }
    
    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntityType() != EntityType.WITCH) {
            return;
        }

        if (!event.getEntity().getScoreboardTags().contains(FunnyCommand.WITCH_TRIAL_TAG)) {
            return;
        }
        
        if (event.getDamager() instanceof Player) {
            event.setCancelled(true);
        }
    }
}
