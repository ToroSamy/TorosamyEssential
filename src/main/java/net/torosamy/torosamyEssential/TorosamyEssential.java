package net.torosamy.torosamyEssential;

import net.milkbowl.vault.economy.Economy;
import net.torosamy.torosamyCore.TorosamyCore;
import net.torosamy.torosamyCore.request.RequestManager;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.bridge.BridgeClient;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.api.TorosamyEconomy;
import net.torosamy.torosamyEssential.bridge.BridgeChannel;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.teleport.TeleportRequest;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.ListenerUtil;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class TorosamyEssential extends JavaPlugin {
    private static TorosamyEssential instance;

    private static TorosamyEconomy economy;
    
    @Override
    public void onEnable() {
        instance = this;
        ConfigUtil.initConfig();
        ConfigUtil.reloadConfig();
        
        
        economy = new TorosamyEconomy();
        registerEconomyService();
        
        CommandUtil.registerCommand();
        CommandUtil.WARP_COMMAND.load();
        CommandUtil.WORTH_COMMAND.load();
        ListenerUtil.registerListener();

        EssentialAPI.loadUsers();

        BridgeClient.getInstance().addListener(BridgeChannel.instance);
        if (ConfigUtil.mainConfig.bungee.enabled) {
            BridgeClient.getInstance().start();
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eTorosamyEssential &a成功开启喵~"));

    }

    // 存在其它经济插件时默认不注册, 避免 Vault 取到的 Provider 与本插件内存账目不一致
    private void registerEconomyService() {
        RegisteredServiceProvider<Economy> existing = getServer().getServicesManager().getRegistration(Economy.class);

        if (existing != null) {
            getLogger().warning("检测到已有的 Vault 经济提供者: " + existing.getProvider().getName());

            if (!ConfigUtil.mainConfig.economy.takeOver) {
                getLogger().warning("economy.take-over 为 false, TorosamyEssential 不会注册自己的 Economy 服务");
                return;
            }

            getLogger().warning("economy.take-over 为 true, 将以 Highest 优先级接管 Vault 经济服务");
        }

        getServer().getServicesManager().register(Economy.class, economy, this,
                ConfigUtil.mainConfig.economy.takeOver ? ServicePriority.Highest : ServicePriority.Normal);
    }

    @Override
    public void onDisable() {
        BridgeClient.getInstance().stop();
        BridgeClient.getInstance().removeListener(BridgeChannel.instance);
        RequestManager.clear(TeleportRequest.class);
        // 正常关服时玩家早已在 PlayerQuitEvent 里保存过一次, 这里的循环主要服务于
        // /reload 这类"玩家仍在线、不会触发退出事件"的关闭方式, 因此刻意保留两条保存路径
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Userdata userdata = EssentialAPI.getUserdata(onlinePlayer);
            userdata.setLogoutLocation(onlinePlayer.getLocation());
            userdata.updateLastLogoutTime();
        }
        CommandUtil.WARP_COMMAND.save();
        ConfigUtil.saveConfig();
        // 兜底保存: 覆盖离线期间被改动的账户(如对离线玩家执行 eco give/pay)
        EssentialAPI.save();
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eTorosamyEssential &c成功关闭喵~"));
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"));
    }

    public static TorosamyEconomy getEconomy() {
        return economy;
    }

    public static TorosamyEssential getInstance() {
        return instance;
    }
}
