/*     */ package me.ichun.mods.ichunutil.common.core.util;
/*     */ import com.google.common.base.Predicate;
/*     */ import com.mojang.authlib.GameProfile;
/*     */ import com.mojang.authlib.properties.Property;
/*     */ import java.lang.reflect.Method;
/*     */ import java.util.HashMap;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import java.util.UUID;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.BossInfoClient;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.init.Blocks;
/*     */ import net.minecraft.inventory.IInventory;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.util.DamageSource;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.SoundCategory;
/*     */ import net.minecraft.util.SoundEvent;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.math.RayTraceResult;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraft.world.IBlockAccess;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ public class EntityHelper {
/*  39 */   public static final UUID uuidExample = UUID.fromString("DEADBEEF-DEAD-BEEF-DEAD-DEADBEEFD00D");
/*     */ 
/*     */   
/*  42 */   public static HashMap<String, GameProfile> gameProfileCache = new HashMap<>();
/*     */   
/*     */   public static PlayerProfileCache profileCache;
/*     */   public static MinecraftSessionService sessionService;
/*  46 */   private static GameProfile dummyProfile = new GameProfile(uuidExample, "ForgeDev");
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public static void injectMinecraftPlayerGameProfile() {
/*  51 */     gameProfileCache.put(Minecraft.func_71410_x().func_110432_I().func_111285_a(), Minecraft.func_71410_x().func_110432_I().func_148256_e());
/*     */   }
/*     */ 
/*     */   
/*     */   public static GameProfile getDummyGameProfile() {
/*  56 */     return dummyProfile;
/*     */   }
/*     */ 
/*     */   
/*     */   public static GameProfile getGameProfile(@Nonnull UUID uuid, @Nullable String playerName) {
/*  61 */     if (playerName != null && gameProfileCache.containsKey(playerName))
/*     */     {
/*  63 */       return gameProfileCache.get(playerName);
/*     */     }
/*     */     
/*  66 */     if (profileCache == null || sessionService == null)
/*     */     {
/*  68 */       iChunUtil.proxy.setGameProfileLookupService();
/*     */     }
/*     */     
/*  71 */     GameProfile gameprofile = profileCache.func_152652_a(uuid);
/*     */     
/*  73 */     if (gameprofile == null)
/*     */     {
/*  75 */       gameprofile = sessionService.fillProfileProperties(new GameProfile(uuid, null), true);
/*     */     }
/*     */     
/*  78 */     Property property = (Property)Iterables.getFirst(gameprofile.getProperties().get("textures"), null);
/*     */     
/*  80 */     if (property == null) {
/*     */       
/*  82 */       gameprofile = sessionService.fillProfileProperties(gameprofile, true);
/*  83 */       gameProfileCache.put(gameprofile.getName(), gameprofile);
/*     */     } 
/*     */     
/*  86 */     return gameprofile;
/*     */   }
/*     */ 
/*     */   
/*     */   public static GameProfile getGameProfile(String playerName) {
/*  91 */     if (gameProfileCache.containsKey(playerName))
/*     */     {
/*  93 */       return gameProfileCache.get(playerName);
/*     */     }
/*     */     
/*  96 */     if (profileCache == null || sessionService == null)
/*     */     {
/*  98 */       iChunUtil.proxy.setGameProfileLookupService();
/*     */     }
/*     */     
/* 101 */     GameProfile gameprofile = profileCache.func_152655_a(playerName);
/*     */     
/* 103 */     if (gameprofile == null)
/*     */     {
/* 105 */       return new GameProfile(null, playerName);
/*     */     }
/*     */ 
/*     */     
/* 109 */     Property property = (Property)Iterables.getFirst(gameprofile.getProperties().get("textures"), null);
/*     */     
/* 111 */     if (property == null) {
/*     */       
/* 113 */       gameprofile = sessionService.fillProfileProperties(gameprofile, true);
/* 114 */       gameProfileCache.put(playerName, gameprofile);
/*     */     } 
/*     */     
/* 117 */     return gameprofile;
/*     */   }
/*     */ 
/*     */   
/* 121 */   public static final Map<UUID, BossInfoClient> BOSS_INFO_STORE = Maps.newLinkedHashMap();
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public static void storeBossStatus() {
/* 126 */     BOSS_INFO_STORE.clear();
/* 127 */     Iterator<Map.Entry<UUID, BossInfoClient>> ite = ((Minecraft.func_71410_x()).field_71456_v.func_184046_j()).field_184060_g.entrySet().iterator();
/* 128 */     while (ite.hasNext()) {
/*     */       
/* 130 */       Map.Entry<UUID, BossInfoClient> e = ite.next();
/* 131 */       BOSS_INFO_STORE.put(e.getKey(), e.getValue());
/* 132 */       ite.remove();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public static void restoreBossStatus() {
/* 139 */     Map<UUID, BossInfoClient> bossMap = ((Minecraft.func_71410_x()).field_71456_v.func_184046_j()).field_184060_g;
/* 140 */     Iterator<Map.Entry<UUID, BossInfoClient>> ite = BOSS_INFO_STORE.entrySet().iterator();
/* 141 */     while (ite.hasNext()) {
/*     */       
/* 143 */       Map.Entry<UUID, BossInfoClient> e = ite.next();
/* 144 */       bossMap.put(e.getKey(), e.getValue());
/* 145 */       ite.remove();
/*     */     } 
/* 147 */     BOSS_INFO_STORE.clear();
/*     */   }
/*     */ 
/*     */   
/*     */   public static int countInInventory(IInventory inv, Item item, int damage) {
/* 152 */     int totalCount = 0;
/*     */     
/* 154 */     for (int i = 0; i < inv.func_70302_i_(); i++) {
/*     */       
/* 156 */       ItemStack is = inv.func_70301_a(i);
/* 157 */       if (!is.func_190926_b() && is.func_77973_b() == item && (damage <= -1 || is.func_77960_j() == damage))
/*     */       {
/* 159 */         totalCount += is.func_190916_E();
/*     */       }
/*     */     } 
/*     */     
/* 163 */     return totalCount;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean consumeInventoryItem(IInventory inventory, Item item) {
/* 168 */     return consumeInventoryItem(inventory, item, -1, 1);
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean consumeInventoryItem(IInventory inventory, Item itemIn, int metadataIn, int removeCount) {
/* 173 */     if (removeCount > 0 && countInInventory(inventory, itemIn, metadataIn) < removeCount)
/*     */     {
/* 175 */       return false;
/*     */     }
/*     */     
/* 178 */     int i = 0;
/* 179 */     for (int j = inventory.func_70302_i_() - 1; j >= 0; j--) {
/*     */       
/* 181 */       ItemStack itemstack = inventory.func_70301_a(j);
/*     */       
/* 183 */       if (!itemstack.func_190926_b() && (itemIn == null || itemstack.func_77973_b() == itemIn) && (metadataIn <= -1 || itemstack.func_77960_j() == metadataIn)) {
/*     */         
/* 185 */         int k = (removeCount <= 0) ? itemstack.func_190916_E() : Math.min(removeCount - i, itemstack.func_190916_E());
/* 186 */         i += k;
/*     */         
/* 188 */         if (removeCount != 0) {
/*     */           
/* 190 */           itemstack.func_190918_g(k);
/*     */           
/* 192 */           if (itemstack.func_190926_b())
/*     */           {
/* 194 */             inventory.func_70299_a(j, ItemStack.field_190927_a);
/*     */           }
/*     */           
/* 197 */           if (removeCount > 0 && i >= removeCount)
/*     */           {
/* 199 */             return true;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 205 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void playSoundAtEntity(Entity ent, SoundEvent soundEvent, SoundCategory soundCategory, float volume, float pitch) {
/* 210 */     ent.func_130014_f_().func_184148_a((ent.func_130014_f_()).field_72995_K ? iChunUtil.proxy.getMcPlayer() : null, ent.field_70165_t, ent.field_70163_u + ent.func_70047_e(), ent.field_70161_v, soundEvent, soundCategory, volume, pitch);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static <T extends EntityLivingBase> SoundEvent getHurtSound(T ent, Class<EntityLivingBase> clz, DamageSource source) {
/*     */     try {
/* 217 */       Method m = clz.getDeclaredMethod(ObfHelper.obfuscated() ? "func_184601_bQ" : "getHurtSound", new Class[] { DamageSource.class });
/* 218 */       m.setAccessible(true);
/* 219 */       return (SoundEvent)m.invoke(ent, new Object[] { source });
/*     */     }
/* 221 */     catch (NoSuchMethodException e) {
/*     */       
/* 223 */       if (clz != EntityLivingBase.class)
/*     */       {
/* 225 */         return getHurtSound(ent, clz.getSuperclass(), source);
/*     */       }
/*     */     }
/* 228 */     catch (Throwable e) {
/*     */       
/* 230 */       e.printStackTrace();
/*     */     } 
/* 232 */     return SoundEvents.field_187543_bD;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static <T extends EntityLivingBase> SoundEvent getDeathSound(T ent, Class<EntityLivingBase> clz) {
/*     */     try {
/* 239 */       Method m = clz.getDeclaredMethod(ObfHelper.obfuscated() ? "func_188593_c" : "getDeathSound", new Class[0]);
/* 240 */       m.setAccessible(true);
/* 241 */       return (SoundEvent)m.invoke(ent, new Object[0]);
/*     */     }
/* 243 */     catch (NoSuchMethodException e) {
/*     */       
/* 245 */       if (clz != EntityLivingBase.class)
/*     */       {
/* 247 */         return getDeathSound(ent, clz.getSuperclass());
/*     */       }
/*     */     }
/* 250 */     catch (Throwable e) {
/*     */       
/* 252 */       e.printStackTrace();
/*     */     } 
/* 254 */     return SoundEvents.field_187661_by;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void setSize(Class<Entity> clz, Entity ent, float width, float height) {
/*     */     try {
/* 261 */       Method m = clz.getDeclaredMethod(ObfHelper.obfuscated() ? "func_70105_a" : "setSize", new Class[] { float.class, float.class });
/* 262 */       m.setAccessible(true);
/* 263 */       m.invoke(ent, new Object[] { Float.valueOf(width), Float.valueOf(height) });
/*     */     }
/* 265 */     catch (NoSuchMethodException e) {
/*     */       
/* 267 */       if (clz != Entity.class)
/*     */       {
/* 269 */         setSize(clz.getSuperclass(), ent, width, height);
/*     */       }
/*     */     }
/* 272 */     catch (Throwable e) {
/*     */       
/* 274 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static float updateRotation(float oriRot, float intendedRot, float maxChange) {
/* 281 */     float var4 = MathHelper.func_76142_g(intendedRot - oriRot);
/*     */     
/* 283 */     if (var4 > maxChange)
/*     */     {
/* 285 */       var4 = maxChange;
/*     */     }
/*     */     
/* 288 */     if (var4 < -maxChange)
/*     */     {
/* 290 */       var4 = -maxChange;
/*     */     }
/*     */     
/* 293 */     return oriRot + var4;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void faceEntity(Entity facer, Entity faced, float maxYaw, float maxPitch) {
/* 298 */     faceLocation(facer, faced.field_70165_t, (faced instanceof EntityLivingBase) ? (faced.field_70163_u + faced.func_70047_e()) : (((faced.func_174813_aQ()).field_72338_b + (faced.func_174813_aQ()).field_72337_e) / 2.0D), faced.field_70161_v, maxYaw, maxPitch);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void faceLocation(Entity facer, double posX, double posY, double posZ, float maxYaw, float maxPitch) {
/* 303 */     double d0 = posX - facer.field_70165_t;
/* 304 */     double d1 = posZ - facer.field_70161_v;
/* 305 */     double d2 = posY - facer.field_70163_u + facer.func_70047_e();
/*     */     
/* 307 */     double d3 = MathHelper.func_76133_a(d0 * d0 + d1 * d1);
/* 308 */     float f2 = (float)(Math.atan2(d1, d0) * 180.0D / Math.PI) - 90.0F;
/* 309 */     float f3 = (float)-(Math.atan2(d2, d3) * 180.0D / Math.PI);
/* 310 */     facer.field_70125_A = updateRotation(facer.field_70125_A, f3, maxPitch);
/* 311 */     facer.field_70177_z = updateRotation(facer.field_70177_z, f2, maxYaw);
/*     */   }
/*     */ 
/*     */   
/*     */   public static Vec3d getEntityPositionEyes(Entity ent, float partialTicks) {
/* 316 */     if (partialTicks == 1.0F)
/*     */     {
/* 318 */       return new Vec3d(ent.field_70165_t, ent.field_70163_u + ent.func_70047_e(), ent.field_70161_v);
/*     */     }
/*     */ 
/*     */     
/* 322 */     double d0 = ent.field_70169_q + (ent.field_70165_t - ent.field_70169_q) * partialTicks;
/* 323 */     double d1 = ent.field_70167_r + (ent.field_70163_u - ent.field_70167_r) * partialTicks + ent.func_70047_e();
/* 324 */     double d2 = ent.field_70166_s + (ent.field_70161_v - ent.field_70166_s) * partialTicks;
/* 325 */     return new Vec3d(d0, d1, d2);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static float interpolateRotation(float prevRotation, float nextRotation, float partialTick) {
/*     */     float f3;
/* 333 */     for (f3 = nextRotation - prevRotation; f3 < -180.0F; f3 += 360.0F);
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 338 */     while (f3 >= 180.0F)
/*     */     {
/* 340 */       f3 -= 360.0F;
/*     */     }
/*     */     
/* 343 */     return prevRotation + partialTick * f3;
/*     */   }
/*     */ 
/*     */   
/*     */   public static float interpolateValues(float prevVal, float nextVal, float partialTick) {
/* 348 */     return prevVal + partialTick * (nextVal - prevVal);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void setVelocity(Entity entity, double d, double d1, double d2) {
/* 353 */     entity.field_70159_w = d;
/* 354 */     entity.field_70181_x = d1;
/* 355 */     entity.field_70179_y = d2;
/*     */   }
/*     */ 
/*     */   
/*     */   public static RayTraceResult getEntityLook(Entity ent, double d) {
/* 360 */     return getEntityLook(ent, d, false);
/*     */   }
/*     */ 
/*     */   
/*     */   public static RayTraceResult getEntityLook(Entity ent, double d, boolean ignoreEntities) {
/* 365 */     return getEntityLook(ent, d, ignoreEntities, false, true, 1.0F);
/*     */   }
/*     */ 
/*     */   
/*     */   public static RayTraceResult getEntityLook(Entity ent, double d, boolean ignoreEntities, boolean ignoreTransparentBlocks, boolean ignoreLiquid, float renderTick) {
/* 370 */     Vec3d vec3 = getEntityPositionEyes(ent, renderTick);
/* 371 */     Vec3d vec31 = ent.func_70676_i(renderTick);
/* 372 */     Vec3d vec32 = vec3.func_72441_c(vec31.field_72450_a * d, vec31.field_72448_b * d, vec31.field_72449_c * d);
/*     */     
/* 374 */     RayTraceResult rayTrace = rayTraceBlocks(ent.func_130014_f_(), d, vec3, vec32, !ignoreLiquid, ignoreTransparentBlocks, false, true);
/*     */     
/* 376 */     if (!ignoreEntities) {
/*     */       
/* 378 */       double dist = d;
/* 379 */       if (rayTrace != null)
/*     */       {
/* 381 */         dist = rayTrace.field_72307_f.func_72438_d(vec3);
/*     */       }
/*     */       
/* 384 */       Entity entityTrace = null;
/* 385 */       Vec3d vec33 = null;
/* 386 */       float f = 1.0F;
/* 387 */       List<Entity> list = ent.func_130014_f_().func_175674_a(ent, ent.func_174813_aQ().func_72321_a(vec31.field_72450_a * dist, vec31.field_72448_b * dist, vec31.field_72449_c * dist).func_186662_g(f), Predicates.and(EntitySelectors.field_180132_d, new Predicate<Entity>()
/*     */             {
/*     */               public boolean apply(Entity p_apply_1_)
/*     */               {
/* 391 */                 return p_apply_1_.func_70067_L();
/*     */               }
/*     */             }));
/* 394 */       double d2 = dist;
/*     */       
/* 396 */       for (int j = 0; j < list.size(); j++) {
/*     */         
/* 398 */         Entity entity1 = list.get(j);
/* 399 */         float f1 = entity1.func_70111_Y();
/* 400 */         AxisAlignedBB axisalignedbb = entity1.func_174813_aQ().func_186662_g(f1);
/* 401 */         RayTraceResult movingobjectposition = axisalignedbb.func_72327_a(vec3, vec32);
/*     */         
/* 403 */         if (axisalignedbb.func_72318_a(vec3)) {
/*     */           
/* 405 */           if (d2 >= 0.0D)
/*     */           {
/* 407 */             entityTrace = entity1;
/* 408 */             vec33 = (movingobjectposition == null) ? vec3 : movingobjectposition.field_72307_f;
/* 409 */             d2 = 0.0D;
/*     */           }
/*     */         
/* 412 */         } else if (movingobjectposition != null) {
/*     */           
/* 414 */           double d3 = vec3.func_72438_d(movingobjectposition.field_72307_f);
/*     */           
/* 416 */           if (d3 < d2 || d2 == 0.0D)
/*     */           {
/* 418 */             if (entity1 == ent.func_184187_bx() && !ent.canRiderInteract()) {
/*     */               
/* 420 */               if (d2 == 0.0D)
/*     */               {
/* 422 */                 entityTrace = entity1;
/* 423 */                 vec33 = movingobjectposition.field_72307_f;
/*     */               }
/*     */             
/*     */             } else {
/*     */               
/* 428 */               entityTrace = entity1;
/* 429 */               vec33 = movingobjectposition.field_72307_f;
/* 430 */               d2 = d3;
/*     */             } 
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/* 436 */       if (entityTrace != null && (d2 < dist || rayTrace == null))
/*     */       {
/* 438 */         rayTrace = new RayTraceResult(entityTrace, vec33);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/* 443 */     return rayTrace;
/*     */   }
/*     */ 
/*     */   
/*     */   public static RayTraceResult rayTraceBlocks(World world, double dist, Vec3d vec31, Vec3d vec32, boolean stopOnLiquid, boolean ignoreTransparentBlocks, boolean ignoreBlockWithoutBoundingBox, boolean returnLastUncollidableBlock) {
/* 448 */     if (!Double.isNaN(vec31.field_72450_a) && !Double.isNaN(vec31.field_72448_b) && !Double.isNaN(vec31.field_72449_c)) {
/*     */       
/* 450 */       if (!Double.isNaN(vec32.field_72450_a) && !Double.isNaN(vec32.field_72448_b) && !Double.isNaN(vec32.field_72449_c)) {
/*     */         
/* 452 */         int i = MathHelper.func_76128_c(vec32.field_72450_a);
/* 453 */         int j = MathHelper.func_76128_c(vec32.field_72448_b);
/* 454 */         int k = MathHelper.func_76128_c(vec32.field_72449_c);
/* 455 */         int l = MathHelper.func_76128_c(vec31.field_72450_a);
/* 456 */         int i1 = MathHelper.func_76128_c(vec31.field_72448_b);
/* 457 */         int j1 = MathHelper.func_76128_c(vec31.field_72449_c);
/* 458 */         BlockPos blockpos = new BlockPos(l, i1, j1);
/* 459 */         IBlockState iblockstate = world.func_180495_p(blockpos);
/* 460 */         Block block = iblockstate.func_177230_c();
/*     */         
/* 462 */         if ((!ignoreBlockWithoutBoundingBox || iblockstate.func_185890_d((IBlockAccess)world, blockpos) != Block.field_185506_k) && block.func_176209_a(iblockstate, stopOnLiquid) && (!ignoreTransparentBlocks || !isTransparent(block, iblockstate, world, blockpos))) {
/*     */           
/* 464 */           RayTraceResult mop = iblockstate.func_185910_a(world, blockpos, vec31, vec32);
/*     */           
/* 466 */           if (mop != null)
/*     */           {
/* 468 */             return mop;
/*     */           }
/*     */         } 
/*     */         
/* 472 */         RayTraceResult movingobjectposition2 = null;
/* 473 */         int k1 = (int)Math.ceil(dist + 1.0D) * 2;
/*     */         
/* 475 */         while (k1-- >= 0) {
/*     */           EnumFacing enumfacing;
/* 477 */           if (Double.isNaN(vec31.field_72450_a) || Double.isNaN(vec31.field_72448_b) || Double.isNaN(vec31.field_72449_c))
/*     */           {
/* 479 */             return null;
/*     */           }
/*     */           
/* 482 */           if (l == i && i1 == j && j1 == k)
/*     */           {
/* 484 */             return returnLastUncollidableBlock ? movingobjectposition2 : null;
/*     */           }
/*     */           
/* 487 */           boolean flag2 = true;
/* 488 */           boolean flag = true;
/* 489 */           boolean flag1 = true;
/* 490 */           double d0 = 999.0D;
/* 491 */           double d1 = 999.0D;
/* 492 */           double d2 = 999.0D;
/*     */           
/* 494 */           if (i > l) {
/*     */             
/* 496 */             d0 = l + 1.0D;
/*     */           }
/* 498 */           else if (i < l) {
/*     */             
/* 500 */             d0 = l + 0.0D;
/*     */           }
/*     */           else {
/*     */             
/* 504 */             flag2 = false;
/*     */           } 
/*     */           
/* 507 */           if (j > i1) {
/*     */             
/* 509 */             d1 = i1 + 1.0D;
/*     */           }
/* 511 */           else if (j < i1) {
/*     */             
/* 513 */             d1 = i1 + 0.0D;
/*     */           }
/*     */           else {
/*     */             
/* 517 */             flag = false;
/*     */           } 
/*     */           
/* 520 */           if (k > j1) {
/*     */             
/* 522 */             d2 = j1 + 1.0D;
/*     */           }
/* 524 */           else if (k < j1) {
/*     */             
/* 526 */             d2 = j1 + 0.0D;
/*     */           }
/*     */           else {
/*     */             
/* 530 */             flag1 = false;
/*     */           } 
/*     */           
/* 533 */           double d3 = 999.0D;
/* 534 */           double d4 = 999.0D;
/* 535 */           double d5 = 999.0D;
/* 536 */           double d6 = vec32.field_72450_a - vec31.field_72450_a;
/* 537 */           double d7 = vec32.field_72448_b - vec31.field_72448_b;
/* 538 */           double d8 = vec32.field_72449_c - vec31.field_72449_c;
/*     */           
/* 540 */           if (flag2)
/*     */           {
/* 542 */             d3 = (d0 - vec31.field_72450_a) / d6;
/*     */           }
/*     */           
/* 545 */           if (flag)
/*     */           {
/* 547 */             d4 = (d1 - vec31.field_72448_b) / d7;
/*     */           }
/*     */           
/* 550 */           if (flag1)
/*     */           {
/* 552 */             d5 = (d2 - vec31.field_72449_c) / d8;
/*     */           }
/*     */           
/* 555 */           if (d3 == -0.0D)
/*     */           {
/* 557 */             d3 = -1.0E-4D;
/*     */           }
/*     */           
/* 560 */           if (d4 == -0.0D)
/*     */           {
/* 562 */             d4 = -1.0E-4D;
/*     */           }
/*     */           
/* 565 */           if (d5 == -0.0D)
/*     */           {
/* 567 */             d5 = -1.0E-4D;
/*     */           }
/*     */ 
/*     */ 
/*     */           
/* 572 */           if (d3 < d4 && d3 < d5) {
/*     */             
/* 574 */             enumfacing = (i > l) ? EnumFacing.WEST : EnumFacing.EAST;
/* 575 */             vec31 = new Vec3d(d0, vec31.field_72448_b + d7 * d3, vec31.field_72449_c + d8 * d3);
/*     */           }
/* 577 */           else if (d4 < d5) {
/*     */             
/* 579 */             enumfacing = (j > i1) ? EnumFacing.DOWN : EnumFacing.UP;
/* 580 */             vec31 = new Vec3d(vec31.field_72450_a + d6 * d4, d1, vec31.field_72449_c + d8 * d4);
/*     */           }
/*     */           else {
/*     */             
/* 584 */             enumfacing = (k > j1) ? EnumFacing.NORTH : EnumFacing.SOUTH;
/* 585 */             vec31 = new Vec3d(vec31.field_72450_a + d6 * d5, vec31.field_72448_b + d7 * d5, d2);
/*     */           } 
/*     */           
/* 588 */           l = MathHelper.func_76128_c(vec31.field_72450_a) - ((enumfacing == EnumFacing.EAST) ? 1 : 0);
/* 589 */           i1 = MathHelper.func_76128_c(vec31.field_72448_b) - ((enumfacing == EnumFacing.UP) ? 1 : 0);
/* 590 */           j1 = MathHelper.func_76128_c(vec31.field_72449_c) - ((enumfacing == EnumFacing.SOUTH) ? 1 : 0);
/* 591 */           blockpos = new BlockPos(l, i1, j1);
/* 592 */           IBlockState iblockstate1 = world.func_180495_p(blockpos);
/* 593 */           Block block1 = iblockstate1.func_177230_c();
/*     */           
/* 595 */           if ((!ignoreBlockWithoutBoundingBox || iblockstate1.func_185904_a() == Material.field_151567_E || iblockstate1.func_185890_d((IBlockAccess)world, blockpos) != Block.field_185506_k) && (!ignoreTransparentBlocks || !isTransparent(block1, iblockstate1, world, blockpos))) {
/*     */             
/* 597 */             if (block1.func_176209_a(iblockstate1, stopOnLiquid)) {
/*     */               
/* 599 */               RayTraceResult movingobjectposition1 = iblockstate1.func_185910_a(world, blockpos, vec31, vec32);
/*     */               
/* 601 */               if (movingobjectposition1 != null)
/*     */               {
/* 603 */                 return movingobjectposition1;
/*     */               }
/*     */               
/*     */               continue;
/*     */             } 
/* 608 */             movingobjectposition2 = new RayTraceResult(RayTraceResult.Type.MISS, vec31, enumfacing, blockpos);
/*     */           } 
/*     */         } 
/*     */ 
/*     */         
/* 613 */         return returnLastUncollidableBlock ? movingobjectposition2 : null;
/*     */       } 
/*     */ 
/*     */       
/* 617 */       return null;
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 622 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static void putEntityWithinAABB(Entity ent, AxisAlignedBB aabb) {
/* 628 */     if ((ent.func_174813_aQ()).field_72336_d > aabb.field_72336_d)
/*     */     {
/* 630 */       ent.field_70165_t += aabb.field_72336_d - (ent.func_174813_aQ()).field_72336_d;
/*     */     }
/* 632 */     if ((ent.func_174813_aQ()).field_72340_a < aabb.field_72340_a)
/*     */     {
/* 634 */       ent.field_70165_t += aabb.field_72340_a - (ent.func_174813_aQ()).field_72340_a;
/*     */     }
/* 636 */     if (ent.field_70163_u + ent.func_70047_e() > aabb.field_72337_e)
/*     */     {
/* 638 */       ent.field_70163_u += aabb.field_72337_e - ent.field_70163_u - ent.func_70047_e();
/*     */     }
/* 640 */     if (ent.field_70163_u < aabb.field_72338_b)
/*     */     {
/* 642 */       ent.field_70163_u += aabb.field_72338_b - ent.field_70163_u + 0.001D;
/*     */     }
/* 644 */     if ((ent.func_174813_aQ()).field_72334_f > aabb.field_72334_f)
/*     */     {
/* 646 */       ent.field_70161_v += aabb.field_72334_f - (ent.func_174813_aQ()).field_72334_f;
/*     */     }
/* 648 */     if ((ent.func_174813_aQ()).field_72339_c < aabb.field_72339_c)
/*     */     {
/* 650 */       ent.field_70161_v += aabb.field_72339_c - (ent.func_174813_aQ()).field_72339_c;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static double[] simulateMoveEntity(Entity ent, double x, double y, double z) {
/* 656 */     if (ent.field_70145_X)
/*     */     {
/* 658 */       return new double[] { x, y, z };
/*     */     }
/*     */ 
/*     */     
/* 662 */     double d3 = x;
/* 663 */     double d4 = y;
/* 664 */     double d5 = z;
/* 665 */     boolean flag = (ent.field_70122_E && ent.func_70093_af() && ent instanceof EntityPlayer);
/*     */     
/* 667 */     if (flag) {
/*     */       
/* 669 */       for (double d6 = 0.05D; x != 0.0D && ent.func_130014_f_().func_184144_a(ent, ent.func_174813_aQ().func_72317_d(x, -1.0D, 0.0D)).isEmpty(); d3 = x) {
/*     */         
/* 671 */         if (x < 0.05D && x >= -0.05D) {
/*     */           
/* 673 */           x = 0.0D;
/*     */         }
/* 675 */         else if (x > 0.0D) {
/*     */           
/* 677 */           x -= 0.05D;
/*     */         }
/*     */         else {
/*     */           
/* 681 */           x += 0.05D;
/*     */         } 
/*     */       } 
/*     */       
/* 685 */       for (; z != 0.0D && ent.func_130014_f_().func_184144_a(ent, ent.func_174813_aQ().func_72317_d(0.0D, -1.0D, z)).isEmpty(); d5 = z) {
/*     */         
/* 687 */         if (z < 0.05D && z >= -0.05D) {
/*     */           
/* 689 */           z = 0.0D;
/*     */         }
/* 691 */         else if (z > 0.0D) {
/*     */           
/* 693 */           z -= 0.05D;
/*     */         }
/*     */         else {
/*     */           
/* 697 */           z += 0.05D;
/*     */         } 
/*     */       } 
/*     */       
/* 701 */       for (; x != 0.0D && z != 0.0D && ent.func_130014_f_().func_184144_a(ent, ent.func_174813_aQ().func_72317_d(x, -1.0D, z)).isEmpty(); d5 = z) {
/*     */         
/* 703 */         if (x < 0.05D && x >= -0.05D) {
/*     */           
/* 705 */           x = 0.0D;
/*     */         }
/* 707 */         else if (x > 0.0D) {
/*     */           
/* 709 */           x -= 0.05D;
/*     */         }
/*     */         else {
/*     */           
/* 713 */           x += 0.05D;
/*     */         } 
/*     */         
/* 716 */         d3 = x;
/*     */         
/* 718 */         if (z < 0.05D && z >= -0.05D) {
/*     */           
/* 720 */           z = 0.0D;
/*     */         }
/* 722 */         else if (z > 0.0D) {
/*     */           
/* 724 */           z -= 0.05D;
/*     */         }
/*     */         else {
/*     */           
/* 728 */           z += 0.05D;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 733 */     List<AxisAlignedBB> list1 = ent.func_130014_f_().func_184144_a(ent, ent.func_174813_aQ().func_72321_a(x, y, z));
/* 734 */     AxisAlignedBB axisalignedbb = ent.func_174813_aQ();
/* 735 */     int i = 0;
/*     */     
/* 737 */     for (int j = list1.size(); i < j; i++)
/*     */     {
/* 739 */       y = ((AxisAlignedBB)list1.get(i)).func_72323_b(ent.func_174813_aQ(), y);
/*     */     }
/*     */     
/* 742 */     ent.func_174826_a(ent.func_174813_aQ().func_72317_d(0.0D, y, 0.0D));
/* 743 */     int j4 = 0;
/*     */     
/* 745 */     for (int k = list1.size(); j4 < k; j4++)
/*     */     {
/* 747 */       x = ((AxisAlignedBB)list1.get(j4)).func_72316_a(ent.func_174813_aQ(), x);
/*     */     }
/*     */     
/* 750 */     ent.func_174826_a(ent.func_174813_aQ().func_72317_d(x, 0.0D, 0.0D));
/* 751 */     j4 = 0;
/*     */     
/* 753 */     for (int k4 = list1.size(); j4 < k4; j4++)
/*     */     {
/* 755 */       z = ((AxisAlignedBB)list1.get(j4)).func_72322_c(ent.func_174813_aQ(), z);
/*     */     }
/*     */     
/* 758 */     ent.func_174826_a(axisalignedbb);
/*     */     
/* 760 */     return new double[] { x, y, z };
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static void addPosition(Entity living, double offset, boolean subtract, int axis) {
/* 767 */     if (subtract)
/*     */     {
/* 769 */       offset = -offset;
/*     */     }
/* 771 */     if (axis == 0) {
/*     */       
/* 773 */       living.field_70142_S += offset;
/* 774 */       living.field_70169_q += offset;
/* 775 */       living.field_70165_t += offset;
/*     */     }
/* 777 */     else if (axis == 1) {
/*     */       
/* 779 */       living.field_70137_T += offset;
/* 780 */       living.field_70167_r += offset;
/* 781 */       living.field_70163_u += offset;
/*     */     }
/* 783 */     else if (axis == 2) {
/*     */       
/* 785 */       living.field_70136_U += offset;
/* 786 */       living.field_70166_s += offset;
/* 787 */       living.field_70161_v += offset;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static void relocateEntity(EnumFacing.Axis axis, Entity ent, double degree, double originX, double originY, double originZ, double destX, double destY, double destZ, float renderTick) {
/* 793 */     double rads = Math.toRadians(degree);
/* 794 */     if (axis == EnumFacing.Axis.Y)
/*     */     {
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 818 */       iChunUtil.proxy.adjustRotation(ent, (float)-degree, 0.0F);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static AxisAlignedBB rotateAABB(EnumFacing.Axis axis, AxisAlignedBB aabb, double degree, double originX, double originY, double originZ) {
/* 824 */     double rads = Math.toRadians(degree);
/* 825 */     if (axis == EnumFacing.Axis.X) {
/*     */       
/* 827 */       double oriZ = aabb.field_72339_c - originZ;
/* 828 */       double oriY = aabb.field_72338_b - originY;
/*     */       
/* 830 */       double z1 = oriZ * Math.cos(rads) + oriY * Math.sin(rads);
/* 831 */       double y1 = -oriZ * Math.sin(rads) + oriY * Math.cos(rads);
/*     */       
/* 833 */       oriZ = aabb.field_72334_f - originZ;
/* 834 */       oriY = aabb.field_72337_e - originY;
/*     */       
/* 836 */       double z2 = oriZ * Math.cos(rads) + oriY * Math.sin(rads);
/* 837 */       double y2 = -oriZ * Math.sin(rads) + oriY * Math.cos(rads);
/*     */       
/* 839 */       return new AxisAlignedBB(aabb.field_72340_a, Math.min(y1, y2) + originY, Math.min(z1, z2) + originZ, aabb.field_72336_d, Math.max(y1, y2) + originY, Math.max(z1, z2) + originZ);
/*     */     } 
/* 841 */     if (axis == EnumFacing.Axis.Y) {
/*     */       
/* 843 */       double oriX = aabb.field_72340_a - originX;
/* 844 */       double oriZ = aabb.field_72339_c - originZ;
/*     */       
/* 846 */       double x1 = oriX * Math.cos(rads) + oriZ * Math.sin(rads);
/* 847 */       double z1 = -oriX * Math.sin(rads) + oriZ * Math.cos(rads);
/*     */       
/* 849 */       oriX = aabb.field_72336_d - originX;
/* 850 */       oriZ = aabb.field_72334_f - originZ;
/*     */       
/* 852 */       double x2 = oriX * Math.cos(rads) + oriZ * Math.sin(rads);
/* 853 */       double z2 = -oriX * Math.sin(rads) + oriZ * Math.cos(rads);
/*     */       
/* 855 */       return new AxisAlignedBB(Math.min(x1, x2) + originX, aabb.field_72338_b, Math.min(z1, z2) + originZ, Math.max(x1, x2) + originX, aabb.field_72337_e, Math.max(z1, z2) + originZ);
/*     */     } 
/* 857 */     if (axis == EnumFacing.Axis.Z) {
/*     */       
/* 859 */       double oriX = aabb.field_72340_a - originX;
/* 860 */       double oriY = aabb.field_72338_b - originY;
/*     */       
/* 862 */       double x1 = oriX * Math.cos(rads) + oriY * Math.sin(rads);
/* 863 */       double y1 = -oriX * Math.sin(rads) + oriY * Math.cos(rads);
/*     */       
/* 865 */       oriX = aabb.field_72336_d - originX;
/* 866 */       oriY = aabb.field_72337_e - originY;
/*     */       
/* 868 */       double x2 = oriX * Math.cos(rads) + oriY * Math.sin(rads);
/* 869 */       double y2 = -oriX * Math.sin(rads) + oriY * Math.cos(rads);
/*     */       
/* 871 */       return new AxisAlignedBB(Math.min(x1, x2) + originX, Math.min(y1, y2) + originY, aabb.field_72339_c, Math.max(x1, x2) + originX, Math.max(y1, y2) + originY, aabb.field_72334_f);
/*     */     } 
/* 873 */     return aabb;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean destroyBlocksInAABB(Entity ent, AxisAlignedBB aabb) {
/* 878 */     int i = MathHelper.func_76128_c(aabb.field_72340_a);
/* 879 */     int j = MathHelper.func_76128_c(aabb.field_72338_b);
/* 880 */     int k = MathHelper.func_76128_c(aabb.field_72339_c);
/* 881 */     int l = MathHelper.func_76128_c(aabb.field_72336_d);
/* 882 */     int i1 = MathHelper.func_76128_c(aabb.field_72337_e);
/* 883 */     int j1 = MathHelper.func_76128_c(aabb.field_72334_f);
/* 884 */     boolean flag = false;
/* 885 */     boolean flag1 = false;
/*     */     
/* 887 */     for (int k1 = i; k1 <= l; k1++) {
/*     */       
/* 889 */       for (int l1 = j; l1 <= i1; l1++) {
/*     */         
/* 891 */         for (int i2 = k; i2 <= j1; i2++) {
/*     */           
/* 893 */           BlockPos blockpos = new BlockPos(k1, l1, i2);
/* 894 */           IBlockState iblockstate = ent.func_130014_f_().func_180495_p(blockpos);
/* 895 */           Block block = ent.func_130014_f_().func_180495_p(blockpos).func_177230_c();
/*     */           
/* 897 */           if (!block.isAir(iblockstate, (IBlockAccess)ent.func_130014_f_(), blockpos) && iblockstate.func_185904_a() != Material.field_151581_o)
/*     */           {
/* 899 */             if (!ent.func_130014_f_().func_82736_K().func_82766_b("mobGriefing")) {
/*     */               
/* 901 */               flag = true;
/*     */             }
/* 903 */             else if (block.canEntityDestroy(iblockstate, (IBlockAccess)ent.func_130014_f_(), blockpos, ent)) {
/*     */               
/* 905 */               if (block != Blocks.field_150483_bI && block != Blocks.field_185776_dc && block != Blocks.field_185777_dd && block != Blocks.field_150411_aY && block != Blocks.field_185775_db)
/*     */               {
/* 907 */                 flag1 = (ent.func_130014_f_().func_175698_g(blockpos) || flag1);
/*     */               }
/*     */               else
/*     */               {
/* 911 */                 flag = true;
/*     */               }
/*     */             
/*     */             } else {
/*     */               
/* 916 */               flag = true;
/*     */             } 
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 923 */     if (flag1) {
/*     */       
/* 925 */       double d0 = aabb.field_72340_a + (aabb.field_72336_d - aabb.field_72340_a) * (ent.func_130014_f_()).field_73012_v.nextFloat();
/* 926 */       double d1 = aabb.field_72338_b + (aabb.field_72337_e - aabb.field_72338_b) * (ent.func_130014_f_()).field_73012_v.nextFloat();
/* 927 */       double d2 = aabb.field_72339_c + (aabb.field_72334_f - aabb.field_72339_c) * (ent.func_130014_f_()).field_73012_v.nextFloat();
/* 928 */       ent.func_130014_f_().func_175688_a(EnumParticleTypes.EXPLOSION_LARGE, d0, d1, d2, 0.0D, 0.0D, 0.0D, new int[0]);
/*     */     } 
/*     */     
/* 931 */     return flag;
/*     */   }
/*     */ 
/*     */   
/*     */   public static NBTTagCompound getPlayerPersistentData(EntityPlayer player) {
/* 936 */     NBTTagCompound persistentTag = player.getEntityData().func_74775_l("PlayerPersisted");
/* 937 */     player.getEntityData().func_74782_a("PlayerPersisted", (NBTBase)persistentTag);
/* 938 */     return persistentTag;
/*     */   }
/*     */ 
/*     */   
/*     */   public static NBTTagCompound getPlayerPersistentData(EntityPlayer player, String name) {
/* 943 */     NBTTagCompound persistentTag = getPlayerPersistentData(player).func_74775_l(name);
/* 944 */     getPlayerPersistentData(player).func_74782_a(name, (NBTBase)persistentTag);
/* 945 */     return persistentTag;
/*     */   }
/*     */ 
/*     */   
/*     */   public static boolean isTransparent(Block block, IBlockState state, World world, BlockPos pos) {
/* 950 */     return (block.getLightOpacity(state, (IBlockAccess)world, pos) != 255);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/util/EntityHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */