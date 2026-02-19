package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.game.RockPaperScissors;
import net.torosamy.torosamyEssential.game.RockPaperScissorsOption;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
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

public class RockPaperScissorsCommand {
    @Command(value = "rsp send <target>")
    @Permission("essentials.rockpaperscissors.send")
    @CommandDescription("发起石头剪刀布游戏")
    public void send(Player sender, @Argument("target") Player target) {
        Userdata targetData = EssentialAPI.getUserdata(target);

        if (targetData.isIgnoredRockPaperScissors(sender.getName())) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsBeenIgnore));
            return;
        }

        if (RockPaperScissors.isInGame(sender.getName()) || RockPaperScissors.isInGame(target.getName())) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsRepeat));
            return;
        }
        
        new RockPaperScissors(sender, target).runTaskTimerAsynchronously(TorosamyEssential.instance, 0L, 20L);
    
        sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsSend));
        target.sendMessage(MessageUtil.format(
                ConfigUtil.langConfig.rockPaperScissorsReceive.replaceAll("%player_name%", sender.getName())
        ));
    }

    @Command(value = "rsp confirm")
    @Permission("essentials.rockpaperscissors.confirm")
    @CommandDescription("确认当前选择的石头剪刀布")
    public void ready(Player sender) {
        if (!RockPaperScissors.isInGame(sender.getName())) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsNotFound));
            return;
        }
        
        EssentialAPI.getUserdata(sender).setRockPaperScissorsConfirm(true);
        sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsConfirm));
    }


    @Command(value = "rsp ignore <target>")
    @Permission("essentials.rockpaperscissors.ignore")
    @CommandDescription("切换玩家的石头剪刀布屏蔽状态")
    public void ignore(Player sender, @Argument(value = "target",suggestions = "userdata")String targetName) {
        if (sender.getName().equals(targetName)) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.selfError));
            return;
        }
        
        Userdata userdata = EssentialAPI.getUserdata(sender);
        
        if (userdata.toggleRockPaperScissorsIgnoreList(targetName)) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsIgnore));
            return;
        }
        
        sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsNeverIgnore));
    }


    @Command(value = "rsp select <option>")
    @Permission("essentials.rockpaperscissors.select")
    @CommandDescription("切换石头剪刀布选项")
    public void select(Player sender, @Argument(value = "option",suggestions = "option")String optionName) {
        Userdata userdata = EssentialAPI.getUserdata(sender);
        
        if (userdata.isRockPaperScissorsConfirm()) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsSelectRefuseConfirm));
            return;
        }

        try {
            RockPaperScissorsOption option = RockPaperScissorsOption.valueOf(optionName.toUpperCase());

            RockPaperScissorsOption oldOption = userdata.getRockPaperScissorsOption();

            userdata.setRockPaperScissorsOption(option);
            
            sender.sendMessage(MessageUtil.format(
                    ConfigUtil.langConfig.rockPaperScissorsSelect
                            .replaceAll("%old%", oldOption.getDisplayName())
                            .replaceAll("%new%", option.getDisplayName())
            ));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsSelectRefuseInvalid));
            return;
        }

    }

    @Suggestions("option")
    public List<String> optionNames(CommandContext<CommandSender> context, CommandInput input) {
        return List.of("ROCK", "PAPER", "SCISSORS");
    }


    @Suggestions("userdata")
    public List<String> suggestOnlinePlayers(CommandContext<CommandSender> context, CommandInput input) {
        return EssentialAPI.getUserdataNames();
    }
}
