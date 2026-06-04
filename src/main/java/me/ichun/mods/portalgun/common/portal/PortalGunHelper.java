package me.ichun.mods.portalgun.common.portal;
import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.entity.EntityBlock;
import me.ichun.mods.ichunutil.common.grab.GrabHandler;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.block.BlockPortal;
import me.ichun.mods.portalgun.common.core.SoundIndex;
import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
import me.ichun.mods.portalgun.common.item.ItemPortalGun;
import me.ichun.mods.portalgun.common.packet.PacketGrabEvent;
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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

public class PortalGunHelper {
  public static void shootPortal(EntityLivingBase living, ItemStack is, boolean isTypeA) {
    NBTTagCompound tag = is.getTag();
    if (tag == null && living instanceof EntityPlayer) {

      ItemPortalGun.setRandomNBTTags(is, (EntityPlayer)living);
      tag = is.getTag();
    } 
    if (tag != null) {

      ChannelInfo channel = PortalGun.eventHandlerServer.lookupChannel(tag.getString("uuid"), tag.getString("channelName"));
      PortalInfo info = (new PortalInfo()).setInfo(tag.getString("uuid"), tag.getString("channelName"), isTypeA).setColour(isTypeA ? channel.colourA : channel.colourB);
      living.getEntityWorld().spawnEntity((Entity)new EntityPortalProjectile(living.getEntityWorld(), (Entity)living, tag.getInt("width"), tag.getInt("height"), info, PortalGun.config.maxShootDistance));
      EntityHelper.playSoundAtEntity((Entity)living, isTypeA ? SoundIndex.pg_wpn_portal_gun_fire_blue : SoundIndex.pg_wpn_portal_gun_fire_red, living.getSoundCategory(), 0.2F, 1.0F + (living.getRNG().nextFloat() - living.getRNG().nextFloat()) * 0.1F);
    } 
  }

  public static boolean tryGrab(EntityLivingBase living) {
    EntityBlock entityBlock = null;
    ItemStack currentItem = ItemHandler.getUsableDualHandedItem(living);
    boolean isHoldingPortalGun = (currentItem.getItem() == PortalGun.itemPortalGun);

    if (GrabHandler.hasHandlerType(living, Side.SERVER, null)) {

      GrabHandler.release(living, Side.SERVER, null);
      return true;
    } 


    int strength = 1;
    if (isHoldingPortalGun)
    {
      strength = getGrabStrength(currentItem, living);
    }
    RayTraceResult mop = EntityHelper.getEntityLook((Entity)living, 5.0D);
    Entity grabbedEnt = null;
    if (mop.type == RayTraceResult.Type.ENTITY && canEntityBeGrabbed(strength, mop.entity, isHoldingPortalGun)) {

      grabbedEnt = mop.entity;
    }
    else if (mop.type == RayTraceResult.Type.BLOCK && strength > 1) {

      final BlockPos pos = mop.getBlockPos();
      IBlockState state = living.getEntityWorld().getBlockState(pos);
      Block block = state.getBlock();
      if (state.getBlockHardness(living.getEntityWorld(), pos) < 0.0F)
      {
        return false;
      }
      if ((block.hasTileEntity(state) && strength < 3) || (!block.isNormalCube(state, (IBlockReader)living.getEntityWorld(), pos) && !isGrabableBlockType(state, block)))
      {
        return false;
      }

      HashSet<BlockPos> poses = new HashSet<>();
      poses.add(pos);
      entityBlock = EntityBlock.createEntityBlock(living.getEntityWorld(), living, poses);
      if (entityBlock != null)
      {
        living.getEntityWorld().spawnEntity((Entity)entityBlock);
      }
    } 
    Entity grabbed = entityBlock != null ? entityBlock : grabbedEnt;
    if (grabbed != null) {

      ArrayList<GrabHandler> handlers = (ArrayList<GrabHandler>)GrabHandler.grabbedEntities.get(Side.SERVER);
      for (int i = handlers.size() - 1; i >= 0; i--) {
        GrabHandler grabHandler = handlers.get(i);

        if (grabHandler.grabbed == grabbed) {

          grabHandler.terminate();
          handlers.remove(i);
        } 
      } 
      float dist = 3.5F;
      float width = grabbed.width;
      if (width > 2.0D)
      {
        dist = MathHelper.clamp(dist + width - 2.0F, 3.5F, 6.0F);
      }
      PortalGunGrabHandler handler = new PortalGunGrabHandler(living, grabbed, dist);
      GrabHandler.grab(handler, Side.SERVER);
      PortalGun.channel.sendToAll((AbstractPacket)new PacketGrabEvent(handler.identifier, handler.grabberId, handler.grabbedId, handler.grabDistance, true));
      return true;
    } 
    return false;
  }


