package net.torosamy.torosamyEssential.data;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

public class Userdata {
    public static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;
    
    private BigDecimal money = TorosamyEssential.getEconomy().getMinAmount();

    //homeName, location
    private final Map<String, Location> homes = new HashMap<>();
    
    private final List<String> teleportIgnoreList = new ArrayList<>();
    
    private final Set<String> ip = new LinkedHashSet<>();

    private final String playerName;

    private boolean teleportRequestSilence = false;

    @Nullable
    private Location lastLocation = null;

    @Nullable
    private Location logoutLocation = null;

    private boolean invisible = false;
    
    private boolean autoAcceptTeleport = false;
    
    private boolean anchorLogin = true;
    
    private boolean anchorRespawn = true;

    private boolean persistent = false;
    
    private Long lastLoginTime = System.currentTimeMillis();
    
    private Long lastLogoutTime = System.currentTimeMillis();

    public Userdata(String playerName) {
        this.playerName = playerName;
    }
    
    public Userdata(ConfigurationSection config, String playerName) {
        this.playerName = playerName;
        this.persistent = true;
        this.money = parseMoney(config);
        teleportIgnoreList.addAll(config.getStringList("teleport-ignored"));
        teleportRequestSilence = config.getBoolean("teleport-silence", false);
        lastLocation = TorosamyCoreAPI.getLocation(config.getConfigurationSection("last-location"));
        logoutLocation = TorosamyCoreAPI.getLocation(config.getConfigurationSection("logout-location"));
        invisible = config.getBoolean("invisible", false);
        autoAcceptTeleport = config.getBoolean("auto-accept-teleport", false);
        lastLoginTime = config.getLong("last-login-time", System.currentTimeMillis());
        lastLogoutTime = config.getLong("last-logout-time", System.currentTimeMillis());
        ip.addAll(config.getStringList("ip"));
        anchorRespawn = config.getBoolean("anchor.respawn", true);
        anchorLogin = config.getBoolean("anchor.login", true);

        ConfigurationSection homesSection = config.getConfigurationSection("homes");
        if (homesSection == null) {
            return;
        }

        this.homes.clear();

        for (String sectionName : homesSection.getKeys(false)) {
            ConfigurationSection section = homesSection.getConfigurationSection(sectionName);

            Location location = TorosamyCoreAPI.getLocation(section);

            if (location == null) {
                continue;
            }

            this.homes.put(sectionName, location);
        }
    }

