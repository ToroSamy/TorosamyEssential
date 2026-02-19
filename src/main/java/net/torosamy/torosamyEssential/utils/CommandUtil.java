package net.torosamy.torosamyEssential.utils;


import net.torosamy.torosamyCore.commands.CommandManager;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.commands.*;

public class CommandUtil {
    private static final CommandManager commandManager = new CommandManager(TorosamyEssential.instance);
    
    public static final BallCommand BALL_COMMAND = new BallCommand();
    public static final EconomyCommand ECONOMY_COMMAND = new EconomyCommand();
    public static final AdminCommand ADMIN_COMMAND = new AdminCommand();
    public static final RepairCommand REPAIR_COMMAND = new RepairCommand();
    public static final HomeCommand HOME_COMMAND = new HomeCommand();
    public static final TeleportCommand TELEPORT_COMMAND = new TeleportCommand();
    public static final InventoryCommand INVENTORY_COMMAND = new InventoryCommand();
    public static final StatueCommand STATUE_COMMAND = new StatueCommand();
    public static final ArmorCommand ARMOR_COMMAND = new ArmorCommand();
    public static final WarpCommand WARP_COMMAND = new WarpCommand();
    public static final SpawnCommand SPAWN_COMMAND = new SpawnCommand();
    public static final PunishCommand PUNISH_COMMAND = new PunishCommand();
    public static final ItemCommand ITEM_COMMAND = new ItemCommand();
    public static final WorthCommand WORTH_COMMAND = new WorthCommand();
    public static final TpLoginCommand TP_LOGIN_COMMAND = new TpLoginCommand();
    public static final DamnCommand DAMN_COMMAND = new DamnCommand();
    public static final PotionEffectCommand POTION_EFFECT_COMMAND = new PotionEffectCommand();
    public static final EnchantmentCommand ENCHANTMENT_COMMAND = new EnchantmentCommand();
    public static final FixedRespawnCommand FIXED_RESPAWN_COMMAND = new FixedRespawnCommand();
    public static final WeatherCommand WEATHER_COMMAND = new WeatherCommand();
    public static final TimeCommand TIME_COMMAND = new TimeCommand();
    public static final GameModeCommand GAME_MODE_COMMAND = new GameModeCommand();
    
    public static void registerCommand() {
        commandManager.annotationParser.parse(BALL_COMMAND);
        commandManager.annotationParser.parse(ECONOMY_COMMAND);
        commandManager.annotationParser.parse(ADMIN_COMMAND);
        commandManager.annotationParser.parse(REPAIR_COMMAND);
        commandManager.annotationParser.parse(HOME_COMMAND);
        commandManager.annotationParser.parse(TELEPORT_COMMAND);
        commandManager.annotationParser.parse(INVENTORY_COMMAND);
        commandManager.annotationParser.parse(STATUE_COMMAND);
        commandManager.annotationParser.parse(ARMOR_COMMAND);
        commandManager.annotationParser.parse(WARP_COMMAND);
        commandManager.annotationParser.parse(SPAWN_COMMAND);
        commandManager.annotationParser.parse(PUNISH_COMMAND);
        commandManager.annotationParser.parse(ITEM_COMMAND);
        commandManager.annotationParser.parse(WORTH_COMMAND);
        commandManager.annotationParser.parse(DAMN_COMMAND);
        commandManager.annotationParser.parse(FIXED_RESPAWN_COMMAND);
        commandManager.annotationParser.parse(TP_LOGIN_COMMAND);
        commandManager.annotationParser.parse(POTION_EFFECT_COMMAND);
        commandManager.annotationParser.parse(ENCHANTMENT_COMMAND);
        commandManager.annotationParser.parse(GAME_MODE_COMMAND);
//        commandManager.annotationParser.parse(TIME_COMMAND);
//        commandManager.annotationParser.parse(WEATHER_COMMAND);
    }
}
