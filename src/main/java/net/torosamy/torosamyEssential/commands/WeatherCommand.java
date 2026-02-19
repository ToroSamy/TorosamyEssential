package net.torosamy.torosamyEssential.commands;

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

public class WeatherCommand {
    private final List<String> weatherTypes = List.of("clear", "rain", "thunder");
    
    @Command(value = "weather set <type> [world] [tick]")
    @Permission("essentials.weather")
    @CommandDescription("设置世界的天气")
    public void setWeather(CommandSender sender, @Argument(value = "type",suggestions = "type") String weatherType, @Argument(value = "world",suggestions = "world")@Default("world") String worldName, @Argument("tick")@Default("6000") Integer tick) {
        if (tick <= 0) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        
        World world = worldName == null || worldName.isEmpty() ?
                sender instanceof Player player ? player.getWorld() : Bukkit.getWorld("world") :
                Bukkit.getWorld(worldName);
        
        if (world == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.worldNotFound));
            return;
        }
        
        switch (weatherType) {
            case "rain":
                world.setStorm(true);
                world.setWeatherDuration(tick);
                break;

            case "thunder":
                world.setStorm(true);
                world.setThundering(true);
                world.setWeatherDuration(tick);
                world.setThunderDuration(tick);
                break;

            default:
                world.setStorm(false);
                world.setThundering(false);
                world.setWeatherDuration(0);
                world.setClearWeatherDuration(tick);
                break;
        }
        
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.weatherChange
                .replaceAll("%tick%", tick.toString())));
    }
    

    @Suggestions("type")
    public List<String> suggestionType(CommandContext<CommandSender> context, CommandInput input) {
        return weatherTypes;
    }

    @Suggestions("world")
    public List<String> suggestionWorld(CommandContext<CommandSender> context, CommandInput input) {
        return Bukkit.getWorlds().stream()
                .map(World::getName)
                .toList();
    }
}
