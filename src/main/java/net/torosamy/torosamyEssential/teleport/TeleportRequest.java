package net.torosamy.torosamyEssential.teleport;

import net.torosamy.torosamyCore.request.BaseRequest;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class TeleportRequest extends BaseRequest {
    private final boolean tpHere;

    public TeleportRequest(Player sender, Player receiver, boolean tpHere) {
        super(sender, receiver, ConfigUtil.mainConfig.teleport.requestValidDuration);
        this.tpHere = tpHere;
    }




    @Override
    public void onSend() {
        if (tpHere) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportSenderTpahereMessage.replace("%expired%", ConfigUtil.mainConfig.teleport.requestValidDuration.toString())));
            sender.sendMessage(MessageUtil.component(receiver,
                    ConfigUtil.langConfig.teleportSenderTpahereTpacancelMessage,
                    ConfigUtil.langConfig.teleportSenderTpahereTpacancelHover,
                    ConfigUtil.langConfig.teleportSenderTpahereTpacancelCommand
            ));

            receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.teleportReceiverTpahereMessage.replace("%expired%", ConfigUtil.mainConfig.teleport.requestValidDuration.toString())));
            receiver.sendMessage(MessageUtil.component(sender,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpacceptMessage,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpacceptHover,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpacceptCommand
            ));
            receiver.sendMessage(MessageUtil.component(sender,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpdenyMessage,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpdenyHover,
                    ConfigUtil.langConfig.teleportReceiverTpahereTpdenyCommand
            ));
            return;
        }

        sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportSenderTpaMessage.replace("%expired%", ConfigUtil.mainConfig.teleport.requestValidDuration.toString())));
        sender.sendMessage(MessageUtil.component(receiver,
                ConfigUtil.langConfig.teleportSenderTpaCancelMessage,
                ConfigUtil.langConfig.teleportSenderTpaCancelHover,
                ConfigUtil.langConfig.teleportSenderTpaCancelCommand
        ));

        receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.teleportReceiverTpaMessage.replace("%expired%", ConfigUtil.mainConfig.teleport.requestValidDuration.toString())));
        receiver.sendMessage(MessageUtil.component(sender,
                ConfigUtil.langConfig.teleportReceiverTpaTpacceptMessage,
                ConfigUtil.langConfig.teleportReceiverTpaTpacceptHover,
                ConfigUtil.langConfig.teleportReceiverTpaTpacceptCommand
        ));
        receiver.sendMessage(MessageUtil.component(sender,
                ConfigUtil.langConfig.teleportReceiverTpaTpdenyMessage,
                ConfigUtil.langConfig.teleportReceiverTpaTpdenyHover,
                ConfigUtil.langConfig.teleportReceiverTpaTpdenyCommand
        ));
    }

    @Override
    public void onReverseRequestRefused() {
        return;
    }

    @Override
    public void onDuplicateRequestRefused() {
        return;
    }

    @Override
    public void onSendSelf() {
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
    }

    @Override
    public void onAccept() {
        if (!sender.isOnline()) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        Player beenTeleported = tpHere ? receiver : sender;
        Location location = tpHere ? sender.getLocation() : receiver.getLocation();

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.teleportWaitSeconds, beenTeleported, ConfigUtil.mainConfig.teleport.teleportWaitBypassPermission, location)) {
            (tpHere ? sender : receiver).sendMessage(MessageUtil.component(TeleportTask.getUnsafeMessage()));
            return;
        }

        sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportSenderAccept));
        receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.teleportReceiverAccept));
    }

    @Override
    public void onAutoCancel() {
        if (sender.isOnline()) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportSenderExpired));
        }

        if (receiver.isOnline()) {
            receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.teleportReceiverExpired));
        }
    }

    @Override
    public void onManualCancel() {
        if (sender.isOnline()) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportSenderCancel));
        }

        if (receiver.isOnline()) {
            receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.teleportReceiverCancel));
        }
    }

    @Override
    public void onDeny() {
        if (sender.isOnline()) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.teleportSenderDeny));
        }

        if (receiver.isOnline()) {
            receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.teleportReceiverDeny));
        }
    }
}
