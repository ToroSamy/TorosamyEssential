package net.torosamy.torosamyEssential.utils;


import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.listener.*;

public class ListenerUtil {
    public static void registerListener() {
        TorosamyEssential.instance.getServer().getPluginManager().registerEvents(new SpawnerListener(), TorosamyEssential.instance);
        TorosamyEssential.instance.getServer().getPluginManager().registerEvents(new UpdateListener(), TorosamyEssential.instance);
        TorosamyEssential.instance.getServer().getPluginManager().registerEvents(new DeathListener(), TorosamyEssential.instance);
        TorosamyEssential.instance.getServer().getPluginManager().registerEvents(new TeleportListener(), TorosamyEssential.instance);
        TorosamyEssential.instance.getServer().getPluginManager().registerEvents(new BurnHerListener(), TorosamyEssential.instance);
        TorosamyEssential.instance.getServer().getPluginManager().registerEvents(new ProtectionListener(), TorosamyEssential.instance);
        TorosamyEssential.instance.getServer().getPluginManager().registerEvents(new FastOpenChestListener(), TorosamyEssential.instance);
    }
}
