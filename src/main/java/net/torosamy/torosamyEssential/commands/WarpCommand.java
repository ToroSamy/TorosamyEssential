package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WarpCommand {
    private Map<String, Location> warps = new HashMap<>();

    @Command(value = "setwarp <name>")
    @Permission("essentials.setwarp")
    @CommandDescription("设置传送地标")
    public void setWarp(Player player, @Argument("name") String warpName) {
        warps.put(warpName, player.getLocation());
        
        Bukkit.getScheduler().runTaskAsynchronously(
                TorosamyEssential.instance, CommandUtil.WARP_COMMAND::save
        );
        
        player.sendMessage(MessageUtil.format(player, ConfigUtil.langConfig.warpSetSuccessful.replaceAll("%warp_name%", warpName)));
    }


    @Command(value = "delwarp <name>")
    @Permission("essentials.delwarp")
    @CommandDescription("删除传送地标")
    public void delWarp(CommandSender sender, @Argument(value = "name",suggestions = "warps") String warpName) {
        if (!warps.containsKey(warpName)) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.warpNotFound));
            return;
        }
        
        warps.remove(warpName);
        sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.warpDeleteSuccessful.replaceAll("%warp_name%", warpName)));
    }

    @Command(value = "warps")
    @Permission("essentials.warps")
    @CommandDescription("查看所有地标")
    public void warps(CommandSender sender) {
        if (warps.isEmpty()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.warpNotSetAny));
            return;
        }
        
        String warpList = String.join(", ", warps.keySet().stream().toList());
        
        String message = ConfigUtil.langConfig.warpLookupAllNames.replaceAll("%holder%", warpList);
        
        sender.sendMessage(MessageUtil.format(message));
    }

    @Command(value = "warp <name>")
    @Permission("essentials.warp")
    @CommandDescription("传送到指定传送点")
    public void warp(Player player, @Argument(value = "name", suggestions = "warps") String warpName) {
        if (!warps.containsKey(warpName)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.warpNotFound));
            return;
        }


        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.cooldown, player, warps.get(warpName))) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportTaskUnsafe));
        }
    }

    public void load() {
        warps.clear();

        YamlConfiguration config = new ConfigFile(TorosamyEssential.instance, "teleport-data.yml").getConfig();

        ConfigurationSection section = config.getConfigurationSection("warps");
        if (section == null) {
            return;
        }
        
        section.getKeys(false).forEach(warpName-> {
            final double x = section.getDouble(warpName + ".x", 0);
            final double y = section.getDouble(warpName + ".y", 0);
            final double z = section.getDouble(warpName + ".z", 0);
            final float pitch = (float) section.getDouble(warpName + ".pitch", 0);
            final float yaw = (float) section.getDouble(warpName + ".yaw", 0);
            String worldName = section.getString(warpName + ".world", "world");

            World world = Bukkit.getWorld(worldName);

            Location location = new Location(world, x, y, z, yaw, pitch);
            warps.put(warpName, location);
        });
    }
    
    public void save() {
        ConfigFile configFile = new ConfigFile(TorosamyEssential.instance, "teleport-data.yml");
        YamlConfiguration config = configFile.getConfig();
        
        if (!warps.isEmpty()) {
            warps.forEach((warpName, location)-> {
                config.set("warps."+ warpName +".x", location.getX());
                config.set("warps."+ warpName +".y", location.getY());
                config.set("warps."+ warpName +".z", location.getZ());
                config.set("warps."+ warpName +".yaw", location.getYaw());
                config.set("warps."+ warpName +".pitch", location.getPitch());
                config.set("warps."+ warpName +".world", location.getWorld().getName());
            });
        }else {
            config.set("warps", warps);
        }
        
        try {
            config.save(configFile.getFile());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    @Suggestions("warps")
    public List<String> suggestWarps(CommandContext<CommandSender> context, CommandInput input) {
        List<String> suggestions = new ArrayList<>();
        String currentInput = input.remainingInput();

        for (String warpName : warps.keySet()) {
            if (currentInput.isEmpty()) {
                suggestions.add(warpName);
            }
        }

        return suggestions;
    }
}
