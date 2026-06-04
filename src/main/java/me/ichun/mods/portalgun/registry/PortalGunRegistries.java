package me.ichun.mods.portalgun.registry;

import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.block.PortalBlock;
import me.ichun.mods.portalgun.blockentity.PortalBlockEntity;
import me.ichun.mods.portalgun.entity.PortalProjectile;
import me.ichun.mods.portalgun.item.PortalGunItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PortalGunRegistries {
  public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PortalGunMod.MOD_ID);
  public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, PortalGunMod.MOD_ID);
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PortalGunMod.MOD_ID);
  public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, PortalGunMod.MOD_ID);
  public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, PortalGunMod.MOD_ID);

  public static final RegistryObject<Item> ENDER_PEARL_DUST = ITEMS.register("item_dust_ender_pearl", () -> new Item(new Item.Properties()));
  public static final RegistryObject<Item> MINIATURE_BLACK_HOLE = ITEMS.register("item_miniature_black_hole", () -> new Item(new Item.Properties()));
  public static final RegistryObject<PortalGunItem> PORTAL_GUN = ITEMS.register("item_portalgun", () -> new PortalGunItem(new Item.Properties().stacksTo(1)));

  public static final RegistryObject<PortalBlock> PORTAL_BLOCK = BLOCKS.register("block_portal", () -> new PortalBlock(BlockBehaviour.Properties.of()
      .mapColor(MapColor.NONE)
      .sound(SoundType.GLASS)
      .strength(-1.0F, 3600000.0F)
      .noCollission()
      .noOcclusion()
      .noLootTable()
      .isRedstoneConductor((state, getter, pos) -> false)
      .isSuffocating((state, getter, pos) -> false)
      .isViewBlocking((state, getter, pos) -> false)));

  public static final RegistryObject<BlockEntityType<PortalBlockEntity>> PORTAL_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("portal", () ->
      BlockEntityType.Builder.of(PortalBlockEntity::new, PORTAL_BLOCK.get()).build(null));

  public static final RegistryObject<EntityType<PortalProjectile>> PORTAL_PROJECTILE = ENTITY_TYPES.register("portal_projectile", () ->
      EntityType.Builder.<PortalProjectile>of(PortalProjectile::new, MobCategory.MISC)
          .sized(0.3F, 0.3F)
          .clientTrackingRange(64)
          .updateInterval(1)
          .build(new ResourceLocation(PortalGunMod.MOD_ID, "portal_projectile").toString()));

  public static final RegistryObject<SoundEvent> PORTAL_ENTER = registerSound("portal.portal_enter");
  public static final RegistryObject<SoundEvent> PORTAL_EXIT = registerSound("portal.portal_exit");
  public static final RegistryObject<SoundEvent> PORTAL_FIZZLE = registerSound("portal.portal_fizzle");
  public static final RegistryObject<SoundEvent> PORTAL_INVALID_SURFACE = registerSound("portal.portal_invalid_surface");
  public static final RegistryObject<SoundEvent> PORTAL_OPEN_BLUE = registerSound("portal.portal_open_blue");
  public static final RegistryObject<SoundEvent> PORTAL_OPEN_RED = registerSound("portal.portal_open_red");
  public static final RegistryObject<SoundEvent> PORTAL_AMBIENCE = registerSound("portal.wpn_portal_ambient_lp");
  public static final RegistryObject<SoundEvent> OBJECT_USE_FAILURE = registerSound("portalgun.object_use_failure");
  public static final RegistryObject<SoundEvent> OBJECT_USE_LOOP = registerSound("portalgun.object_use_lp_loop");
  public static final RegistryObject<SoundEvent> OBJECT_USE_START = registerSound("portalgun.object_use_lp_start");
  public static final RegistryObject<SoundEvent> OBJECT_USE_STOP = registerSound("portalgun.object_use_stop");
  public static final RegistryObject<SoundEvent> PORTAL_INVALID_SURFACE_SWITCH = registerSound("portalgun.portal_invalid_surface_swt");
  public static final RegistryObject<SoundEvent> PORTAL_FIZZLER_SHIMMY = registerSound("portalgun.wpn_portal_fizzler_shimmy");
  public static final RegistryObject<SoundEvent> PORTAL_GUN_FIRE_BLUE = registerSound("portalgun.wpn_portal_gun_fire_blue");
  public static final RegistryObject<SoundEvent> PORTAL_GUN_FIRE_RED = registerSound("portalgun.wpn_portal_gun_fire_red");
  public static final RegistryObject<SoundEvent> PORTAL_GUN_ACTIVATION = registerSound("portalgun.wpn_portalgun_activation");

  private PortalGunRegistries() {}

  public static void register(IEventBus modEventBus) {
    ITEMS.register(modEventBus);
    BLOCKS.register(modEventBus);
    BLOCK_ENTITY_TYPES.register(modEventBus);
    ENTITY_TYPES.register(modEventBus);
    SOUND_EVENTS.register(modEventBus);
    modEventBus.addListener(PortalGunRegistries::addCreativeTabContents);
  }

  private static RegistryObject<SoundEvent> registerSound(String name) {
    return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(PortalGunMod.MOD_ID, name)));
  }

  private static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
    if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "Chell"));
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "Atlas"));
      event.accept(PortalGunItem.createGlobalStack(PORTAL_GUN.get(), "P-body"));
    }
    else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
      event.accept(ENDER_PEARL_DUST);
      event.accept(MINIATURE_BLACK_HOLE);
    }
  }
}
