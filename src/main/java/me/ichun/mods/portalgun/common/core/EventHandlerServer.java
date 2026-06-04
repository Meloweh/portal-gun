package me.ichun.mods.portalgun.common.core;
import com.mojang.util.UUIDTypeAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.entity.EntityBlock;
import me.ichun.mods.ichunutil.common.item.ItemGeneric;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.block.BlockPortal;
import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
import me.ichun.mods.portalgun.common.item.ItemPortalGun;
import me.ichun.mods.portalgun.common.packet.PacketPortalChannelIndicator;
import me.ichun.mods.portalgun.common.portal.PortalGunHelper;
import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
import me.ichun.mods.portalgun.common.portal.info.ChannelInfo;
import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import me.ichun.mods.portalgun.common.portal.world.PortalsInWorldSavedData;
import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemGroup;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceFluidMode;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.dimension.DimensionType;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class EventHandlerServer {
  public ArrayList<ChannelIndicator> portalChannelsToUpdate = new ArrayList<>();

  public HashMap<String, ArrayList<ChannelIndicator>> portalChannelListeners = new HashMap<>();

  public HashMap<Integer, PortalsInWorldSavedData> portalInfoByDimension = new HashMap<>();

  private int moonPortalTick;


  @SubscribeEvent
  public void onBlockBreak(BlockEvent.BreakEvent event) {
    ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)event.getPlayer());
    if (is.getItem() == PortalGun.itemPortalGun)
    {
      event.setCanceled(true);
    }
  }


  @SubscribeEvent
  public void onClickBlock(PlayerInteractEvent.LeftClickBlock event) {
    ItemStack is = event.getEntityPlayer().getHeldItem(EnumHand.MAIN_HAND);
    if (is.getItem() == PortalGun.itemPortalGun)
    {
      event.setCanceled(true);
    }
  }


  @SubscribeEvent
  public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
    ItemStack is = event.getCrafting();
    if (is.isItemEqual(PortalGun.itemPortalGunISInstance))
    {
      ItemPortalGun.setRandomNBTTags(is, event.getPlayer());
    }
  }


  @SubscribeEvent
  public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
    if (!(event.getEntityLiving().getEntityWorld()).isRemote && event.getEntityLiving() instanceof EntityZombie) {

      EntityZombie zombie = (EntityZombie)event.getEntityLiving();
      if (zombie.getHeldItem(EnumHand.MAIN_HAND).getItem() == PortalGun.itemPortalGun && zombie.getRNG().nextFloat() < 0.008F)
      {
        PortalGunHelper.shootPortal((EntityLivingBase)zombie, zombie.getHeldItem(EnumHand.MAIN_HAND), zombie.getRNG().nextBoolean());
      }
    } 
  }


  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.END) {

      this.portalChannelsToUpdate.forEach(this::updatePortalChannelListeners);
      this.portalChannelsToUpdate.clear();
      this.moonPortalTick++;
      tickMoonPortals();
    } 
  }


  private void tickMoonPortals() {
    if (PortalGun.config.moonPortals != 1 || PortalGun.config.moonPortalRange <= 0)
    {
      return;
    }
    net.minecraft.server.MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
    if (server == null)
    {
      return;
    }
    for (WorldServer world : server.func_212370_w()) {

      if (world == null)
      {
        continue;
      }
      int dimension = world.dimension.getType().getId();
      PortalsInWorldSavedData data = getWorldSaveData(dimension);
      for (PortalInfo info : new ArrayList<>(data.portalList)) {

        if (info.isMoonPortal() && info.getPair() != null && !info.getPair().isMoonPortal()) {

          PortalPlacement placement = info.getPair().getPortalPlacement(world);
          if (placement != null)
          {
            applyMoonPortalVacuum(world, placement);
          }
        }
      }
    }
  }


  private void applyMoonPortalVacuum(WorldServer world, PortalPlacement placement) {
    double range = PortalGun.config.moonPortalRange;
    Vec3d center = placement.getPosition();
    Vec3d visibilityOrigin = center.add(new Vec3d(placement.getFaceOn().getDirectionVec()).scale(0.75D));
    AxisAlignedBB pullArea = new AxisAlignedBB(center.x - range, center.y - range, center.z - range, center.x + range, center.y + range, center.z + range);
    List<Entity> entities = world.getEntitiesWithinAABB(Entity.class, pullArea);
    for (Entity entity : entities) {

      if (entity.removed || entity instanceof EntityPortalProjectile)
      {
        continue;
      }
      Vec3d entityCenter = new Vec3d(entity.posX, (entity.getBoundingBox().minY + entity.getBoundingBox().maxY) / 2.0D, entity.posZ);
      if (!canMoonPortalSee(world, visibilityOrigin, entityCenter, null))
      {
        continue;
      }
      if (entity.getBoundingBox().intersects(placement.getFlatPlane().grow(0.4D))) {

        consumeEntityThroughMoonPortal(entity);
        continue;
      }
      double distance = Math.max(0.001D, entityCenter.distanceTo(center));
      Vec3d pull = center.subtract(entityCenter).normalize();
      double strength = 0.08D + (1.0D - Math.min(1.0D, distance / range)) * 0.22D;
      entity.motionX += pull.x * strength;
      entity.motionY += pull.y * strength;
      entity.motionZ += pull.z * strength;
      entity.fallDistance = 0.0F;
      entity.velocityChanged = true;
    }
    if (this.moonPortalTick % 5 == 0)
    {
      pullBlocksIntoMoonPortal(world, placement, center, visibilityOrigin, Math.min(PortalGun.config.moonPortalRange, 10));
    }
  }


  private void pullBlocksIntoMoonPortal(WorldServer world, PortalPlacement placement, Vec3d center, Vec3d visibilityOrigin, int range) {
    if (range <= 0 || world.playerEntities.isEmpty())
    {
      return;
    }
    EntityPlayer player = world.getClosestPlayer(center.x, center.y, center.z, range + 8.0D, false);
    if (player == null)
    {
      return;
    }
    BlockPos origin = new BlockPos(center);
    int moved = 0;
    int attempts = Math.min(160, (range * 2 + 1) * (range * 2 + 1) * (range * 2 + 1));
    for (int attempt = 0; attempt < attempts && moved < 3; attempt++) {

      BlockPos pos = origin.add(world.rand.nextInt(range * 2 + 1) - range, world.rand.nextInt(range * 2 + 1) - range, world.rand.nextInt(range * 2 + 1) - range);
      IBlockState state = world.getBlockState(pos);
      if (state.getMaterial() == Material.AIR || state.getMaterial().isLiquid() || state.getBlock() == PortalGun.blockPortal || state.getBlockHardness(world, pos) < 0.0F)
      {
        continue;
      }
      Vec3d blockCenter = new Vec3d(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
      if (blockCenter.distanceTo(center) > range || !canMoonPortalSee(world, visibilityOrigin, blockCenter, pos))
      {
        continue;
      }

      HashSet<BlockPos> poses = new HashSet<>();
      poses.add(pos);
      EntityBlock entityBlock = EntityBlock.createEntityBlock(world, (EntityLivingBase)player, poses);
      if (entityBlock == null)
      {
        continue;
      }
      world.spawnEntity((Entity)entityBlock);
      Vec3d pull = center.subtract(new Vec3d(entityBlock.posX, entityBlock.posY + entityBlock.height / 2.0D, entityBlock.posZ)).normalize();
      entityBlock.motionX = pull.x * 0.25D;
      entityBlock.motionY = pull.y * 0.25D;
      entityBlock.motionZ = pull.z * 0.25D;
      entityBlock.velocityChanged = true;
      moved++;
    }
  }


  private boolean canMoonPortalSee(WorldServer world, Vec3d start, Vec3d end, BlockPos allowedHit) {
    RayTraceResult result = world.rayTraceBlocks(start, end, RayTraceFluidMode.NEVER, true, false);
    return result == null || (allowedHit != null && result.getBlockPos().equals(allowedHit));
  }


  private void consumeEntityThroughMoonPortal(Entity entity) {
    if (entity instanceof EntityPlayer)
    {
      teleportPlayerIntoVoid((EntityPlayer)entity);
    }
    else if (entity instanceof EntityLivingBase)
    {
      entity.remove();
    }
    else if (entity instanceof EntityItem || entity instanceof EntityBlock)
    {
      entity.remove();
    }
    else
    {
      entity.remove();
    }
  }


  private void teleportPlayerIntoVoid(EntityPlayer player) {
    player.fallDistance = 0.0F;
    player.motionX = 0.0D;
    player.motionY = -1.0D;
    player.motionZ = 0.0D;
    if (player instanceof EntityPlayerMP) {

      ((EntityPlayerMP)player).connection.setPlayerLocation(player.posX, -500.0D, player.posZ, player.rotationYaw, player.rotationPitch);
    }
    else {

      player.setPositionAndUpdate(player.posX, -500.0D, player.posZ);
    }
  }


  public void updatePortalInfo(World world, PortalInfo info, boolean removal) {
    PortalsInWorldSavedData data = getWorldSaveData(world.dimension.getType().getId());
    data.updatePortalInfo(world, info, removal);
    ChannelIndicator indicator = data.getChannelIndicator(info.uuid, info.channelName, world.dimension.getType().getId(), getWorldSaveData(0).getChannel(info.uuid, info.channelName));
    if (info.isTypeA) {

      indicator.portalAAvailable = !removal;
    }
    else {

      indicator.portalBAvailable = !removal;
    } 
    if (this.portalChannelsToUpdate.contains(indicator))
    {
      this.portalChannelsToUpdate.remove(indicator);
    }
    this.portalChannelsToUpdate.add(indicator);
  }


  public ChannelIndicator getPortalChannelIndicator(EntityPlayer player, String uuid, String channel, int dimension) {
    String playerUuid = UUIDTypeAdapter.fromUUID(player.getGameProfile().getId());
    ArrayList<ChannelIndicator> listeningChannels = this.portalChannelListeners.computeIfAbsent(playerUuid, k -> new ArrayList());
    ChannelIndicator indicatorToReturn = null;
    for (ChannelIndicator indicator : listeningChannels) {

      if (indicator.info.uuid.equals(uuid) && indicator.info.channelName.equals(channel)) {

        indicatorToReturn = indicator;
        break;
      } 
    } 
    if (indicatorToReturn == null) {

      indicatorToReturn = getWorldSaveData((player.getEntityWorld()).dimension.getType().getId()).getChannelIndicator(uuid, channel, dimension, getWorldSaveData(0).getChannel(uuid, channel));
      listeningChannels.add(indicatorToReturn);
    } 
    return indicatorToReturn;
  }


  public void updatePortalChannelListeners(ChannelIndicator indicator) {
    for (Map.Entry<String, ArrayList<ChannelIndicator>> e : this.portalChannelListeners.entrySet()) {

      for (ChannelIndicator listenedIndicator : e.getValue()) {

        if (listenedIndicator.equals(indicator)) {
          UUID uuid;


          try {
            uuid = UUIDTypeAdapter.fromString(e.getKey());
          }
          catch (IllegalArgumentException ex) {

            uuid = EntityHelper.uuidExample;
            PortalGun.LOGGER.error("This UUID wasn't valid. Game no likey: " + (String)e.getKey());
            ex.printStackTrace();
          } 

          EntityPlayerMP player = FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayerByUUID(uuid);
          if (player != null) {

            PortalGun.channel.sendTo((AbstractPacket)new PacketPortalChannelIndicator(indicator.info.uuid, indicator.info.channelName, indicator.dimension, indicator.info.colourA, indicator.portalAAvailable, indicator.info.colourB, indicator.portalBAvailable), (EntityPlayer)player);

            break;
          } 

          PortalGun.LOGGER.error("Uh oh, this shouldn't be happening! We can't find a player we're trying to updatePortalChannelListeners! We're telling EVERYONE then.");
          PortalGun.channel.sendToAll((AbstractPacket)new PacketPortalChannelIndicator(indicator.info.uuid, indicator.info.channelName, indicator.dimension, indicator.info.colourA, indicator.portalAAvailable, indicator.info.colourB, indicator.portalBAvailable));
        } 
      } 
    } 
  }


  public PortalsInWorldSavedData getWorldSaveData(int i) {
    PortalsInWorldSavedData data = this.portalInfoByDimension.get(Integer.valueOf(i));
    if (data == null) {

      net.minecraft.server.MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
      DimensionType type = DimensionType.getById(i);
      WorldServer world = (server != null && type != null) ? server.getWorld(type) : null;
      data = (world != null) ? PortalGunHelper.getSaveDataForWorld((World)world) : new PortalsInWorldSavedData("PortalGunPortalData_somethingBroke");
    } 
    return data;
  }


  public ChannelInfo lookupChannel(String uuid, String channelName) {
    PortalsInWorldSavedData data = getWorldSaveData(0);
    return data.getChannel(uuid, channelName);
  }


  @SubscribeEvent
  public void onWorldUnload(WorldEvent.Unload event) {
    if (!(event.getWorld()).getWorld().isRemote)
    {
      this.portalInfoByDimension.remove(Integer.valueOf((event.getWorld()).getWorld().dimension.getType().getId()));
    }
  }


  @SubscribeEvent
  public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
    this.portalChannelListeners.remove(UUIDTypeAdapter.fromUUID(event.getPlayer().getGameProfile().getId()));
  }


  @SubscribeEvent
  public void onEntityEnterChunk(EntityEvent.EnteringChunk event) {
    if (PortalGun.config.canPortalProjectilesChunkload == 1)
    {
      ChunkLoadHandler.checkAndCreateTicket(event);
    }
  }


  @SubscribeEvent
  public void onRegisterBlock(RegistryEvent.Register<Block> event) {
    PortalGun.blockPortal = (Block)(new BlockPortal()).setRegistryName("portalgun", "block_portal");

    event.getRegistry().register(PortalGun.blockPortal);
  }


  @SubscribeEvent
  public void onRegisterItem(RegistryEvent.Register<Item> event) {
    PortalGun.itemEnderPearlDust = (Item)(new ItemGeneric((new Item.Properties()).group(ItemGroup.MATERIALS))).setRegistryName("portalgun", "item_dust_ender_pearl");
    PortalGun.itemMiniatureBlackHole = (Item)(new ItemGeneric((new Item.Properties()).maxStackSize(1).group(ItemGroup.MATERIALS)) { @SideOnly(Side.CLIENT) public boolean hasEffect(ItemStack stack) { return true; } }).setRegistryName("portalgun", "item_miniature_black_hole");
    PortalGun.itemPortalGun = (Item)(new ItemPortalGun()).setRegistryName("portalgun", "item_portalgun");

    event.getRegistry().register(PortalGun.itemEnderPearlDust);
    event.getRegistry().register(PortalGun.itemMiniatureBlackHole);
    event.getRegistry().register(PortalGun.itemPortalGun);

    FurnaceRecipes.instance().addSmelting(Items.ENDER_PEARL, new ItemStack(PortalGun.itemEnderPearlDust, 1), 0.15F);
    OreDictionary.registerOre("dustEnderPearl", PortalGun.itemEnderPearlDust);

    PortalGun.itemPortalGunISInstance = new ItemStack(PortalGun.itemPortalGun, 1);
  }


  @SubscribeEvent
  public void onRegisterSoundEvent(RegistryEvent.Register<SoundEvent> event) {
    SoundIndex.init(event.getRegistry());
  }


  @SubscribeEvent
  public void onRegisterEntityTypes(RegistryEvent.Register<EntityType<?>> event) {
    PortalGun.entityPortalProjectileType = (EntityType<EntityPortalProjectile>)EntityType.Builder.<EntityPortalProjectile>create(EntityPortalProjectile.class, EntityPortalProjectile::new).tracker(64, 1, true).disableSerialization().build("portalgun:entity_portal").setRegistryName("portalgun", "entity_portal");
    event.getRegistry().register(PortalGun.entityPortalProjectileType);
  }


  @SubscribeEvent
  public void onRegisterTileEntityTypes(RegistryEvent.Register<TileEntityType<?>> event) {
    PortalGun.tilePortalMasterType = (TileEntityType<TilePortalMaster>)TileEntityType.Builder.<TilePortalMaster>create(TilePortalMaster::new).build(null).setRegistryName("portalgun", "tile_portal_master");
    PortalGun.tilePortalBaseType = (TileEntityType<TilePortalBase>)TileEntityType.Builder.<TilePortalBase>create(TilePortalBase::new).build(null).setRegistryName("portalgun", "tile_portal_base");
    event.getRegistry().register(PortalGun.tilePortalMasterType);
    event.getRegistry().register(PortalGun.tilePortalBaseType);
  }


  public void onServerStopping() {
    this.portalChannelListeners.clear();
    this.portalInfoByDimension.clear();
    ChunkLoadHandler.entToTicketMap.clear();
  }
}
