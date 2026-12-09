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
        changeGameMode(player, player, GameMode.SURVIVAL);
    }

    @Command("gm|gamemode survival|0 <player>")
    @Permission("essentials.gamemode.survival.others")
    public void gmSurvivalOther(CommandSender sender, @Argument("player") Player target) {
        changeGameMode(sender, target, GameMode.SURVIVAL);
    }

    @Command("gm|gamemode creative|1")
    @Permission("essentials.gamemode.creative")
    public void gmCreativeSelf(Player player) {
        changeGameMode(player, player, GameMode.CREATIVE);
    }

    @Command("gm|gamemode creative|1 <player>")
    @Permission("essentials.gamemode.creative.others")
    public void gmCreativeOther(CommandSender sender, @Argument("player") Player target) {
        changeGameMode(sender, target, GameMode.CREATIVE);
    }

    @Command("gm|gamemode adventure|2")
    @Permission("essentials.gamemode.adventure")
    public void gmAdventureSelf(Player player) {
        changeGameMode(player, player, GameMode.ADVENTURE);
    }

    @Command("gm|gamemode adventure|2 <player>")
    @Permission("essentials.gamemode.adventure.others")
    public void gmAdventureOther(CommandSender sender, @Argument("player") Player target) {
        changeGameMode(sender, target, GameMode.ADVENTURE);
    }

    @Command("gm|gamemode spectator|3")
    @Permission("essentials.gamemode.spectator")
    public void gmSpectatorSelf(Player player) {
        changeGameMode(player, player, GameMode.SPECTATOR);
    }

    @Command("gm|gamemode spectator|3 <player>")
    @Permission("essentials.gamemode.spectator.others")
    public void gmSpectatorOther(CommandSender sender, @Argument("player") Player target) {
        changeGameMode(sender, target, GameMode.SPECTATOR);
    }


    private void changeGameMode(CommandSender sender, Player target, GameMode mode) {
        target.setGameMode(mode);

        String message = MessageUtil.format(target, ConfigUtil.langConfig.gamemodeSet.replace("%mode%", gamemodeName(mode)));

        sender.sendMessage(message);

        if (!sender.getName().equals(target.getName())) {
            target.sendMessage(message);
        }
    }

    private String gamemodeName(GameMode mode) {
        return switch (mode) {
            case CREATIVE -> ConfigUtil.langConfig.gamemodeCreative;
            case ADVENTURE -> ConfigUtil.langConfig.gamemodeAdventure;
            case SPECTATOR -> ConfigUtil.langConfig.gamemodeSpectator;
            default -> ConfigUtil.langConfig.gamemodeSurvival;
        };
    }
}
