package net.torosamy.torosamyEssential.listener;


import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.HistoryOnline;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.net.InetSocketAddress;

public class UpdateListener implements Listener {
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
        Userdata userdata = EssentialAPI.getUserdata(e.getPlayer());
        userdata.setLogoutLocation(e.getPlayer().getLocation());
        userdata.updateLastLogoutTime();
 
        userdata.save();
        HistoryOnline.updateHistoryOnline();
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
        
        if (!ConfigUtil.mainConfig.tpLogin.enable) {
            return;
        }
        
        if (!userdata.isTpLogin()) {
            return;
        }

        Location location = ConfigUtil.mainConfig.tpLogin.location;

        if (location != null && location.getWorld() != null) {
            player.teleport(location);
        }
    }

    private void restoreInvisible(Player player, Userdata userdata) {
        if (!userdata.isInvisible()) {
            return;
        }

        if (!player.hasPermission("essentials.invisible")) {
            userdata.toggleInvisible();
            return;
        }

        player.addPotionEffect(new PotionEffect(
                PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 1, false, false
        ), true);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!online.equals(player)) {
                online.hidePlayer(TorosamyEssential.instance, player);
            }
        }
    }
}
