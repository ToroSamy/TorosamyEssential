package net.torosamy.torosamyEssential.config;

import net.torosamy.torosamyCore.config.IConfigManage;
import org.bukkit.Location;
import org.jspecify.annotations.Nullable;


import java.util.List;

public class MainConfig implements IConfigManage {
    public boolean giveMoreItemDropGround;
    public boolean worthSystemEnable;
    public TpLoginOption tpLogin = new TpLoginOption();
    public TpLoginOption respawnPoint = new TpLoginOption();
    public class TpLoginOption implements IConfigManage {
        public boolean enable;
        public boolean defaultEnable;
        @Nullable
        public Location location;
    }

    @Nullable
    public Location spawn;
    
    public Economy economy = new Economy();
    public class Economy implements IConfigManage {
        public double minAmount;
        public double maxAmount;
        public String currencySymbol;
        public Integer baltopDuring;
    }
    public List<String> say;

    public List<String> suicideBombReason;
    public Integer suicideBombPower;
    public Integer spawnProtectRadius;
    
    public Repair repair = new Repair();
    public class Repair implements IConfigManage {
        public RepairEconomy economy = new RepairEconomy();
        public class RepairEconomy implements IConfigManage{
            public boolean enable;
            public String bypassPermission;
            public double amount;
        }
    }
    
    public Home home = new Home();
    public class Home implements IConfigManage{
        public Integer defaultAmount;
        public Integer maxAmount;
        public String amountPermission;
    }
    
    public Teleport teleport = new Teleport();
    public class Teleport implements IConfigManage {
        public Integer cooldown;
    }
    
    public String fastOpenShulkerPermission;
    public boolean cleanDropsEnable;
    public Integer cleanDropsSeconds;
    public Integer cleanDropsRemindSeconds;

    public TeleportRequestOption teleportRequest = new TeleportRequestOption();
    public class TeleportRequestOption implements IConfigManage {
        public Integer validDuration;
    }
    
    public double ballSpeed;
    
    public Suicide suicide = new Suicide();
    public class Suicide implements IConfigManage {
        public SuicideEconomy economy = new SuicideEconomy();
        public class SuicideEconomy implements IConfigManage{
            public boolean enable;
            public String bypassPermission;
            public double amount;
        }
    }

    public Louis louis = new Louis();
    public class Louis implements IConfigManage {
        public LouisEconomy economy = new LouisEconomy();
        public class LouisEconomy implements IConfigManage{
            public boolean enable;
            public String bypassPermission;
            public double amount;
        }
    }

    public Heal heal = new Heal();
    public class Heal implements IConfigManage {
        public HealEconomy economy = new HealEconomy();
        public class HealEconomy implements IConfigManage{
            public boolean enable;
            public String bypassPermission;
            public double amount;
        }
    }

    public Feed feed = new Feed();
    public class Feed implements IConfigManage {
        public FeedEconomy economy = new FeedEconomy();
        public class FeedEconomy implements IConfigManage{
            public boolean enable;
            public String bypassPermission;
            public double amount;
        }
    }
}
