package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class AnchorCommand {
    @Command(value = "anchor login toggle")
    @Permission("essentials.anchor.login")
    @CommandDescription("切换固定上线位置")
    public void login(Player player) {
        login(player, player);
    }

    @Command(value = "anchor login toggle <player>")
    @Permission("essentials.anchor.login.other")
    @CommandDescription("切换固定上线位置")
    public void login(CommandSender sender, @Argument("player") Player player) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (userdata.toggleAnchorLogin()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tpLogin));
            return;
        }
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.neverTpLogin));
    }

    @Command(value = "anchor respawn toggle")
    @Permission("essentials.anchor.respawn")
    @CommandDescription("切换固定复活位置")
    public void respawn(Player player) {
        respawn(player, player);
    }

    @Command(value = "anchor respawn toggle <player>")
    @Permission("essentials.anchor.respawn.other")
    @CommandDescription("切换固定复活位置")
    public void respawn(CommandSender sender, @Argument("player") Player player) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (userdata.toggleAnchorRespawn()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.respawnPoint));
            return;
        }
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.neverRespawnPoint));
    }
}
