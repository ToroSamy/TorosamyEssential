package net.torosamy.torosamyEssential.teleport;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import net.torosamy.torosamyCore.request.BaseRequest;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class TeleportRequest extends BaseRequest {
    private final boolean tpHere;
    
    public TeleportRequest(Player sender, Player receiver, boolean tpHere) {
        super(sender, receiver, ConfigUtil.mainConfig.teleportRequest.validDuration);
        this.tpHere = tpHere;
    }
    

    @Override
    public void onTryToSendSame() {
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportRequestRepeat));
    }

    @Override
    public void onSend() {
        if (tpHere) {
            sender.sendMessage(MessageUtil.format(receiver, replaceExpired(ConfigUtil.langConfig.teleportSenderTpahereMessage)));
            sender.sendMessage(getComponent(
                    MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderTpahereTpacancelMessage),
                    MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderTpahereTpacancelHover),
                    MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderTpahereTpacancelCommand)
            ));
            
            receiver.sendMessage(MessageUtil.format(sender, replaceExpired(ConfigUtil.langConfig.teleportReceiverTpahereMessage)));
            receiver.sendMessage(getComponent(
                    MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpahereTpacceptMessage),
                    MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpahereTpacceptHover),
                    MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpahereTpacceptCommand)
            ));
            receiver.sendMessage(getComponent(
                    MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpahereTpdenyMessage),
                    MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpahereTpdenyHover),
                    MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpahereTpdenyCommand)
            ));
            return;
        }
        
        sender.sendMessage(MessageUtil.format(receiver, replaceExpired(ConfigUtil.langConfig.teleportSenderTpaMessage)));
        sender.sendMessage(getComponent(
                MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderTpaCancelMessage),
                MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderTpaCancelHover),
                MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderTpaCancelCommand)
        ));

        receiver.sendMessage(MessageUtil.format(sender, replaceExpired(ConfigUtil.langConfig.teleportReceiverTpaMessage)));
        receiver.sendMessage(getComponent(
                MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpaTpacceptMessage),
                MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpaTpacceptHover),
                MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpaTpacceptCommand)
        ));
        receiver.sendMessage(getComponent(
                MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpaTpdenyMessage),
                MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpaTpdenyHover),
                MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverTpaTpdenyCommand)
        ));
    }
    
    @Override
    public void onAccept() {
        if (!sender.isOnline()) {
            receiver.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (EssentialAPI.getUserdata(receiver).isIgnoredTeleport(sender.getName())) {
            receiver.sendMessage(MessageUtil.format(sender, ConfigUtil.langConfig.teleportIgnored));
            return;
        }

        Userdata userdata = EssentialAPI.getUserdata(sender);

        if (userdata.isTeleportRequestSilence()) {
            receiver.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportSenderSilence));
            return;
        }

        if (userdata.isIgnoredTeleport(receiver.getName())) {
            receiver.sendMessage(MessageUtil.format(sender, ConfigUtil.langConfig.teleportBeenIgnored));
            return;
        }
        
        Player beenTeleported = tpHere ? receiver : sender;
        Location location = tpHere ? sender.getLocation() : receiver.getLocation();

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.cooldown, beenTeleported, location)) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportTaskUnsafe));
            receiver.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportTaskUnsafe));
            return;
        }
        
        sender.sendMessage(MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderAccept));
        receiver.sendMessage(MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverAccept));
    }

    @Override
    public void onAutoCancel() {
        if (sender.isOnline()) {
            sender.sendMessage(MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderExpired));
        }

        if (receiver.isOnline()) {
            receiver.sendMessage(MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverExpired));
        }
    }

    @Override
    public void onManualCancel() {
        if (sender.isOnline()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportSenderCancel.replaceAll("%player_name%", receiver.getName())));
        }
        
        if (receiver.isOnline()) {
            receiver.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportReceiverCancel.replaceAll("%player_name%", sender.getName())));
        }
    }

    @Override
    public void onDeny() {
        if (!sender.isOnline()) {
            receiver.sendMessage(MessageUtil.format(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (EssentialAPI.getUserdata(sender).isTeleportRequestSilence()) {
            receiver.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportSenderSilence));
            return;
        }

        sender.sendMessage(MessageUtil.format(receiver, ConfigUtil.langConfig.teleportSenderDeny));
        receiver.sendMessage(MessageUtil.format(sender, ConfigUtil.langConfig.teleportReceiverDeny));
    }
    
    private String replaceExpired(String message) {
        return message.replaceAll("%expired%", ConfigUtil.mainConfig.teleportRequest.validDuration.toString());
    }

    private TextComponent getComponent(String message, String hoverMessage, String command) {
        TextComponent textComponent = new TextComponent(message);

        textComponent.setHoverEvent(
                new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(hoverMessage))
        );

        textComponent.setClickEvent(
                new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)
        );

        return textComponent;
    }
}
