package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.HistoryOnline;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.incendo.cloud.annotation.specifier.Greedy;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.annotations.suggestion.Suggestions;

import java.util.List;

import static org.bukkit.potion.PotionEffectType.INVISIBILITY;

public class AdminCommand {
    @Command(value = "ess reload")
    @Permission("essentials.reload")
    @CommandDescription("重载TorosamyEssential配置文件")
    public void reloadConfig(CommandSender sender) {
        ConfigUtil.reloadConfig();

        TorosamyEssential.economy.reloadConfig();
        CommandUtil.WARP_COMMAND.load();
        CommandUtil.WORTH_COMMAND.load();
        EssentialAPI.load();
        
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage));
    }

    @Command(value = "say <message>")
    @Permission("essentials.say")
    @CommandDescription("以管理员的身份说话")
    public void say(CommandSender sender, @Greedy @Argument("message") String message) {
        List<String> say = ConfigUtil.mainConfig.say;
        Bukkit.getOnlinePlayers().forEach(it-> {
            say.forEach(line-> {
                it.sendMessage(MessageUtil.component(it, line.replace("%message%", message)));
            });
        });
        
        say.forEach(it-> {
            Bukkit.getConsoleSender().sendMessage(MessageUtil.component(it.replace("%message%", message)));
        });
    }
    

    @Command(value = "seen info <player>")
    @Permission("essentials.seen")
    @CommandDescription("查看玩家信息")
    public void seen(CommandSender sender, @Argument(value = "player", suggestions = "userdata") String playerName) {
        if (!EssentialAPI.hasUserdata(playerName)) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        Userdata userdata = EssentialAPI.getUserdata(playerName);

        String lastLoginTime = MessageUtil.formatTimestamp(userdata.getLastLoginTime());
        String lastLogoutTime = MessageUtil.formatTimestamp(userdata.getLastLogoutTime());
    
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.lastLogin.replace("%time%", lastLoginTime)));
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.lastLogout.replace("%time%", lastLogoutTime)));
        
        List<String> ip = userdata.getIp();
        String holder = ip.isEmpty() ? "-" : String.join(", ", ip);

        String message = ConfigUtil.langConfig.seenIp
                .replace("%player_name%", userdata.getPlayerName())
                .replace("%amount%", String.valueOf(ip.size()))
                .replace("%holder%", holder);


        sender.sendMessage(MessageUtil.component(message));
    }

    
    @Command(value = "list")
    @Permission("essentials.list")
    @CommandDescription("查看在线玩家名单")
    public void list(CommandSender sender) {
        List<String> names = Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();

        for (String info : ConfigUtil.langConfig.list) {
            String message = info.replace("%max%", String.valueOf(HistoryOnline.getMaxOnline()))
                    .replace("%now%", String.valueOf(names.size()))
                    .replace("%list%", String.join(", ", names));

            sender.sendMessage(MessageUtil.component(message));
        }
    }

    @Command(value = "seen ip <ip>")
    @Permission("essentials.seen")
    @CommandDescription("查询相同ip登录的玩家")
    public void searchIp(CommandSender sender, @Argument("ip") String ip) {
        List<Userdata> users = EssentialAPI.getUserdatasByIp(ip);

        if (users.isEmpty()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        List<String> names = users.stream().map(Userdata::getPlayerName).toList();

        String message = ConfigUtil.langConfig.seenIpHeader
                .replace("%holder%", String.join(", ", names));

        sender.sendMessage(MessageUtil.component(message));
    }
    
    

    @Command(value = "kickall")
    @Permission("essentials.kickall")
    @CommandDescription("踢出所有在线玩家")
    public void kickAll(CommandSender sender) {
        boolean isConsole = !(sender instanceof Player);

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!isConsole && player.getName().equals(sender.getName())) {
                continue;
            }
            player.kick();
        }
    }

    @Command(value = "v")
    @Permission("essentials.invisible")
    @CommandDescription("隐藏自身")
    public void invisible(Player player) {
        if (!EssentialAPI.getUserdata(player).toggleInvisible()) {
            player.removePotionEffect(INVISIBILITY);
            Bukkit.getOnlinePlayers().forEach(it->it.showPlayer(TorosamyEssential.instance, player));
            return;
        }
        
        PotionEffect invisibilityEffect = new PotionEffect(
                INVISIBILITY,
                Integer.MAX_VALUE,
                1,
                false,
                false
        );
        
        player.addPotionEffect(invisibilityEffect, true);
    
        Bukkit.getOnlinePlayers().forEach(it->it.hidePlayer(TorosamyEssential.instance, player));
    }

    @Suggestions("userdata")
    public List<String> suggestUserdata() {
        return EssentialAPI.getUserdataNames();
    }
}
