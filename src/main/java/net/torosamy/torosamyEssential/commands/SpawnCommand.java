package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

import java.io.IOException;

public class SpawnCommand {
    private Location spawnLocation = null;
    
    private double PROTECTION_RADIUS_SQUARED = 0;
    
    @Command(value = "setspawn", requiredSender = Player.class)
    @Permission("essentials.setspawn")
    @CommandDescription("设置spawn")
    public void setSpawn(CommandSender sender) {
        Player player = (Player) sender;

        spawnLocation = player.getLocation();

        ConfigFile configFile = new ConfigFile(TorosamyEssential.instance, "teleport-data.yml");
        YamlConfiguration config = configFile.getConfig();
        
        config.set("spawn.x", spawnLocation.getX());
        config.set("spawn.y", spawnLocation.getY());
        config.set("spawn.z", spawnLocation.getZ());
        config.set("spawn.yaw", spawnLocation.getYaw());
        config.set("spawn.pitch", spawnLocation.getPitch());
        config.set("spawn.world", spawnLocation.getWorld().getName());

        try {
            config.save(configFile.getFile());
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.spawnSetSuccessful));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Command(value = "spawn", requiredSender = Player.class)
    @Permission("essentials.spawn")
    @CommandDescription("传送到spawn")
    public void spawn(CommandSender sender) {
        if (spawnLocation == null) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.spawnNotSetAny));
            return;
        }
        
        Player player = (Player) sender;

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.cooldown, player, spawnLocation)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportTaskUnsafe));
        }
    }

    public void load() {
        YamlConfiguration config = new ConfigFile(TorosamyEssential.instance, "teleport-data.yml").getConfig();

        ConfigurationSection section = config.getConfigurationSection("spawn");
        if (section == null) {
            spawnLocation = null;
            return;
        }

        final double x = config.getDouble("spawn.x", 0);
        final double y = config.getDouble("spawn.y", 0);
        final double z = config.getDouble("spawn.z", 0);
        final float pitch = (float) config.getDouble("spawn.pitch", 0);
        final float yaw = (float) config.getDouble("spawn.yaw", 0);
        String worldName = config.getString("spawn.world", "world");
        World world = Bukkit.getWorld(worldName);
        spawnLocation = new Location(world, x, y, z, yaw, pitch);
        PROTECTION_RADIUS_SQUARED = ConfigUtil.mainConfig.spawnProtectRadius * ConfigUtil.mainConfig.spawnProtectRadius;
    }
    
    public Location getLocation() {
        return spawnLocation;
    }
    
    public boolean inLocation(Location location) {
        if (!location.getWorld().equals(spawnLocation.getWorld())) {
            return false;
        }
        
        return location.distanceSquared(spawnLocation) <= PROTECTION_RADIUS_SQUARED;
    }
}
