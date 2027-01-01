package net.torosamy.torosamyEssential.config;

import net.torosamy.torosamyCore.config.IConfigManage;
import org.bukkit.Location;
import org.jspecify.annotations.Nullable;


import java.util.List;

public class MainConfig implements IConfigManage {
    public Economy economy = new Economy();
    public class Economy implements IConfigManage {
        public double minAmount;
        public double maxAmount;
        public String currencySymbol;
        public Integer balanceTopDuring;
        public boolean takeOver;
    }
    public CommandEconomy repair = new CommandEconomy();
    public CommandEconomy suicide = new CommandEconomy();
    public CommandEconomy louis = new CommandEconomy();
    public CommandEconomy heal = new CommandEconomy();
    public CommandEconomy feed = new CommandEconomy();
    public class CommandEconomy implements IConfigManage {
        public boolean economyEnable;
        public String economyBypassPermission;
        public double economyAmount;
    }

    public Bungee bungee = new Bungee();
    public class Bungee implements IConfigManage {
        public Boolean enabled;
        public String eventName;
        public String host = "127.0.0.1";
        public Integer port = 25566;
        public String token = "";
        public Integer reconnectInterval = 3000;
    }

    public Teleport teleport = new Teleport();
    public class Teleport implements IConfigManage {
        public Integer teleportWaitSeconds;
        public Integer requestValidDuration;
        public String teleportWaitBypassPermission;
    }

    public Home home = new Home();
    public class Home implements IConfigManage{
        public Integer defaultAmount;
        public Integer maxAmount;
        public String amountPermission;
    }

    public TpLoginOption anchorLogin = new TpLoginOption();
    public TpLoginOption anchorRespawn = new TpLoginOption();
    public class TpLoginOption implements IConfigManage {
        public boolean enable;
        public boolean defaultEnable;
        @Nullable
        public Location location;
        public List<String> ignoredPlayers;
    }
    @Nullable
    public Location spawn;


    public boolean giveMoreItemDropGround;
    public boolean worthSystemEnable;
    public Integer spawnProtectRadius;
    public double ballSpeed;

    public Integer suicideBombPower;
    public List<String> suicideBombReason;
    public List<String> say;
}
