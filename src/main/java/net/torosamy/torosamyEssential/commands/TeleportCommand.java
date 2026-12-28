package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.request.RequestManager;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.teleport.TeleportRequest;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.parser.Parser;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.List;

public class TeleportCommand {
    @Command(value = "tpa <player>")
    @Permission("essentials.tpa")
    @CommandDescription("请求传送到玩家位置")
    public void teleportPlayer(Player sender, @Argument("player") Player receiver) {
        sendTeleportRequest(sender, receiver, false);
    }

    
    @Command(value = "tpahere <player>")
    @Permission("essentials.tpahere")
    @CommandDescription("请求玩家传送到当前位置")
    public void teleportHere(Player sender, @Argument("player") Player receiver) {
        sendTeleportRequest(sender, receiver, true);
    }

    private void sendTeleportRequest(Player sender, Player receiver, boolean tpHere) {
        if (!teleportApply(sender, receiver)) {
            return;
        }


        if (!RequestManager.sendRequest(new TeleportRequest(sender, receiver, tpHere))) {
            return;
        }

        if (!EssentialAPI.getUserdata(receiver).isAutoAcceptTeleport()) {
            return;
        }

        RequestManager.acceptRequest(receiver.getName(), sender.getName(), TeleportRequest.class);
    }

    private boolean teleportApply(Player sender, Player receiver) {
        Userdata senderUserdata = EssentialAPI.getUserdata(sender);

        if (senderUserdata.isTeleportRequestSilence()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfSilence));
            return false;
        }

        Userdata receiverUserdata = EssentialAPI.getUserdata(receiver);

        if (receiverUserdata.isTeleportRequestSilence()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportOtherSilence));
            return false;
        }

        if (receiverUserdata.isIgnoredTeleport(sender.getName())) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportOtherIgnored));
            return false;
        }

        if (senderUserdata.isIgnoredTeleport(receiver.getName())) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportSelfIgnored));
            return false;
        }

        return true;
    }

    @Command(value = "tpacancel <player>")
    @Permission("essentials.tpacancel")
    @CommandDescription("取消向玩家发送的请求")
    public void tpacancel(Player sender, @Argument("player") String receiverName) {
        if (RequestManager.cancelRequest(receiverName, sender.getName(), TeleportRequest.class)) {
            return;
        }
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestNotFound));
    }

    @Command(value = "tpaccept <player>")
    @Permission("essentials.tpaccept")
    @CommandDescription("接受指定玩家发起的传送请求")
    public void tpacceptFrom(Player player, @Argument("player") Player sender) {
        if (!handleRequest(player, sender.getName())) {
            return;
        }
        if (RequestManager.acceptRequest(player.getName(), sender.getName(), TeleportRequest.class)) {
            return;
        }
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestNotFound));
    }

    @Command(value = "tpdeny <player>")
    @Permission("essentials.tpdeny")
    @CommandDescription("拒绝指定玩家发起的传送请求")
    public void tpdenyFrom(Player player, @Argument("player") Player sender) {
        if (!handleRequest(player, sender.getName())) {
            return;
        }
        if (RequestManager.denyRequest(player.getName(), sender.getName(), TeleportRequest.class)) {
            return;
        }

        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestNotFound));
    }


    private boolean handleRequest(Player receiver, String senderName) {
        Userdata receiverUserdata = EssentialAPI.getUserdata(receiver);

        if (receiverUserdata.isTeleportRequestSilence()) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfSilence));
            return false;
        }

        Userdata senderUserdata = EssentialAPI.getUserdata(senderName);

        if (senderUserdata.isTeleportRequestSilence()) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportOtherSilence));
            return false;
        }

        if (receiverUserdata.isIgnoredTeleport(senderName)) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfIgnored));
            return false;
        }

        if (senderUserdata.isIgnoredTeleport(receiver.getName())) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportOtherIgnored));
            return false;
        }
        return true;
    }


    @Command(value = "tpignore <player>")
    @Permission("essentials.tpignore")
    @CommandDescription("屏蔽某位玩家的传送请求")
    public void tpIgnore(Player commandSender, @Argument("player") String playerName) {
        String targetName = InfoUtil.formatName(playerName);

        if (targetName == null) {
            commandSender.sendMessage(MessageUtil.component(MessageUtil.invalidName()));
            return;
        }

        if (commandSender.getName().equalsIgnoreCase(targetName)) {
            commandSender.sendMessage(MessageUtil.component(MessageUtil.invalidTarget()));
            return;
        }

        Userdata userdata = EssentialAPI.getUserdata(commandSender);

        if (userdata.toggleTeleportRequestIgnore(targetName)) {
            RequestManager.clearByName(targetName, commandSender.getName(), TeleportRequest.class);
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportIgnored.replace("%player_name%", targetName)));
            return;
        }

        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportCancelIgnored.replace("%player_name%", targetName)));
    }
    
    @Command(value = "tptoggle")
    @Permission("essentials.tptoggle")
    @CommandDescription("切换传送静默模式")
    public void tpToggle(Player commandSender) {
        Userdata userdata = EssentialAPI.getUserdata(commandSender);

        if (userdata.toggleTeleportRequestSilence()) {
            RequestManager.clearByName(commandSender.getName(), TeleportRequest.class);
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSilence));
            return;
        }

        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportCancelSilence));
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
        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.cancelAutoAcceptTeleport));
    }
    
    @Command(value = "back")
    @Permission("essentials.back")
    @CommandDescription("传送回上一个传送点")
    public void back(Player player) {
        Location lastLocation = EssentialAPI.getUserdata(player).getLastLocation();

        TeleportTask.startTask(ConfigUtil.mainConfig.teleport.teleportWaitSeconds, player, ConfigUtil.mainConfig.teleport.teleportWaitBypassPermission, lastLocation);
    }

    @Command(value = "tphere <player>")
    @Permission("essentials.tphere")
    @CommandDescription("强制玩家传送到这里")
    public void tphere(Player commandSender, @Argument("player") Player receiver) {
        if (commandSender.getName().equals(receiver.getName())) {
            commandSender.sendMessage(MessageUtil.component(MessageUtil.invalidTarget()));
            return;
        }
        
        Player player = Bukkit.getPlayer(receiver.getName());
        
        if (player == null || !player.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(MessageUtil.playerNotFound()));
            return;
        }
        
        player.teleport(commandSender.getLocation());
    }
    @Command(value = "tppos <player> <x> <y> <z> [world] [pitch] [yaw]")
    @Permission("essentials.tppos")
    @CommandDescription("强制玩家传送到指定位置")
    public void tppos(CommandSender commandSender,
                      @Argument("player") Player player,
                      @Argument("x") float x,
                      @Argument("y") float y,
                      @Argument("z") float z,
                      @Argument("pitch") Float pitch,
                      @Argument("yaw") Float yaw,
                      @Argument(value = "world",suggestions = "world") World world) {

        Location location = new Location(
                (world != null) ? world : player.getWorld(),
                x, y, z,
                (yaw != null) ? yaw : player.getLocation().getYaw(),
                (pitch != null) ? pitch : player.getLocation().getPitch()
        );

        TeleportTask.startTask(ConfigUtil.mainConfig.teleport.teleportWaitSeconds, player, ConfigUtil.mainConfig.teleport.teleportWaitBypassPermission, location);
    }

    @Suggestions("world")
    public List<String> suggestionWorld(CommandContext<CommandSender> context, CommandInput input) {
        return Bukkit.getWorlds().stream().map(World::getName).toList();
    }
}
