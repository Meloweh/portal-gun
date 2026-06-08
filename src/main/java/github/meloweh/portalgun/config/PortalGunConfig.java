package github.meloweh.portalgun.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class PortalGunConfig {
  public static final ModConfigSpec COMMON_SPEC;
  public static final ModConfigSpec.BooleanValue SEE_THROUGH_PORTALS;
  public static final ModConfigSpec.IntValue PORTAL_RECURSION_LEVELS;
  public static final ModConfigSpec.BooleanValue DEBUG_PORTAL_STENCIL_MASK;
  public static final ModConfigSpec.BooleanValue DEBUG_PORTAL_CHUNK_LOADING;
  public static final ModConfigSpec.BooleanValue FANCY_PORTALS;
  public static final ModConfigSpec.IntValue PORTAL_GUN_INDICATOR_SIZE;
  public static final ModConfigSpec.BooleanValue EQUIP_ITEM_SOUND;
  public static final ModConfigSpec.IntValue ENTITY_GRAB_WEIGHT_BASE;
  public static final ModConfigSpec.IntValue MAX_SHOOT_DISTANCE;
  public static final ModConfigSpec.BooleanValue CAN_FIRE_THROUGH_GLASS;
  public static final ModConfigSpec.BooleanValue CAN_FIRE_THROUGH_LIQUID;
  public static final ModConfigSpec.BooleanValue CAN_PORTALS_RESIZE_WHEN_CREATED;
  public static final ModConfigSpec.BooleanValue CAN_PORTAL_PROJECTILES_CHUNKLOAD;
  public static final ModConfigSpec.BooleanValue MOON_PORTALS;
  public static final ModConfigSpec.IntValue MOON_PORTAL_RANGE;

  static {
    ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
    builder.push("portalgun");
    PORTAL_GUN_INDICATOR_SIZE = builder
        .comment("The size of the indicator around the crosshair when holding the Portal Gun. Value is a percentage; 0 disables it.")
        .defineInRange("portalgunIndicatorSize", 30, 0, 100);
    SEE_THROUGH_PORTALS = builder
        .comment("Enable rendering to see through portals. The 1.20.1 renderer migration still needs follow-up repair.")
        .define("seeThroughPortals", true);
    PORTAL_RECURSION_LEVELS = builder
        .comment("Maximum portal recursion levels for see-through portal rendering.")
        .defineInRange("portalRecursionLevels", 2, 0, 16);
    DEBUG_PORTAL_STENCIL_MASK = builder
        .comment("Debug-only: draw a flat colored fill through the portal stencil instead of rendering the linked world.")
        .define("debugPortalStencilMask", false);
    DEBUG_PORTAL_CHUNK_LOADING = builder
        .comment("Debug-only: log portal endpoint reset/place/chunk-loader lifecycle. Disable after diagnosing cross-dimension chunk loading.")
        .define("debugPortalChunkLoading", true);
    FANCY_PORTALS = builder
        .comment("Enable fancy portal shader/outline rendering where supported.")
        .define("fancyPortals", true);
    EQUIP_ITEM_SOUND = builder
        .comment("Play a sound when the Portal Gun is equipped.")
        .define("equipItemSound", true);
    ENTITY_GRAB_WEIGHT_BASE = builder
        .comment("Base weight percentage that the Portal Gun can carry. 0 disables grabbing.")
        .defineInRange("entityGrabWeightBase", 100, 0, 1000);
    MAX_SHOOT_DISTANCE = builder
        .comment("Maximum distance in blocks that a portal projectile may travel.")
        .defineInRange("maxShootDistance", 10000, 1, 10000);
    CAN_FIRE_THROUGH_GLASS = builder
        .comment("Allow portal projectiles to pass through glass. Placeholder for the projectile migration.")
        .define("canFireThroughGlass", false);
    CAN_FIRE_THROUGH_LIQUID = builder
        .comment("Allow portal projectiles to pass through liquid. Placeholder for the projectile migration.")
        .define("canFireThroughLiquid", false);
    CAN_PORTALS_RESIZE_WHEN_CREATED = builder
        .comment("Allow portal placement to resize downwards if the configured size does not fit.")
        .define("canPortalsResizeWhenCreated", true);
    CAN_PORTAL_PROJECTILES_CHUNKLOAD = builder
        .comment("Allow portal projectiles to keep chunks loaded while travelling. Not ported yet.")
        .define("canPortalProjectilesChunkload", true);
    MOON_PORTALS = builder
        .comment("Allow portal projectiles to create remote moon/earth portals when fired upward into open sky.")
        .define("moonPortals", true);
    MOON_PORTAL_RANGE = builder
        .comment("Range of celestial portal suction/repulsion in blocks. 0 disables vacuum forces while still allowing celestial portals.")
        .defineInRange("moonPortalRange", 8, 0, 32);
    builder.pop();
    COMMON_SPEC = builder.build();
  }

  private PortalGunConfig() {}
}
