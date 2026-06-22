package github.meloweh.portalgun.registry;

import java.util.EnumMap;
import java.util.List;
import net.minecraft.Util;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.block.ApertureDispenserBlock;
import github.meloweh.portalgun.block.HighEnergyPelletBlock;
import github.meloweh.portalgun.block.PortalBlock;
import github.meloweh.portalgun.block.SpringPlatformBlock;
import github.meloweh.portalgun.blockentity.ApertureDispenserBlockEntity;
import github.meloweh.portalgun.blockentity.HighEnergyPelletBlockEntity;
import github.meloweh.portalgun.blockentity.PortalBlockEntity;
import github.meloweh.portalgun.blockentity.SpringPlatformBlockEntity;
import github.meloweh.portalgun.entity.HighEnergyPelletEntity;
import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.entity.PortalProjectile;
import github.meloweh.portalgun.entity.RadioEntity;
import github.meloweh.portalgun.entity.TurretBulletEntity;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.entity.TurretLaserSegmentEntity;
import github.meloweh.portalgun.entity.TurretVariant;
import github.meloweh.portalgun.item.LongFallBootsItem;
import github.meloweh.portalgun.item.MiniatureBlackHoleItem;
import github.meloweh.portalgun.item.PortalGunItem;
import github.meloweh.portalgun.item.RadioItem;
import github.meloweh.portalgun.item.SpringPlatformItem;
import github.meloweh.portalgun.item.TurretItem;
import github.meloweh.portalgun.item.WhitelistRestrictedBlockItem;
import github.meloweh.portalgun.menu.ApertureDispenserMenu;
import github.meloweh.portalgun.menu.HighEnergyPelletCatcherMenu;
import github.meloweh.portalgun.menu.SpringPlatformMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PortalGunRegistries {
  private static final float HIGH_ENERGY_PELLET_SOUND_RANGE = 16.0F;

  public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, PortalGunMod.MOD_ID);
  public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, PortalGunMod.MOD_ID);
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, PortalGunMod.MOD_ID);
  public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, PortalGunMod.MOD_ID);
  public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, PortalGunMod.MOD_ID);
  public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(BuiltInRegistries.ARMOR_MATERIAL, PortalGunMod.MOD_ID);
  public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(BuiltInRegistries.MENU, PortalGunMod.MOD_ID);

  public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LONG_FALL_ARMOR_MATERIAL = ARMOR_MATERIALS.register("long_fall", () ->
      new ArmorMaterial(
          Util.make(new EnumMap<>(ArmorItem.Type.class), defense -> {
            for (ArmorItem.Type type : ArmorItem.Type.values()) {
              defense.put(type, type == ArmorItem.Type.BOOTS ? 3 : 0);
            }
          }),
          10,
          SoundEvents.ARMOR_EQUIP_IRON,
          () -> Ingredient.of(Items.DIAMOND),
          List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "long_fall"))),
          2.0F,
          0.0F));

  public static final DeferredHolder<Block, Block> MOON_ROCK = BLOCKS.register("moon_rock", () -> new Block(BlockBehaviour.Properties.of()
      .mapColor(MapColor.SAND)
      .sound(SoundType.STONE)
      .strength(3.0F, 9.0F)
      .requiresCorrectToolForDrops()));
  public static final DeferredHolder<Block, SpringPlatformBlock> SPRING_PLATFORM = BLOCKS.register("spring_platform", () ->
      new SpringPlatformBlock(BlockBehaviour.Properties.of()
          .mapColor(MapColor.METAL)
          .sound(SoundType.METAL)
          .strength(1.5F, 6.0F)
          .noOcclusion()));
  public static final DeferredHolder<Block, ApertureDispenserBlock> APERTURE_DISPENSER = BLOCKS.register("aperture_dispenser", () ->
      new ApertureDispenserBlock(BlockBehaviour.Properties.of()
          .mapColor(MapColor.METAL)
          .sound(SoundType.METAL)
          .strength(2.5F, 8.0F)
          .noOcclusion()));
  public static final DeferredHolder<Block, HighEnergyPelletBlock> HIGH_ENERGY_PELLET_LAUNCHER = BLOCKS.register("high_energy_pellet_launcher", () ->
      new HighEnergyPelletBlock(false, BlockBehaviour.Properties.of()
          .mapColor(MapColor.METAL)
          .sound(SoundType.METAL)
          .strength(1.5F, 6.0F)
          .noOcclusion()));
  public static final DeferredHolder<Block, HighEnergyPelletBlock> HIGH_ENERGY_PELLET_CATCHER = BLOCKS.register("high_energy_pellet_catcher", () ->
      new HighEnergyPelletBlock(true, BlockBehaviour.Properties.of()
          .mapColor(MapColor.METAL)
          .sound(SoundType.METAL)
          .strength(1.5F, 6.0F)
          .noOcclusion()));

  public static final DeferredHolder<Item, Item> ENDER_PEARL_DUST = ITEMS.register("item_dust_ender_pearl", () -> new Item(new Item.Properties()));
  public static final DeferredHolder<Item, MiniatureBlackHoleItem> MINIATURE_BLACK_HOLE = ITEMS.register("item_miniature_black_hole", () ->
      new MiniatureBlackHoleItem(new Item.Properties()));
  public static final DeferredHolder<Item, PortalGunItem> PORTAL_GUN = ITEMS.register("item_portalgun", () -> new PortalGunItem(new Item.Properties().stacksTo(1)));
  public static final DeferredHolder<Item, Item> LONG_FALL_BOOT = ITEMS.register("long_fall_boot", () -> new Item(new Item.Properties()));
  public static final DeferredHolder<Item, LongFallBootsItem> LONG_FALL_BOOTS = ITEMS.register("long_fall_boots",
      () -> new LongFallBootsItem(new Item.Properties()));
  public static final DeferredHolder<Item, TurretItem> SENTRY_TURRET_ITEM = ITEMS.register("sentry_turret",
      () -> new TurretItem(TurretVariant.SENTRY, new Item.Properties().stacksTo(16)));
  public static final DeferredHolder<Item, TurretItem> ORACLE_TURRET_ITEM = ITEMS.register("oracle_turret",
      () -> new TurretItem(TurretVariant.ORACLE, new Item.Properties().stacksTo(16)));
  public static final DeferredHolder<Item, TurretItem> DEFECTIVE_TURRET_ITEM = ITEMS.register("defective_turret",
      () -> new TurretItem(TurretVariant.DEFECTIVE, new Item.Properties().stacksTo(16)));
  public static final DeferredHolder<Item, SpringPlatformItem> SPRING_PLATFORM_ITEM = ITEMS.register("spring_platform",
      () -> new SpringPlatformItem(SPRING_PLATFORM.get(), new Item.Properties().stacksTo(16)));
  public static final DeferredHolder<Item, BlockItem> APERTURE_DISPENSER_ITEM = ITEMS.register("aperture_dispenser",
      () -> new WhitelistRestrictedBlockItem(APERTURE_DISPENSER.get(), new Item.Properties().stacksTo(16)));
  public static final DeferredHolder<Item, BlockItem> HIGH_ENERGY_PELLET_LAUNCHER_ITEM = ITEMS.register("high_energy_pellet_launcher",
      () -> new WhitelistRestrictedBlockItem(HIGH_ENERGY_PELLET_LAUNCHER.get(), new Item.Properties().stacksTo(16)));
  public static final DeferredHolder<Item, BlockItem> HIGH_ENERGY_PELLET_CATCHER_ITEM = ITEMS.register("high_energy_pellet_catcher",
      () -> new WhitelistRestrictedBlockItem(HIGH_ENERGY_PELLET_CATCHER.get(), new Item.Properties().stacksTo(16)));
  public static final DeferredHolder<Item, RadioItem> RADIO_ITEM = ITEMS.register("radio",
      () -> new RadioItem(new Item.Properties().stacksTo(16)));
  public static final DeferredHolder<Item, BlockItem> MOON_ROCK_ITEM = ITEMS.register("moon_rock", () -> new BlockItem(MOON_ROCK.get(), new Item.Properties()));

  public static final DeferredHolder<Block, PortalBlock> PORTAL_BLOCK = BLOCKS.register("block_portal", () -> new PortalBlock(BlockBehaviour.Properties.of()
      .mapColor(MapColor.NONE)
      .sound(SoundType.EMPTY)
      .strength(-1.0F, 3600000.0F)
      .noCollission()
      .noOcclusion()
      .noLootTable()
      .isRedstoneConductor((state, getter, pos) -> false)
      .isSuffocating((state, getter, pos) -> false)
      .isViewBlocking((state, getter, pos) -> false)));

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PortalBlockEntity>> PORTAL_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("portal", () ->
      BlockEntityType.Builder.of(PortalBlockEntity::new, PORTAL_BLOCK.get()).build(null));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpringPlatformBlockEntity>> SPRING_PLATFORM_BLOCK_ENTITY =
      BLOCK_ENTITY_TYPES.register("spring_platform", () -> BlockEntityType.Builder.of(SpringPlatformBlockEntity::new, SPRING_PLATFORM.get()).build(null));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ApertureDispenserBlockEntity>> APERTURE_DISPENSER_BLOCK_ENTITY =
      BLOCK_ENTITY_TYPES.register("aperture_dispenser", () -> BlockEntityType.Builder.of(ApertureDispenserBlockEntity::new, APERTURE_DISPENSER.get()).build(null));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HighEnergyPelletBlockEntity>> HIGH_ENERGY_PELLET_BLOCK_ENTITY =
      BLOCK_ENTITY_TYPES.register("high_energy_pellet", () -> BlockEntityType.Builder.of(HighEnergyPelletBlockEntity::new,
          HIGH_ENERGY_PELLET_LAUNCHER.get(), HIGH_ENERGY_PELLET_CATCHER.get()).build(null));
  public static final DeferredHolder<MenuType<?>, MenuType<ApertureDispenserMenu>> APERTURE_DISPENSER_MENU =
      MENU_TYPES.register("aperture_dispenser", () -> new MenuType<>(ApertureDispenserMenu::new, FeatureFlags.VANILLA_SET));
  public static final DeferredHolder<MenuType<?>, MenuType<HighEnergyPelletCatcherMenu>> HIGH_ENERGY_PELLET_CATCHER_MENU =
      MENU_TYPES.register("high_energy_pellet_catcher", () -> new MenuType<>(HighEnergyPelletCatcherMenu::new, FeatureFlags.VANILLA_SET));
  public static final DeferredHolder<MenuType<?>, MenuType<SpringPlatformMenu>> SPRING_PLATFORM_MENU =
      MENU_TYPES.register("spring_platform", () -> new MenuType<>(SpringPlatformMenu::new, FeatureFlags.VANILLA_SET));

  public static final DeferredHolder<EntityType<?>, EntityType<PortalProjectile>> PORTAL_PROJECTILE = ENTITY_TYPES.register("portal_projectile", () ->
      EntityType.Builder.<PortalProjectile>of(PortalProjectile::new, MobCategory.MISC)
          .sized(0.3F, 0.3F)
          .clientTrackingRange(64)
          .updateInterval(1)
          .build(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "portal_projectile").toString()));

  public static final DeferredHolder<EntityType<?>, EntityType<PortalGunPortal>> PORTAL_GUN_PORTAL = ENTITY_TYPES.register("portal", () ->
      EntityType.Builder.<PortalGunPortal>of(PortalGunPortal::new, MobCategory.MISC)
          .sized(0.01F, 0.01F)
          .clientTrackingRange(128)
          .updateInterval(1)
          .build(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "portal").toString()));

  public static final DeferredHolder<EntityType<?>, EntityType<TurretEntity>> SENTRY_TURRET = ENTITY_TYPES.register("sentry_turret", () ->
      EntityType.Builder.<TurretEntity>of(TurretEntity::new, MobCategory.MISC)
          .sized(0.5F, 1.4F)
          .eyeHeight(0.78F)
          .clientTrackingRange(10)
          .updateInterval(1)
          .build(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "sentry_turret").toString()));

  public static final DeferredHolder<EntityType<?>, EntityType<TurretBulletEntity>> TURRET_BULLET = ENTITY_TYPES.register("turret_bullet", () ->
      EntityType.Builder.<TurretBulletEntity>of(TurretBulletEntity::new, MobCategory.MISC)
          .sized(0.125F, 0.125F)
          .clientTrackingRange(10)
          .updateInterval(1)
          .build(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "turret_bullet").toString()));

  public static final DeferredHolder<EntityType<?>, EntityType<HighEnergyPelletEntity>> HIGH_ENERGY_PELLET = ENTITY_TYPES.register("high_energy_pellet", () ->
      EntityType.Builder.<HighEnergyPelletEntity>of(HighEnergyPelletEntity::new, MobCategory.MISC)
          .noSave()
          .sized(0.4F, 0.4F)
          .clientTrackingRange(80)
          .updateInterval(1)
          .build(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "high_energy_pellet").toString()));

  public static final DeferredHolder<EntityType<?>, EntityType<RadioEntity>> RADIO = ENTITY_TYPES.register("radio", () ->
      EntityType.Builder.<RadioEntity>of(RadioEntity::new, MobCategory.MISC)
          .sized(0.4F, 0.4F)
          .clientTrackingRange(64)
          .updateInterval(2)
          .build(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "radio").toString()));

  public static final DeferredHolder<EntityType<?>, EntityType<TurretLaserSegmentEntity>> TURRET_LASER_SEGMENT =
      ENTITY_TYPES.register("turret_laser_segment", () ->
          EntityType.Builder.<TurretLaserSegmentEntity>of(TurretLaserSegmentEntity::new, MobCategory.MISC)
              .noSave()
              .noSummon()
              .sized(0.01F, 0.01F)
              .clientTrackingRange(128)
              .updateInterval(1)
              .build(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "turret_laser_segment").toString()));

  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_ENTER = registerSound("portal.portal_enter");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_EXIT = registerSound("portal.portal_exit");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_FIZZLE = registerSound("portal.portal_fizzle");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_INVALID_SURFACE = registerSound("portal.portal_invalid_surface");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_OPEN_BLUE = registerSound("portal.portal_open_blue");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_OPEN_RED = registerSound("portal.portal_open_red");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_AMBIENCE = registerSound("portal.wpn_portal_ambient_lp");
  public static final DeferredHolder<SoundEvent, SoundEvent> MOON_PORTAL_WIND = registerSound("portal.moon_wind_loop");
  public static final DeferredHolder<SoundEvent, SoundEvent> OBJECT_USE_FAILURE = registerSound("portalgun.object_use_failure");
  public static final DeferredHolder<SoundEvent, SoundEvent> OBJECT_USE_LOOP = registerSound("portalgun.object_use_lp_loop");
  public static final DeferredHolder<SoundEvent, SoundEvent> OBJECT_USE_START = registerSound("portalgun.object_use_lp_start");
  public static final DeferredHolder<SoundEvent, SoundEvent> OBJECT_USE_STOP = registerSound("portalgun.object_use_stop");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_INVALID_SURFACE_SWITCH = registerSound("portalgun.portal_invalid_surface_swt");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_FIZZLER_SHIMMY = registerSound("portalgun.wpn_portal_fizzler_shimmy");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_GUN_FIRE_BLUE = registerSound("portalgun.wpn_portal_gun_fire_blue");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_GUN_FIRE_RED = registerSound("portalgun.wpn_portal_gun_fire_red");
  public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_GUN_ACTIVATION = registerSound("portalgun.wpn_portalgun_activation");
  public static final DeferredHolder<SoundEvent, SoundEvent> HEP_LAUNCHER_CHARGE = registerSound("hep.launcher_charge", HIGH_ENERGY_PELLET_SOUND_RANGE);
  public static final DeferredHolder<SoundEvent, SoundEvent> HEP_PELLET_TRAVEL = registerSound("hep.pellet_travel", HIGH_ENERGY_PELLET_SOUND_RANGE);
  public static final DeferredHolder<SoundEvent, SoundEvent> HEP_PELLET_IMPACT = registerSound("hep.pellet_impact", HIGH_ENERGY_PELLET_SOUND_RANGE);
  public static final DeferredHolder<SoundEvent, SoundEvent> HEP_RECEIVER_CAPTURE = registerSound("hep.receiver_capture", HIGH_ENERGY_PELLET_SOUND_RANGE);
  public static final DeferredHolder<SoundEvent, SoundEvent> HEP_RECEIVER_RELEASE = registerSound("hep.receiver_release", HIGH_ENERGY_PELLET_SOUND_RANGE);
  public static final DeferredHolder<SoundEvent, SoundEvent> HEP_RECEIVER_LOOP = registerSound("hep.receiver_loop", HIGH_ENERGY_PELLET_SOUND_RANGE);
  public static final DeferredHolder<SoundEvent, SoundEvent> SPRING_PLATFORM_LAUNCH = registerSound("spring_platform.launch", 16.0F);
  public static final DeferredHolder<SoundEvent, SoundEvent> APERTURE_DISPENSER_HATCH_OPEN = registerSound("aperture_dispenser.hatch_open", 16.0F);
  public static final DeferredHolder<SoundEvent, SoundEvent> APERTURE_DISPENSER_HATCH_CLOSE = registerSound("aperture_dispenser.hatch_close", 16.0F);
  public static final DeferredHolder<SoundEvent, SoundEvent> RADIO_LOOP = registerSound("radio.loop", 24.0F);
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_ACTIVE = registerSound("turret.active");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_AUTOSEARCH = registerSound("turret.autosearch");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_COLLIDE = registerSound("turret.collide");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_DEPLOY = registerSound("turret.deploy");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_DISABLED = registerSound("turret.disabled");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_FIZZLER = registerSound("turret.fizzler");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_PICKUP = registerSound("turret.pickup");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_RETIRE = registerSound("turret.retire");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_SEARCH = registerSound("turret.search");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_SHOT_AT = registerSound("turret.shot_at");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_TIPPED = registerSound("turret.tipped");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_FIRE = registerSound("turret.fire");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_FIRE_1 = registerSound("turret.fire_1");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_FIRE_2 = registerSound("turret.fire_2");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_FIRE_3 = registerSound("turret.fire_3");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_LAUNCHED = registerSound("turret.launched");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_ORACLE = registerSound("turret.oracle");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_DEFECTIVE = registerSound("turret.defective");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_WITNESS_DEATH = registerSound("turret.witness_death");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_SQUASHED = registerSound("turret.squashed");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_SHOT_BY_LASER = registerSound("turret.shot_by_laser");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_LIGHT_BRIDGE_BLOCK = registerSound("turret.light_bridge_block");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_STUCK_IN_TUBE = registerSound("turret.stuck_in_tube");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_MECHANICAL_DEPLOY = registerSound("turret.mechanical_deploy");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_MECHANICAL_RETRACT = registerSound("turret.mechanical_retract");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_MECHANICAL_ACTIVE = registerSound("turret.mechanical_active");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_ALARM = registerSound("turret.alarm");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_PING = registerSound("turret.ping");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_DIE = registerSound("turret.die");
  public static final DeferredHolder<SoundEvent, SoundEvent> TURRET_LOOP = registerSound("turret.loop");

  private PortalGunRegistries() {}

  public static void register(IEventBus modEventBus) {
    ITEMS.register(modEventBus);
    BLOCKS.register(modEventBus);
    BLOCK_ENTITY_TYPES.register(modEventBus);
    ENTITY_TYPES.register(modEventBus);
    SOUND_EVENTS.register(modEventBus);
    ARMOR_MATERIALS.register(modEventBus);
    MENU_TYPES.register(modEventBus);
    modEventBus.addListener(PortalGunRegistries::addCreativeTabContents);
    modEventBus.addListener(PortalGunRegistries::registerEntityAttributes);
  }

  private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name) {
    return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, name)));
  }

  private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name, float range) {
    return SOUND_EVENTS.register(name, () -> SoundEvent.createFixedRangeEvent(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, name), range));
  }

  private static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
    if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "Chell"));
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "Atlas"));
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "P-body"));
      event.accept(LONG_FALL_BOOT.get());
      event.accept(LONG_FALL_BOOTS.get());
      event.accept(SENTRY_TURRET_ITEM.get());
      event.accept(ORACLE_TURRET_ITEM.get());
      event.accept(DEFECTIVE_TURRET_ITEM.get());
      event.accept(SPRING_PLATFORM_ITEM.get());
      event.accept(APERTURE_DISPENSER_ITEM.get());
      event.accept(HIGH_ENERGY_PELLET_LAUNCHER_ITEM.get());
      event.accept(HIGH_ENERGY_PELLET_CATCHER_ITEM.get());
      event.accept(RADIO_ITEM.get());
    }
    else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
      event.accept(ENDER_PEARL_DUST.get());
      event.accept(MINIATURE_BLACK_HOLE.get());
    }
    else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
      event.accept(MOON_ROCK_ITEM.get());
    }
  }

  private static void registerEntityAttributes(EntityAttributeCreationEvent event) {
    event.put(SENTRY_TURRET.get(), TurretEntity.createAttributes().build());
  }
}
