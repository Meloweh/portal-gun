package github.meloweh.portalgun.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class PortalGunConfig {
  public static final ModConfigSpec COMMON_SPEC;
  public static final ModConfigSpec.BooleanValue SEE_THROUGH_PORTALS;
  public static final ModConfigSpec.IntValue PORTAL_RECURSION_LEVELS;
  public static final ModConfigSpec.BooleanValue DEBUG_PORTAL_STENCIL_MASK;
  public static final ModConfigSpec.BooleanValue DEBUG_PORTAL_SHADER_DEPTH;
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
  public static final ModConfigSpec.BooleanValue DISABLE_IMMERSIVE_VANILLA_NETHER_PORTALS;
  public static final ModConfigSpec.BooleanValue MOON_PORTALS;
  public static final ModConfigSpec.IntValue MOON_PORTAL_RANGE;
  public static final ModConfigSpec.IntValue TURRET_RANGE;
  public static final ModConfigSpec.DoubleValue TURRET_DAMAGE;
  public static final ModConfigSpec.BooleanValue TURRET_INVINCIBLE;
  public static final ModConfigSpec.DoubleValue TURRET_EXPLOSION_POWER;
  public static final ModConfigSpec.IntValue TURRET_TARGET_MODE;
  public static final ModConfigSpec.BooleanValue TURRET_DROPS;
  public static final ModConfigSpec.IntValue TURRET_BULLETS_BREAK_GLASS;
  public static final ModConfigSpec.BooleanValue TURRET_SEES_THROUGH_PORTALS;
  public static final ModConfigSpec.BooleanValue RENDER_TURRET_LASER;
  public static final ModConfigSpec.IntValue TURRET_ORACLE_CHANCE;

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
    DEBUG_PORTAL_SHADER_DEPTH = builder
        .comment("Debug-only: log framebuffer/depth state and depth samples for the custom portal shader replay pass.")
        .define("debugPortalShaderDepth", false);
    DEBUG_PORTAL_CHUNK_LOADING = builder
        .comment("Debug-only: log portal endpoint reset/place/chunk-loader lifecycle.")
        .define("debugPortalChunkLoading", false);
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
    DISABLE_IMMERSIVE_VANILLA_NETHER_PORTALS = builder
        .comment("Make vanilla Nether portals use vanilla behavior instead of the embedded Immersive Portals backend. True disables immersive vanilla Nether portals.")
        .define("disableImmersiveVanillaNetherPortals", true);
    MOON_PORTALS = builder
        .comment("Allow portal projectiles to create remote moon/earth portals when fired upward into open sky.")
        .define("moonPortals", true);
    MOON_PORTAL_RANGE = builder
        .comment("Range of celestial portal suction/repulsion in blocks. 0 disables vacuum forces while still allowing celestial portals.")
        .defineInRange("moonPortalRange", 8, 0, 32);
    builder.pop();
    builder.push("turrets");
    TURRET_RANGE = builder.comment("Turret targeting and firing range in blocks.")
        .defineInRange("range", 20, 1, 128);
    TURRET_DAMAGE = builder.comment("Damage dealt by each turret bullet.")
        .defineInRange("damage", 9.0D, 0.0D, 100.0D);
    TURRET_INVINCIBLE = builder.comment("Prevent turrets from taking damage.")
        .define("invincible", false);
    TURRET_EXPLOSION_POWER = builder.comment("Explosion power when a burning turret detonates.")
        .defineInRange("explosionPower", 1.5D, 0.0D, 16.0D);
    TURRET_TARGET_MODE = builder
        .comment("1 attacks all valid living targets; 2 ignores players and tamed pets; 3 also ignores animals and villagers; 4 also ignores hostile mobs.")
        .defineInRange("targetMode", 1, 1, 4);
    TURRET_DROPS = builder.comment("Drop the corresponding turret item on death.")
        .define("drops", true);
    TURRET_BULLETS_BREAK_GLASS = builder.comment("0 disables glass breaking, 1 breaks panes, 2 breaks panes and glass blocks.")
        .defineInRange("bulletsBreakGlass", 1, 0, 2);
    TURRET_SEES_THROUGH_PORTALS = builder.comment("Allow turrets to acquire and fire at targets through linked portals.")
        .define("seesThroughPortals", true);
    RENDER_TURRET_LASER = builder.comment("Render the turret targeting laser.")
        .define("renderLaser", true);
    TURRET_ORACLE_CHANCE = builder
        .comment("Chance denominator for a placed sentry turret to become an Oracle turret. 0 is always, 20 is 1 in 21, -1 disables random conversion.")
        .defineInRange("oracleChance", 20, -1, 10000);
    builder.pop();
    COMMON_SPEC = builder.build();
  }

  public static boolean disableImmersiveVanillaNetherPortals() {
    if (!COMMON_SPEC.isLoaded()) {
      return true;
    }
    return DISABLE_IMMERSIVE_VANILLA_NETHER_PORTALS.get();
  }

  private PortalGunConfig() {}
}
