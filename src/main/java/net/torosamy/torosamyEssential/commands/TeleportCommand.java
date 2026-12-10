package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.request.RequestManager;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.teleport.TeleportRequest;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.*;

public class TeleportCommand {
    @Command(value = "tpa <player>")
    @Permission("essentials.tpa")
    @CommandDescription("请求传送到玩家位置")
    public void tpaPlayer(Player sender, @Argument("player") Player receiver) {
        if (sender.getName().equals(receiver.getName())) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }
        
        if (EssentialAPI.getUserdata(sender).isTeleportRequestSilence()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfSilence));
            return;
        }
        
        if (!receiver.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (EssentialAPI.getUserdata(receiver).isTeleportRequestSilence()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSenderSilence));
            return;
        }

        Userdata receiverUserdata = EssentialAPI.getUserdata(receiver);
        
        if (receiverUserdata.isIgnoredTeleport(sender.getName())) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportBeenIgnored));
            return;
        }
        
        if (EssentialAPI.getUserdata(sender).isIgnoredTeleport(receiver.getName())) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportIgnored));
            return;
        }
        
        if (!RequestManager.getInstance().sendRequest(new TeleportRequest(sender, receiver, false), TeleportRequest.class)) {
            return;
        }

        if (!receiverUserdata.isAutoAcceptTeleport()) {
            return;
        }

        tpaccept(receiver);
    }

    
    @Command(value = "tpahere <player>")
    @Permission("essentials.tpahere")
    @CommandDescription("请求玩家传送到当前位置")
    public void tpahere(Player sender, @Argument("player") Player receiver) {
        if (sender.getName().equals(receiver.getName())) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }
        
        if (EssentialAPI.getUserdata(sender).isTeleportRequestSilence()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfSilence));
            return;
        }


        if (!receiver.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (EssentialAPI.getUserdata(receiver).isTeleportRequestSilence()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSenderSilence));
            return;
        }

        Userdata receiverUserdata = EssentialAPI.getUserdata(receiver);

        if (receiverUserdata.isIgnoredTeleport(sender.getName())) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportBeenIgnored));
            return;
        }

        if (EssentialAPI.getUserdata(sender).isIgnoredTeleport(receiver.getName())) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportIgnored));
            return;
        }

        if (!RequestManager.getInstance().sendRequest(new TeleportRequest(sender, receiver, true), TeleportRequest.class)) {
            return;
        }

        if (!receiverUserdata.isAutoAcceptTeleport()) {
            return;
        }

        tpaccept(receiver);
    }

    @Command(value = "tpacancel <player>")
    @Permission("essentials.tpacancel")
    @CommandDescription("取消向玩家发送的请求")
    public void tpacancel(Player sender, @Argument("player") Player receiver) {
        if (sender.getName().equals(receiver.getName())) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }

        RequestManager instance = RequestManager.getInstance();
        TeleportRequest request = instance.getRequestByReceiverName(receiver.getName(), TeleportRequest.class);
        
        if (request == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestNotFound));
            return;
        }
        
        instance.cancelRequest(request);
    }

    @Command(value = "tpaccept")
    @Permission("essentials.tpaccept")
    @CommandDescription("接受玩家的传送请求")
    public void tpaccept(Player player) {
        if (EssentialAPI.getUserdata(player).isTeleportRequestSilence()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfSilence));
            return;
        }

        RequestManager instance = RequestManager.getInstance();

        TeleportRequest request = instance.getRequestByReceiverName(player.getName(), TeleportRequest.class);

        if (request == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestNotFound));
            return;
        }

        instance.acceptRequest(request);
    }

    @Command(value = "tpdeny")
    @Permission("essentials.tpdeny")
    @CommandDescription("拒绝玩家的传送请求")
    public void tpdeny(Player player) {
        if (EssentialAPI.getUserdata(player).isTeleportRequestSilence()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfSilence));
            return;
        }

        RequestManager instance = RequestManager.getInstance();

        TeleportRequest request = instance.getRequestByReceiverName(player.getName(), TeleportRequest.class);
        
        if (request == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestNotFound));
            return;
        }

        instance.denyRequest(request);
    }

    @Command(value = "tpignore <player>")
    @Permission("essentials.tpignore")
    @CommandDescription("屏蔽某位玩家的传送请求")
    public void tpIgnore(Player commandSender, @Argument("player") String playerName) {
        if (commandSender.getName().equals(playerName)) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }


        Userdata userdata = EssentialAPI.getUserdata(commandSender);
        if (userdata.toggleTeleportRequestIgnore(playerName)) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportIgnored.replace("%player_name%", playerName)));
            return;
        }
        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportCancelIgnored.replace("%player_name%", playerName)));
    }
    
    @Command(value = "tptoggle")
    @Permission("essentials.tptoggle")
    @CommandDescription("切换传送静默模式")
    public void tpToggle(Player commandSender) {
        Userdata userdata = EssentialAPI.getUserdata(commandSender);
        if (userdata.toggleTeleportRequestSilence()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSilence));
            return;
        }
        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportNeverSilence));
    }

    @Command(value = "tpauto")
    @Permission("essentials.tpauto")
    @CommandDescription("切换自动同意传送请求")
    public void tpauto(Player commandSender) {
        Userdata userdata = EssentialAPI.getUserdata(commandSender);
        if (userdata.toggleAutoAcceptTeleport()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.autoAcceptTeleport));
            return;
        }
        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.neverAutoAcceptTeleport));
    }
    
    @Command(value = "back")
    @Permission("essentials.back")
    @CommandDescription("传送回上一个传送点")
    public void back(Player player) {
        Location lastLocation = EssentialAPI.getUserdata(player).getLastLocation();

        TeleportTask.startTask(ConfigUtil.mainConfig.teleport.teleportWaitSeconds, player, lastLocation);
    }

    @Command(value = "tphere <player>")
    @Permission("essentials.tphere")
    @CommandDescription("强制玩家传送到这里")
    public void tphere(Player commandSender, @Argument("player") Player receiver) {
        if (commandSender.getName().equals(receiver.getName())) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }
        
        Player player = Bukkit.getPlayer(receiver.getName());
        
        if (player == null || !player.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        player.teleport(commandSender.getLocation());
    }
}