  private static boolean canEntityBeGrabbed(int strength, Entity ent, boolean isHoldingPortalGun) {
    if (!isHoldingPortalGun)
    {
      return false;
    }
    if (ent instanceof EntityPlayer)
    {
      return false;
    }
    int weight = PortalGun.config.entityGrabWeightBase;

    double totalStrength = (weight / 100.0F) * ((strength == 1) ? 1.0D : ((strength == 2) ? 1.5D : ((strength == 3) ? 2.25D : 3.0D)));
    double volume = Math.pow((ent.height * ent.width * ent.width), 0.3333333333333333D);
    return (volume < totalStrength);
  }


  private static int getGrabStrength(ItemStack is, EntityLivingBase living) {
    NBTTagCompound tag = is.getTag();
    if (tag == null && living instanceof EntityPlayer) {

      ItemPortalGun.setRandomNBTTags(is, (EntityPlayer)living);
      tag = is.getTag();
    } 
    if (tag != null)
    {
      return MathHelper.clamp(tag.getInt("grabStrength"), 1, 4);
    }
    return 1;
  }


  private static boolean isGrabableBlockType(IBlockState state, Block block) {
    return (state.getRenderType() == EnumBlockRenderType.ENTITYBLOCK_ANIMATED || state.getMaterial() == Material.GLASS || block == Blocks.GLOWSTONE || block == Blocks.CAKE || block == Blocks.TNT || block == Blocks.ICE || block instanceof net.minecraft.block.BlockSlab || block == Blocks.ANVIL || block instanceof net.minecraft.block.BlockStairs);
  }


  public static PortalsInWorldSavedData getSaveDataForWorld(World world) {
    String dataIdForDim = getDataIdForDim(world);
    PortalsInWorldSavedData savedData = (PortalsInWorldSavedData)world.getMapStorage().func_212426_a(world.dimension.getType(), PortalsInWorldSavedData::new, dataIdForDim);
    if (savedData == null) {

      savedData = new PortalsInWorldSavedData(dataIdForDim);
      world.getMapStorage().func_212424_a(world.dimension.getType(), dataIdForDim, savedData);
      if (world.dimension.getType().getId() == 0) {

        ArrayList<ChannelInfo> list = new ArrayList<>();
        list.add((new ChannelInfo("Global", "Chell")).setColour(361215, 16756742));
        list.add((new ChannelInfo("Global", "Atlas")).setColour(5482192, 4064209));
        list.add((new ChannelInfo("Global", "P-body")).setColour(16373344, 8394260));
        savedData.channelList.put("Global", list);
      } 
    } 
    savedData.initialize(world);
    PortalGun.eventHandlerServer.portalInfoByDimension.put(Integer.valueOf(world.dimension.getType().getId()), savedData);

    return savedData;
  }


  public static String getDataIdForDim(World world) {
    return getDataIdForDim(world.dimension.getType().getId());
  }


  public static String getDataIdForDim(int i) {
    return "PortalGunPortalData_dim" + i;
  }


  public static boolean spawnPortal(World world, BlockPos blockHitPos, EnumFacing sideHit, EnumFacing upDir, PortalInfo portal, int portalWidth, int portalHeight, boolean variableSize) {
    for (int height = portalHeight; height >= 2; height--) {

      for (int width = portalWidth; width >= 1; width--) {

        BlockPos[] portalPos = canPlacePortal(world, blockHitPos, sideHit, upDir, portal, width, height);
        if (portalPos != null) {

          portal.setPos(portalPos[0]);
          TileEntity te = world.getTileEntity(portal.getPos());
          if (te instanceof TilePortalMaster) {

            TilePortalMaster pm = (TilePortalMaster)te;
            PortalPlacement placedPortal = (PortalPlacement)pm.portals.get(sideHit);

            if (placedPortal != null && placedPortal.getPortal().equals(portal) && placedPortal.getWidth() == width && placedPortal.getHeight() == height && placedPortal.getFaceOn().equals(sideHit) && ((placedPortal.getFaceOn() != EnumFacing.UP && placedPortal.getFaceOn() != EnumFacing.DOWN) || placedPortal.getUpDir() == upDir)) {


              placedPortal.time = 0;
              IBlockState state = world.getBlockState(portal.getPos());
              world.notifyBlockUpdate(portal.getPos(), state, state, 3);
              world.playSound(null, (placedPortal.getPosition()).x, (placedPortal.getPosition()).y, (placedPortal.getPosition()).z, SoundIndex.p_portal_fizzle, SoundCategory.BLOCKS, 0.4F, 1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.1F);
              return true;
            } 
          } 

          PortalGun.eventHandlerServer.getWorldSaveData(world.dimension.getType().getId()).removePortal(world, portal);


          EnumMap<EnumFacing, PortalPlacement> portals = new EnumMap<>(EnumFacing.class);
          te = world.getTileEntity(portal.getPos());
          if (te instanceof TilePortalBase)
          {
            portals = ((TilePortalBase)te).portals;
          }
          world.setBlockState(portal.getPos(), ((BlockPortal)PortalGun.blockPortal).getStateFromMeta(1), 2);
          te = world.getTileEntity(portal.getPos());
          // 1.13 BlockContainer creates tiles without state, so upgrade the master tile explicitly.
          if (!(te instanceof TilePortalMaster)) {

            TilePortalMaster master = new TilePortalMaster();
            world.setTileEntity(portal.getPos(), (TileEntity)master);
            te = master;
          }
          if (te instanceof TilePortalMaster)
          {
            TilePortalMaster pm = (TilePortalMaster)te;
            pm.portals = portals;

            PortalPlacement newPortal = new PortalPlacement(world, getCentralPosition(portalPos), sideHit, upDir, width, height, portal, portalPos);
            pm.addPortal(newPortal);
            if (newPortal.create())
            {
              return true;
            }


            newPortal.remove(portal.getPos());
            pm.removePortal(newPortal);
          }

        }
        else if (!variableSize) {

          return false;
        } 
      } 
    } 
    return false;
  }


