package net.torosamy.torosamyEssential.utils;


import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.listener.*;

public class ListenerUtil {
    public static void registerListener() {
        TorosamyEssential.getInstance().getServer().getPluginManager().registerEvents(new SpawnerListener(), TorosamyEssential.getInstance());
        TorosamyEssential.getInstance().getServer().getPluginManager().registerEvents(new UpdateListener(), TorosamyEssential.getInstance());
        TorosamyEssential.getInstance().getServer().getPluginManager().registerEvents(new DeathListener(), TorosamyEssential.getInstance());
        TorosamyEssential.getInstance().getServer().getPluginManager().registerEvents(new TeleportListener(), TorosamyEssential.getInstance());
        TorosamyEssential.getInstance().getServer().getPluginManager().registerEvents(new BurnHerListener(), TorosamyEssential.getInstance());
        TorosamyEssential.getInstance().getServer().getPluginManager().registerEvents(new ProtectionListener(), TorosamyEssential.getInstance());
    }
}
