package net.torosamy.torosamyEssential.scheduler;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;

public class TimeStopTask extends BukkitRunnable {
    private static final Set<String> PLAYERS = new HashSet<>();

    private long ticksElapsed = 0;
    
    private final Player target;
    
    private final Integer ticks;
    
    private final Location oldLocation;

    public TimeStopTask(Player target, Integer seconds, Location oldLocation) {
        this.target = target;
        this.ticks = seconds * 20;
        this.oldLocation = oldLocation;
        PLAYERS.add(target.getName());
    }

    @Override
    public void run() {
        if (!target.isOnline() || ticksElapsed >= ticks) {
            this.cancel();
            PLAYERS.remove(target.getName());
            target.removePotionEffect(PotionEffectType.WEAKNESS);
            target.removePotionEffect(PotionEffectType.JUMP_BOOST);
            target.removePotionEffect(PotionEffectType.SLOWNESS);
            
            return;
        }
        
        target.teleport(oldLocation);

        ticksElapsed++;
    }

    public static boolean contains(String name) {
        return PLAYERS.contains(name);
    }
}
