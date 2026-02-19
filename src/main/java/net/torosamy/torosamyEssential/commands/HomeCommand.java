package net.torosamy.torosamyEssential.commands;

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

import java.util.ArrayList;
import java.util.List;

public class HomeCommand {
    @Command(value = "home", requiredSender = Player.class)
    @Permission("essentials.home")
    @CommandDescription("传送到默认的家")
    public void home(CommandSender sender) {
        Player player = (Player) sender;

        Userdata userdata = EssentialAPI.getUserdata(player);

        if (!userdata.hasHome()) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.homeNotSetAny));
            return;
        }
        
        Location home = userdata.getDefaultHome();

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.cooldown, player, home)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportTaskUnsafe));
        }
    }

    @Command(value = "delhome")
    @Permission("essentials.delhome")
    @CommandDescription("删除默认的家")
    public void delDefaultHome(Player sender) {
        delHome(
            sender, 
            EssentialAPI.getUserdata(sender).getDefaultHomeName()
        );
    }

    @Command(value = "delhome <home>", requiredSender = Player.class)
    @Permission("essentials.delhome")
    @CommandDescription("删除指定家")
    public void delHome(CommandSender sender, @Argument(value = "home", suggestions = "homes") String home) {
        Player player = (Player) sender;

        Userdata userdata = EssentialAPI.getUserdata(player);

        if (!userdata.hasHome(home)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.homeNotFound));
            return;
        }
        
        userdata.removeHome(home);
        player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.homeDeleteSuccess.replaceAll("%home_name%", home)));
    }

    @Command(value = "home <home>", requiredSender = Player.class)
    @Permission("essentials.home")
    @CommandDescription("传送到指定的家")
    public void home(CommandSender sender, @Argument(value = "home",suggestions = "homes") String home) {
        Player player = (Player) sender;

        Userdata userdata = EssentialAPI.getUserdata(player);

        if (!userdata.hasHome(home)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.homeNotFound));
            return;
        }

        Location location = userdata.getHome(home);

        if (!TeleportTask.startTask(ConfigUtil.mainConfig.teleport.cooldown, player, location)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.teleportTaskUnsafe));
        }
    }

    @Command(value = "homes")
    @Permission("essentials.homes")
    @CommandDescription("查看当前拥有的家")
    public void homes(Player sender) {
        if (!EssentialAPI.getUserdata(sender).hasHome()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.homeNotSetAny));
            return;
        }
        
        List<String> homeNames = EssentialAPI.getUserdata(sender).getHomeNames();
        
        String message = ConfigUtil.langConfig.homeLookupAllNames.replaceAll("%holder%", String.join(", ", homeNames));
    
        sender.sendMessage(MessageUtil.format(message));
    }
    

    @Command(value = "sethome", requiredSender = Player.class)
    @Permission("essentials.sethome")
    @CommandDescription("设置当前位置为默认的家")
    public void setDefaultHome(CommandSender sender) {
        setHome(sender, "home");
    }
    
    @Command(value = "sethome <home>", requiredSender = Player.class)
    @Permission("essentials.sethome")
    @CommandDescription("设置当前位置为指定的家")
    public void setHome(CommandSender sender, @Argument("home") String home) {
        Player player = (Player) sender;
        
        if (!canContinueAddHome(player, home)) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.homeSetMaxLimit));
            return;
        }

        Location location = player.getLocation();
        Userdata userdata = EssentialAPI.getUserdata(player);
        userdata.updateHome(home, location);
        player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.homeSetSuccess.replaceAll("%home_name%", home)));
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
            String permission = ConfigUtil.mainConfig.home.amountPermission.replaceAll("<amount>", String.valueOf(i));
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
