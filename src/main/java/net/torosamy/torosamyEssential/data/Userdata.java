package net.torosamy.torosamyEssential.data;

import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.CommandUtil;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

public class Userdata {
    public static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;
    
    private BigDecimal money = TorosamyEssential.economy.getMinAmount();
    
    private String playerName = null;
    //homeName, location
    private final Map<String, Location> homes = new HashMap<>();
    
    private final List<String> teleportIgnoreList = new ArrayList<>();
    
    private final Set<String> ip = new LinkedHashSet<>();
    
    private boolean teleportRequestSilence = false;

    private Location lastLocation = null;
    
    private Location logoutLocation = null;

    private boolean invisible = false;
    
    private boolean autoAcceptTeleport = false;
    
    private boolean tpLogin = true;
    
    private boolean respawnPoint = true;
    
    private Long lastLoginTime = System.currentTimeMillis();
    
    private Long lastLogoutTime = System.currentTimeMillis();
    
    private boolean tes = false;

    public Userdata(String playerName) {
        this.playerName = playerName;
    }
    
    public Userdata(ConfigurationSection config) {
        this.setUserdata(config);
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
        
        if (!player.hasPermission("essentials.tplogin")) {
            this.tpLogin = ConfigUtil.mainConfig.tpLogin.defaultEnable;
        }
        
        if (!player.hasPermission("essentials.respawn.point")) {
            this.respawnPoint = ConfigUtil.mainConfig.respawnPoint.defaultEnable;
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
    
    public Location getDefaultHome() {
        if (homes.containsKey("home")) {
            return homes.get("home");
        }

        return homes.entrySet().iterator().next().getValue();
    }
    public String getDefaultHomeName() {
        if (homes.containsKey("home")) {
            return "home";
        }

        return homes.entrySet().iterator().next().getKey();
    }
    


    public boolean hasHome() {
        return !homes.isEmpty();
    }
    public boolean hasHome(String homeName) {
        return homes.containsKey(homeName);
    }
    
    public YamlConfiguration generateYamlConfiguration() {
        YamlConfiguration config = new YamlConfiguration();
        saveHomes(config);
        saveMoney(config);
        saveTeleportIgnoreList(config);
        saveTeleportRequestSilence(config);
        savePlayerName(config);
        saveLastLocation(config);
        saveLogoutLocation(config);
        saveInvisible(config);
        saveAutoAcceptTeleport(config);
        saveLastLoginTime(config);
        saveLastLogoutTime(config);
        saveTpLogin(config);
        saveRespawnPoint(config);
        saveIP(config);
        return config;
    }
    public ConfigurationSection saveIP(ConfigurationSection config) {
        config.set("ip", ip.stream().toList());
        return config;
    }
    
    public ConfigurationSection saveRespawnPoint(ConfigurationSection config) {
        config.set("respawn-point", respawnPoint);
        return config;
    }
    
    public ConfigurationSection saveLastLocation(ConfigurationSection config) {
        Location location = lastLocation != null ?
                lastLocation :
                Bukkit.getWorlds().getFirst().getSpawnLocation();

        config.set("last-location.x", location.getX());
        config.set("last-location.y", location.getY());
        config.set("last-location.z", location.getZ());
        config.set("last-location.yaw", location.getYaw());
        config.set("last-location.pitch", location.getPitch());
        config.set("last-location.world", location.getWorld().getName());

        return config;
    }

    public ConfigurationSection saveLogoutLocation(ConfigurationSection config) {
        if (this.logoutLocation == null) {
            Player player = Bukkit.getPlayer(this.playerName);
            if (player == null) {
                this.logoutLocation = CommandUtil.FIXED_RESPAWN_COMMAND.getLocation();
            }else {
                this.logoutLocation = player.getLocation();
            }
        }
        
        config.set("logout-location.x", logoutLocation.getX());
        config.set("logout-location.y", logoutLocation.getY());
        config.set("logout-location.z", logoutLocation.getZ());
        config.set("logout-location.yaw", logoutLocation.getYaw());
        config.set("logout-location.pitch", logoutLocation.getPitch());
        config.set("logout-location.world", logoutLocation.getWorld().getName());
        return config;
    }
    
    
    public ConfigurationSection saveHomes(ConfigurationSection config) {
        if (homes.isEmpty()) {
            config.set("homes", homes);
            return config;
        }
        
        homes.forEach((name, location)-> {
            config.set("homes." + name + ".x", location.getX());
            config.set("homes." + name + ".y", location.getY());
            config.set("homes." + name + ".z", location.getZ());
            config.set("homes." + name + ".yaw", location.getYaw());
            config.set("homes." + name + ".pitch", location.getPitch());
            config.set("homes." + name + ".world", location.getWorld().getName());
        });
        return config;
    }
    public ConfigurationSection saveTpLogin(ConfigurationSection config) {
        config.set("tp-login", tpLogin);
        return config;
    }
    public ConfigurationSection saveLastLoginTime(ConfigurationSection config) {
        config.set("last-login-time", lastLoginTime);
        return config;
    }

    public ConfigurationSection saveLastLogoutTime(ConfigurationSection config) {
        config.set("last-logout-time", lastLogoutTime);
        return config;
    }
    
    public ConfigurationSection saveAutoAcceptTeleport(ConfigurationSection config) {
        config.set("auto-accept-teleport", autoAcceptTeleport);
        return config;
    }
    public ConfigurationSection saveInvisible(ConfigurationSection config) {
        config.set("invisible", invisible);
        return config;
    }
    
    public ConfigurationSection savePlayerName(ConfigurationSection config) {
        config.set("name", playerName);
        return config;
    }

    public ConfigurationSection saveMoney(ConfigurationSection config) {
        config.set("money", money.doubleValue());
        return config;
    }
    
    public ConfigurationSection saveTeleportIgnoreList(ConfigurationSection config) {
        config.set("teleport-ignored", teleportIgnoreList);
        return config;
    }

    public ConfigurationSection saveTeleportRequestSilence(ConfigurationSection config) {
        config.set("teleport-silence", teleportRequestSilence);
        return config;
    }
    
    public Userdata setUserdata(ConfigurationSection config) {
        setMoney(config);
        setHomes(config);
        setTeleportIgnoreList(config);
        setTeleportRequestSilence(config);
        setPlayerName(config);
        setLastLocation(config);
        setLogoutLocation(config);
        setInvisible(config);
        setAutoAcceptTeleport(config);
        setLastLoginTime(config);
        setLastLogoutTime(config);
        setTpLogin(config);
        setRespawnPoint(config);
        setIP(config);
        return this;
    }

    public void addIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return;
        }
        
        this.ip.add(ip);
    }

