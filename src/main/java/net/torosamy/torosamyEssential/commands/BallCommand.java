package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class BallCommand {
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
        Vector currentVelocity = player.getVelocity();

        Vector newVelocity = new Vector(x, y, z);
        
        player.setVelocity(newVelocity);
    }

    @Command(value = "windcharge <player>")
    @Permission("essentials.windcharge")
    @CommandDescription("发射风弹")
    public void windCharge(CommandSender commandSender, @Argument("player") Player player) {
        final WindCharge windCharge = player.launchProjectile(WindCharge.class);
        
        final float explosionPower = 2.0F;
        windCharge.setYield(explosionPower);
        
        windCharge.setIsIncendiary(false);

        final Vector direction = player.getLocation().subtract(0, 0.2, 0).getDirection();
        
        final double speed = ConfigUtil.mainConfig.ballSpeed;
        
        windCharge.setVelocity(direction.multiply(speed));
        
        windCharge.setShooter(player);
        
        windCharge.setDirection(direction);
    }
    
    @Command(value = "fireball <player>")
    @Permission("essentials.fireball")
    @CommandDescription("发射火球")
    public void fireball(CommandSender commandSender, @Argument("player") Player player) {
        final Fireball fireball = player.launchProjectile(Fireball.class);
        
        fireball.setYield(0F);

        fireball.setIsIncendiary(false);

        final Vector direction = player.getLocation().subtract(0, 0.2, 0).getDirection();

        final double speed = ConfigUtil.mainConfig.ballSpeed;

        fireball.setVelocity(direction.multiply(speed));

        fireball.setShooter(player);

        fireball.setDirection(direction);
    }

    @Command(value = "arrow <player>")
    @Permission("essentials.arrow")
    @CommandDescription("发射箭矢")
    public void launchArrow(CommandSender commandSender, @Argument("player") Player player) {
        final Arrow arrow = player.launchProjectile(Arrow.class);

        final Vector direction = player.getLocation().subtract(0, 0.2, 0).getDirection();

        final double speed = ConfigUtil.mainConfig.ballSpeed;

        arrow.setVelocity(direction.multiply(speed));
        
        arrow.setShooter(player);
    }

    @Command(value = "spit <player>")
    @Permission("essentials.spit")
    @CommandDescription("发射口水")
    public void launchSpit(CommandSender commandSender, @Argument("player") Player player) {
        final LlamaSpit llamaSpit = player.launchProjectile(LlamaSpit.class);

        final Vector direction = player.getLocation().subtract(0, 0.2, 0).getDirection();

        final double speed = ConfigUtil.mainConfig.ballSpeed;

        llamaSpit.setVelocity(direction.multiply(speed));

        llamaSpit.setShooter(player);
    }


    @Command(value = "tntcannon <player>")
    @Permission("essentials.tntcannon")
    @CommandDescription("发射 TNT")
    public void tntcannon(CommandSender commandSender, @Argument("player") Player player) {
        final Location location = player.getEyeLocation().add(player.getLocation().getDirection().normalize().multiply(1));
        
        final TNTPrimed tnt = (TNTPrimed) player.getWorld().spawnEntity(location, EntityType.TNT);

        final Vector direction = player.getLocation().subtract(0, 0.2, 0).getDirection();

        final double speed = ConfigUtil.mainConfig.ballSpeed;

        tnt.setVelocity(direction.multiply(speed));

        tnt.setFuseTicks(80);

        tnt.setYield(4.0F);
    }

    @Command(value = "throwegg <player>")
    @Permission("essentials.throwegg")
    @CommandDescription("发射鸡蛋")
    public void throwEgg(CommandSender commandSender, @Argument("player") Player player) {
        final Egg egg = player.launchProjectile(Egg.class);

        final Vector direction = player.getLocation().subtract(0, 0.2, 0).getDirection();

        final double speed = ConfigUtil.mainConfig.ballSpeed;

        egg.setVelocity(direction.multiply(speed));

        egg.setShooter(player);
    }

    @Command(value = "throwpearl <player>")
    @Permission("essentials.throwpearl")
    @CommandDescription("发射末影珍珠")
    public void throwPearl(CommandSender commandSender, @Argument("player") Player player) {
        final EnderPearl enderPearl = player.launchProjectile(EnderPearl.class);

        final Vector direction = player.getLocation().subtract(0, 0.2, 0).getDirection();
        
        final double speed = ConfigUtil.mainConfig.ballSpeed;

        enderPearl.setVelocity(direction.multiply(speed));

        enderPearl.setShooter(player);
    }


    @Command(value = "snowball <player>")
    @Permission("essentials.snowball")
    @CommandDescription("发射雪球")
    public void snowball(CommandSender commandSender, @Argument("player") Player player) {
        final Snowball snowball = player.launchProjectile(Snowball.class);

        final Vector direction = player.getLocation().subtract(0, 0.2, 0).getDirection();

        final double speed = ConfigUtil.mainConfig.ballSpeed;

        snowball.setVelocity(direction.multiply(speed));
        
        snowball.setShooter(player);
    }

}
