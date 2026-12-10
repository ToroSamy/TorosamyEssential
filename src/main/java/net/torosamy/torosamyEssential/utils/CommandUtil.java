package net.torosamy.torosamyEssential.utils;


import net.torosamy.torosamyCore.commands.CommandManager;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.commands.*;

public class CommandUtil {
    private static final CommandManager commandManager = new CommandManager(TorosamyEssential.instance);

    public static final AdminCommand ADMIN_COMMAND = new AdminCommand();
    public static final AnchorCommand ANCHOR_COMMAND = new AnchorCommand();
    public static final ArmorCommand ARMOR_COMMAND = new ArmorCommand();
    public static final DropCommand DROP_COMMAND = new DropCommand();
    public static final EconomyCommand ECONOMY_COMMAND = new EconomyCommand();
    public static final EnchantmentCommand ENCHANTMENT_COMMAND = new EnchantmentCommand();
    public static final EquipCommand EQUIP_COMMAND = new EquipCommand();
    public static final FeedCommand FEED_COMMAND = new FeedCommand();
    public static final FixedRespawnCommand FIXED_RESPAWN_COMMAND = new FixedRespawnCommand();
    public static final FlyCommand FLY_COMMAND = new FlyCommand();
    public static final FunnyCommand FUNNY_COMMAND = new FunnyCommand();
    public static final GameModeCommand GAME_MODE_COMMAND = new GameModeCommand();
    public static final HealCommand HEAL_COMMAND = new HealCommand();
    public static final HomeCommand HOME_COMMAND = new HomeCommand();
    public static final InventoryCommand INVENTORY_COMMAND = new InventoryCommand();
    public static final ItemCommand ITEM_COMMAND = new ItemCommand();
    public static final PotionEffectCommand POTION_EFFECT_COMMAND = new PotionEffectCommand();
    public static final ProjectileCommand PROJECTILE_COMMAND = new ProjectileCommand();
    public static final PunishCommand PUNISH_COMMAND = new PunishCommand();
    public static final RepairCommand REPAIR_COMMAND = new RepairCommand();
    public static final SpawnCommand SPAWN_COMMAND = new SpawnCommand();
    public static final TeleportCommand TELEPORT_COMMAND = new TeleportCommand();
    public static final VelocityCommand VELOCITY_COMMAND = new VelocityCommand();
    public static final WarpCommand WARP_COMMAND = new WarpCommand();
    public static final WorthCommand WORTH_COMMAND = new WorthCommand();


    public static void registerCommand() {
        commandManager.annotationParser.parse(ADMIN_COMMAND);
        commandManager.annotationParser.parse(ANCHOR_COMMAND);
        commandManager.annotationParser.parse(ARMOR_COMMAND);
        commandManager.annotationParser.parse(DROP_COMMAND);
        commandManager.annotationParser.parse(ECONOMY_COMMAND);
        commandManager.annotationParser.parse(ENCHANTMENT_COMMAND);
        commandManager.annotationParser.parse(EQUIP_COMMAND);
        commandManager.annotationParser.parse(FEED_COMMAND);
        commandManager.annotationParser.parse(FIXED_RESPAWN_COMMAND);
        commandManager.annotationParser.parse(FLY_COMMAND);
        commandManager.annotationParser.parse(FUNNY_COMMAND);
        commandManager.annotationParser.parse(GAME_MODE_COMMAND);
        commandManager.annotationParser.parse(HEAL_COMMAND);
        commandManager.annotationParser.parse(HOME_COMMAND);
        commandManager.annotationParser.parse(INVENTORY_COMMAND);
        commandManager.annotationParser.parse(ITEM_COMMAND);
        commandManager.annotationParser.parse(POTION_EFFECT_COMMAND);
        commandManager.annotationParser.parse(PROJECTILE_COMMAND);
        commandManager.annotationParser.parse(PUNISH_COMMAND);
        commandManager.annotationParser.parse(REPAIR_COMMAND);
        commandManager.annotationParser.parse(SPAWN_COMMAND);
        commandManager.annotationParser.parse(TELEPORT_COMMAND);
        commandManager.annotationParser.parse(VELOCITY_COMMAND);
        commandManager.annotationParser.parse(WARP_COMMAND);
        commandManager.annotationParser.parse(WORTH_COMMAND);
    }
}
