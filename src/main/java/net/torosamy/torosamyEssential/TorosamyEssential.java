package net.torosamy.torosamyEssential;

import net.milkbowl.vault.economy.Economy;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.api.TorosamyEconomy;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.scheduler.CleanDropsTask;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.ListenerUtil;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class TorosamyEssential extends JavaPlugin {
    public static TorosamyEssential instance;
    
    public static TorosamyEconomy economy;
    
    @Override
    public void onEnable() {
        instance = this;
        ConfigUtil.initConfig();
        ConfigUtil.reloadConfig();
        
        
        economy = new TorosamyEconomy(this);
        getServer().getServicesManager().register(Economy.class, economy, this, ServicePriority.Normal);
        
        CommandUtil.registerCommand();
        CommandUtil.WARP_COMMAND.load();
        CommandUtil.WORTH_COMMAND.load();
        ListenerUtil.registerListener();
        new CleanDropsTask().runTaskTimer(this, 0, 20L);

        EssentialAPI.load();
        
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eTorosamyEssential &a成功开启喵~"));

    }

    @Override
    public void onDisable() {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Userdata userdata = EssentialAPI.getUserdata(onlinePlayer);
            userdata.setLogoutLocation(onlinePlayer.getLocation());
            userdata.updateLastLogoutTime();
        }
        CommandUtil.WARP_COMMAND.save();
        ConfigUtil.saveConfig();
        EssentialAPI.save();
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eTorosamyEssential &c成功关闭喵~"));
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"));
    }
}
