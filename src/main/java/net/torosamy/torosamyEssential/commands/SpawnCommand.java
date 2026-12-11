package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

import java.util.List;

public class SpawnCommand {
    @Command(value = "setspawn")
    @Permission("essentials.setspawn")
    @CommandDescription("设置spawn")
    public void setSpawn(Player player) {
        ConfigUtil.mainConfig.spawn = player.getLocation();

        ConfigFile file = new ConfigFile(TorosamyEssential.getInstance(), "config.yml", List.of());
        YamlConfiguration config = file.getConfig();
        ConfigurationSection section = TorosamyCoreAPI.getConfig(ConfigUtil.mainConfig.spawn);
        config.set("spawn", section);
        file.save(config);

        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.spawnSetSuccessful));
    }

    @Command(value = "spawn")
    @Permission("essentials.spawn")
    @CommandDescription("传送到spawn")
    public void spawn(Player player) {
        if (ConfigUtil.mainConfig.spawn == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.spawnNotSetAny));
            return;
        }

        TeleportTask.startTask(ConfigUtil.mainConfig.teleport.teleportWaitSeconds, player, ConfigUtil.mainConfig.teleport.teleportWaitBypassPermission, ConfigUtil.mainConfig.spawn);
    }
}
