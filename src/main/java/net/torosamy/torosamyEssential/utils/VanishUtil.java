package net.torosamy.torosamyEssential.utils;

import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 隐身状态的统一入口, 实现思路参考 EssentialsX 的 User#setVanished:
 * 对没有 see 权限的玩家逐个 hidePlayer, 并按权限决定是否附加隐身药水。
 */
public final class VanishUtil {
    public static final String COMMAND_PERMISSION = "essentials.invisible";

    public static final String SEE_PERMISSION = "essentials.invisible.see";

    public static final String EFFECT_PERMISSION = "essentials.invisible.effect";

    // 只记录由本功能附加的隐身药水, 撤销时不会误删玩家原有的同类效果
    private static final Set<String> APPLIED_EFFECTS = ConcurrentHashMap.newKeySet();

    private VanishUtil() {
    }

    public static void apply(Player vanished) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (viewer.equals(vanished) || viewer.hasPermission(SEE_PERMISSION)) {
                continue;
            }
            viewer.hidePlayer(TorosamyEssential.getInstance(), vanished);
        }

        if (!vanished.hasPermission(EFFECT_PERMISSION)) {
            return;
        }

        if (vanished.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            return;
        }

        vanished.addPotionEffect(new PotionEffect(
                PotionEffectType.INVISIBILITY,
                Integer.MAX_VALUE,
                1,
                false,
                false
        ), true);

        APPLIED_EFFECTS.add(vanished.getName());
    }

    public static void remove(Player vanished) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            viewer.showPlayer(TorosamyEssential.getInstance(), vanished);
        }

        if (APPLIED_EFFECTS.remove(vanished.getName())) {
            vanished.removePotionEffect(PotionEffectType.INVISIBILITY);
        }
    }

    /**
     * 新玩家进入时, 把当前所有隐身玩家对其隐藏, 拥有 see 权限则保持可见
     */
    public static void hideVanishedFrom(Player viewer) {
        if (viewer.hasPermission(SEE_PERMISSION)) {
            return;
        }

        for (String name : EssentialAPI.invisibleList()) {
            Player vanished = Bukkit.getPlayerExact(name);

            if (vanished == null || vanished.equals(viewer)) {
                continue;
            }

            viewer.hidePlayer(TorosamyEssential.getInstance(), vanished);
        }
    }

    public static void forget(Player player) {
        APPLIED_EFFECTS.remove(player.getName());
    }
}
