package net.torosamy.torosamyEssential.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.item.meta.DisplayName;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.config.MainConfig;
import net.torosamy.torosamyEssential.scheduler.TimeStopTask;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.DeathMessageUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Witch;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.incendo.cloud.annotations.*;

public class FunnyCommand {
    public static final String WITCH_TRIAL_TAG = "NoDropWitch";

    private static final int BURN_DURATION_TICKS = 20 * 120;

    private static final long WITCH_CLEANUP_TICKS = BURN_DURATION_TICKS + 20L * 5;

    private static final int MAX_TIME_STOP_SECONDS = 120;

    private static final int MAX_BLINK_DISTANCE = 50;

    private static final int MAX_SOAP_DISTANCE = 10;

    @Command("soap <drop> <target> [distance]")
    @Permission("essentials.soap")
    @CommandDescription("丢肥皂")
    public void dropSoap(CommandSender sender, @Argument("drop") Player dropPlayer, @Argument("target") Player target, @Argument("distance")@Default("1") Integer distance) {
        if (distance < 1 || distance > MAX_SOAP_DISTANCE) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        Location playerLocation = dropPlayer.getLocation();

        Location behindLocation = playerLocation.clone().add(
                playerLocation.getDirection().multiply(-1).multiply(distance)
        );

        target.teleport(behindLocation);
    }

    @Command("burnher")
    @Permission("essentials.burnher")
    @CommandDescription("烧死她")
    public void burnHer(Player player) {
        Location loc = player.getLocation();

        Witch witch = (Witch) loc.getWorld().spawnEntity(loc, EntityType.WITCH);

        witch.addScoreboardTag(WITCH_TRIAL_TAG);
        witch.setHealth(witch.getMaxHealth() / 2.0);
        witch.setTarget(null);
        witch.setSilent(true);
        witch.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.0);


        witch.setFireTicks(BURN_DURATION_TICKS);
        new BukkitRunnable() {
            @Override
            public void run() {
                if (witch.isValid()) {
                    witch.remove();
                }
            }
        }.runTaskLater(TorosamyEssential.getInstance(), WITCH_CLEANUP_TICKS);

        player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.burnHer));
    }

    @Command("louis")
    @Permission("essentials.louis")
    @CommandDescription("像国王一样对待自己")
    public void louis(Player player) {
        MainConfig.CommandEconomy economy = ConfigUtil.mainConfig.louis;

        if (!TorosamyEssential.getEconomy().cost(player, economy.economyBypassPermission, economy.economyEnable, economy.economyAmount)) {
            return;
        }

        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        if (!(head.getItemMeta() instanceof SkullMeta meta)) {
            return;
        }
        meta.setOwningPlayer(player);
        head.setItemMeta(meta);
        DisplayName.getInstance().setValue(player, head, "§e"+player.getName());

        player.getWorld().dropItemNaturally(player.getLocation(), head);
        
        DeathMessageUtil.set(player.getName(), MessageUtil.component(player, ConfigUtil.langConfig.louis));

        player.setHealth(0);
    }
    @Command(value = "mamba")
    @Permission("essentials.mamba")
    @CommandDescription("将自己肘出服务器")
    public void mamba(Player player) {
        TextComponent.Builder reasonBuilder = Component.text();
        for (int i = 0; i < ConfigUtil.langConfig.mambaOut.size(); i++) {
            TextComponent textComponent = Component.text(MessageUtil.placeholders(player, ConfigUtil.langConfig.mambaOut.get(i)));

            reasonBuilder.append(textComponent);

            if (i < ConfigUtil.langConfig.mambaOut.size() - 1) {
                reasonBuilder.append(Component.newline());
            }
        }

        player.kick(reasonBuilder.build());

        Bukkit.getOnlinePlayers().forEach(it-> {
            it.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.mambaOutBroadcast));
        });
    }


    @Command("suicidebomb|kamikaze")
    @Permission("essentials.suicidebomb")
    @CommandDescription("自爆并炸死周围的玩家")
    public void suicideBomb(Player player) {
        float power = (float)ConfigUtil.mainConfig.suicideBombPower;

        int index = TorosamyCoreAPI.RANDOM.nextInt(ConfigUtil.mainConfig.suicideBombReason.size());

        DeathMessageUtil.set(player.getName(), MessageUtil.component(player, ConfigUtil.mainConfig.suicideBombReason.get(index)));

        player.getWorld().createExplosion(player.getLocation(), power, false, false);

        if (!player.isDead()) {
            player.setHealth(0);
        }
    }

    @Command(value = "chrono-stasis <player> <seconds> [message]")
    @Permission("essentials.chrono-stasis")
    @CommandDescription("时停一名玩家")
    public void timeStop(CommandSender sender, @Argument("player") Player target, @Argument("seconds") Integer seconds, @Argument("message")@Default("true") boolean message) {
        if (!target.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (seconds < 1 || seconds > MAX_TIME_STOP_SECONDS) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }
        Location oldLocation = target.getLocation();

        target.addPotionEffect(new PotionEffect(
                PotionEffectType.WEAKNESS,
                seconds * 20,
                255,
                false,
                false
        ));

        target.addPotionEffect(new PotionEffect(
                PotionEffectType.SLOWNESS,
                seconds * 20,
                255,
                false,
                false
        ));

        target.addPotionEffect(new PotionEffect(
                PotionEffectType.JUMP_BOOST,
                seconds * 20,
                250,
                false,
                false
        ));

        new TimeStopTask(target, seconds, oldLocation)
                .runTaskTimer(TorosamyEssential.getInstance(), 0L, 1L);

        if (message) {
            InfoUtil.sendSameMessage(sender, target, ConfigUtil.langConfig.chronoStasisSuccess
                    .replace("%player_name%", target.getName())
                    .replace("%seconds%", String.valueOf(seconds)));
        }
    }


    @Command(value = "space-exchange <user> <target>")
    @Permission("essentials.space-exchange")
    @CommandDescription("与指定玩家交换位置")
    public void consoleSpaceExchange(CommandSender sender, @Argument("user") Player user, @Argument("target") Player target) {
        if (user.getName().equals(target.getName())) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
            return;
        }

        if (!user.isOnline() || !target.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        Location targetLocation = target.getLocation();

        Location myLocation = user.getLocation();

        target.teleport(myLocation);
        user.teleport(targetLocation);
    }


    @Command(value = "blink <player> <distance>")
    @Permission("essentials.blink")
    @CommandDescription("使玩家向前闪现一段距离")
    public void blinkOther(CommandSender sender, @Argument("player") Player target, @Argument("distance") Integer distance) {
        if (!target.isOnline()) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.playerNotFound));
            return;
        }

        if (distance <= 0 || distance > MAX_BLINK_DISTANCE) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError));
            return;
        }

        Location startLoc = target.getEyeLocation();
        Vector direction = startLoc.getDirection();

        RayTraceResult rayTrace = target.getWorld().rayTraceBlocks(startLoc, direction, distance, FluidCollisionMode.NEVER);

        Location targetLoc = rayTrace == null ?
                startLoc.clone().add(direction.multiply(distance)) :
                rayTrace.getHitPosition().toLocation(target.getWorld()).add(direction.clone().multiply(-0.2));


        targetLoc.setY(targetLoc.getY() - target.getEyeHeight());

        targetLoc.setYaw(startLoc.getYaw());
        targetLoc.setPitch(startLoc.getPitch());

        target.teleport(targetLoc);
    }
}
