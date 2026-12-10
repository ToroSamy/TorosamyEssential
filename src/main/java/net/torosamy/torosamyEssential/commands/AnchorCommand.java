package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class AnchorCommand {
    @Command(value = "anchor login toggle")
    @Permission("essentials.anchor.login")
    @CommandDescription("切换固定上线位置")
    public void login(Player player) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (userdata.toggleTpLogin()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tpLogin));
            return;
        }
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.neverTpLogin));
    }

    @Command(value = "anchor respawn toggle")
    @Permission("essentials.anchor.respawn")
    @CommandDescription("切换固定复活位置")
    public void respawn(Player player) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (userdata.toggleRespawnPoint()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.respawnPoint));
            return;
        }
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.neverRespawnPoint));
    }
}
