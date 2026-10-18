package net.torosamy.torosamyEssential.api;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class EssentialAPI {
    public static final Random RANDOM = new Random();
    
    public static final HashMap<String, String> DeathMessage = new HashMap<>();

    private static final ConcurrentHashMap<String, Userdata> userdatas = new ConcurrentHashMap<>();
    
    public static Userdata getUserdata(String playerName) {
        return userdatas.computeIfAbsent(playerName, Userdata::new);
    }
    
    public static Userdata getUserdata(Player player) {
        Userdata userdata = getUserdata(player.getName());

        userdata.update(player);
        
        return userdata;
    }
    
    public static void removeUserdata(String playerName) {
        userdatas.remove(playerName);
    }

    public static boolean hasUserdata(String playerName) {
        return userdatas.containsKey(playerName);
    }
    
    
    public static List<String> getUserdataNames() {
        return userdatas.keySet().stream().toList();
    }
    
    public static void updateUserdata(String playerName, Userdata userdata) {
        userdatas.put(playerName, userdata);
    }
    
    public static int cleanDrops() {
        int totalRemoved = 0;

        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Item) {
                    entity.remove();
                    totalRemoved++;
                }
            }
        }

        return totalRemoved;
    }
    
    public static List<String> getInvisiblePlayer() {
        List<String> list = new ArrayList<>();
        userdatas.forEach((name, data)->{
            if (data.isInvisible()) {
                list.add(name);
            }
        });
        return list;
    }

    
    public static Userdata load(String playerName) {
        File userdataFolder = new File(TorosamyEssential.instance.getDataFolder(), "userdata");

        if (!userdataFolder.exists()) {
            userdataFolder.mkdirs();
            Userdata userdata = new Userdata(playerName);
            userdatas.put(playerName, userdata);
            return userdata;
        }

        File userFile = new File(userdataFolder, playerName + ".yml");
        if (!userFile.exists()) {
            Userdata userdata = new Userdata(playerName);
            userdatas.put(playerName, userdata);
            return userdata;
        }
        
        YamlConfiguration config = YamlConfiguration.loadConfiguration(userFile);
        Userdata userdata = new Userdata(config);
        userdatas.put(playerName, userdata);
        return userdata;
    }

    public static List<ConfigurationSection> getUserdataConfigs() {
        return TorosamyCoreAPI.getConfigs(TorosamyEssential.instance, List.of("userdata")).values().stream().toList();
    }

    public static void save(String playerName) {
        File userdataFolder = new File(TorosamyEssential.instance.getDataFolder(), "userdata");

        if (!userdataFolder.exists()) {
            userdataFolder.mkdirs();
            load(playerName);
        }

        Userdata userdata = userdatas.get(playerName);
        
        File file = new File(userdataFolder, playerName + ".yml");
        YamlConfiguration config = userdata.generateYamlConfiguration();
        try {
            config.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void load() {
        userdatas.clear();
        for (ConfigurationSection it : TorosamyCoreAPI.getConfigs(TorosamyEssential.instance, List.of("userdata")).values()) {
            Userdata userdata = new Userdata(it);
            if (userdata.getPlayerName() == null) {
                continue;
            }
            
            userdatas.put(userdata.getPlayerName(), userdata);
        }
        Bukkit.getConsoleSender().sendMessage(MessageUtil.format(ConfigUtil.langConfig.loadUserdatasMessage.replaceAll("%amount%", String.valueOf(userdatas.size()))));
    }
    
    public static void save() {
        userdatas.forEach((playerName, userdata)-> {
            save(playerName);
        });
    }
    
    public static List<Userdata> getUserdatasByIp(String ip) {
        if (ip == null || ip.isBlank()) {
            return List.of();
        }

        return userdatas.values().stream()
                .filter(userdata -> userdata.getIp().contains(ip))
                .toList();
    }
}
