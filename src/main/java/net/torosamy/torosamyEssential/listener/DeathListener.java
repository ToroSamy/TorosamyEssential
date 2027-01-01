package net.torosamy.torosamyEssential.listener;
import net.kyori.adventure.text.Component;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.DeathMessageUtil;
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
        
        Component message = DeathMessageUtil.take(player.getName());
        if (message == null) {
            return;
        }

        event.deathMessage(message);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!ConfigUtil.mainConfig.anchorRespawn.enable) {
            return;
        }

        Player player = event.getPlayer();

        Userdata userdata = EssentialAPI.getUserdata(player);

        if (!userdata.isAnchorRespawn()) {
            return;
        }

        if (ConfigUtil.mainConfig.anchorRespawn.ignoredPlayers.contains(player.getName())) {
            return;
        }

        Location location = ConfigUtil.mainConfig.anchorRespawn.location;
        if (location != null && location.getWorld() != null) {
            event.setRespawnLocation(location);
        }
    }
}