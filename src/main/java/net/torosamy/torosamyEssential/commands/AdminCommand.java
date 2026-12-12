package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.request.RequestManager;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.teleport.TeleportRequest;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.VanishUtil;
import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotation.specifier.Greedy;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.List;

public class AdminCommand {
    @Command(value = "ess reload [user]")
    @Permission("essentials.reload")
    @CommandDescription("重载TorosamyEssential配置文件")
    public void reload(CommandSender sender, @Argument("user")@Default("false")boolean user) {
        RequestManager.clear(TeleportRequest.class);
        ConfigUtil.reloadConfig();

        TorosamyEssential.getEconomy().reloadConfig();
        if (user) {
            EssentialAPI.loadUsers();
        }
        CommandUtil.WARP_COMMAND.load();
        CommandUtil.WORTH_COMMAND.load();

        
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

        String lastLoginTime = MessageUtil.pareTimestamp(userdata.getLastLoginTime());
        String lastLogoutTime = MessageUtil.pareTimestamp(userdata.getLastLogoutTime());
    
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

        String message = ConfigUtil.langConfig.list
                .replace("%now%", String.valueOf(names.size()))
                .replace("%list%", String.join(", ", names));

        sender.sendMessage(MessageUtil.component(message));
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
    @Permission(VanishUtil.COMMAND_PERMISSION)
    @CommandDescription("隐藏自身")
    public void invisible(Player player) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (userdata.toggleInvisible()) {
            VanishUtil.apply(player);
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.vanishEnable));
            return;
        }

        VanishUtil.remove(player);
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.vanishDisable));
    }
    @Suggestions("userdata")
    public List<String> suggestOnlinePlayers(CommandContext<CommandSender> context, CommandInput input) {
        return EssentialAPI.getUserdataNames();
    }
}