  public static Vec3d getCentralPosition(BlockPos[] poses) {
    int[][] boundaries = new int[2][3];

    int lowX = Integer.MAX_VALUE;
    int lowY = Integer.MAX_VALUE;
    int lowZ = Integer.MAX_VALUE;

    int highX = Integer.MIN_VALUE;
    int highY = Integer.MIN_VALUE;
    int highZ = Integer.MIN_VALUE;

    for (BlockPos pos : poses) {

      if (pos.getX() < lowX)
      {
        lowX = pos.getX();
      }
      if (pos.getY() < lowY)
      {
        lowY = pos.getY();
      }
      if (pos.getZ() < lowZ)
      {
        lowZ = pos.getZ();
      }
      if (pos.getX() > highX)
      {
        highX = pos.getX();
      }
      if (pos.getY() > highY)
      {
        highY = pos.getY();
      }
      if (pos.getZ() > highZ)
      {
        highZ = pos.getZ();
      }
    } 
    boundaries[0][0] = lowX;
    boundaries[0][1] = lowY;
    boundaries[0][2] = lowZ;
    boundaries[1][0] = highX + 1;
    boundaries[1][1] = highY + 1;
    boundaries[1][2] = highZ + 1;

    double centerX = (boundaries[0][0] + boundaries[1][0]) / 2.0D;
    double centerY = (boundaries[0][1] + boundaries[1][1]) / 2.0D;
    double centerZ = (boundaries[0][2] + boundaries[1][2]) / 2.0D;

    return new Vec3d(centerX, centerY, centerZ);
  }


