package net.torosamy.torosamyEssential.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class VelocityCommand {
    @Command(value = "superjump <speed> <high>")
    @Permission("essentials.superjump")
    @CommandDescription("给玩家一个面朝方向的大跳")
    public void superJumpSelf(Player player, @Argument("speed") double speed, @Argument("high") double high) {
        superJump(player, speed, high);
    }


    @Command(value = "superjump <speed> <high> <player>")
    @Permission("essentials.superjump")
    @CommandDescription("给玩家一个面朝方向的大跳")
    public void superJumpOther(CommandSender sender, @Argument("speed") double speed, @Argument("high") double high, @Argument("player") Player player) {
        superJump(player, speed, high);
    }

    
    public void superJump(Player player, double speed, double high) {
        Vector direction = player.getLocation().getDirection();
        
        direction.setY(0).normalize().multiply(speed);
        
        Vector finalVelocity = direction.add(new Vector(0, high, 0));
        
        player.setVelocity(finalVelocity);
    }
    
    @Command(value = "vector <x> <y> <z>")
    @Permission("essentials.vector")
    @CommandDescription("施加动量")
    public void vectorSelf(Player player, @Argument("x") double x, @Argument("y") double y, @Argument("z") double z) {
        vector(player, x, y, z);
    }

    
    @Command(value = "vector <x> <y> <z> <player>")
    @Permission("essentials.vector")
    @CommandDescription("施加动量")
    public void vectorOther(CommandSender commandSender, @Argument("x") double x, @Argument("y") double y, @Argument("z") double z, @Argument("player") Player player) {
        vector(player, x, y, z);
    }
    
    public void vector(Player player, double x, double y, double z) {
        Vector newVelocity = new Vector(x, y, z);
        
        player.setVelocity(newVelocity);
    }

}
