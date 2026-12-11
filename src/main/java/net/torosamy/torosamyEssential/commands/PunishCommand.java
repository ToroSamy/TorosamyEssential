package net.torosamy.torosamyEssential.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.config.MainConfig;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.DeathMessageUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.incendo.cloud.annotations.*;

public class PunishCommand {
    @Command(value = "suicide")
    @Permission("essentials.suicide")
    @CommandDescription("自杀")
    public void suicideCommand(Player player) {
        MainConfig.CommandEconomy economy = ConfigUtil.mainConfig.suicide;

        if (!TorosamyEssential.getEconomy().cost(player, economy.economyBypassPermission, economy.economyEnable, economy.economyAmount)) {
            return;
        }

        suicide(player);
    }
    private void suicide(Player player) {
        DeathMessageUtil.set(player.getName(), MessageUtil.component(player, ConfigUtil.langConfig.suicideSuccessful));

        player.setHealth(0);
    }

    @Command(value = "burn <player> <seconds>")
    @Permission("essentials.burn")
    @CommandDescription("点燃目标玩家指定秒数")
    public void burnPlayerWithTime(CommandSender commandSender, @Argument("player") Player target, @Argument("seconds") int seconds) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        
        if (seconds <= 0) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }


        target.setFireTicks(seconds * 20);

        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.burnSuccessful.replace("%s%", String.valueOf(seconds))));
    }
    
    
    @Command(value = "lightning")
    @Permission("essentials.lightning")
    @CommandDescription("在自己脚下召唤闪电")
    public void strikeSelf(Player player) {
        strikeOther(player, player);
    }
    
    @Command(value = "lightning <player>")
    @Permission("essentials.lightning")
    @CommandDescription("在目标玩家身上召唤闪电")
    public void strikeOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        target.getWorld().strikeLightning(target.getLocation());
    }

    
    @Command(value = "nuke")
    @Permission("essentials.nuke")
    @CommandDescription("在自己当前位置生成并引爆25个从天而降的TNT")
    public void nukeSelf(Player player) {
        nukeOther(player, player);
    }
    @Command(value = "explosion <player> [power] [fire] [break] [particle]")
    @Permission("essentials.explosion")
    @CommandDescription("在目标玩家位置生成并爆炸")
    public void explosion(
        CommandSender commandSender, 
        @Argument("player") Player target,
        @Argument("power")@Default("4.0") float power,
        @Argument("fire")@Default("false") boolean fire,
        @Argument("break")@Default("false") boolean breakBlock,
        @Argument("particle")@Default("true") boolean particle) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        Location location = target.getLocation();

        if (power < 1) {
            power = 4.0f;
        }
        
        World world = location.getWorld();

        world.createExplosion(location, power, fire, breakBlock);

        if (!particle) {
            return;
        }
        
        world.spawnParticle(Particle.EXPLOSION, location, 1);
        world.spawnParticle(Particle.EXPLOSION_EMITTER, location, 1);

        world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
    }

    @Command(value = "nuke <player>")
    @Permission("essentials.nuke")
    @CommandDescription("在目标玩家位置生成并引爆25个从天而降的TNT")
    public void nukeOther(CommandSender commandSender, @Argument("player") Player target) {
        if (!target.isOnline()) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }
        Location center = target.getLocation();

        lineNuke(center.clone().add(0,0,+4));
        lineNuke(center.clone().add(0,0,+8));
        lineNuke(center.clone().add(0,0,0));
        lineNuke(center.clone().add(0,0,-4));
        lineNuke(center.clone().add(0,0,-8));
        
        target.sendMessage(MessageUtil.component(ConfigUtil.langConfig.nukeSuccessful));
    }
    
    public void lineNuke(Location location) {
        Location startLoc = location.add(-8,0,0);
        
        for (int i = 0; i < 5; i++) {
            Location spawnLoc = startLoc.clone()
                    .add(i * 4, 10, 0);

            TNTPrimed tnt = (TNTPrimed) spawnLoc.getWorld().spawnEntity(spawnLoc, EntityType.TNT);


            tnt.setFuseTicks(60);
        }
    }


}
