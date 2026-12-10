package net.torosamy.torosamyEssential.listener;

import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.scheduler.TimeStopTask;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;

public class TeleportListener implements Listener {
    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if (TimeStopTask.contains(player.getName())) {
            return;
        }

        EssentialAPI.getUserdata(player).setLastLocation(event.getFrom());
    }
}
