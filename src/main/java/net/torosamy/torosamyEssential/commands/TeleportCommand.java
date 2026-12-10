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
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.*;
import org.jspecify.annotations.Nullable;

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

        RequestManager manager = RequestManager.getInstance();

        // 同一发送者已有未处理的请求时, 先取消旧的并通知双方, 再用新请求替换
        TeleportRequest oldRequest = manager.getRequestBySenderName(sender.getName(), TeleportRequest.class);

        if (oldRequest != null) {
            manager.cancelRequest(oldRequest);
        }

        TeleportRequest request = new TeleportRequest(sender, receiver, tpHere);

        if (!manager.sendRequest(request, TeleportRequest.class)) {
            return;
        }

        if (!EssentialAPI.getUserdata(receiver).isAutoAcceptTeleport()) {
            return;
        }

        // 直接接受刚发出的这条请求, 不再按接收者反查, 避免命中别人发来的请求
        manager.acceptRequest(request);
    }

    private boolean teleportApply(Player sender, Player receiver) {
        if (sender.getName().equals(receiver.getName())) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return false;
        }

        Userdata senderUserdata = EssentialAPI.getUserdata(sender);

        if (senderUserdata.isTeleportRequestSilence()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfSilence));
            return false;
        }

        Userdata receiverUserdata = EssentialAPI.getUserdata(receiver);

        if (receiverUserdata.isTeleportRequestSilence()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSenderSilence));
            return false;
        }

        if (receiverUserdata.isIgnoredTeleport(sender.getName())) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportBeenIgnored));
            return false;
        }

        if (senderUserdata.isIgnoredTeleport(receiver.getName())) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportIgnored));
            return false;
        }

        return true;
    }

    @Command(value = "tpacancel <player>")
    @Permission("essentials.tpacancel")
    @CommandDescription("取消向玩家发送的请求")
    public void tpacancel(Player sender, @Argument("player") String receiverName) {
        if (sender.getName().equalsIgnoreCase(receiverName)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }

        RequestManager manager = RequestManager.getInstance();
        TeleportRequest request = manager.getRequestBySenderName(sender.getName(), TeleportRequest.class);

        if (request == null || request.isExpired() || !request.getReceiver().getName().equalsIgnoreCase(receiverName)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestNotFound));
            return;
        }

        manager.cancelRequest(request);
    }

    @Command(value = "tpaccept")
    @Permission("essentials.tpaccept")
    @CommandDescription("接受玩家的传送请求")
    public void tpaccept(Player player) {
        handleRequest(player, null, true);
    }

    @Command(value = "tpaccept <player>")
    @Permission("essentials.tpaccept")
    @CommandDescription("接受指定玩家发起的传送请求")
    public void tpacceptFrom(Player player, @Argument("player") Player sender) {
        handleRequest(player, sender.getName(), true);
    }

    @Command(value = "tpdeny")
    @Permission("essentials.tpdeny")
    @CommandDescription("拒绝玩家的传送请求")
    public void tpdeny(Player player) {
        handleRequest(player, null, false);
    }

    @Command(value = "tpdeny <player>")
    @Permission("essentials.tpdeny")
    @CommandDescription("拒绝指定玩家发起的传送请求")
    public void tpdenyFrom(Player player, @Argument("player") Player sender) {
        handleRequest(player, sender.getName(), false);
    }

    // accept 为 true 时接受, false 时拒绝; senderName 为 null 时要求只有一条待处理请求
    private void handleRequest(Player receiver, @Nullable String senderName, boolean accept) {
        if (EssentialAPI.getUserdata(receiver).isTeleportRequestSilence()) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSelfSilence));
            return;
        }

        RequestManager manager = RequestManager.getInstance();
        List<TeleportRequest> requests = manager.getRequestsByReceiverName(receiver.getName(), TeleportRequest.class);

        TeleportRequest target = null;

        if (senderName != null) {
            for (TeleportRequest request : requests) {
                if (request.isSender(senderName)) {
                    target = request;
                    break;
                }
            }
        } else if (requests.size() > 1) {
            String holder = String.join(", ", requests.stream().map(request -> request.getSender().getName()).toList());
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestMultiple.replace("%holder%", holder)));
            return;
        } else if (requests.size() == 1) {
            target = requests.get(0);
        }

        if (target == null) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestNotFound));
            return;
        }

        if (accept) {
            manager.acceptRequest(target);
            return;
        }

        manager.denyRequest(target);
    }

    private void cancelIncomingRequests(Player player) {
        RequestManager manager = RequestManager.getInstance();

        for (TeleportRequest request : manager.getRequestsByReceiverName(player.getName(), TeleportRequest.class)) {
            manager.cancelRequest(request);
        }
    }

    private void cancelRequestBetween(Player player, String otherName) {
        RequestManager manager = RequestManager.getInstance();

        TeleportRequest outgoing = manager.getRequestBySenderName(player.getName(), TeleportRequest.class);

        if (outgoing != null && outgoing.getReceiver().getName().equalsIgnoreCase(otherName)) {
            manager.cancelRequest(outgoing);
        }

        for (TeleportRequest incoming : manager.getRequestsByReceiverName(player.getName(), TeleportRequest.class)) {
            if (incoming.getSender().getName().equalsIgnoreCase(otherName)) {
                manager.cancelRequest(incoming);
                return;
            }
        }
    }

    @Command(value = "tpignore <player>")
    @Permission("essentials.tpignore")
    @CommandDescription("屏蔽某位玩家的传送请求")
    public void tpIgnore(Player commandSender, @Argument("player") String playerName) {
        String targetName = InfoUtil.formatName(playerName);

        if (targetName == null) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.invalidName));
            return;
        }

        if (commandSender.getName().equalsIgnoreCase(targetName)) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }

        Userdata userdata = EssentialAPI.getUserdata(commandSender);

        if (userdata.toggleTeleportRequestIgnore(targetName)) {
            cancelRequestBetween(commandSender, targetName);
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
            cancelIncomingRequests(commandSender);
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
