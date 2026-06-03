/*     */ package me.ichun.mods.portalgun.common.portal;
/*     */ import java.awt.Color;
/*     */ import java.util.ArrayList;
/*     */ import java.util.EnumMap;
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import java.util.Random;
/*     */ import java.util.function.Supplier;
/*     */ import java.util.stream.Collectors;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.core.SoundIndex;
/*     */ import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
/*     */ import me.ichun.mods.portalgun.common.item.ItemPortalGun;
/*     */ import me.ichun.mods.portalgun.common.packet.PacketGrabEvent;
/*     */ import me.ichun.mods.portalgun.common.portal.info.ChannelInfo;
/*     */ import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalsInWorldSavedData;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.material.Material;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.init.Blocks;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.util.EnumBlockRenderType;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.SoundCategory;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.math.RayTraceResult;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraft.world.IBlockAccess;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraft.world.storage.WorldSavedData;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ public class PortalGunHelper {
/*     */   public static void shootPortal(EntityLivingBase living, ItemStack is, boolean isTypeA) {
/*  49 */     NBTTagCompound tag = is.func_77978_p();
/*  50 */     if (tag == null && living instanceof EntityPlayer) {
/*     */       
/*  52 */       ItemPortalGun.setRandomNBTTags(is, (EntityPlayer)living);
/*  53 */       tag = is.func_77978_p();
/*     */     } 
/*  55 */     if (tag != null) {
/*     */       
/*  57 */       ChannelInfo channel = PortalGun.eventHandlerServer.lookupChannel(tag.func_74779_i("uuid"), tag.func_74779_i("channelName"));
/*  58 */       PortalInfo info = (new PortalInfo()).setInfo(tag.func_74779_i("uuid"), tag.func_74779_i("channelName"), isTypeA).setColour(isTypeA ? channel.colourA : channel.colourB);
/*  59 */       living.func_130014_f_().func_72838_d((Entity)new EntityPortalProjectile(living.func_130014_f_(), (Entity)living, tag.func_74762_e("width"), tag.func_74762_e("height"), info, PortalGun.config.maxShootDistance));
/*  60 */       EntityHelper.playSoundAtEntity((Entity)living, isTypeA ? SoundIndex.pg_wpn_portal_gun_fire_blue : SoundIndex.pg_wpn_portal_gun_fire_red, living.func_184176_by(), 0.2F, 1.0F + (living.func_70681_au().nextFloat() - living.func_70681_au().nextFloat()) * 0.1F);
/*     */     } 
/*     */   }
/*     */   
/*     */   public static boolean tryGrab(EntityLivingBase living) {
/*     */     EntityBlock entityBlock;
/*  66 */     ItemStack currentItem = ItemHandler.getUsableDualHandedItem(living);
/*  67 */     boolean isHoldingPortalGun = (currentItem.func_77973_b() == PortalGun.itemPortalGun);
/*     */     
/*  69 */     if (GrabHandler.hasHandlerType(living, Side.SERVER, null)) {
/*     */       
/*  71 */       GrabHandler.release(living, Side.SERVER, null);
/*  72 */       return true;
/*     */     } 
/*     */ 
/*     */     
/*  76 */     int strength = 1;
/*  77 */     if (isHoldingPortalGun)
/*     */     {
/*  79 */       strength = getGrabStrength(currentItem, living);
/*     */     }
/*  81 */     RayTraceResult mop = EntityHelper.getEntityLook((Entity)living, 5.0D);
/*  82 */     Entity grabbedEnt = null;
/*  83 */     if (mop.field_72313_a == RayTraceResult.Type.ENTITY && canEntityBeGrabbed(strength, mop.field_72308_g, isHoldingPortalGun)) {
/*     */       
/*  85 */       grabbedEnt = mop.field_72308_g;
/*     */     }
/*  87 */     else if (mop.field_72313_a == RayTraceResult.Type.BLOCK && strength > 1) {
/*     */       
/*  89 */       final BlockPos pos = mop.func_178782_a();
/*  90 */       IBlockState state = living.func_130014_f_().func_180495_p(pos);
/*  91 */       Block block = state.func_177230_c();
/*  92 */       if (state.func_185887_b(living.func_130014_f_(), pos) < 0.0F)
/*     */       {
/*  94 */         return false;
/*     */       }
/*  96 */       if ((block.hasTileEntity(state) && strength < 3) || (!block.isNormalCube(state, (IBlockAccess)living.func_130014_f_(), pos) && !isGrabableBlockType(state, block)))
/*     */       {
/*  98 */         return false;
/*     */       }
/*     */       
/* 101 */       entityBlock = EntityBlock.createEntityBlock(living.func_130014_f_(), living, new HashSet<BlockPos>()
/*     */           {
/*     */           
/*     */           });
/* 105 */       if (entityBlock != null)
/*     */       {
/* 107 */         living.func_130014_f_().func_72838_d((Entity)entityBlock);
/*     */       }
/*     */     } 
/* 110 */     if (entityBlock != null) {
/*     */       
/* 112 */       ArrayList<GrabHandler> handlers = (ArrayList<GrabHandler>)GrabHandler.grabbedEntities.get(Side.SERVER);
/* 113 */       for (GrabHandler grabHandler : handlers) {
/*     */         
/* 115 */         if (grabHandler.grabbed == entityBlock) {
/*     */           
/* 117 */           grabHandler.terminate();
/* 118 */           handlers.remove(grabHandler);
/*     */         } 
/*     */       } 
/* 121 */       float dist = 3.5F;
/* 122 */       float width = ((Entity)entityBlock).field_70130_N;
/* 123 */       if (width > 2.0D)
/*     */       {
/* 125 */         dist = MathHelper.func_76131_a(dist + width - 2.0F, 3.5F, 6.0F);
/*     */       }
/* 127 */       PortalGunGrabHandler handler = new PortalGunGrabHandler(living, (Entity)entityBlock, dist);
/* 128 */       GrabHandler.grab(handler, Side.SERVER);
/* 129 */       PortalGun.channel.sendToAll((AbstractPacket)new PacketGrabEvent(handler.identifier, handler.grabberId, handler.grabbedId, handler.grabDistance, true));
/* 130 */       return true;
/*     */     } 
/* 132 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static boolean canEntityBeGrabbed(int strength, Entity ent, boolean isHoldingPortalGun) {
/* 139 */     if (!isHoldingPortalGun)
/*     */     {
/* 141 */       return false;
/*     */     }
/* 143 */     if (ent instanceof EntityPlayer)
/*     */     {
/* 145 */       return false;
/*     */     }
/* 147 */     int weight = PortalGun.config.entityGrabWeightBase;
/*     */     
/* 149 */     double totalStrength = (weight / 100.0F) * ((strength == 1) ? 1.0D : ((strength == 2) ? 1.5D : ((strength == 3) ? 2.25D : 3.0D)));
/* 150 */     double volume = Math.pow((ent.field_70131_O * ent.field_70130_N * ent.field_70130_N), 0.3333333333333333D);
/* 151 */     return (volume < totalStrength);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static int getGrabStrength(ItemStack is, EntityLivingBase living) {
/* 161 */     NBTTagCompound tag = is.func_77978_p();
/* 162 */     if (tag == null && living instanceof EntityPlayer) {
/*     */       
/* 164 */       ItemPortalGun.setRandomNBTTags(is, (EntityPlayer)living);
/* 165 */       tag = is.func_77978_p();
/*     */     } 
/* 167 */     if (tag != null)
/*     */     {
/* 169 */       return MathHelper.func_76125_a(tag.func_74762_e("grabStrength"), 1, 4);
/*     */     }
/* 171 */     return 1;
/*     */   }
/*     */ 
/*     */   
/*     */   private static boolean isGrabableBlockType(IBlockState state, Block block) {
/* 176 */     return (state.func_185901_i() == EnumBlockRenderType.ENTITYBLOCK_ANIMATED || state.func_185904_a() == Material.field_151592_s || block == Blocks.field_150426_aN || block == Blocks.field_150414_aQ || block == Blocks.field_150335_W || block == Blocks.field_150432_aD || block instanceof net.minecraft.block.BlockSlab || block == Blocks.field_150467_bQ || block instanceof net.minecraft.block.BlockStairs);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static PortalsInWorldSavedData getSaveDataForWorld(World world) {
/* 182 */     String dataIdForDim = getDataIdForDim(world);
/* 183 */     PortalsInWorldSavedData savedData = (PortalsInWorldSavedData)world.func_72943_a(PortalsInWorldSavedData.class, dataIdForDim);
/* 184 */     if (savedData == null) {
/*     */       
/* 186 */       savedData = new PortalsInWorldSavedData(dataIdForDim);
/* 187 */       world.func_72823_a(dataIdForDim, (WorldSavedData)savedData);
/* 188 */       if (world.field_73011_w.getDimension() == 0) {
/*     */         
/* 190 */         ArrayList<ChannelInfo> list = new ArrayList<>();
/* 191 */         list.add((new ChannelInfo("Global", "Chell")).setColour(361215, 16756742));
/* 192 */         list.add((new ChannelInfo("Global", "Atlas")).setColour(5482192, 4064209));
/* 193 */         list.add((new ChannelInfo("Global", "P-body")).setColour(16373344, 8394260));
/* 194 */         savedData.channelList.put("Global", list);
/*     */       } 
/*     */     } 
/* 197 */     savedData.initialize(world);
/* 198 */     PortalGun.eventHandlerServer.portalInfoByDimension.put(Integer.valueOf(world.field_73011_w.getDimension()), savedData);
/*     */     
/* 200 */     return savedData;
/*     */   }
/*     */ 
/*     */   
/*     */   public static String getDataIdForDim(World world) {
/* 205 */     return getDataIdForDim(world.field_73011_w.getDimension());
/*     */   }
/*     */ 
/*     */   
/*     */   public static String getDataIdForDim(int i) {
/* 210 */     return "PortalGunPortalData_dim" + i;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean spawnPortal(World world, BlockPos blockHitPos, EnumFacing sideHit, EnumFacing upDir, PortalInfo portal, int portalWidth, int portalHeight, boolean variableSize) {
/* 215 */     for (int height = portalHeight; height >= 2; height--) {
/*     */       
/* 217 */       for (int width = portalWidth; width >= 1; width--) {
/*     */         
/* 219 */         BlockPos[] portalPos = canPlacePortal(world, blockHitPos, sideHit, upDir, portal, width, height);
/* 220 */         if (portalPos != null) {
/*     */           
/* 222 */           portal.setPos(portalPos[0]);
/* 223 */           TileEntity te = world.func_175625_s(portal.getPos());
/* 224 */           if (te instanceof TilePortalMaster) {
/*     */             
/* 226 */             TilePortalMaster pm = (TilePortalMaster)te;
/* 227 */             PortalPlacement placedPortal = (PortalPlacement)pm.portals.get(sideHit);
/*     */             
/* 229 */             if (placedPortal != null && placedPortal.getPortal().equals(portal) && placedPortal.getWidth() == width && placedPortal.getHeight() == height && placedPortal.getFaceOn().equals(sideHit) && ((placedPortal.getFaceOn() != EnumFacing.UP && placedPortal.getFaceOn() != EnumFacing.DOWN) || placedPortal.getUpDir() == upDir)) {
/*     */ 
/*     */               
/* 232 */               placedPortal.time = 0;
/* 233 */               IBlockState state = world.func_180495_p(portal.getPos());
/* 234 */               world.func_184138_a(portal.getPos(), state, state, 3);
/* 235 */               world.func_184148_a(null, (placedPortal.getPosition()).field_72450_a, (placedPortal.getPosition()).field_72448_b, (placedPortal.getPosition()).field_72449_c, SoundIndex.p_portal_fizzle, SoundCategory.BLOCKS, 0.4F, 1.0F + (world.field_73012_v.nextFloat() - world.field_73012_v.nextFloat()) * 0.1F);
/* 236 */               return true;
/*     */             } 
/*     */           } 
/*     */           
/* 240 */           PortalGun.eventHandlerServer.getWorldSaveData(world.field_73011_w.getDimension()).removePortal(world, portal);
/*     */ 
/*     */           
/* 243 */           EnumMap<EnumFacing, PortalPlacement> portals = new EnumMap<>(EnumFacing.class);
/* 244 */           te = world.func_175625_s(portal.getPos());
/* 245 */           if (te instanceof TilePortalBase)
/*     */           {
/* 247 */             portals = ((TilePortalBase)te).portals;
/*     */           }
/* 249 */           world.func_180501_a(portal.getPos(), PortalGun.blockPortal.func_176203_a(1), 2);
/* 250 */           te = world.func_175625_s(portal.getPos());
/* 251 */           if (te instanceof TilePortalMaster)
/*     */           {
/* 253 */             TilePortalMaster pm = (TilePortalMaster)te;
/* 254 */             pm.portals = portals;
/*     */             
/* 256 */             PortalPlacement newPortal = new PortalPlacement(world, getCentralPosition(portalPos), sideHit, upDir, width, height, portal, portalPos);
/* 257 */             pm.addPortal(newPortal);
/* 258 */             if (newPortal.create())
/*     */             {
/* 260 */               return true;
/*     */             }
/*     */ 
/*     */             
/* 264 */             newPortal.remove(portal.getPos());
/* 265 */             pm.removePortal(newPortal);
/*     */           }
/*     */         
/*     */         }
/* 269 */         else if (!variableSize) {
/*     */           
/* 271 */           return false;
/*     */         } 
/*     */       } 
/*     */     } 
/* 275 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public static Vec3d getCentralPosition(BlockPos[] poses) {
/* 280 */     int[][] boundaries = new int[2][3];
/*     */     
/* 282 */     int lowX = Integer.MAX_VALUE;
/* 283 */     int lowY = Integer.MAX_VALUE;
/* 284 */     int lowZ = Integer.MAX_VALUE;
/*     */     
/* 286 */     int highX = Integer.MIN_VALUE;
/* 287 */     int highY = Integer.MIN_VALUE;
/* 288 */     int highZ = Integer.MIN_VALUE;
/*     */     
/* 290 */     for (BlockPos pos : poses) {
/*     */       
/* 292 */       if (pos.func_177958_n() < lowX)
/*     */       {
/* 294 */         lowX = pos.func_177958_n();
/*     */       }
/* 296 */       if (pos.func_177956_o() < lowY)
/*     */       {
/* 298 */         lowY = pos.func_177956_o();
/*     */       }
/* 300 */       if (pos.func_177952_p() < lowZ)
/*     */       {
/* 302 */         lowZ = pos.func_177952_p();
/*     */       }
/* 304 */       if (pos.func_177958_n() > highX)
/*     */       {
/* 306 */         highX = pos.func_177958_n();
/*     */       }
/* 308 */       if (pos.func_177956_o() > highY)
/*     */       {
/* 310 */         highY = pos.func_177956_o();
/*     */       }
/* 312 */       if (pos.func_177952_p() > highZ)
/*     */       {
/* 314 */         highZ = pos.func_177952_p();
/*     */       }
/*     */     } 
/* 317 */     boundaries[0][0] = lowX;
/* 318 */     boundaries[0][1] = lowY;
/* 319 */     boundaries[0][2] = lowZ;
/* 320 */     boundaries[1][0] = highX + 1;
/* 321 */     boundaries[1][1] = highY + 1;
/* 322 */     boundaries[1][2] = highZ + 1;
/*     */     
/* 324 */     double centerX = (boundaries[0][0] + boundaries[1][0]) / 2.0D;
/* 325 */     double centerY = (boundaries[0][1] + boundaries[1][1]) / 2.0D;
/* 326 */     double centerZ = (boundaries[0][2] + boundaries[1][2]) / 2.0D;
/*     */     
/* 328 */     return new Vec3d(centerX, centerY, centerZ);
/*     */   }
/*     */ 
/*     */   
/*     */   public static BlockPos[] canPlacePortal(World world, BlockPos blockPlacementPos, EnumFacing sideHit, EnumFacing lookEF, PortalInfo portalInfo, int portalWidth, int portalHeight) {
/* 333 */     HashMap<BlockPos, Boolean> checkedPositions = new HashMap<>();
/* 334 */     for (int i = -portalWidth + 1; i < portalWidth; i++) {
/*     */       
/* 336 */       for (int k = -portalHeight + 1; k < portalHeight; k++) {
/*     */         
/* 338 */         int offsetX = 0;
/* 339 */         int offsetY = 0;
/* 340 */         int offsetZ = 0;
/*     */         
/* 342 */         switch (sideHit) {
/*     */ 
/*     */           
/*     */           case UP:
/*     */           case DOWN:
/* 347 */             switch (lookEF) {
/*     */ 
/*     */               
/*     */               case NORTH:
/*     */               case SOUTH:
/* 352 */                 offsetX = i;
/* 353 */                 offsetZ = k;
/*     */                 break;
/*     */               
/*     */               case WEST:
/*     */               case EAST:
/* 358 */                 offsetX = k;
/* 359 */                 offsetZ = i;
/*     */                 break;
/*     */             } 
/*     */ 
/*     */ 
/*     */             
/*     */             break;
/*     */ 
/*     */           
/*     */           case NORTH:
/*     */           case SOUTH:
/* 370 */             offsetX = i;
/* 371 */             offsetY = k;
/*     */             break;
/*     */ 
/*     */           
/*     */           case WEST:
/*     */           case EAST:
/* 377 */             offsetZ = i;
/* 378 */             offsetY = k;
/*     */             break;
/*     */         } 
/*     */         
/* 382 */         BlockPos offsetPos = blockPlacementPos.func_177982_a(offsetX, offsetY, offsetZ);
/* 383 */         checkedPositions.put(offsetPos, null);
/*     */       } 
/*     */     } 
/* 386 */     ArrayList<Integer> order = new ArrayList<>();
/* 387 */     for (int j = 0; j < Math.max(portalWidth, portalHeight); j++)
/*     */     {
/* 389 */       order.add(Integer.valueOf(j));
/*     */     }
/* 391 */     int firstTry = (int)Math.floor(Math.max(portalWidth, portalHeight) / 2.0D);
/* 392 */     order.remove(new Integer(firstTry));
/* 393 */     order.add(0, Integer.valueOf(firstTry));
/*     */     
/* 395 */     for (Integer radius : order) {
/*     */       
/* 397 */       for (int k = radius.intValue(); k >= 0; k--) {
/*     */         
/* 399 */         for (int m = radius.intValue(); m >= 0; m--) {
/*     */           
/* 401 */           ArrayList<BlockPos> validPositions = new ArrayList<>();
/* 402 */           for (int l = -portalWidth + 1; l <= 0; l++) {
/*     */             
/* 404 */             int n = -portalHeight + 1; while (true) { if (n <= 0)
/*     */               
/* 406 */               { int checkX = 0;
/* 407 */                 int checkY = 0;
/* 408 */                 int checkZ = 0;
/*     */                 
/* 410 */                 int offsetX = 0;
/* 411 */                 int offsetY = 0;
/* 412 */                 int offsetZ = 0;
/*     */                 
/* 414 */                 switch (sideHit) {
/*     */ 
/*     */                   
/*     */                   case UP:
/*     */                   case DOWN:
/* 419 */                     switch (lookEF) {
/*     */ 
/*     */ 
/*     */                       
/*     */                       case NORTH:
/* 424 */                         checkX = l;
/* 425 */                         checkZ = n;
/*     */                         
/* 427 */                         offsetX = k;
/* 428 */                         offsetZ = m;
/*     */                         break;
/*     */ 
/*     */ 
/*     */                       
/*     */                       case SOUTH:
/* 434 */                         checkX = l;
/* 435 */                         checkZ = -n;
/*     */                         
/* 437 */                         offsetX = k;
/* 438 */                         offsetZ = -m;
/*     */                         break;
/*     */ 
/*     */ 
/*     */                       
/*     */                       case WEST:
/* 444 */                         checkX = -n;
/* 445 */                         checkZ = l;
/*     */                         
/* 447 */                         offsetX = -m;
/* 448 */                         offsetZ = k;
/*     */                         break;
/*     */ 
/*     */ 
/*     */                       
/*     */                       case EAST:
/* 454 */                         checkX = n;
/* 455 */                         checkZ = l;
/*     */                         
/* 457 */                         offsetX = m;
/* 458 */                         offsetZ = k;
/*     */                         break;
/*     */                     } 
/*     */ 
/*     */                     
/*     */                     break;
/*     */ 
/*     */                   
/*     */                   case NORTH:
/*     */                   case SOUTH:
/* 468 */                     checkX = l;
/* 469 */                     checkY = -n;
/*     */                     
/* 471 */                     offsetX = k;
/* 472 */                     offsetY = -m;
/*     */                     break;
/*     */ 
/*     */                   
/*     */                   case WEST:
/*     */                   case EAST:
/* 478 */                     checkZ = l;
/* 479 */                     checkY = -n;
/*     */                     
/* 481 */                     offsetZ = k;
/* 482 */                     offsetY = -m;
/*     */                     break;
/*     */                 } 
/*     */                 
/* 486 */                 BlockPos checkedPos = blockPlacementPos.func_177982_a(offsetX + checkX, offsetY + checkY, offsetZ + checkZ);
/* 487 */                 if (checkedPositions.containsKey(checkedPos)) {
/*     */                   
/* 489 */                   if (checkedPositions.get(checkedPos) == null) {
/*     */                     
/* 491 */                     boolean valid = world.isSideSolid(checkedPos, sideHit);
/* 492 */                     if (valid) {
/*     */                       
/* 494 */                       BlockPos portalOffset = checkedPos.func_177972_a(sideHit);
/* 495 */                       TileEntity te = world.func_175625_s(portalOffset);
/* 496 */                       if (te instanceof TilePortalBase) {
/*     */                         
/* 498 */                         TilePortalBase portalBase = (TilePortalBase)te;
/* 499 */                         valid = (!portalBase.portals.containsKey(sideHit) || ((PortalPlacement)portalBase.portals.get(sideHit)).getPortal().isSameType(portalInfo));
/*     */                       }
/*     */                       else {
/*     */                         
/* 503 */                         valid = (world.func_180495_p(portalOffset).func_185890_d((IBlockAccess)world, portalOffset) == null);
/*     */                       } 
/*     */                     } 
/* 506 */                     checkedPositions.put(checkedPos, Boolean.valueOf(valid));
/* 507 */                     if (blockPlacementPos.equals(checkedPos) && !valid)
/*     */                     {
/* 509 */                       return null;
/*     */                     }
/*     */                   } 
/* 512 */                   if (((Boolean)checkedPositions.get(checkedPos)).booleanValue()) {
/*     */                     
/* 514 */                     if (!validPositions.contains(checkedPos))
/*     */                     {
/* 516 */                       validPositions.add(checkedPos);
/*     */                     }
/*     */                   }
/*     */                   else {
/*     */                     
/* 521 */                     validPositions.clear();
/*     */ 
/*     */                     
/*     */                     n++;
/*     */                   } 
/*     */                 } else {
/* 527 */                   validPositions.clear();
/*     */                   n++;
/*     */                 } 
/* 530 */                 if (validPositions.size() == portalWidth * portalHeight)
/*     */                 {
/* 532 */                   if (validPositions.contains(blockPlacementPos)) {
/*     */                     
/* 534 */                     BlockPos masterPos = null;
/* 535 */                     for (BlockPos masterPosition : validPositions) {
/*     */                       
/* 537 */                       if (world.func_190527_a(PortalGun.blockPortal, masterPosition.func_177972_a(sideHit), true, sideHit, null) && !(world.func_180495_p(masterPosition.func_177972_a(sideHit)).func_185904_a() instanceof net.minecraft.block.material.MaterialLiquid)) {
/*     */                         
/* 539 */                         masterPos = masterPosition;
/*     */                         break;
/*     */                       } 
/*     */                     } 
/* 543 */                     if (masterPos == null)
/*     */                     {
/* 545 */                       return null;
/*     */                     }
/* 547 */                     validPositions.add(0, masterPos);
/* 548 */                     ArrayList<BlockPos> portalPositions = (ArrayList<BlockPos>)validPositions.stream().map(pos -> pos.func_177972_a(sideHit)).collect(Collectors.toCollection(ArrayList::new));
/* 549 */                     return portalPositions.<BlockPos>toArray(new BlockPos[portalWidth * portalHeight]);
/*     */                   }  }  }
/*     */               else { break; }
/*     */                n++; }
/*     */           
/*     */           } 
/*     */         } 
/*     */       } 
/* 557 */     }  return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public static int[] generateChannelColour(String uuid, String channelName) {
/* 562 */     String generator = uuid + "_" + channelName;
/* 563 */     Random rand = new Random();
/* 564 */     rand.setSeed(Math.abs(generator.hashCode() * uuid.hashCode()));
/* 565 */     int colourA = Math.round(1.6777215E7F * rand.nextFloat());
/* 566 */     float[] hsb = new float[3];
/* 567 */     Color.RGBtoHSB(colourA >> 16 & 0xFF, colourA >> 8 & 0xFF, colourA & 0xFF, hsb);
/* 568 */     hsb[2] = 0.65F + 0.25F * hsb[2];
/* 569 */     colourA = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
/* 570 */     hsb[0] = hsb[0] + 0.5F;
/* 571 */     if (hsb[0] > 1.0F)
/*     */     {
/* 573 */       hsb[0] = hsb[0] - 1.0F;
/*     */     }
/* 575 */     int colourB = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
/* 576 */     return new int[] { colourA, colourB };
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/portal/PortalGunHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */