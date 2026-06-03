/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.common.portal;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import me.ichun.mods.ichunutil.client.render.RendererHelper;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.packet.PacketEntityLocation;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.particle.Particle;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.item.EntityFallingBlock;
/*     */ import net.minecraft.entity.projectile.EntityArrow;
/*     */ import net.minecraft.entity.projectile.EntityFireball;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.common.network.NetworkRegistry;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public abstract class WorldPortal
/*     */ {
/*     */   private EnumFacing faceOn;
/*     */   private EnumFacing upDir;
/*     */   private QuaternionFormula quaternionFormula;
/*     */   private AxisAlignedBB plane;
/*     */   private AxisAlignedBB flatPlane;
/*     */   public AxisAlignedBB scanRange;
/*     */   public AxisAlignedBB portalInsides;
/*     */   private float width;
/*     */   private float height;
/*     */   private Vec3d position;
/*     */   private BlockPos posBlock;
/*     */   private HashSet<AxisAlignedBB> collisions;
/*     */   private WorldPortal pair;
/*     */   public World world;
/*     */   public int time;
/*  54 */   public List<Entity> lastScanEntities = new ArrayList<>();
/*  55 */   public HashMap<Entity, Integer> teleportCooldown = new HashMap<>();
/*     */ 
/*     */   
/*     */   private boolean firstUpdate;
/*     */ 
/*     */   
/*     */   public boolean renderAll = false;
/*     */ 
/*     */   
/*     */   public WorldPortal(World world) {
/*  65 */     this.world = world;
/*  66 */     this.position = new Vec3d(0.0D, 0.0D, 0.0D);
/*  67 */     this.posBlock = new BlockPos(this.position);
/*     */     
/*  69 */     this.faceOn = EnumFacing.NORTH;
/*  70 */     this.upDir = EnumFacing.UP;
/*     */     
/*  72 */     this.time = 0;
/*  73 */     this.firstUpdate = true;
/*     */   }
/*     */ 
/*     */   
/*     */   public WorldPortal(World world, Vec3d position, EnumFacing faceOn, EnumFacing upDir, float width, float height) {
/*  78 */     this.world = world;
/*  79 */     this.position = position;
/*  80 */     this.posBlock = new BlockPos(this.position);
/*     */     
/*  82 */     this.faceOn = faceOn;
/*  83 */     this.upDir = upDir;
/*     */     
/*  85 */     this.width = width;
/*  86 */     this.height = height;
/*     */     
/*  88 */     setupAABBs();
/*     */     
/*  90 */     this.time = 0;
/*  91 */     this.firstUpdate = true;
/*     */   }
/*     */ 
/*     */   
/*     */   public abstract float getPlaneOffset();
/*     */   
/*     */   public abstract boolean canCollideWithBorders();
/*     */   
/*     */   public abstract String owner();
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public abstract void drawPlane(float paramFloat);
/*     */   
/*     */   public void setFace(EnumFacing faceOut, EnumFacing upDir) {
/* 105 */     this.faceOn = faceOut;
/* 106 */     this.upDir = upDir;
/* 107 */     setupAABBs();
/*     */   }
/*     */ 
/*     */   
/*     */   public EnumFacing getFaceOn() {
/* 112 */     return this.faceOn;
/*     */   }
/*     */ 
/*     */   
/*     */   public EnumFacing getUpDir() {
/* 117 */     return this.upDir;
/*     */   }
/*     */ 
/*     */   
/*     */   public BlockPos getPos() {
/* 122 */     return this.posBlock;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getWidth() {
/* 127 */     return this.width;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getHeight() {
/* 132 */     return this.height;
/*     */   }
/*     */ 
/*     */   
/*     */   public void setSize(float width, float height) {
/* 137 */     this.width = width;
/* 138 */     this.height = height;
/* 139 */     setupAABBs();
/*     */   }
/*     */ 
/*     */   
/*     */   public float getScanDistance() {
/* 144 */     return 3.0F;
/*     */   }
/*     */ 
/*     */   
/*     */   public void updateWorldPortal() {
/* 149 */     if (this.firstUpdate)
/*     */     {
/* 151 */       this.firstUpdate = false;
/*     */     }
/* 153 */     this.time++;
/* 154 */     if (!canTeleportEntities()) {
/*     */       return;
/*     */     }
/*     */     
/* 158 */     Iterator<Map.Entry<Entity, Integer>> ite = this.teleportCooldown.entrySet().iterator();
/* 159 */     while (ite.hasNext()) {
/*     */       
/* 161 */       Map.Entry<Entity, Integer> e = ite.next();
/* 162 */       e.setValue(Integer.valueOf(((Integer)e.getValue()).intValue() - 1));
/* 163 */       if (((Integer)e.getValue()).intValue() < 0) {
/*     */         
/* 165 */         WorldPortals.eventHandler.removeMonitoredEntity(e.getKey(), this);
/* 166 */         ite.remove();
/*     */       } 
/*     */     } 
/* 169 */     if (!hasPair()) {
/*     */       return;
/*     */     }
/*     */ 
/*     */     
/* 174 */     EnumFacing faceOn = getFaceOn();
/* 175 */     List<Entity> entitiesInRange = this.world.func_72872_a(Entity.class, this.scanRange);
/* 176 */     for (int i = entitiesInRange.size() - 1; i >= 0; i--) {
/*     */       
/* 178 */       Entity ent = entitiesInRange.get(i);
/*     */       
/* 180 */       if (isAgainstWall())
/*     */       {
/* 182 */         WorldPortals.eventHandler.addMonitoredEntity(ent, this);
/*     */       }
/* 184 */       if (!canEntityTeleport(ent)) {
/*     */         
/* 186 */         entitiesInRange.remove(i);
/*     */       
/*     */       }
/* 189 */       else if (!this.teleportCooldown.containsKey(ent) && (!(ent instanceof net.minecraft.entity.player.EntityPlayerMP) || (ent.func_130014_f_()).field_72995_K)) {
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 194 */         double[] motions = EntityHelper.simulateMoveEntity(ent, ent.field_70159_w, ent.field_70181_x, ent.field_70179_y);
/* 195 */         Vec3d newEntPos = new Vec3d(ent.field_70165_t + motions[0], ent.field_70163_u + ent.func_70047_e() + motions[1], ent.field_70161_v + motions[2]);
/* 196 */         boolean teleport = false;
/* 197 */         AxisAlignedBB teleportPlane = this.flatPlane;
/* 198 */         float offset = 0.0F;
/* 199 */         if (isAgainstWall() && ent instanceof net.minecraft.entity.player.EntityPlayer) {
/*     */           
/* 201 */           offset = Math.min(0.05F, (float)Math.abs((this.flatPlane.field_72340_a - ent.field_70165_t) * faceOn.func_82601_c() + (this.flatPlane.field_72338_b - ent.field_70163_u) * faceOn.func_96559_d() + (this.flatPlane.field_72339_c - ent.field_70161_v) * faceOn.func_82599_e()));
/* 202 */           if (!this.scanRange.func_72317_d((faceOn.func_82601_c() * offset), (faceOn.func_96559_d() * offset), (faceOn.func_82599_e() * offset)).func_72318_a(newEntPos) && this.portalInsides
/* 203 */             .func_72317_d((faceOn.func_82601_c() * offset), (faceOn.func_96559_d() * offset), (faceOn.func_82599_e() * offset)).func_72318_a(newEntPos) && ((faceOn
/* 204 */             .func_176740_k().func_176722_c() && (ent.func_174813_aQ()).field_72338_b >= this.flatPlane.field_72338_b && (ent.func_174813_aQ()).field_72337_e <= this.flatPlane.field_72337_e) || (faceOn.func_176740_k().func_176720_b() && (ent.func_174813_aQ()).field_72340_a >= this.flatPlane.field_72340_a && (ent.func_174813_aQ()).field_72336_d <= this.flatPlane.field_72336_d && (ent.func_174813_aQ()).field_72339_c >= this.flatPlane.field_72339_c && (ent.func_174813_aQ()).field_72334_f <= this.flatPlane.field_72334_f)))
/*     */           {
/*     */             
/* 207 */             teleportPlane = getTeleportPlane(offset);
/* 208 */             teleport = true;
/*     */           
/*     */           }
/*     */         
/*     */         }
/* 213 */         else if (!this.scanRange.func_72318_a(newEntPos) && this.portalInsides.func_72318_a(newEntPos)) {
/*     */           
/* 215 */           teleport = true;
/*     */         } 
/*     */ 
/*     */         
/* 219 */         if (teleport) {
/*     */           
/* 221 */           double centerX = (teleportPlane.field_72336_d + teleportPlane.field_72340_a) / 2.0D;
/* 222 */           double centerY = (teleportPlane.field_72337_e + teleportPlane.field_72338_b) / 2.0D;
/* 223 */           double centerZ = (teleportPlane.field_72334_f + teleportPlane.field_72339_c) / 2.0D;
/*     */           
/* 225 */           if (this.pair != null) {
/*     */             
/* 227 */             float[] appliedOffset = getQuaternionFormula().applyPositionalRotation(new float[] { (float)(newEntPos.field_72450_a - centerX), (float)(newEntPos.field_72448_b - centerY), (float)(newEntPos.field_72449_c - centerZ) });
/* 228 */             float[] appliedMotion = getQuaternionFormula().applyPositionalRotation(new float[] { (float)motions[0], (float)motions[1], (float)motions[2] });
/* 229 */             float[] appliedRotation = getQuaternionFormula().applyRotationalRotation(new float[] { ent.field_70177_z, ent.field_70125_A, (ent.func_130014_f_()).field_72995_K ? getRoll(ent) : 0.0F });
/*     */             
/* 231 */             AxisAlignedBB pairTeleportPlane = this.pair.getTeleportPlane(offset);
/*     */             
/* 233 */             double destX = (pairTeleportPlane.field_72336_d + pairTeleportPlane.field_72340_a) / 2.0D;
/* 234 */             double destY = (pairTeleportPlane.field_72337_e + pairTeleportPlane.field_72338_b) / 2.0D;
/* 235 */             double destZ = (pairTeleportPlane.field_72334_f + pairTeleportPlane.field_72339_c) / 2.0D;
/*     */             
/* 237 */             EntityTransformationStack ets = new EntityTransformationStack(ent);
/* 238 */             ets.translate(destX - ent.field_70165_t + appliedOffset[0], destY - ent.field_70163_u + ent.func_70047_e() + appliedOffset[1], destZ - ent.field_70161_v + appliedOffset[2]);
/* 239 */             ets.rotate(appliedRotation[0], appliedRotation[1], appliedRotation[2]);
/*     */             
/* 241 */             ent.func_70107_b(ent.field_70165_t, ent.field_70163_u, ent.field_70161_v);
/* 242 */             double maxWidthHeight = Math.max(ent.field_70130_N, ent.field_70131_O);
/* 243 */             EntityHelper.putEntityWithinAABB(ent, this.pair.scanRange.func_72321_a(this.pair.getFaceOn().func_82601_c() * -maxWidthHeight, this.pair.getFaceOn().func_96559_d() * -maxWidthHeight, this.pair.getFaceOn().func_82599_e() * -maxWidthHeight));
/*     */             
/* 245 */             ent.field_70159_w = appliedMotion[0];
/* 246 */             ent.field_70181_x = appliedMotion[1];
/* 247 */             ent.field_70179_y = appliedMotion[2];
/*     */ 
/*     */             
/* 250 */             if (Math.abs(ent.field_70159_w) > 0.99D)
/*     */             {
/* 252 */               ent.field_70159_w /= Math.abs(ent.field_70159_w) + 0.001D;
/*     */             }
/* 254 */             if (Math.abs(ent.field_70181_x) > 0.99D)
/*     */             {
/* 256 */               ent.field_70181_x /= Math.abs(ent.field_70181_x) + 0.001D;
/*     */             }
/* 258 */             if (Math.abs(ent.field_70179_y) > 0.99D)
/*     */             {
/* 260 */               ent.field_70179_y /= Math.abs(ent.field_70179_y) + 0.001D;
/*     */             }
/* 262 */             ent.field_70143_R = 0.1F * (float)ent.field_70181_x / -0.1F * (float)ent.field_70181_x / -0.1F;
/* 263 */             ent.func_70107_b(ent.field_70165_t, ent.field_70163_u, ent.field_70161_v);
/*     */ 
/*     */             
/* 266 */             this.pair.teleportCooldown.put(ent, Integer.valueOf(3));
/* 267 */             this.pair.lastScanEntities.add(ent);
/* 268 */             if (this.pair.isAgainstWall())
/*     */             {
/* 270 */               WorldPortals.eventHandler.addMonitoredEntity(ent, this.pair);
/*     */             }
/* 272 */             this.teleportCooldown.put(ent, Integer.valueOf(3));
/* 273 */             this.lastScanEntities.remove(ent);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */             
/* 279 */             handleSpecialEntities(ent);
/*     */             
/* 281 */             if ((ent.func_130014_f_()).field_72995_K) {
/*     */               
/* 283 */               handleClientEntityTeleport(ent, appliedRotation);
/*     */             }
/*     */             else {
/*     */               
/* 287 */               WorldPortals.channel.sendToAllAround((AbstractPacket)new PacketEntityLocation(ent), new NetworkRegistry.TargetPoint(ent.field_71093_bK, ent.field_70165_t, ent.field_70163_u, ent.field_70161_v, 256.0D));
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/* 293 */     if (this.world.field_72995_K)
/*     */     {
/* 295 */       handleClient();
/*     */     }
/*     */     
/* 298 */     if (isAgainstWall()) {
/*     */       
/* 300 */       this.lastScanEntities.removeAll(entitiesInRange);
/* 301 */       for (Entity ent : this.lastScanEntities) {
/*     */         
/* 303 */         if (!this.teleportCooldown.containsKey(ent))
/*     */         {
/* 305 */           WorldPortals.eventHandler.removeMonitoredEntity(ent, this);
/*     */         }
/*     */       } 
/*     */       
/* 309 */       this.lastScanEntities = entitiesInRange;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public float getRoll(Entity ent) {
/* 316 */     if (ent == Minecraft.func_71410_x().func_175606_aa())
/*     */     {
/* 318 */       return WorldPortals.eventHandlerClient.cameraRoll;
/*     */     }
/* 320 */     return 0.0F;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canEntityTeleport(Entity ent) {
/* 325 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public void handleSpecialEntities(Entity ent) {
/* 330 */     if (ent instanceof EntityBlock) {
/*     */       
/* 332 */       ((EntityBlock)ent).timeExisting = 2;
/*     */     }
/* 334 */     else if (ent instanceof EntityFallingBlock) {
/*     */       
/* 336 */       ((EntityFallingBlock)ent).field_145812_b = 2;
/*     */     }
/* 338 */     else if (ent instanceof EntityFireball) {
/*     */       
/* 340 */       EntityFireball fireball = (EntityFireball)ent;
/* 341 */       float[] appliedAcceleration = getQuaternionFormula().applyPositionalRotation(new float[] { (float)fireball.field_70232_b, (float)fireball.field_70233_c, (float)fireball.field_70230_d });
/* 342 */       fireball.field_70232_b = appliedAcceleration[0];
/* 343 */       fireball.field_70233_c = appliedAcceleration[1];
/* 344 */       fireball.field_70230_d = appliedAcceleration[2];
/*     */     }
/* 346 */     else if (ent instanceof EntityArrow) {
/*     */       
/* 348 */       ((EntityArrow)ent).field_70254_i = false;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void handleClient() {
/* 355 */     Minecraft mc = Minecraft.func_71410_x();
/*     */ 
/*     */     
/* 358 */     EnumFacing faceOn = getFaceOn();
/* 359 */     for (int i = 0; i < 4; i++) {
/*     */       
/* 361 */       for (int j = 0; j < 2; j++) {
/*     */         
/* 363 */         for (Particle particle : mc.field_71452_i.field_78876_b[i][j]) {
/*     */           
/* 365 */           Vec3d particlePos = new Vec3d(particle.field_187123_c, particle.field_187124_d, particle.field_187125_e);
/* 366 */           Vec3d newParticlePos = new Vec3d(particle.field_187126_f, particle.field_187127_g, particle.field_187128_h);
/*     */           
/* 368 */           float offset = (float)Math.abs((particle.field_187123_c - particle.field_187126_f) * faceOn.func_82601_c() * 1.5D + (particle.field_187124_d - particle.field_187127_g) * faceOn.func_96559_d() * 1.5D + (particle.field_187125_e - particle.field_187128_h) * faceOn.func_82599_e() * 1.5D);
/* 369 */           boolean isRain = (particle instanceof net.minecraft.client.particle.ParticleRain && faceOn == EnumFacing.UP && this.scanRange.func_72318_a(particlePos));
/* 370 */           if (isRain || (!this.portalInsides.func_72317_d((faceOn.func_82601_c() * offset), (faceOn.func_96559_d() * offset), (faceOn.func_82599_e() * offset)).func_72326_a(particle.func_187116_l()) && this.portalInsides.func_72317_d((faceOn.func_82601_c() * offset), (faceOn.func_96559_d() * offset), (faceOn.func_82599_e() * offset)).func_72326_a(particle.func_187116_l().func_72317_d(particle.field_187129_i, particle.field_187130_j, particle.field_187131_k)))) {
/*     */             
/* 372 */             AxisAlignedBB teleportPlane = getTeleportPlane(offset);
/*     */             
/* 374 */             double centerX = (teleportPlane.field_72336_d + teleportPlane.field_72340_a) / 2.0D;
/* 375 */             double centerY = (teleportPlane.field_72337_e + teleportPlane.field_72338_b) / 2.0D;
/* 376 */             double centerZ = (teleportPlane.field_72334_f + teleportPlane.field_72339_c) / 2.0D;
/*     */             
/* 378 */             if (this.pair != null) {
/*     */               
/* 380 */               float[] appliedOffset = getQuaternionFormula().applyPositionalRotation(new float[] { (float)(newParticlePos.field_72450_a - centerX), (float)(newParticlePos.field_72448_b - centerY), (float)(newParticlePos.field_72449_c - centerZ) });
/* 381 */               float[] appliedMotion = getQuaternionFormula().applyPositionalRotation(new float[] { (float)(newParticlePos.field_72450_a - particlePos.field_72450_a), (float)(newParticlePos.field_72448_b - particlePos.field_72448_b), (float)(newParticlePos.field_72449_c - particlePos.field_72449_c) });
/*     */               
/* 383 */               AxisAlignedBB pairTeleportPlane = this.pair.getTeleportPlane(offset);
/*     */               
/* 385 */               double destX = (pairTeleportPlane.field_72336_d + pairTeleportPlane.field_72340_a) / 2.0D;
/* 386 */               double destY = (pairTeleportPlane.field_72337_e + pairTeleportPlane.field_72338_b) / 2.0D;
/* 387 */               double destZ = (pairTeleportPlane.field_72334_f + pairTeleportPlane.field_72339_c) / 2.0D;
/*     */               
/* 389 */               double x = destX - particle.field_187126_f + appliedOffset[0];
/* 390 */               double y = destY - particle.field_187127_g + appliedOffset[1];
/* 391 */               double z = destZ - particle.field_187128_h + appliedOffset[2];
/* 392 */               particle.field_187126_f += x;
/* 393 */               particle.field_187127_g += y;
/* 394 */               particle.field_187128_h += z;
/* 395 */               particle.field_187123_c += x;
/* 396 */               particle.field_187124_d += y;
/* 397 */               particle.field_187125_e += z;
/* 398 */               particle.func_187109_b(particle.field_187126_f, particle.field_187127_g, particle.field_187128_h);
/* 399 */               particle.field_187129_i = appliedMotion[0];
/* 400 */               particle.field_187130_j = appliedMotion[1];
/* 401 */               particle.field_187131_k = appliedMotion[2];
/* 402 */               if (isRain) {
/*     */                 
/* 404 */                 particle.field_187129_i *= 5.0D;
/* 405 */                 particle.field_187130_j *= 5.0D;
/* 406 */                 particle.field_187131_k *= 5.0D;
/*     */               } 
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void terminate() {
/* 417 */     if (isAgainstWall())
/*     */     {
/* 419 */       for (Entity ent : this.lastScanEntities) {
/*     */         
/* 421 */         if (ent.func_174813_aQ().func_72326_a(this.portalInsides)) {
/*     */           
/* 423 */           EnumFacing faceOn = getFaceOn();
/* 424 */           EntityHelper.putEntityWithinAABB(ent, this.flatPlane.func_72317_d(faceOn.func_82601_c() * 0.5D, faceOn.func_96559_d() * 0.5D, faceOn.func_82599_e() * 0.5D));
/* 425 */           ent.func_70107_b(ent.field_70165_t, ent.field_70163_u, ent.field_70161_v);
/*     */         } 
/* 427 */         WorldPortals.eventHandler.removeMonitoredEntity(ent, this);
/*     */       } 
/*     */     }
/* 430 */     if (hasPair()) {
/*     */       
/* 432 */       this.pair.setPair(null);
/* 433 */       setPair(null);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isValid() {
/* 439 */     return !this.firstUpdate;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isFirstUpdate() {
/* 444 */     return this.firstUpdate;
/*     */   }
/*     */ 
/*     */   
/*     */   public void forceFirstUpdate() {
/* 449 */     this.firstUpdate = true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean isAgainstWall() {
/* 455 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   private AxisAlignedBB createPlaneAround(double size) {
/* 460 */     return createPlaneAround(getPosition(), size);
/*     */   }
/*     */ 
/*     */   
/*     */   private AxisAlignedBB createPlaneAround(Vec3d pos, double size) {
/* 465 */     double halfW = this.width / 2.0D;
/* 466 */     double halfH = this.height / 2.0D;
/*     */     
/* 468 */     AxisAlignedBB plane = new AxisAlignedBB(pos.field_72450_a - halfW, pos.field_72448_b - halfH, pos.field_72449_c - size, pos.field_72450_a + halfW, pos.field_72448_b + halfH, pos.field_72449_c + size);
/* 469 */     EnumFacing faceOn = getFaceOn();
/* 470 */     if (faceOn.func_176740_k() == EnumFacing.Axis.Y)
/*     */     {
/* 472 */       plane = EntityHelper.rotateAABB(EnumFacing.Axis.X, plane, (faceOn == EnumFacing.UP) ? -90.0D : 90.0D, pos.field_72450_a, pos.field_72448_b, pos.field_72449_c);
/*     */     }
/* 474 */     plane = EntityHelper.rotateAABB(EnumFacing.Axis.Y, plane, (faceOn.func_176740_k() == EnumFacing.Axis.X) ? 90.0D : ((faceOn.func_176740_k() == EnumFacing.Axis.Y && getUpDir().func_176740_k() == EnumFacing.Axis.X) ? 90.0D : 0.0D), pos.field_72450_a, pos.field_72448_b, pos.field_72449_c).func_72317_d((faceOn.func_82601_c() * getPlaneOffset()), (faceOn.func_96559_d() * getPlaneOffset()), (faceOn.func_82599_e() * getPlaneOffset()));
/* 475 */     return plane;
/*     */   }
/*     */ 
/*     */   
/*     */   public AxisAlignedBB getCollisionRemovalAabbForEntity(Entity ent) {
/* 480 */     double max = Math.max(Math.max(ent.field_70130_N, ent.field_70131_O) + Math.sqrt(ent.field_70159_w * ent.field_70159_w + ent.field_70181_x * ent.field_70181_x + ent.field_70179_y * ent.field_70179_y), 1.0D);
/* 481 */     EnumFacing faceOn = getFaceOn();
/* 482 */     return this.flatPlane.func_72321_a(faceOn.func_82601_c() * -max, faceOn.func_96559_d() * -max, faceOn.func_82599_e() * -max);
/*     */   }
/*     */ 
/*     */   
/*     */   public AxisAlignedBB getPortalInsides(Entity ent) {
/* 487 */     if (isAgainstWall() && ent instanceof net.minecraft.entity.player.EntityPlayer) {
/*     */       
/* 489 */       EnumFacing faceOn = getFaceOn();
/* 490 */       float offset = Math.min(0.05F, (float)Math.abs((this.flatPlane.field_72340_a - ent.field_70165_t) * faceOn.func_82601_c() + (this.flatPlane.field_72338_b - ent.field_70163_u) * faceOn.func_96559_d() + (this.flatPlane.field_72339_c - ent.field_70161_v) * faceOn.func_82599_e()));
/* 491 */       return this.portalInsides.func_72317_d((faceOn.func_82601_c() * offset), (faceOn.func_96559_d() * offset), (faceOn.func_82599_e() * offset));
/*     */     } 
/* 493 */     return this.portalInsides;
/*     */   }
/*     */ 
/*     */   
/*     */   public AxisAlignedBB getPlane() {
/* 498 */     return this.plane;
/*     */   }
/*     */ 
/*     */   
/*     */   private void setupAABBs() {
/* 503 */     EnumFacing faceOn = getFaceOn();
/* 504 */     this.plane = createPlaneAround(0.0125D);
/* 505 */     this.flatPlane = createPlaneAround(0.0D);
/* 506 */     this.scanRange = this.flatPlane.func_72321_a((faceOn.func_82601_c() * getScanDistance()), (faceOn.func_96559_d() * getScanDistance()), (faceOn.func_82599_e() * getScanDistance()));
/* 507 */     this.portalInsides = this.flatPlane.func_72321_a(faceOn.func_82601_c() * -100.0D, faceOn.func_96559_d() * -100.0D, faceOn.func_82599_e() * -100.0D);
/*     */   }
/*     */ 
/*     */   
/*     */   public AxisAlignedBB getFlatPlane() {
/* 512 */     return this.flatPlane;
/*     */   }
/*     */ 
/*     */   
/*     */   public AxisAlignedBB getTeleportPlane(float offset) {
/* 517 */     if (offset != 0.0F) {
/*     */       
/* 519 */       EnumFacing faceOn = getFaceOn();
/* 520 */       return this.flatPlane.func_72317_d((faceOn.func_82601_c() * offset), (faceOn.func_96559_d() * offset), (faceOn.func_82599_e() * offset));
/*     */     } 
/* 522 */     return this.flatPlane;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean getCullRender() {
/* 527 */     return !this.renderAll;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void setCullRender(boolean flag) {
/* 533 */     this.renderAll = !flag;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canTeleportEntities() {
/* 538 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public HashSet<AxisAlignedBB> getCollisionBoundaries() {
/* 543 */     if (this.collisions == null) {
/*     */       
/* 545 */       this.collisions = new HashSet<>(4);
/*     */       
/* 547 */       if (canCollideWithBorders()) {
/*     */         
/* 549 */         double size = 0.0125D;
/* 550 */         AxisAlignedBB plane = this.flatPlane;
/*     */         
/* 552 */         if (plane.field_72336_d - plane.field_72340_a > size * 3.0D) {
/*     */           
/* 554 */           this.collisions.add(new AxisAlignedBB(plane.field_72336_d, plane.field_72338_b, plane.field_72339_c, plane.field_72336_d + size, plane.field_72337_e, plane.field_72334_f));
/* 555 */           this.collisions.add(new AxisAlignedBB(plane.field_72340_a - size, plane.field_72338_b, plane.field_72339_c, plane.field_72340_a, plane.field_72337_e, plane.field_72334_f));
/*     */         } 
/* 557 */         if (plane.field_72337_e - plane.field_72338_b > size * 3.0D) {
/*     */           
/* 559 */           this.collisions.add(new AxisAlignedBB(plane.field_72340_a, plane.field_72337_e, plane.field_72339_c, plane.field_72336_d, plane.field_72337_e + size, plane.field_72334_f));
/* 560 */           this.collisions.add(new AxisAlignedBB(plane.field_72340_a, plane.field_72338_b - size, plane.field_72339_c, plane.field_72336_d, plane.field_72338_b, plane.field_72334_f));
/*     */         } 
/* 562 */         if (plane.field_72334_f - plane.field_72339_c > size * 3.0D) {
/*     */           
/* 564 */           this.collisions.add(new AxisAlignedBB(plane.field_72340_a, plane.field_72338_b, plane.field_72334_f, plane.field_72336_d, plane.field_72337_e, plane.field_72334_f + size));
/* 565 */           this.collisions.add(new AxisAlignedBB(plane.field_72340_a, plane.field_72338_b, plane.field_72339_c - size, plane.field_72336_d, plane.field_72337_e, plane.field_72339_c));
/*     */         } 
/*     */       } 
/*     */     } 
/* 569 */     return this.collisions;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean hasPair() {
/* 574 */     return (this.pair != null && this.pair.position.field_72448_b > 0.0D);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setPair(WorldPortal portal) {
/* 579 */     if (this.pair != portal) {
/*     */       
/* 581 */       this.pair = portal;
/* 582 */       if (this.pair != null)
/*     */       {
/* 584 */         this.quaternionFormula = QuaternionFormula.createFromPlanes(getFaceOn(), getUpDir(), this.pair.getFaceOn(), this.pair.getUpDir());
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public WorldPortal getPair() {
/* 591 */     return this.pair;
/*     */   }
/*     */ 
/*     */   
/*     */   public void setPosition(Vec3d v) {
/* 596 */     this.position = v;
/* 597 */     this.posBlock = new BlockPos(v);
/* 598 */     setupAABBs();
/*     */   }
/*     */ 
/*     */   
/*     */   public Vec3d getPosition() {
/* 603 */     return this.position;
/*     */   }
/*     */ 
/*     */   
/*     */   public QuaternionFormula getQuaternionFormula() {
/* 608 */     return (this.pair != null) ? this.quaternionFormula : QuaternionFormula.NO_ROTATION;
/*     */   }
/*     */ 
/*     */   
/*     */   public NBTTagCompound write(NBTTagCompound tag) {
/* 613 */     return writePair(writeSelf(tag));
/*     */   }
/*     */ 
/*     */   
/*     */   public NBTTagCompound writeSelf(NBTTagCompound tag) {
/* 618 */     tag.func_74776_a("width", this.width);
/* 619 */     tag.func_74776_a("height", this.height);
/*     */     
/* 621 */     tag.func_74768_a("faceOn", this.faceOn.func_176745_a());
/* 622 */     tag.func_74768_a("up", this.upDir.func_176745_a());
/*     */     
/* 624 */     tag.func_74780_a("posX", this.position.field_72450_a);
/* 625 */     tag.func_74780_a("posY", this.position.field_72448_b);
/* 626 */     tag.func_74780_a("posZ", this.position.field_72449_c);
/*     */     
/* 628 */     tag.func_74768_a("time", this.time);
/*     */     
/* 630 */     return tag;
/*     */   }
/*     */ 
/*     */   
/*     */   public NBTTagCompound writePair(NBTTagCompound tag) {
/* 635 */     if (hasPair())
/*     */     {
/* 637 */       tag.func_74782_a("pair", (NBTBase)this.pair.writeSelf(new NBTTagCompound()));
/*     */     }
/* 639 */     return tag;
/*     */   }
/*     */ 
/*     */   
/*     */   public void read(NBTTagCompound tag) {
/* 644 */     readSelf(tag);
/* 645 */     readPair(tag);
/*     */   }
/*     */ 
/*     */   
/*     */   public void readSelf(NBTTagCompound tag) {
/* 650 */     setSize(tag.func_74760_g("width"), tag.func_74760_g("height"));
/* 651 */     setFace(EnumFacing.func_82600_a(tag.func_74762_e("faceOn")), EnumFacing.func_82600_a(tag.func_74762_e("up")));
/* 652 */     setPosition(new Vec3d(tag.func_74769_h("posX"), tag.func_74769_h("posY"), tag.func_74769_h("posZ")));
/*     */     
/* 654 */     this.time = tag.func_74762_e("time");
/*     */     
/* 656 */     this.firstUpdate = true;
/*     */   }
/*     */ 
/*     */   
/*     */   public void readPair(NBTTagCompound tag) {
/* 661 */     if (tag.func_74764_b("pair"))
/*     */     {
/* 663 */       setPair(createFakeInstance(tag.func_74775_l("pair")));
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public abstract <T extends WorldPortal> T createFakeInstance(NBTTagCompound paramNBTTagCompound);
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void handleClientEntityTeleport(Entity ent, float[] rotations) {
/* 672 */     if (ent == (Minecraft.func_71410_x()).field_71439_g) {
/*     */       
/* 674 */       WorldPortals.eventHandlerClient.prevCameraRoll = WorldPortals.eventHandlerClient.cameraRoll = rotations[2];
/* 675 */       WorldPortals.channel.sendToServer((AbstractPacket)new PacketEntityLocation(ent));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean shouldRenderFront(Entity viewer, float partialTicks) {
/* 682 */     Vec3d position = RendererHelper.getCameraPosition(viewer, partialTicks);
/* 683 */     return (!getCullRender() || (this.faceOn.func_82601_c() < 0 && position.field_72450_a < this.flatPlane.field_72340_a) || (this.faceOn.func_82601_c() > 0 && position.field_72450_a > this.flatPlane.field_72340_a) || (this.faceOn
/* 684 */       .func_96559_d() < 0 && position.field_72448_b < this.flatPlane.field_72338_b) || (this.faceOn.func_96559_d() > 0 && position.field_72448_b > this.flatPlane.field_72338_b) || (this.faceOn
/* 685 */       .func_82599_e() < 0 && position.field_72449_c < this.flatPlane.field_72339_c) || (this.faceOn.func_82599_e() > 0 && position.field_72449_c > this.flatPlane.field_72339_c));
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public int getRenderDistanceChunks() {
/* 691 */     return (iChunUtil.config.renderDistanceChunks == 0) ? (Minecraft.func_71410_x()).field_71474_y.field_151451_c : iChunUtil.config.renderDistanceChunks;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/common/portal/WorldPortal.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */