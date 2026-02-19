package net.torosamy.torosamyEssential.listener;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.CommandUtil;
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
        
        String message = EssentialAPI.DeathMessage.get(player.getName());
        if (message == null || message.isEmpty()) {
            return;
        }
        EssentialAPI.DeathMessage.remove(player.getName());
        event.setDeathMessage(message);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        Userdata userdata = EssentialAPI.getUserdata(player);
        
        if (ConfigUtil.mainConfig.respawnPoint.enable && userdata.isRespawnPoint()) {
            Location location = CommandUtil.FIXED_RESPAWN_COMMAND.getLocation();
            if (location != null && location.getWorld() != null) {
                event.setRespawnLocation(location);
            }
        }
    }
}