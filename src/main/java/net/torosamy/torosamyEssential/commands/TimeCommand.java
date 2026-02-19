package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.List;
import java.util.Map;

public class TimeCommand {
    private final Map<String, Integer> timeTypes = Map.of(
            "day", 1000,
            "midnight", 18000,
            "night", 13000,
            "noon", 6000
    );
    
    @Command(value = "world-time set <type> [world]")
    @Permission("essentials.time")
    @CommandDescription("设置当前世界的时间刻")
    public void setTime(CommandSender sender, @Argument(value = "type",suggestions = "type") String type, @Argument(value = "world",suggestions = "world") String worldName) {
        World world = worldName == null || worldName.isEmpty() ?
                sender instanceof Player player ? player.getWorld() : Bukkit.getWorld("world") :
                Bukkit.getWorld(worldName);

        if (world == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.worldNotFound));
            return;
        }
        
        Integer tick = TorosamyCoreAPI.parseInt(type);
        
        if (tick > 0) {
            world.setTime(tick);
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.timeSet
                    .replaceAll("%tick%", tick.toString())));
            return;
        }
        
        tick = timeTypes.getOrDefault(type, 1000);
        
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.timeSet
                .replaceAll("%tick%", tick.toString())));
    }



    @Suggestions("type")
    public List<String> suggestionType(CommandContext<CommandSender> context, CommandInput input) {
        return timeTypes.keySet().stream().toList();
    }


    @Suggestions("world")
    public List<String> suggestionWorld(CommandContext<CommandSender> context, CommandInput input) {
        return Bukkit.getWorlds().stream()
                .map(World::getName)
                .toList();
    }
}
