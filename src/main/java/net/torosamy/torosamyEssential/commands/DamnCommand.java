package net.torosamy.torosamyEssential.commands;

import net.milkbowl.vault.economy.EconomyResponse;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.TorosamyEconomy;
import org.bukkit.attribute.Attribute;
import net.kyori.adventure.text.TextComponent;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Witch;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.incendo.cloud.annotations.*;

public class DamnCommand {
    public static final String WITCH_TRIAL_TAG = "NoDropWitch";

    private static final int BURN_DURATION_TICKS = 20 * 120;

    @Command("drop-soap <drop> <target> [distance]")
    @Permission("essentials.drop-soap")
    @CommandDescription("丢肥皂")
    public void dropSoap(CommandSender sender, @Argument("drop") Player dropPlayer, @Argument("target") Player target, @Argument("distance")@Default("1") Integer distance) {
        Location playerLocation = dropPlayer.getLocation();
        
        Location behindLocation = playerLocation.clone().add(
                playerLocation.getDirection().multiply(-1).multiply(distance)
        );
        
        target.teleport(behindLocation);
    }
    
    @Command("burnher")
    @Permission("essentials.burnher")
    @CommandDescription("烧死她")
    public void burnher(Player player) {
        Location loc = player.getLocation();

        Witch witch = (Witch) loc.getWorld().spawnEntity(loc, EntityType.WITCH);
        
        witch.addScoreboardTag(WITCH_TRIAL_TAG);
        witch.setHealth(witch.getMaxHealth() / 2.0);
        witch.setTarget(null);
        witch.setSilent(true);
        witch.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.0);
        witch.setFireTicks(BURN_DURATION_TICKS);
        player.sendMessage(MessageUtil.format(player, ConfigUtil.langConfig.burnHer));
    }
    
    @Command("louis")
    @Permission("essentials.louis")
    @CommandDescription("像国王一样对待自己")
    public void louis(Player player) {
        if (ConfigUtil.mainConfig.louis.economy.enable &&
            !player.hasPermission(ConfigUtil.mainConfig.louis.economy.bypassPermission)) {
            
            TorosamyEconomy economy = TorosamyEssential.economy;
            
            double costAmount = ConfigUtil.mainConfig.louis.economy.amount;


            if (!economy.has(player.getName(), costAmount)) {
                player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.economyDeficiency));
                return;
            }

            EconomyResponse response = economy.withdrawPlayer(player.getName(), costAmount);
            if (response.type == EconomyResponse.ResponseType.FAILURE) {
                player.sendMessage(TorosamyEconomy.getMessage(response.errorMessage, player, costAmount));
                return;
            }

        }
        
        
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);

        if (!(head.getItemMeta() instanceof SkullMeta)) {
            return;
        }
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        meta.setOwningPlayer(player);

        meta.setDisplayName("§e"+player.getName());
        
        head.setItemMeta(meta);
        
        player.getWorld().dropItemNaturally(player.getLocation(), head);
        
        EssentialAPI.DeathMessage.put(player.getName(), MessageUtil.format(player, ConfigUtil.langConfig.louis));
        
        player.setHealth(0);
    }
    @Command(value = "mamba", requiredSender = Player.class)
    @Permission("essentials.mamba")
    @CommandDescription("将自己肘出服务器")
    public void mamba(CommandSender sender) {
        Player player = (Player) sender;
        
        TextComponent.Builder reasonBuilder = Component.text();
        for (int i = 0; i < ConfigUtil.langConfig.mambaOut.size(); i++) {
            reasonBuilder.append(
                    Component.text(MessageUtil.format(ConfigUtil.langConfig.mambaOut.get(i)))
            );
            
            if (i < ConfigUtil.langConfig.mambaOut.size() - 1) {
                reasonBuilder.append(Component.newline());
            }
        }

        player.kick(reasonBuilder.build());

        Bukkit.getOnlinePlayers().forEach(it-> {
            it.sendMessage(MessageUtil.format(player, ConfigUtil.langConfig.mambaOutBroadcast));
        });
    }


    @Command("suicidebomb|kamikaze")
    @Permission("essentials.suicidebomb")
    @CommandDescription("自爆并炸死周围的玩家")
    public void suicideBomb(Player player) {
        float power = (float)ConfigUtil.mainConfig.suicideBombPower;

        String reason = MessageUtil.format(player, ConfigUtil.mainConfig.suicideBombReason.get(
                EssentialAPI.RANDOM.nextInt(ConfigUtil.mainConfig.suicideBombReason.size())
        ));
        EssentialAPI.DeathMessage.put(player.getName(), reason);
        
        player.getWorld().createExplosion(player.getLocation(), power, false, false);
        
        if (!player.isDead()) {
            player.setHealth(0);
        }
        
    }


//    @Command("tes")
//    @Permission("essentials.tes")
//    @CommandDescription("听见你说")
//    public void tes(Player player) {
//        if (EssentialAPI.getUserdata(player).toggleTes()) {
//            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.tes));
//            return;
//        }
//        
//        player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.neverTes));
//    }
}