    public void setIP(ConfigurationSection config) {
        ip.addAll(config.getStringList("ip"));
    }
    
    public void setRespawnPoint(ConfigurationSection config) {
        respawnPoint = config.getBoolean("respawn-point", true);
    }
    public void setTpLogin(ConfigurationSection config) {
        tpLogin = config.getBoolean("tp-login", true);
    }
    
    public void setLastLoginTime(ConfigurationSection config) {
        lastLoginTime = config.getLong("last-login-time", System.currentTimeMillis());
    }

    public void setLastLogoutTime(ConfigurationSection config) {
        lastLogoutTime = config.getLong("last-logout-time", System.currentTimeMillis());
    }
    
    public void setAutoAcceptTeleport(ConfigurationSection config) {
        autoAcceptTeleport = config.getBoolean("auto-accept-teleport", false);
    }
    public void setInvisible(ConfigurationSection config) {
        invisible = config.getBoolean("invisible", false);
    }

    public void setLogoutLocation(ConfigurationSection config) {
        ConfigurationSection section = config.getConfigurationSection("logout-location");
        if (section == null) {
            logoutLocation = null;
            return;
        }

        String worldName = section.getString("world", null);
        if (worldName == null) {
            logoutLocation = null;
            return;
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            logoutLocation = null;
            return;
        }

        final double x = section.getDouble("x", 0);
        final double y = section.getDouble("y", 0);
        final double z = section.getDouble("z", 0);
        final float pitch = (float) section.getDouble("pitch", 0);
        final float yaw = (float) section.getDouble("yaw", 0);

        logoutLocation = new Location(world, x, y, z, yaw, pitch);
    }
    

