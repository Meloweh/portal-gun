package github.meloweh.portalgun.registry;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.block.PortalBlock;
import github.meloweh.portalgun.blockentity.PortalBlockEntity;
import github.meloweh.portalgun.entity.PortalGunPortal;
import github.meloweh.portalgun.entity.PortalProjectile;
import github.meloweh.portalgun.item.PortalGunItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PortalGunRegistries {
  public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, PortalGunMod.MOD_ID);
  public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, PortalGunMod.MOD_ID);
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, PortalGunMod.MOD_ID);
  public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, PortalGunMod.MOD_ID);
  public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, PortalGunMod.MOD_ID);

  public static final DeferredHolder<Block, Block> MOON_ROCK = BLOCKS.register("moon_rock", () -> new Block(BlockBehaviour.Properties.of()
      .mapColor(MapColor.SAND)
      .sound(SoundType.STONE)
      .strength(3.0F, 9.0F)
      .requiresCorrectToolForDrops()));

  public static final DeferredHolder<Item, Item> ENDER_PEARL_DUST = ITEMS.register("item_dust_ender_pearl", () -> new Item(new Item.Properties()));
  public static final DeferredHolder<Item, Item> MINIATURE_BLACK_HOLE = ITEMS.register("item_miniature_black_hole", () -> new Item(new Item.Properties()));
  public static final DeferredHolder<Item, PortalGunItem> PORTAL_GUN = ITEMS.register("item_portalgun", () -> new PortalGunItem(new Item.Properties().stacksTo(1)));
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

  private PortalGunRegistries() {}

  public static void register(IEventBus modEventBus) {
    ITEMS.register(modEventBus);
    BLOCKS.register(modEventBus);
    BLOCK_ENTITY_TYPES.register(modEventBus);
    ENTITY_TYPES.register(modEventBus);
    SOUND_EVENTS.register(modEventBus);
    modEventBus.addListener(PortalGunRegistries::addCreativeTabContents);
  }

  private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name) {
    return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, name)));
  }

  private static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
    if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "Chell"));
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "Atlas"));
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "P-body"));
    }
    else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
      event.accept(ENDER_PEARL_DUST.get());
      event.accept(MINIATURE_BLACK_HOLE.get());
    }
    else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
      event.accept(MOON_ROCK_ITEM.get());
    }
  }
}
