package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class FixedRespawnCommand {
    @Command(value = "respawn point toggle")
    @Permission("essentials.respawn.point")
    @CommandDescription("切换固定复活位置")
    public void toggleTpLogin(Player player) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (userdata.toggleRespawnPoint()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.respawnPoint));
            return;
        }
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.neverRespawnPoint));
    }
}
