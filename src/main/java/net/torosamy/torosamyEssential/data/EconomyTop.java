package net.torosamy.torosamyEssential.data;

import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class EconomyTop {
    private static volatile long updateTime = 0L;
    private static volatile double totalMoney = 0;
    private static volatile List<EconomyTop> topList = List.of();

    private static final AtomicBoolean UPDATING = new AtomicBoolean(false);

    public static boolean tryStartUpdate() {
        return UPDATING.compareAndSet(false, true);
    }

    public static void endUpdate() {
        UPDATING.set(false);
    }

    private final String name;
    
    private final Double money;
    
    private EconomyTop(String name, Double money) {
        this.name = name;
        this.money = money;
    }

    public static void updateTopList() {
        List<EconomyTop> tempList = new ArrayList<>();
        double sum = 0;

        for (ConfigurationSection config : EssentialAPI.getUserdataConfigs()) {
            String name = config.getString("name", null);
            if (name == null) {
                continue;
            }

            double money = config.getDouble("money", ConfigUtil.mainConfig.economy.minAmount);
            tempList.add(new EconomyTop(name, money));
            sum += money;
        }

        tempList.sort(Comparator.comparing(EconomyTop::getMoney).reversed());

        topList = List.copyOf(tempList);
        totalMoney = sum;
        updateTime = System.currentTimeMillis();
    }
    
    public static List<EconomyTop> getTopList() {
        return topList;
    }

    public Double getMoney() {
        return money;
    }
    
    public String getName() {
        return name;
    }

    public static Long getUpdateTime() {
        return updateTime;
    }
    
    public static String getTotalMoney() {
        return String.format(Locale.ENGLISH, "%.2f", totalMoney);
    }
}
