package net.torosamy.torosamyEssential.scheduler;

import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class SpinTask extends BukkitRunnable {
    private static final float ROTATION_STEP = 10.0f;

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Userdata userdata = EssentialAPI.getUserdata(player);

            if (!userdata.isTes()) {
                continue;
            }
            
            Location loc = player.getLocation();

            float newYaw = loc.getYaw() + ROTATION_STEP;

            Location newLoc = loc.clone();
            
            newLoc.setYaw(newYaw);
            
            player.teleport(newLoc);
        }
    }
}
