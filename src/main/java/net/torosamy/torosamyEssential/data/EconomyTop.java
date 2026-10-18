package net.torosamy.torosamyEssential.data;

import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;

public class EconomyTop {
    private static Long updateTime = 0L;
    
    private static double totalMoney = 0;
    
    private final String name;
    
    private final Double money;
    
    private EconomyTop(String name, Double money) {
        this.name = name;
        this.money = money;
    }
    
    private static List<EconomyTop> topList = new ArrayList<>();
    
    public static void updateTopList() {
        topList.clear();
        List<EconomyTop> tempList = new ArrayList<>();
        
        double sum = 0;

        for (ConfigurationSection config : EssentialAPI.getUserdataConfigs()) {
            String name = config.getString("name", null);
            double money = config.getDouble("money", ConfigUtil.mainConfig.economy.minAmount);
            if (name == null) {
                continue;
            }
            tempList.add(new EconomyTop(name, money));
            sum += money;
        }
        tempList.sort(Comparator.comparing(EconomyTop::getMoney).reversed());

        topList = tempList;
        updateTime = System.currentTimeMillis();
        totalMoney = sum;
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
