package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class SpawnCommand {
    @Command(value = "setspawn")
    @Permission("essentials.setspawn")
    @CommandDescription("设置spawn")
    public void setSpawn(Player player) {
        ConfigUtil.mainConfig.spawn = player.getLocation();

        ConfigUtil.saveConfig();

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

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.cooldown, player, ConfigUtil.mainConfig.spawn)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportTaskUnsafe));
        }
    }
}
