package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.config.Config;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyCore.teleport.TeleportTask;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.List;

public class HomeCommand {
    @Command(value = "home")
    @Permission("essentials.home")
    @CommandDescription("传送到默认的家")
    public void home(Player player) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (!userdata.hasHome()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeNotSetAny));
            return;
        }
        
        Location home = userdata.getDefaultHome();

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.cooldown, player, home)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportTaskUnsafe));
        }
    }

    @Command(value = "delhome")
    @Permission("essentials.delhome")
    @CommandDescription("删除默认的家")
    public void delDefaultHome(Player sender) {
        String homeName = EssentialAPI.getUserdata(sender).getDefaultHomeName();

        if (homeName == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeNotFound));
            return;
        }

        delHome(sender, homeName);
    }

    @Command(value = "delhome <home>")
    @Permission("essentials.delhome")
    @CommandDescription("删除指定家")
    public void delHome(Player player, @Argument(value = "home", suggestions = "homes") String home) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (home == null || !userdata.hasHome(home)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeNotFound));
            return;
        }
        
        userdata.removeHome(home);
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeDeleteSuccess.replace("%home_name%", home)));
    }

    @Command(value = "home <home>")
    @Permission("essentials.home")
    @CommandDescription("传送到指定的家")
    public void home(Player player, @Argument(value = "home",suggestions = "homes") String home) {
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (!userdata.hasHome(home)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeNotFound));
            return;
        }

        Location location = userdata.getHome(home);

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.cooldown, player, location)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.teleportTaskUnsafe));
        }
    }

    @Command(value = "homes")
    @Permission("essentials.homes")
    @CommandDescription("查看当前拥有的家")
    public void homes(Player sender) {
        if (!EssentialAPI.getUserdata(sender).hasHome()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeNotSetAny));
            return;
        }
        
        List<String> homeNames = EssentialAPI.getUserdata(sender).getHomeNames();
        
        String message = ConfigUtil.langConfig.homeLookupAllNames.replace("%holder%", String.join(", ", homeNames));
    
        sender.sendMessage(MessageUtil.component(message));
    }
    

    @Command(value = "sethome")
    @Permission("essentials.sethome")
    @CommandDescription("设置当前位置为默认的家")
    public void setDefaultHome(Player player) {
        setHome(player, "home");
    }
    
    @Command(value = "sethome <home>")
    @Permission("essentials.sethome")
    @CommandDescription("设置当前位置为指定的家")
    public void setHome(Player player, @Argument("home") String homeName) {
        if (homeName.contains(".")) {
            //TODO 加消息
//            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.));
            return;
        }

        Userdata userdata = EssentialAPI.getUserdata(player);

        Location home = userdata.getHome(homeName);

        if (home != null) {
            userdata.updateHome(homeName, player.getLocation());
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeSetSuccess.replace("%home_name%", homeName)));
            return;
        }

        if (!canContinueAddHome(player, homeName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeSetMaxLimit));
            return;
        }

        userdata.updateHome(homeName, player.getLocation());
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.homeSetSuccess.replace("%home_name%", homeName)));
    }
    
    public boolean canContinueAddHome(Player player, String homeName) {
        if (player == null || homeName == null || homeName.isEmpty()) {
            return false;
        }

        Userdata userdata = player.isOnline() ?
                EssentialAPI.getUserdata(player) :
                EssentialAPI.load(player.getName());
        
        int maxHomeAmount = ConfigUtil.mainConfig.home.defaultAmount;

        for (int i = ConfigUtil.mainConfig.home.maxAmount; i > 0; i--) {
            String permission = ConfigUtil.mainConfig.home.amountPermission.replace("<amount>", String.valueOf(i));
            if (!player.hasPermission(permission)) {
                continue;
            }
            maxHomeAmount = i;
            break;
        }

        if (userdata.getHomeSize() >= maxHomeAmount) {
            return false;
        }

        return userdata.hasHome(homeName) ?
                userdata.getHomeSize() <= maxHomeAmount :
                userdata.getHomeSize() + 1 <= maxHomeAmount;
    }

    @Suggestions("homes")
    public List<String> homes(CommandContext<CommandSender> context, CommandInput input) {
        Player player = Bukkit.getPlayer(context.sender().getName());

        if (player == null) {
            return List.of();
        }
        
        Userdata userdata = EssentialAPI.getUserdata(player);
        
        return userdata.getHomeNames();
    }
}
