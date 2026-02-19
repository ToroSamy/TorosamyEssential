package net.torosamy.torosamyEssential.scheduler;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class TimeStopTask extends BukkitRunnable {
    private long ticksElapsed = 0;
    
    private final Player target;
    
    private final Integer ticks;
    
    private final Location oldLocation;

    public TimeStopTask(Player target, Integer seconds, Location oldLocation) {
        this.target = target;
        this.ticks = seconds * 20;
        this.oldLocation = oldLocation;
    }

    @Override
    public void run() {
        if (!target.isOnline() || ticksElapsed >= ticks) {
            this.cancel();
            
            target.removePotionEffect(PotionEffectType.WEAKNESS);
            target.removePotionEffect(PotionEffectType.JUMP_BOOST);
            target.removePotionEffect(PotionEffectType.SLOWNESS);
            
            return;
        }
        
        target.teleport(oldLocation);

        ticksElapsed++;
    }
}