    // 兼容旧版本以字符串形式写出的余额(如 '1648102.5')
    public static BigDecimal parseMoney(ConfigurationSection config) {
        Object raw = config.get("money");
        if (raw instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        if (raw instanceof String text && !text.isBlank()) {
            try {
                return new BigDecimal(text.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return TorosamyEssential.getEconomy().getMinAmount();
    }

    public YamlConfiguration generateYamlConfiguration() {
        YamlConfiguration config = new YamlConfiguration();

        if (this.lastLocation != null) {
            config.set("last-location", TorosamyCoreAPI.getConfig(lastLocation));
        }
        if (this.logoutLocation != null) {
            config.set("logout-location", TorosamyCoreAPI.getConfig(logoutLocation));
        }
        config.set("last-login-time", lastLoginTime);
        config.set("last-logout-time", lastLogoutTime);
        config.set("auto-accept-teleport", autoAcceptTeleport);
        config.set("invisible", invisible);
        config.set("name", playerName);
        config.set("money", money.doubleValue());
        config.set("teleport-ignored", teleportIgnoreList);
        config.set("teleport-silence", teleportRequestSilence);
        config.set("anchor.respawn", anchorRespawn);
        config.set("anchor.login", anchorLogin);
        config.set("ip", ip.stream().toList());


        if (homes.isEmpty()) {
            config.set("homes", null);
            return config;
        }

        homes.forEach((name, location)-> {
            config.set("homes." + name, TorosamyCoreAPI.getConfig(location));
        });

        return config;
    }

    public void save() {
        YamlConfiguration config = generateYamlConfiguration();

        new ConfigFile(
                TorosamyEssential.getInstance(),
                playerName + ".yml",
                List.of("userdata")
        ).save(config);
    }
    
    public void update(Player player) {
        if (!player.getName().equals(this.playerName)) {
            return;
        }

        if (!player.hasPermission("essentials.tpauto")) {
            this.autoAcceptTeleport = false;
        }
        
        if (!player.hasPermission("essentials.tptoggle")) {
            this.teleportRequestSilence = false;
        }
        
        if (!player.hasPermission("essentials.anchor.login")) {
            this.anchorLogin = ConfigUtil.mainConfig.anchorLogin.defaultEnable;
        }
        
        if (!player.hasPermission("essentials.anchor.respawn")) {
            this.anchorRespawn = ConfigUtil.mainConfig.anchorRespawn.defaultEnable;
        }
    }
    
    public void updateHome(String homeName, Location location) {
        homes.put(homeName, location);
    }
    
    public int getHomeSize() {
        return homes.size();
    }

    
    public String getPlayerName() {
        return playerName;
    }
    
    public Location getHome(String homeName) {
        return homes.get(homeName);
    }
    
    public @Nullable Location getDefaultHome() {
        if (homes.containsKey("home")) {
            return homes.get("home");
        }

        if (homes.isEmpty()) {
            return null;
        }

        return homes.entrySet().iterator().next().getValue();
    }
    public @Nullable String getDefaultHomeName() {
        if (homes.containsKey("home")) {
            return "home";
        }

        if (homes.isEmpty()) {
            return null;
        }

        return homes.keySet().stream().toList().getFirst();
    }

    public boolean hasHome() {
        return !homes.isEmpty();
    }
    public boolean hasHome(String homeName) {
        return homes.containsKey(homeName);
    }

    public void addIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return;
        }
        
        this.ip.add(ip);
    }


    public boolean toggleTeleportRequestIgnore(String playerName) {
        if (teleportIgnoreList.contains(playerName)) {
            teleportIgnoreList.remove(playerName);
            return false;
        }
        teleportIgnoreList.add(playerName);
        return true;
    }
    
    public boolean isIgnoredTeleport(String playerName) {
        if (playerName == null || playerName.isEmpty()) {
            return false;
        }
        for (String ignoredName : teleportIgnoreList) {
            if (playerName.equals(ignoredName)) {
                return true;
            }
        }
        return false;
    }
    
    public BigDecimal getMoney() {
        return money;
    }
    
    public boolean subtractMoney(final BigDecimal amount) {
        BigDecimal result = money.subtract(amount, MATH_CONTEXT);
        return setMoney(result);
    }

    public boolean addMoney(final BigDecimal amount) {
        BigDecimal result = money.add(amount, MATH_CONTEXT);
        return setMoney(result);
    }

    public boolean setMoney(final BigDecimal balance) {
        if (balance.compareTo(TorosamyEssential.getEconomy().getMinAmount()) < 0) {
            return false;
        }
        if (balance.signum() < 0) {
            return false;
        }
        if (balance.compareTo(TorosamyEssential.getEconomy().getMaxAmount()) > 0) {
            return false;
        }
        this.money = balance;
        return true;
    }
    
    public boolean toggleTeleportRequestSilence() {
        teleportRequestSilence = !teleportRequestSilence;
        return teleportRequestSilence;
    }

    public boolean isAnchorRespawn() {
        return anchorRespawn;
    }

    public boolean toggleAnchorRespawn() {
        anchorRespawn = !anchorRespawn;
        return anchorRespawn;
    }
    
    public boolean isTeleportRequestSilence() {
        return teleportRequestSilence;
    }
    public boolean toggleAutoAcceptTeleport() {
        autoAcceptTeleport = !autoAcceptTeleport;
        return autoAcceptTeleport;
    }
    public boolean toggleInvisible() {
        invisible = !invisible;
        return invisible;
    }
    
    public void updateLastLoginTime() {
        lastLoginTime = System.currentTimeMillis();
    }
    
    public void updateLastLogoutTime() {
        lastLogoutTime = System.currentTimeMillis();
    }

    public boolean isInvisible() {
        return invisible;
    }
    
    public List<String> getHomeNames() {
        return homes.keySet().stream().toList();
    }

    public void removeHome(String home) {
        homes.remove(home);
    }
    
    public void setLogoutLocation(@Nullable Location logoutLocation) {
        this.logoutLocation = logoutLocation;
    }


    public void setLastLocation(@Nullable Location lastLocation) {
        this.lastLocation = lastLocation;
    }


    public @Nullable Location getLogoutLocation() {
        return logoutLocation;
    }

    public boolean isAutoAcceptTeleport() {
        return autoAcceptTeleport;
    }

    public boolean toggleAnchorLogin() {
        anchorLogin = !anchorLogin;
        return anchorLogin;
    }
    
    public boolean isAnchorLogin() {
        return anchorLogin;
    }

    public Long getLastLoginTime() {
        return lastLoginTime;
    }

    public Long getLastLogoutTime() {
        return lastLogoutTime;
    }

    public @Nullable Location getLastLocation() {
        return this.lastLocation;
    }
    
    public List<String> getIp() {
        return this.ip.stream().toList();
    }

    public boolean isPersistent() {
        return persistent;
    }
    public void markPersistent() {
        this.persistent = true;
    }
}
