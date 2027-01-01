package net.torosamy.torosamyEssential.listener;


import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.DeathMessageUtil;
import net.torosamy.torosamyEssential.utils.VanishUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.net.InetSocketAddress;
import java.util.List;

public class UpdateListener implements Listener {
    private static int maxOnline = 0;

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        Userdata userdata = EssentialAPI.getUserdata(player);
        
        setLoginLocation(event, userdata);
        restoreInvisible(player, userdata);

        userdata.updateLastLoginTime();

        InetSocketAddress address = player.getAddress();
        if (address != null) {
            userdata.addIp(address.getHostString());
        }
        
        VanishUtil.hideVanishedFrom(player);

        List<String> names = Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        if (maxOnline >= names.size()) {
           return;
        }

        maxOnline = names.size();

        String message = ConfigUtil.langConfig.list
                .replace("%now%", String.valueOf(names.size()))
                .replace("%list%", String.join(", ", names));

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(message));
    }
    
    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        Userdata userdata = EssentialAPI.getUserdata(e.getPlayer());
        userdata.setLogoutLocation(e.getPlayer().getLocation());
        userdata.updateLastLogoutTime();
 
        userdata.save();

        DeathMessageUtil.clear(e.getPlayer().getName());
        VanishUtil.forget(e.getPlayer());
    }


    private void setLoginLocation(PlayerJoinEvent event, Userdata userdata) {
        Player player = event.getPlayer();

        if (!player.hasPlayedBefore()) {
            Location location = ConfigUtil.mainConfig.spawn;
            if (location != null && location.getWorld() != null) {
                player.teleport(location);
            }
            return;
        }
        
        if (!ConfigUtil.mainConfig.anchorLogin.enable) {
            return;
        }

        if (ConfigUtil.mainConfig.anchorLogin.ignoredPlayers.contains(player.getName())) {
            return;
        }
        
        if (!userdata.isAnchorLogin()) {
            return;
        }

        Location location = ConfigUtil.mainConfig.anchorLogin.location;

        if (location != null && location.getWorld() != null) {
            player.teleport(location);
        }
    }

    private void restoreInvisible(Player player, Userdata userdata) {
        if (!userdata.isInvisible()) {
            return;
        }

        if (!player.hasPermission(VanishUtil.COMMAND_PERMISSION)) {
            userdata.toggleInvisible();
            return;
        }

        VanishUtil.apply(player);
    }
}
