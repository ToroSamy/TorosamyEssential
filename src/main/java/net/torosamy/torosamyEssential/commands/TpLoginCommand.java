package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class TpLoginCommand {
    private Location tpLoginLocation = null;
    
    public void load() {
        YamlConfiguration config = new ConfigFile(TorosamyEssential.instance, "config.yml").getConfig();
        
        
        ConfigurationSection section = config.getConfigurationSection("tp-login");
        if (section == null) {
            tpLoginLocation = null;
            return;
        }

        final double x = section.getDouble("x", 0);
        final double y = section.getDouble("y", 0);
        final double z = section.getDouble("z", 0);
        final float pitch = (float) section.getDouble("pitch", 0);
        final float yaw = (float) section.getDouble("yaw", 0);
        String worldName = section.getString("world", "world");
        World world = Bukkit.getWorld(worldName);
        tpLoginLocation = new Location(world, x, y, z, yaw, pitch);
    }
    public Location getTpLoginLocation() {
        return tpLoginLocation;
    }
    
    @Command(value = "tplogin toggle", requiredSender = Player.class)
    @Permission("essentials.tplogin")
    @CommandDescription("切换固定上线位置")
    public void toggleTpLogin(CommandSender sender) {
        Player player = (Player) sender;
        Userdata userdata = EssentialAPI.getUserdata(player);

        if (userdata.toggleTpLogin()) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.tpLogin));
            return;
        }
        player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.neverTpLogin));
    }
}
