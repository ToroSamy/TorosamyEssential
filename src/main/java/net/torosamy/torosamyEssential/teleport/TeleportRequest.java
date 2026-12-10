package net.torosamy.torosamyEssential.teleport;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.torosamy.torosamyCore.request.BaseRequest;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class TeleportRequest extends BaseRequest {
    private final boolean tpHere;

    public TeleportRequest(Player sender, Player receiver, boolean tpHere) {
        super(sender, receiver, ConfigUtil.mainConfig.teleport.requestValidDuration);
        this.tpHere = tpHere;
    }


    @Override
    public void onTryToSendSame() {
        sender.sendMessage(message(ConfigUtil.langConfig.teleportRequestRepeat, sender.getName()));
    }

    @Override
    public void onSend() {
        if (tpHere) {
            sender.sendMessage(message(replaceExpired(ConfigUtil.langConfig.teleportSenderTpahereMessage), receiver.getName()));
            sender.sendMessage(clickable(
                    ConfigUtil.langConfig.teleportSenderTpahereTpacancelMessage,
                    ConfigUtil.langConfig.teleportSenderTpahereTpacancelHover,
                    ConfigUtil.langConfig.teleportSenderTpahereTpacancelCommand,
                    receiver.getName()
            ));

            receiver.sendMessage(message(replaceExpired(ConfigUtil.langConfig.teleportReceiverTpahereMessage), sender.getName()));
            receiver.sendMessage(clickable(
                    ConfigUtil.langConfig.teleportReceiverTpahereTpacceptMessage,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpacceptHover,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpacceptCommand,
                    sender.getName()
            ));
            receiver.sendMessage(clickable(
                    ConfigUtil.langConfig.teleportReceiverTpahereTpdenyMessage,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpdenyHover,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpdenyCommand,
                    sender.getName()
            ));
            return;
        }

        sender.sendMessage(message(replaceExpired(ConfigUtil.langConfig.teleportSenderTpaMessage), receiver.getName()));
        sender.sendMessage(clickable(
                ConfigUtil.langConfig.teleportSenderTpaCancelMessage,
                ConfigUtil.langConfig.teleportSenderTpaCancelHover,
                ConfigUtil.langConfig.teleportSenderTpaCancelCommand,
                receiver.getName()
        ));

        receiver.sendMessage(message(replaceExpired(ConfigUtil.langConfig.teleportReceiverTpaMessage), sender.getName()));
        receiver.sendMessage(clickable(
                ConfigUtil.langConfig.teleportReceiverTpaTpacceptMessage,
                ConfigUtil.langConfig.teleportReceiverTpaTpacceptHover,
                ConfigUtil.langConfig.teleportReceiverTpaTpacceptCommand,
                sender.getName()
        ));
        receiver.sendMessage(clickable(
                ConfigUtil.langConfig.teleportReceiverTpaTpdenyMessage,
                ConfigUtil.langConfig.teleportReceiverTpaTpdenyHover,
                ConfigUtil.langConfig.teleportReceiverTpaTpdenyCommand,
                sender.getName()
        ));
    }

    @Override
    public void onAccept() {
        if (!sender.isOnline()) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        // 这里的两次忽略校验是刻意保留的: 请求从发出到对方同意的这段时间里,
        // 双方都可能在 Userdata 里把对方加入忽略名单, 因此实际传送前再确认一次。
        if (EssentialAPI.getUserdata(receiver).isIgnoredTeleport(sender.getName())) {
            receiver.sendMessage(message(ConfigUtil.langConfig.teleportIgnored, sender.getName()));
            return;
        }

        Userdata userdata = EssentialAPI.getUserdata(sender);

        if (userdata.isTeleportRequestSilence()) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSenderSilence));
            return;
        }

        if (userdata.isIgnoredTeleport(receiver.getName())) {
            sender.sendMessage(message(ConfigUtil.langConfig.teleportIgnored, receiver.getName()));
            return;
        }

        Player beenTeleported = tpHere ? receiver : sender;
        Location location = tpHere ? sender.getLocation() : receiver.getLocation();

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.teleportWaitSeconds, beenTeleported, location)) {
            (tpHere ? sender : receiver).sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportTargetUnavailable));
            return;
        }

        sender.sendMessage(message(ConfigUtil.langConfig.teleportSenderAccept, receiver.getName()));
        receiver.sendMessage(message(ConfigUtil.langConfig.teleportReceiverAccept, sender.getName()));
    }

    @Override
    public void onAutoCancel() {
        if (sender.isOnline()) {
            sender.sendMessage(message(ConfigUtil.langConfig.teleportSenderExpired, receiver.getName()));
        }

        if (receiver.isOnline()) {
            receiver.sendMessage(message(ConfigUtil.langConfig.teleportReceiverExpired, sender.getName()));
        }
    }

    @Override
    public void onManualCancel() {
        if (sender.isOnline()) {
            sender.sendMessage(message(ConfigUtil.langConfig.teleportSenderCancel, receiver.getName()));
        }

        if (receiver.isOnline()) {
            receiver.sendMessage(message(ConfigUtil.langConfig.teleportReceiverCancel, sender.getName()));
        }
    }

    @Override
    public void onDeny() {
        if (!sender.isOnline()) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (EssentialAPI.getUserdata(sender).isTeleportRequestSilence()) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportSenderSilence));
            return;
        }

        sender.sendMessage(message(ConfigUtil.langConfig.teleportSenderDeny, receiver.getName()));
        receiver.sendMessage(message(ConfigUtil.langConfig.teleportReceiverDeny, sender.getName()));
    }

    @Override
    public void onSendFailedByRepeat() {
        sender.sendMessage(message(ConfigUtil.langConfig.teleportRequestPending, sender.getName()));
    }

    @Override
    public void onSendFailedByReceiverSent() {
        sender.sendMessage(message(ConfigUtil.langConfig.teleportRequestReceived, sender.getName()));
    }

    private String replaceExpired(String message) {
        return message.replace("%expired%", ConfigUtil.mainConfig.teleport.requestValidDuration.toString());
    }

    private Component message(String text, String playerName) {
        return MessageUtil.component(text.replace("%player_name%", playerName));
    }

    private Component clickable(String text, String hover, String command, String playerName) {
        return message(text, playerName)
                .hoverEvent(HoverEvent.showText(message(hover, playerName)))
                .clickEvent(ClickEvent.runCommand(command.replace("%player_name%", playerName)));
    }
}
