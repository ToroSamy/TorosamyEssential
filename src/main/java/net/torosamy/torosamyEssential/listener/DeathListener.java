package net.torosamy.torosamyEssential.listener;
import net.kyori.adventure.text.Component;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerRespawnEvent;

public class DeathListener implements Listener {
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        
        Userdata userdata = EssentialAPI.getUserdata(player);
        userdata.setLastLocation(player.getLocation());
        
        Component message = EssentialAPI.DeathMessage.get(player.getName());
        if (message == null) {
            return;
        }
        EssentialAPI.DeathMessage.remove(player.getName());

        event.deathMessage(message);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        Userdata userdata = EssentialAPI.getUserdata(player);
        
        if (ConfigUtil.mainConfig.respawnPoint.enable && userdata.isRespawnPoint()) {
            Location location = ConfigUtil.mainConfig.respawnPoint.location;
            if (location != null && location.getWorld() != null) {
                event.setRespawnLocation(location);
            }
        }
    }
}