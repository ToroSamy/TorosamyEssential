package net.torosamy.torosamyEssential.data;

import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HistoryOnline {
    private static int maxOnline = 0;
    
    public final static Map<String, List<String>> historyOnline = new HashMap<>();

    public static void updateHistoryOnline() {
        List<String> names = Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();

        historyOnline.put(
                MessageUtil.formatTimestamp(System.currentTimeMillis()),
                names
        );

        int size = names.size();

        if (size > maxOnline) {
            maxOnline = size;
        }
    }
    
    public static int getMaxOnline() {
        return maxOnline;
    }
    
    private HistoryOnline() {}
}