    public void setLastLocation(ConfigurationSection config) {
        ConfigurationSection section = config.getConfigurationSection("last-location");
        if (section == null) {
            lastLocation = null;
            return;
        }

        String worldName = section.getString("world", null);
        if (worldName == null) {
            lastLocation = null;
            return;
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            lastLocation = null;
            return;
        }
        
        final double x = section.getDouble("x", 0);
        final double y = section.getDouble("y", 0);
        final double z = section.getDouble("z", 0);
        final float pitch = (float) section.getDouble("pitch", 0);
        final float yaw = (float) section.getDouble("yaw", 0);
        
        lastLocation = new Location(world, x, y, z, yaw, pitch);
    }
    
    public void setHomes(ConfigurationSection config) {
        ConfigurationSection homesSection = config.getConfigurationSection("homes");
        if (homesSection == null) {
            return;
        }
        
        this.homes.clear();

        for (String sectionName : homesSection.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection("homes." + sectionName);
            
            final double x = section.getDouble("x", 0);
            final double y = section.getDouble("y", 0);
            final double z = section.getDouble("z", 0);
            final float pitch = (float) section.getDouble("pitch", 0);
            final float yaw = (float) section.getDouble("yaw", 0);

            String worldName = section.getString("world", null);
            if (worldName == null) {
                continue;
            }

            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                continue;
            }

            Location location = new Location(world, x, y, z, yaw, pitch);
            this.homes.put(sectionName, location);
        }
    }
    
    public void setTeleportIgnoreList(ConfigurationSection config) {
        if (config.getConfigurationSection("teleport-ignored") == null) {
            return;
        }

        teleportIgnoreList.clear();

        teleportIgnoreList.addAll(config.getStringList("teleport-ignored"));
    }
    public void setPlayerName(ConfigurationSection config) {
        playerName = config.getString("name", null);
    }
    public void setTeleportRequestSilence(ConfigurationSection config) {
        teleportRequestSilence = config.getBoolean("teleport-silence", false);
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
    
    public void setMoney(ConfigurationSection config) {
        this.money = BigDecimal.valueOf(config.getDouble("money", ConfigUtil.mainConfig.economy.minAmount));
    }
    
    public boolean setMoney(final BigDecimal balance) {
        if (balance.compareTo(TorosamyEssential.economy.getMinAmount()) < 0) {
            return false;
        }
        if (balance.signum() < 0) {
            return false;
        }
        if (balance.compareTo(TorosamyEssential.economy.getMaxAmount()) > 0) {
            return false;
        }
        this.money = balance;
        return true;
    }
    
    public boolean toggleTeleportRequestSilence() {
        teleportRequestSilence = !teleportRequestSilence;
        return teleportRequestSilence;
    }

    public boolean isRespawnPoint() {
        return respawnPoint;
    }

    public boolean toggleRespawnPoint() {
        respawnPoint = !respawnPoint;
        return respawnPoint;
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
    
    public void setLogoutLocation(Location logoutLocation) {
        this.logoutLocation = logoutLocation;
    }

    public boolean isTes() {
        return tes;
    }

    public boolean toggleTes() {
        tes = !tes;
        return tes;
    }
    
    public void setLastLocation(Location lastLocation) {
        this.lastLocation = lastLocation;
    }

    public Location getLogoutLocation() {
        return logoutLocation;
    }

    public boolean isAutoAcceptTeleport() {
        return autoAcceptTeleport;
    }

    public boolean toggleTpLogin() {
        tpLogin = !tpLogin;
        return tpLogin;
    }
    
    public boolean isTpLogin() {
        return tpLogin;
    }

    public Long getLastLoginTime() {
        return lastLoginTime;
    }

    public Long getLastLogoutTime() {
        return lastLogoutTime;
    }

    public Location getLastLocation() {
        return this.lastLocation;
    }
    
    public List<String> getIp() {
        return this.ip.stream().toList();
    }
}
