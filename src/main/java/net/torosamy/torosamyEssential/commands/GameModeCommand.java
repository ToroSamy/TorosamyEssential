package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

public class GameModeCommand {
    @Command("gm|gamemode survival|0")
    @Permission("essentials.gamemode.survival")
    public void gmSurvivalSelf(Player player) {
        changeGameMode(player, player, GameMode.SURVIVAL, "生存");
    }

    @Command("gm|gamemode survival|0 <player>")
    @Permission("essentials.gamemode.survival.others")
    public void gmSurvivalOther(CommandSender sender, @Argument("player") Player target) {
        changeGameMode(sender, target, GameMode.SURVIVAL, "生存");
    }
    
    @Command("gm|gamemode creative|1")
    @Permission("essentials.gamemode.creative")
    public void gmCreativeSelf(Player player) {
        changeGameMode(player, player, GameMode.CREATIVE, "创造");
    }

    @Command("gm|gamemode creative|1 <player>")
    @Permission("essentials.gamemode.creative.others")
    public void gmCreativeOther(CommandSender sender, @Argument("player") Player target) {
        changeGameMode(sender, target, GameMode.CREATIVE, "创造");
    }
    
    @Command("gm|gamemode adventure|2")
    @Permission("essentials.gamemode.adventure")
    public void gmAdventureSelf(Player player) {
        changeGameMode(player, player, GameMode.ADVENTURE, "冒险");
    }

    @Command("gm|gamemode adventure|2 <player>")
    @Permission("essentials.gamemode.adventure.others")
    public void gmAdventureOther(CommandSender sender, @Argument("player") Player target) {
        changeGameMode(sender, target, GameMode.ADVENTURE, "冒险");
    }
    
    @Command("gm|gamemode spectator|3")
    @Permission("essentials.gamemode.spectator")
    public void gmSpectatorSelf(Player player) {
        changeGameMode(player, player, GameMode.SPECTATOR, "旁观");
    }

    @Command("gm|gamemode spectator|3 <player>")
    @Permission("essentials.gamemode.spectator.others")
    public void gmSpectatorOther(CommandSender sender, @Argument("player") Player target) {
        changeGameMode(sender, target, GameMode.SPECTATOR, "旁观");
    }


    private void changeGameMode(CommandSender sender, Player target, GameMode mode, String modeName) {
        target.setGameMode(mode);
        
        String message = MessageUtil.format(target, ConfigUtil.langConfig.gamemodeSet.replace("%mode%", modeName));
        
        sender.sendMessage(message);

        if (!sender.getName().equals(target.getName())) {
            target.sendMessage(message);
        }
    }
}