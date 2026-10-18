package net.torosamy.torosamyEssential.listener;


import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.HistoryOnline;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.net.InetSocketAddress;

public class UpdateListener implements Listener {
    


    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        Userdata userdata = EssentialAPI.getUserdata(player);
        
        setLoginLocation(event, userdata);
        
        userdata.updateLastLoginTime();

        InetSocketAddress address = player.getAddress();
        
        if (address != null) {
            userdata.addIp(address.getHostString());
        }
        
        for (String it : EssentialAPI.getInvisiblePlayer()) {
            Player op = Bukkit.getPlayer(it);
            
            if (op == null) {
                continue;
            }

            player.hidePlayer(op);
        }

        HistoryOnline.updateHistoryOnline();
    }
    
    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        String name = e.getPlayer().getName();
        Userdata userdata = EssentialAPI.getUserdata(e.getPlayer());
        userdata.setLogoutLocation(e.getPlayer().getLocation());
        userdata.updateLastLogoutTime();
 
        EssentialAPI.save(name);
        HistoryOnline.updateHistoryOnline();
    }
    
 
    private void setLoginLocation(PlayerJoinEvent event, Userdata userdata) {
        Player player = event.getPlayer();

        if (!player.hasPlayedBefore()) {
            Location location = CommandUtil.SPAWN_COMMAND.getLocation();
            if (location != null && location.getWorld() != null) {
                player.teleport(location);
            }
            return;
        }
        
        if (!ConfigUtil.mainConfig.tpLogin.enable) {
            return;
        }
        
        if (!userdata.isTpLogin()) {
            return;
        }

        Location location = CommandUtil.TP_LOGIN_COMMAND.getTpLoginLocation();

        if (location != null && location.getWorld() != null) {
            player.teleport(location);
        }
    }
}