  public static BlockPos[] canPlacePortal(World world, BlockPos blockPlacementPos, EnumFacing sideHit, EnumFacing lookEF, PortalInfo portalInfo, int portalWidth, int portalHeight) {
    HashMap<BlockPos, Boolean> checkedPositions = new HashMap<>();
    for (int i = -portalWidth + 1; i < portalWidth; i++) {

      for (int k = -portalHeight + 1; k < portalHeight; k++) {

        int offsetX = 0;
        int offsetY = 0;
        int offsetZ = 0;

        switch (sideHit) {


          case UP:
          case DOWN:
            switch (lookEF) {


              case NORTH:
              case SOUTH:
                offsetX = i;
                offsetZ = k;
                break;

              case WEST:
              case EAST:
                offsetX = k;
                offsetZ = i;
                break;
            } 


            break;


          case NORTH:
          case SOUTH:
            offsetX = i;
            offsetY = k;
            break;


          case WEST:
          case EAST:
            offsetZ = i;
            offsetY = k;
            break;
        } 

        BlockPos offsetPos = blockPlacementPos.add(offsetX, offsetY, offsetZ);
        checkedPositions.put(offsetPos, null);
      } 
    } 
    ArrayList<Integer> order = new ArrayList<>();
    for (int j = 0; j < Math.max(portalWidth, portalHeight); j++)
    {
      order.add(Integer.valueOf(j));
    }
    int firstTry = (int)Math.floor(Math.max(portalWidth, portalHeight) / 2.0D);
    order.remove(new Integer(firstTry));
    order.add(0, Integer.valueOf(firstTry));

    for (Integer radius : order) {

      for (int k = radius.intValue(); k >= 0; k--) {

        for (int m = radius.intValue(); m >= 0; m--) {

          ArrayList<BlockPos> validPositions = new ArrayList<>();
          for (int l = -portalWidth + 1; l <= 0; l++) {

            int n = -portalHeight + 1; while (true) { if (n <= 0)

              { int checkX = 0;
                int checkY = 0;
                int checkZ = 0;

                int offsetX = 0;
                int offsetY = 0;
                int offsetZ = 0;

                switch (sideHit) {


                  case UP:
                  case DOWN:
                    switch (lookEF) {


                      case NORTH:
                        checkX = l;
                        checkZ = n;

                        offsetX = k;
                        offsetZ = m;
                        break;


                      case SOUTH:
                        checkX = l;
                        checkZ = -n;

                        offsetX = k;
                        offsetZ = -m;
                        break;


                      case WEST:
                        checkX = -n;
                        checkZ = l;

                        offsetX = -m;
                        offsetZ = k;
                        break;


                      case EAST:
                        checkX = n;
                        checkZ = l;

                        offsetX = m;
                        offsetZ = k;
                        break;
                    } 


                    break;


                  case NORTH:
                  case SOUTH:
                    checkX = l;
                    checkY = -n;

                    offsetX = k;
                    offsetY = -m;
                    break;


                  case WEST:
                  case EAST:
                    checkZ = l;
                    checkY = -n;

                    offsetZ = k;
                    offsetY = -m;
                    break;
                } 

                BlockPos checkedPos = blockPlacementPos.add(offsetX + checkX, offsetY + checkY, offsetZ + checkZ);
                if (checkedPositions.containsKey(checkedPos)) {

                  if (checkedPositions.get(checkedPos) == null) {

                    boolean valid = !world.getBlockState(checkedPos).getCollisionShape(world, checkedPos).isEmpty();
                    if (valid) {

                      BlockPos portalOffset = checkedPos.offset(sideHit);
                      TileEntity te = world.getTileEntity(portalOffset);
                      if (te instanceof TilePortalBase) {

                        TilePortalBase portalBase = (TilePortalBase)te;
                        valid = (!portalBase.portals.containsKey(sideHit) || ((PortalPlacement)portalBase.portals.get(sideHit)).getPortal().isSameType(portalInfo));
                      }
                      else {

                        valid = (world.getBlockState(portalOffset).getCollisionShape(world, portalOffset).isEmpty());
                      } 
                    } 
                    checkedPositions.put(checkedPos, Boolean.valueOf(valid));
                    if (blockPlacementPos.equals(checkedPos) && !valid)
                    {
                      return null;
                    }
                  } 
                  if (((Boolean)checkedPositions.get(checkedPos)).booleanValue()) {

                    if (!validPositions.contains(checkedPos))
                    {
                      validPositions.add(checkedPos);
                    }
                  }
                  else {

                    validPositions.clear();


                    n++;
                  } 
                } else {
                  validPositions.clear();
                  n++;
                } 
                if (validPositions.size() == portalWidth * portalHeight)
                {
                  if (validPositions.contains(blockPlacementPos)) {

                    BlockPos masterPos = null;
                    for (BlockPos masterPosition : validPositions) {

                      if (world.getBlockState(masterPosition.offset(sideHit)).getMaterial().isReplaceable() && !world.getBlockState(masterPosition.offset(sideHit)).getMaterial().isLiquid()) {

                        masterPos = masterPosition;
                        break;
                      } 
                    } 
                    if (masterPos == null)
                    {
                      return null;
                    }
                    validPositions.add(0, masterPos);
                    ArrayList<BlockPos> portalPositions = (ArrayList<BlockPos>)validPositions.stream().map(pos -> pos.offset(sideHit)).collect(Collectors.toCollection(ArrayList::new));
                    return portalPositions.<BlockPos>toArray(new BlockPos[portalWidth * portalHeight]);
                  }  }  }
              else { break; }
               n++; }

          } 
        } 
      } 
    }  return null;
  }


  public static int[] generateChannelColour(String uuid, String channelName) {
    String generator = uuid + "_" + channelName;
    Random rand = new Random();
    rand.setSeed(Math.abs(generator.hashCode() * uuid.hashCode()));
    int colourA = Math.round(1.6777215E7F * rand.nextFloat());
    float[] hsb = new float[3];
    Color.RGBtoHSB(colourA >> 16 & 0xFF, colourA >> 8 & 0xFF, colourA & 0xFF, hsb);
    hsb[2] = 0.65F + 0.25F * hsb[2];
    colourA = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
    hsb[0] = hsb[0] + 0.5F;
    if (hsb[0] > 1.0F)
    {
      hsb[0] = hsb[0] - 1.0F;
    }
    int colourB = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
    return new int[] { colourA, colourB };
  }
}
