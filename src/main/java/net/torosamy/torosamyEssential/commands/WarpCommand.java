package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WarpCommand {
    private final Map<String, Location> warps = new HashMap<>();

    @Command(value = "setwarp <name>")
    @Permission("essentials.setwarp")
    @CommandDescription("设置传送地标")
    public void setWarp(Player player, @Argument("name") String warpName) {
        String realName = InfoUtil.formatName(warpName);

        if (realName == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.invalidName));
            return;
        }

        warps.put(realName, player.getLocation());

        save();

        player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.warpSetSuccessful.replace("%warp_name%", warpName)));
    }


    @Command(value = "delwarp <name>")
    @Permission("essentials.delwarp")
    @CommandDescription("删除传送地标")
    public void delWarp(CommandSender sender, @Argument(value = "name",suggestions = "warps") String warpName) {
        if (!warps.containsKey(warpName)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.warpNotFound));
            return;
        }
        
        warps.remove(warpName);

        save();

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.warpDeleteSuccessful.replace("%warp_name%", warpName)));
    }

    @Command(value = "warps")
    @Permission("essentials.warps")
    @CommandDescription("查看所有地标")
    public void warps(CommandSender sender) {
        if (warps.isEmpty()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.warpNotSetAny));
            return;
        }
        
        String warpList = String.join(", ", warps.keySet().stream().toList());
        
        String message = ConfigUtil.langConfig.warpLookupAllNames.replace("%holder%", warpList);
        
        sender.sendMessage(MessageUtil.component(message));
    }

    @Command(value = "warp <name>")
    @Permission("essentials.warp")
    @CommandDescription("传送到指定传送点")
    public void warp(Player player, @Argument(value = "name", suggestions = "warps") String warpName) {
        if (!warps.containsKey(warpName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.warpNotFound));
            return;
        }

        TeleportTask.startTask(ConfigUtil.mainConfig.teleport.teleportWaitSeconds, player, ConfigUtil.mainConfig.teleport.teleportWaitBypassPermission, warps.get(warpName));
    }

    public void load() {
        warps.clear();

        YamlConfiguration config = new ConfigFile(TorosamyEssential.getInstance(), "warps.yml").getConfig();



        config.getKeys(false).forEach(warpName-> {
            Location location = TorosamyCoreAPI.getLocation(config.getConfigurationSection(warpName));
            if (location == null) {
                return;
            }

            warps.put(warpName, location);
        });
    }
    
    public void save() {
        ConfigFile configFile = new ConfigFile(TorosamyEssential.getInstance(), "warps.yml");

        YamlConfiguration config = new YamlConfiguration();

        if (warps.isEmpty()) {
            configFile.save(config);
            return;
        }


        warps.forEach((warpName, location)-> {
            config.set(warpName, TorosamyCoreAPI.getConfig(location));
        });

        configFile.save(config);
    }


    @Suggestions("warps")
    public List<String> suggestWarps(CommandContext<CommandSender> context, CommandInput input) {
        return warps.keySet().stream().toList();
    }
}
