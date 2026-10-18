package net.torosamy.torosamyEssential.commands;

import io.papermc.paper.datacomponent.DataComponentHolder;
import io.papermc.paper.datacomponent.DataComponentType;
import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.HistoryOnline;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.apiguardian.api.API;
import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.incendo.cloud.annotation.specifier.Greedy;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.time.LocalDate;
import java.util.ArrayList;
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
        CommandUtil.SPAWN_COMMAND.load();
        CommandUtil.TP_LOGIN_COMMAND.load();
        CommandUtil.FIXED_RESPAWN_COMMAND.load();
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
                it.sendMessage(MessageUtil.component(it, line.replaceAll("%message%", message)));
            });
        });
        
        say.forEach(it-> {
            Bukkit.getConsoleSender().sendMessage(MessageUtil.component(it.replaceAll("%message%", message)));
        });
    }
    
    @Command(value = "clean-drops")
    @Permission("essentials.clean")
    @CommandDescription("手动清理一遍所有掉落物")
    public void clearItemsInChunk(CommandSender sender) {
        int amount = EssentialAPI.cleanDrops();
        
        Component component = MessageUtil.component(
                ConfigUtil.langConfig.cleanDropFinish.replaceAll("%amount%", String.valueOf(amount))
        );
        
        sender.sendMessage(component);
    }
    
    
    @Command(value = "seen <player>")
    @Permission("essentials.seen")
    @CommandDescription("查看玩家信息")
    public void seen(CommandSender sender, @Argument(value = "player", suggestions = "userdata") String playerName) {
        Userdata userdata = EssentialAPI.getUserdata(playerName);

        String lastLoginTime = MessageUtil.formatTimestamp(userdata.getLastLoginTime());
        String lastLogoutTime = MessageUtil.formatTimestamp(userdata.getLastLogoutTime());
    
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.lastLogin.replaceAll("%time%", lastLoginTime)));
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.lastLogout.replaceAll("%time%", lastLogoutTime)));
        
        List<String> ip = userdata.getIp();

        sender.sendMessage(ip.size() + ": " + String.join(", ", ip));
    }

    
    @Command(value = "list")
    @Permission("essentials.list")
    @CommandDescription("查看在线玩家名单")
    public void list(CommandSender sender) {
        List<String> names = Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();

        for (String info : ConfigUtil.langConfig.list) {
            sender.sendMessage(MessageUtil.component(info
                    .replaceAll("%max%", String.valueOf(HistoryOnline.getMaxOnline()))
                    .replaceAll("%now%", String.valueOf(names.size()))
                    .replaceAll("%list%", String.join(", ", names))
            ));
        }
    }

    @Command(value = "seen-ip <ip>")
    @Permission("essentials.seen")
    @CommandDescription("查询相同ip登录的玩家")
    public void searchIp(CommandSender sender, @Argument("ip") String ip) {
        List<Userdata> userdatas = EssentialAPI.getUserdatasByIp(ip);
        
        userdatas.forEach(it->sender.sendMessage(it.getPlayerName()));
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

    @Command(value = "v|invisible")
    @Permission("essentials.invisible")
    @CommandDescription("隐藏自身")
    public void invisible(Player player) {
        if (!EssentialAPI.getUserdata(player).toggleInvisible()) {
            player.removePotionEffect(INVISIBILITY);
            Bukkit.getOnlinePlayers().forEach(it->it.showPlayer(player));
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
    
        Bukkit.getOnlinePlayers().forEach(it->it.hidePlayer(player));
    }

    @Suggestions("online_players")
    public List<String> suggestOnlinePlayers(CommandContext<CommandSender> context, CommandInput input) {
        List<String> suggestions = new ArrayList<>();
        String currentInput = input.remainingInput();

        for (Player player : context.sender().getServer().getOnlinePlayers()) {
            String playerName = player.getName();
            if (currentInput.isEmpty() || playerName.toLowerCase().startsWith(currentInput.toLowerCase())) {
                suggestions.add(playerName);
            }
        }

        return suggestions;
    }
    @Suggestions("userdata")
    public List<String> suggestUserdata() {
        return EssentialAPI.getUserdataNames();
    }
}
