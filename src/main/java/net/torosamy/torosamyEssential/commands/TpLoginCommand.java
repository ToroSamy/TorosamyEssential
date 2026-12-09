package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class TpLoginCommand {
    @Command(value = "tplogin toggle")
    @Permission("essentials.tplogin")
    @CommandDescription("切换固定上线位置")
    public void toggleTpLogin(Player player) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (userdata.toggleTpLogin()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tpLogin));
            return;
        }
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.neverTpLogin));
    }
}
