package net.torosamy.torosamyEssential.utils;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public final class DeathMessageUtil {
    private static final long DEFAULT_TTL_MILLIS = 5_000L;

    private static final Map<String, PendingDeath> PENDING_DEATHS = new ConcurrentHashMap<>();

    private DeathMessageUtil() {
    }

    public static void set(String playerName, Component message) {
        set(playerName, message, DEFAULT_TTL_MILLIS);
    }

    public static void set(String playerName, Component message, long ttlMillis) {
        PENDING_DEATHS.put(playerName, new PendingDeath(message, System.currentTimeMillis() + ttlMillis));
    }

    /**
     * 取出并移除文案, 取不到或已过期时返回 null
     */
    public static @Nullable Component take(String playerName) {
        PendingDeath pending = PENDING_DEATHS.remove(playerName);

        if (pending == null || pending.expireAt() < System.currentTimeMillis()) {
            return null;
        }

        return pending.message();
    }

    public static void clear(String playerName) {
        PENDING_DEATHS.remove(playerName);
    }

    private record PendingDeath(Component message, long expireAt) {
    }
}
