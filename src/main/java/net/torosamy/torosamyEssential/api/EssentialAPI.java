package net.torosamy.torosamyEssential.api;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class EssentialAPI {
    private static final ConcurrentHashMap<String, Userdata> userdatas = new ConcurrentHashMap<>();
    
    public static @NonNull Userdata getUserdata(String playerName) {
        Userdata userdata = userdatas.get(playerName);

        if (userdata != null) {
            return userdata;
        }

        // 未登记的玩家只返回临时对象 不写入 userdatas
        return new Userdata(playerName);
    }
    
    public static @NonNull Userdata getUserdata(Player player) {
        Userdata userdata = userdatas.computeIfAbsent(player.getName(), Userdata::new);
        userdata.markPersistent();
        userdata.update(player);
        
        return userdata;
    }

    public static boolean hasUserdata(String playerName) {
        return userdatas.containsKey(playerName);
    }


    public static List<String> getUserdataNames() {
        return userdatas.values().stream()
                .filter(Userdata::isPersistent)
                .map(Userdata::getPlayerName)
                .toList();
    }


    public static List<String> invisibleList() {
        return userdatas.values().stream()
                .filter(Userdata::isInvisible)
                .map(Userdata::getPlayerName).toList();
    }

    public static Userdata load(String playerName) {
        File userdataFolder = new File(TorosamyEssential.getInstance().getDataFolder(), "userdata");

        if (!userdataFolder.exists()) {
            userdataFolder.mkdirs();
            return createUserdata(playerName);
        }

        File userFile = new File(userdataFolder, playerName + ".yml");
        if (!userFile.exists()) {
            return createUserdata(playerName);
        }
        
        YamlConfiguration config = YamlConfiguration.loadConfiguration(userFile);
        Userdata userdata = new Userdata(config, playerName);
        userdatas.put(playerName, userdata);
        return userdata;
    }

    private static Userdata createUserdata(String playerName) {
        Userdata userdata = new Userdata(playerName);
        userdata.markPersistent();
        userdatas.put(playerName, userdata);
        return userdata;
    }

    public static List<ConfigurationSection> getUserdataConfigs() {
        return TorosamyCoreAPI.getConfigs(TorosamyEssential.getInstance(), List.of("userdata")).values().stream().toList();
    }



    public static void loadUsers() {
        userdatas.clear();
        for (ConfigurationSection it : TorosamyCoreAPI.getConfigs(TorosamyEssential.getInstance(), List.of("userdata")).values()) {
            String playerName = it.getString("name", null);

            if (playerName == null) {
                continue;
            }

            Userdata userdata = new Userdata(it, playerName);

            userdatas.put(playerName, userdata);
        }
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(ConfigUtil.langConfig.loadUserdatasMessage.replace("%amount%", String.valueOf(userdatas.size()))));
    }
    

    public static void save() {
        userdatas.forEach((playerName, userdata) -> {
            try {
                if (!userdata.isPersistent()) {
                    return;
                }
                userdata.save();
            } catch (Exception e) {
                TorosamyEssential.getInstance().getLogger().log(Level.WARNING, "保存玩家数据失败: " + playerName, e);
            }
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
