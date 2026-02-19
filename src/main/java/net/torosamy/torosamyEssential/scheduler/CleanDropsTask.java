package net.torosamy.torosamyEssential.scheduler;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

public class CleanDropsTask extends BukkitRunnable {
    private Integer count = 0;
    @Override
    public void run() {
        if (!ConfigUtil.mainConfig.cleanDropsEnable) {
            return;
        }
        
        if (count < ConfigUtil.mainConfig.cleanDropsSeconds) {
            int gap = ConfigUtil.mainConfig.cleanDropsSeconds - count;
            
            if (gap == ConfigUtil.mainConfig.cleanDropsRemindSeconds) {
                Component component = MessageUtil.component(
                        ConfigUtil.langConfig.cleanDropRemain.replaceAll("%time%", String.valueOf(gap))
                );
                Bukkit.getOnlinePlayers().forEach(it-> it.sendMessage(component));
            }
            count ++;
            return;
        }

        int cleanedAmount = EssentialAPI.cleanDrops();
        
        Component component = MessageUtil.component(
                ConfigUtil.langConfig.cleanDropFinish.replaceAll("%amount%", String.valueOf(cleanedAmount))
        );
        Bukkit.getOnlinePlayers().forEach(it-> it.sendMessage(component));
        count = 0;
    }


}
