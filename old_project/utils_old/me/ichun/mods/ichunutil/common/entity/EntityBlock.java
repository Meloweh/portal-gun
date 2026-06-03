/*     */ package me.ichun.mods.ichunutil.common.entity;
/*     */ 
/*     */ import java.util.Iterator;
/*     */ import java.util.Set;
/*     */ import javax.annotation.Nullable;
/*     */ import me.ichun.mods.ichunutil.api.event.BlockEntityEvent;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketRequestBlockEntityData;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.MoverType;
/*     */ import net.minecraft.entity.item.EntityItem;
/*     */ import net.minecraft.init.Blocks;
/*     */ import net.minecraft.inventory.IInventory;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.network.datasync.DataParameter;
/*     */ import net.minecraft.network.datasync.DataSerializers;
/*     */ import net.minecraft.network.datasync.EntityDataManager;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.tileentity.TileEntityMobSpawner;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.common.MinecraftForge;
/*     */ import net.minecraftforge.fml.common.FMLCommonHandler;
/*     */ import net.minecraftforge.fml.common.eventhandler.Event;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ import net.minecraftforge.items.IItemHandler;
/*     */ 
/*     */ public class EntityBlock extends Entity {
/*  39 */   private static final DataParameter<Float> ROT_YAW = EntityDataManager.func_187226_a(EntityBlock.class, DataSerializers.field_187193_c);
/*  40 */   private static final DataParameter<Float> ROT_PITCH = EntityDataManager.func_187226_a(EntityBlock.class, DataSerializers.field_187193_c);
/*  41 */   private static final DataParameter<Boolean> CAN_ROTATE = EntityDataManager.func_187226_a(EntityBlock.class, DataSerializers.field_187198_h);
/*  42 */   private static final DataParameter<Integer> BEHAVIOUR = EntityDataManager.func_187226_a(EntityBlock.class, DataSerializers.field_187192_b);
/*  43 */   private static final DataParameter<BlockPos> ORIGIN = EntityDataManager.func_187226_a(EntityBlock.class, DataSerializers.field_187200_j);
/*     */   
/*     */   public EntityLivingBase creator;
/*     */   
/*     */   public float rotYaw;
/*     */   
/*     */   public float rotPitch;
/*     */   
/*     */   public float prevRotYaw;
/*     */   
/*     */   public float prevRotPitch;
/*     */   
/*     */   public double prevMotionX;
/*     */   
/*     */   public double prevMotionY;
/*     */   
/*     */   public double prevMotionZ;
/*     */   
/*     */   public int timeOnGround;
/*     */   public int timeExisting;
/*     */   public int timeout;
/*     */   public boolean canDropItems;
/*     */   public boolean requestedSetupPacket;
/*     */   public boolean setup;
/*     */   public IBlockState[][][] blocks;
/*     */   public NBTTagCompound[][][] tileEntityNBTs;
/*     */   public TileEntityMobSpawner[][][] mobSpawners;
/*     */   @SideOnly(Side.CLIENT)
/*     */   public TileEntity[][][] renderingTileEntities;
/*  72 */   public static float maxRotFac = 25.0F;
/*     */ 
/*     */   
/*     */   public EntityBlock(World world) {
/*  76 */     super(world);
/*  77 */     func_70105_a(0.95F, 0.95F);
/*     */     
/*  79 */     this.field_70156_m = true;
/*  80 */     this.field_70178_ae = true;
/*  81 */     this.canDropItems = true;
/*  82 */     this.blocks = new IBlockState[][][] { { { Blocks.field_150350_a.func_176223_P() } } };
/*  83 */     this.tileEntityNBTs = new NBTTagCompound[1][1][1];
/*     */   }
/*     */ 
/*     */   
/*     */   @Nullable
/*     */   public static EntityBlock createEntityBlock(World world, EntityLivingBase living, Set<BlockPos> poses) {
/*  89 */     return (MinecraftForge.EVENT_BUS.post((Event)new BlockEntityEvent.Pickup(world, living, poses)) || poses.isEmpty()) ? null : new EntityBlock(world, living, poses);
/*     */   }
/*     */ 
/*     */   
/*     */   private EntityBlock(World world, EntityLivingBase living, Set<BlockPos> poses) {
/*  94 */     this(world);
/*  95 */     this.creator = living;
/*     */     
/*  97 */     int lowX = Integer.MAX_VALUE;
/*  98 */     int lowY = Integer.MAX_VALUE;
/*  99 */     int lowZ = Integer.MAX_VALUE;
/*     */     
/* 101 */     int highX = Integer.MIN_VALUE;
/* 102 */     int highY = Integer.MIN_VALUE;
/* 103 */     int highZ = Integer.MIN_VALUE;
/*     */     
/* 105 */     for (BlockPos pos : poses) {
/*     */       
/* 107 */       if (pos.func_177958_n() < lowX)
/*     */       {
/* 109 */         lowX = pos.func_177958_n();
/*     */       }
/* 111 */       if (pos.func_177956_o() < lowY)
/*     */       {
/* 113 */         lowY = pos.func_177956_o();
/*     */       }
/* 115 */       if (pos.func_177952_p() < lowZ)
/*     */       {
/* 117 */         lowZ = pos.func_177952_p();
/*     */       }
/* 119 */       if (pos.func_177958_n() > highX)
/*     */       {
/* 121 */         highX = pos.func_177958_n();
/*     */       }
/* 123 */       if (pos.func_177956_o() > highY)
/*     */       {
/* 125 */         highY = pos.func_177956_o();
/*     */       }
/* 127 */       if (pos.func_177952_p() > highZ)
/*     */       {
/* 129 */         highZ = pos.func_177952_p();
/*     */       }
/*     */     } 
/*     */     
/* 133 */     int countX = highX - lowX + 1;
/* 134 */     int countY = highY - lowY + 1;
/* 135 */     int countZ = highZ - lowZ + 1;
/*     */     
/* 137 */     this.blocks = new IBlockState[countX][countY][countZ];
/* 138 */     this.tileEntityNBTs = new NBTTagCompound[countX][countY][countZ];
/* 139 */     this.mobSpawners = new TileEntityMobSpawner[countX][countY][countZ];
/*     */     
/* 141 */     world.restoringBlockSnapshots = true;
/* 142 */     for (BlockPos pos : poses) {
/*     */       
/* 144 */       IBlockState state = world.func_180495_p(pos);
/*     */       
/* 146 */       if (state.func_177230_c() != Blocks.field_150350_a) {
/*     */         
/* 148 */         this.blocks[highX - pos.func_177958_n()][highY - pos.func_177956_o()][highZ - pos.func_177952_p()] = state;
/*     */         
/* 150 */         TileEntity te = world.func_175625_s(pos);
/* 151 */         if (te != null && state.func_177230_c().hasTileEntity(state)) {
/*     */           
/* 153 */           world.func_175690_a(pos, state.func_177230_c().createTileEntity(world, state));
/*     */           
/* 155 */           this.tileEntityNBTs[highX - pos.func_177958_n()][highY - pos.func_177956_o()][highZ - pos.func_177952_p()] = new NBTTagCompound();
/* 156 */           te.func_189515_b(this.tileEntityNBTs[highX - pos.func_177958_n()][highY - pos.func_177956_o()][highZ - pos.func_177952_p()]);
/*     */           
/* 158 */           te.func_145843_s();
/*     */           
/* 160 */           TileEntity te1 = state.func_177230_c().createTileEntity(world, state);
/* 161 */           if (te instanceof TileEntityMobSpawner && te1 instanceof TileEntityMobSpawner) {
/*     */             
/* 163 */             te1.func_145839_a(this.tileEntityNBTs[highX - pos.func_177958_n()][highY - pos.func_177956_o()][highZ - pos.func_177952_p()]);
/* 164 */             this.mobSpawners[highX - pos.func_177958_n()][highY - pos.func_177956_o()][highZ - pos.func_177952_p()] = (TileEntityMobSpawner)te1;
/*     */           } 
/*     */         } 
/*     */       } 
/*     */       
/* 169 */       world.func_180501_a(pos, Blocks.field_150346_d.func_176223_P(), 2);
/*     */     } 
/* 171 */     world.restoringBlockSnapshots = false;
/*     */     
/* 173 */     for (BlockPos pos : poses)
/*     */     {
/* 175 */       world.func_175698_g(pos);
/*     */     }
/*     */     
/* 178 */     setSize();
/* 179 */     func_70012_b((lowX + countX / 2.0F), lowY + 0.025D, (lowZ + countZ / 2.0F), 0.0F, 0.0F);
/*     */     
/* 181 */     func_184212_Q().func_187227_b(ORIGIN, new BlockPos(lowX, lowY, lowZ));
/*     */   }
/*     */ 
/*     */   
/*     */   public void setSize() {
/* 186 */     func_70105_a(Math.max(this.blocks.length, (this.blocks[0][0]).length) - 0.05F, (this.blocks[0]).length - 0.05F);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70105_a(float width, float height) {
/* 192 */     float f2 = this.field_70130_N;
/* 193 */     this.field_70130_N = width;
/* 194 */     this.field_70131_O = height;
/* 195 */     if (this.blocks == null) {
/*     */       
/* 197 */       func_174826_a(new AxisAlignedBB((func_174813_aQ()).field_72340_a, (func_174813_aQ()).field_72338_b, (func_174813_aQ()).field_72339_c, (func_174813_aQ()).field_72340_a + this.field_70130_N, (func_174813_aQ()).field_72338_b + this.field_70131_O, (func_174813_aQ()).field_72339_c + this.field_70130_N));
/*     */     }
/*     */     else {
/*     */       
/* 201 */       func_174826_a(new AxisAlignedBB((func_174813_aQ()).field_72340_a, (func_174813_aQ()).field_72338_b, (func_174813_aQ()).field_72339_c, (func_174813_aQ()).field_72340_a + (this.blocks.length - 0.05F), (func_174813_aQ()).field_72338_b + ((this.blocks[0]).length - 0.05F), (func_174813_aQ()).field_72339_c + ((this.blocks[0][0]).length - 0.05F)));
/*     */     } 
/*     */     
/* 204 */     if (this.field_70130_N > f2 && !this.field_70148_d && !this.field_70170_p.field_72995_K)
/*     */     {
/* 206 */       func_70091_d(MoverType.SELF, (f2 - this.field_70130_N), 0.0D, (f2 - this.field_70130_N));
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean func_70112_a(double distance) {
/* 214 */     double d0 = func_174813_aQ().func_72320_b() * 20.0D;
/*     */     
/* 216 */     if (Double.isNaN(d0))
/*     */     {
/* 218 */       d0 = 1.0D;
/*     */     }
/*     */     
/* 221 */     d0 = d0 * 64.0D * func_184183_bd();
/* 222 */     return (distance < d0 * d0);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70107_b(double x, double y, double z) {
/* 228 */     this.field_70165_t = x;
/* 229 */     this.field_70163_u = y;
/* 230 */     this.field_70161_v = z;
/* 231 */     if (this.blocks == null) {
/*     */       
/* 233 */       float f = this.field_70130_N / 2.0F;
/* 234 */       float f1 = this.field_70131_O;
/* 235 */       func_174826_a(new AxisAlignedBB(x - f, y, z - f, x + f, y + f1, z + f));
/*     */     }
/*     */     else {
/*     */       
/* 239 */       float fx = (this.blocks.length - 0.05F) / 2.0F;
/* 240 */       float f1 = (this.blocks[0]).length - 0.05F;
/* 241 */       float fz = ((this.blocks[0][0]).length - 0.05F) / 2.0F;
/* 242 */       func_174826_a(new AxisAlignedBB(x - fx, y, z - fz, x + fx, y + f1, z + fz));
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void func_70088_a() {
/* 249 */     func_184212_Q().func_187214_a(ROT_YAW, Float.valueOf(this.field_70146_Z.nextFloat() * 2.0F * maxRotFac - maxRotFac));
/* 250 */     func_184212_Q().func_187214_a(ROT_PITCH, Float.valueOf(this.field_70146_Z.nextFloat() * 2.0F * maxRotFac - maxRotFac));
/* 251 */     func_184212_Q().func_187214_a(CAN_ROTATE, Boolean.valueOf(true));
/* 252 */     func_184212_Q().func_187214_a(BEHAVIOUR, Integer.valueOf(0));
/* 253 */     func_184212_Q().func_187214_a(ORIGIN, BlockPos.field_177992_a);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setRotFacYaw(float f) {
/* 258 */     func_184212_Q().func_187227_b(ROT_YAW, Float.valueOf(f));
/*     */   }
/*     */ 
/*     */   
/*     */   public float getRotFacYaw() {
/* 263 */     return ((Float)func_184212_Q().func_187225_a(ROT_YAW)).floatValue();
/*     */   }
/*     */ 
/*     */   
/*     */   public void setRotFacPitch(float f) {
/* 268 */     func_184212_Q().func_187227_b(ROT_PITCH, Float.valueOf(f));
/*     */   }
/*     */ 
/*     */   
/*     */   public float getRotFacPitch() {
/* 273 */     return ((Float)func_184212_Q().func_187225_a(ROT_PITCH)).floatValue();
/*     */   }
/*     */ 
/*     */   
/*     */   public void setCanRotate(boolean flag) {
/* 278 */     func_184212_Q().func_187227_b(CAN_ROTATE, Boolean.valueOf(flag));
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean getCanRotate() {
/* 283 */     return ((Boolean)func_184212_Q().func_187225_a(CAN_ROTATE)).booleanValue();
/*     */   }
/*     */ 
/*     */   
/*     */   public void setBehaviour(int i) {
/* 288 */     func_184212_Q().func_187227_b(BEHAVIOUR, Integer.valueOf(1));
/*     */   }
/*     */ 
/*     */   
/*     */   public int getBehaviour() {
/* 293 */     return ((Integer)func_184212_Q().func_187225_a(BEHAVIOUR)).intValue();
/*     */   }
/*     */ 
/*     */   
/*     */   public BlockPos getOrigin() {
/* 298 */     return (BlockPos)func_184212_Q().func_187225_a(ORIGIN);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70071_h_() {
/* 304 */     if (this.field_70170_p.field_72995_K && !this.setup) {
/*     */       
/* 306 */       if (!this.requestedSetupPacket) {
/*     */         
/* 308 */         this.requestedSetupPacket = true;
/* 309 */         iChunUtil.channel.sendToServer((AbstractPacket)new PacketRequestBlockEntityData(this));
/*     */       } 
/*     */       
/*     */       return;
/*     */     } 
/* 314 */     this.timeExisting++;
/*     */     
/* 316 */     if (!this.field_70170_p.field_72995_K && this.field_70163_u < -500.0D) {
/*     */       
/* 318 */       func_70106_y();
/*     */       
/*     */       return;
/*     */     } 
/* 322 */     this.field_70145_X = (this.timeExisting < this.timeout);
/*     */     
/* 324 */     this.prevRotYaw = this.rotYaw;
/* 325 */     this.prevRotPitch = this.rotPitch;
/* 326 */     this.field_70169_q = this.field_70165_t;
/* 327 */     this.field_70167_r = this.field_70163_u;
/* 328 */     this.field_70166_s = this.field_70161_v;
/*     */     
/* 330 */     if (!GrabHandler.isGrabbed(this, FMLCommonHandler.instance().getEffectiveSide())) {
/*     */       
/* 332 */       this.rotYaw += getRotFacYaw();
/* 333 */       this.rotPitch += getRotFacPitch();
/*     */     } 
/*     */     
/* 336 */     this.prevMotionX = this.field_70159_w;
/* 337 */     this.prevMotionY = this.field_70181_x;
/* 338 */     this.prevMotionZ = this.field_70179_y;
/*     */     
/* 340 */     this.field_70181_x -= 0.06D;
/*     */     
/* 342 */     func_70091_d(MoverType.SELF, this.field_70159_w, this.field_70181_x, this.field_70179_y);
/*     */     
/* 344 */     boolean setBlock = false;
/*     */     
/* 346 */     if (!GrabHandler.isGrabbed(this, FMLCommonHandler.instance().getEffectiveSide())) {
/*     */       
/* 348 */       if (this.field_70122_E && this.field_70173_aa > 2) {
/*     */         
/* 350 */         this.timeOnGround++;
/* 351 */         if (this.field_70181_x == 0.0D)
/*     */         {
/* 353 */           if (this.prevMotionY < -0.1D) {
/*     */             
/* 355 */             double minBounceFactor = Math.sqrt(1.3333333333333333D);
/* 356 */             float blockHardness = getAverageBlockHardness();
/* 357 */             double bounceFactor = (blockHardness < minBounceFactor) ? minBounceFactor : blockHardness;
/* 358 */             this.field_70181_x = this.prevMotionY * -(1.0D / 2.0D * bounceFactor);
/*     */             
/* 360 */             setRotFacYaw(this.field_70146_Z.nextFloat() * 2.0F * maxRotFac - maxRotFac);
/* 361 */             setRotFacPitch(this.field_70146_Z.nextFloat() * 2.0F * maxRotFac - maxRotFac);
/*     */           } 
/* 363 */           if (this.timeOnGround > 3) {
/*     */             
/* 365 */             setRotFacYaw(getRotFacYaw() * 0.6F);
/* 366 */             setRotFacPitch(getRotFacPitch() * 0.6F);
/*     */           } 
/* 368 */           this.field_70159_w *= 0.7D;
/* 369 */           this.field_70179_y *= 0.7D;
/*     */           
/* 371 */           if (Math.abs(this.prevMotionX) < 0.05D && Math.abs(this.prevMotionZ) < 0.05D && Math.abs(this.prevMotionY) < 0.05D && Math.abs(getRotFacYaw()) < 0.05D && Math.abs(getRotFacPitch()) < 0.05D)
/*     */           {
/* 373 */             setBlock = true;
/*     */           }
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 379 */         this.timeOnGround = 0;
/*     */       } 
/*     */       
/* 382 */       if (this.field_70159_w == 0.0D && this.prevMotionX != this.field_70159_w) {
/*     */         
/* 384 */         double minBounceFactor = Math.sqrt(1.3333333333333333D);
/* 385 */         float blockHardness = getAverageBlockHardness();
/* 386 */         double bounceFactor = 2.0D * ((blockHardness < minBounceFactor) ? minBounceFactor : blockHardness);
/* 387 */         this.field_70159_w = this.prevMotionX * -(1.0D / bounceFactor * bounceFactor);
/*     */         
/* 389 */         setRotFacYaw(this.field_70146_Z.nextFloat() * 2.0F * maxRotFac - maxRotFac);
/* 390 */         setRotFacPitch(this.field_70146_Z.nextFloat() * 2.0F * maxRotFac - maxRotFac);
/*     */       } 
/* 392 */       if (this.field_70179_y == 0.0D && this.prevMotionZ != this.field_70179_y)
/*     */       {
/* 394 */         double minBounceFactor = Math.sqrt(1.3333333333333333D);
/* 395 */         float blockHardness = getAverageBlockHardness();
/* 396 */         double bounceFactor = 2.0D * ((blockHardness < minBounceFactor) ? minBounceFactor : blockHardness);
/* 397 */         this.field_70179_y = this.prevMotionZ * -(1.0D / bounceFactor * bounceFactor);
/*     */         
/* 399 */         setRotFacYaw(this.field_70146_Z.nextFloat() * 2.0F * maxRotFac - maxRotFac);
/* 400 */         setRotFacPitch(this.field_70146_Z.nextFloat() * 2.0F * maxRotFac - maxRotFac);
/*     */       }
/*     */     
/* 403 */     } else if (!this.field_70170_p.field_72995_K) {
/*     */       
/* 405 */       for (int i = 0; i < this.mobSpawners.length; i++) {
/*     */         
/* 407 */         for (int j = (this.mobSpawners[i]).length - 1; j >= 0; j--) {
/*     */           
/* 409 */           for (int k = 0; k < (this.mobSpawners[i][j]).length; k++) {
/*     */             
/* 411 */             if (this.mobSpawners[i][j][k] != null) {
/*     */               
/* 413 */               BlockPos pos = new BlockPos(this.field_70165_t - ((func_174813_aQ()).field_72336_d - (func_174813_aQ()).field_72340_a + 0.05D) / 2.0D + this.blocks.length - i - 0.5D, this.field_70163_u + (this.blocks[i]).length - j - 0.5D, this.field_70161_v - ((func_174813_aQ()).field_72334_f - (func_174813_aQ()).field_72339_c + 0.05D) / 2.0D + (this.blocks[i][j]).length - k - 0.5D);
/* 414 */               TileEntityMobSpawner spawner = this.mobSpawners[i][j][k];
/* 415 */               spawner.func_145834_a(this.field_70170_p);
/* 416 */               spawner.func_174878_a(pos);
/*     */               
/* 418 */               spawner.func_73660_a();
/* 419 */               spawner.func_73660_a();
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 426 */     if (!this.field_70170_p.field_72995_K && (setBlock || this.timeExisting > 6000)) {
/*     */       
/* 428 */       func_70106_y();
/*     */       int i;
/* 430 */       for (i = 0; i < this.blocks.length; i++) {
/*     */         
/* 432 */         for (int j = (this.blocks[i]).length - 1; j >= 0; j--) {
/*     */           
/* 434 */           for (int k = 0; k < (this.blocks[i][j]).length; k++) {
/*     */             
/* 436 */             if (this.blocks[i][j][k] != null) {
/*     */               
/* 438 */               BlockPos pos = new BlockPos(this.field_70165_t - ((func_174813_aQ()).field_72336_d - (func_174813_aQ()).field_72340_a + 0.05D) / 2.0D + this.blocks.length - i - 0.5D, this.field_70163_u + (this.blocks[i]).length - j - 0.5D, this.field_70161_v - ((func_174813_aQ()).field_72334_f - (func_174813_aQ()).field_72339_c + 0.05D) / 2.0D + (this.blocks[i][j]).length - k - 0.5D);
/* 439 */               if (MinecraftForge.EVENT_BUS.post((Event)new BlockEntityEvent.Place(this.field_70170_p, this, this.creator, this.blocks[i][j][k], pos)) || (!this.field_70170_p.func_180501_a(pos, this.blocks[i][j][k], 2) && this.canDropItems)) {
/*     */                 
/* 441 */                 this.blocks[i][j][k].func_177230_c().func_176226_b(this.field_70170_p, pos, this.blocks[i][j][k], 0);
/*     */                 
/* 443 */                 if (this.tileEntityNBTs[i][j][k] != null && this.blocks[i][j][k].func_177230_c().hasTileEntity(this.blocks[i][j][k])) {
/*     */                   
/* 445 */                   TileEntity te = this.blocks[i][j][k].func_177230_c().createTileEntity(this.field_70170_p, this.blocks[i][j][k]);
/* 446 */                   if (te instanceof IInventory)
/*     */                   {
/* 448 */                     te.func_145839_a(this.tileEntityNBTs[i][j][k]);
/* 449 */                     handleIInventoryBreak((IInventory)te);
/*     */                   }
/* 451 */                   else if (te instanceof IItemHandler)
/*     */                   {
/* 453 */                     te.func_145839_a(this.tileEntityNBTs[i][j][k]);
/* 454 */                     handleIItemHandlerBreak((IItemHandler)te);
/*     */                   }
/*     */                 
/*     */                 } 
/* 458 */               } else if (this.tileEntityNBTs[i][j][k] != null && this.blocks[i][j][k].func_177230_c().hasTileEntity(this.blocks[i][j][k])) {
/*     */                 
/* 460 */                 TileEntity te = this.field_70170_p.func_175625_s(pos);
/*     */                 
/* 462 */                 if (te != null) {
/*     */                   
/* 464 */                   NBTTagCompound nbttagcompound = new NBTTagCompound();
/* 465 */                   te.func_189515_b(nbttagcompound);
/* 466 */                   Iterator<String> iterator = this.tileEntityNBTs[i][j][k].func_150296_c().iterator();
/*     */                   
/* 468 */                   while (iterator.hasNext()) {
/*     */                     
/* 470 */                     String s = iterator.next();
/* 471 */                     NBTBase nbtbase = this.tileEntityNBTs[i][j][k].func_74781_a(s);
/*     */                     
/* 473 */                     if (!s.equals("x") && !s.equals("y") && !s.equals("z"))
/*     */                     {
/* 475 */                       nbttagcompound.func_74782_a(s, nbtbase.func_74737_b());
/*     */                     }
/*     */                   } 
/*     */                   
/* 479 */                   te.func_145839_a(nbttagcompound);
/* 480 */                   te.func_70296_d();
/*     */                 } 
/*     */               } 
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/* 487 */       for (i = 0; i < this.blocks.length; i++) {
/*     */         
/* 489 */         for (int j = (this.blocks[i]).length - 1; j >= 0; j--) {
/*     */           
/* 491 */           for (int k = 0; k < (this.blocks[i][j]).length; k++) {
/*     */             
/* 493 */             if (this.blocks[i][j][k] != null) {
/*     */               
/* 495 */               BlockPos pos = new BlockPos(this.field_70165_t - ((func_174813_aQ()).field_72336_d - (func_174813_aQ()).field_72340_a + 0.05D) / 2.0D + this.blocks.length - i - 0.5D, this.field_70163_u + (this.blocks[i]).length - j - 0.5D, this.field_70161_v - ((func_174813_aQ()).field_72334_f - (func_174813_aQ()).field_72339_c + 0.05D) / 2.0D + (this.blocks[i][j]).length - k - 0.5D);
/* 496 */               this.field_70170_p.func_175722_b(pos, Blocks.field_150350_a, false);
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 503 */     this.field_70159_w *= 0.95D;
/* 504 */     this.field_70181_x *= 0.95D;
/* 505 */     this.field_70179_y *= 0.95D;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getAverageBlockHardness() {
/* 510 */     float hardness = 0.0F;
/* 511 */     int count = 0;
/* 512 */     for (int i = 0; i < this.blocks.length; i++) {
/*     */       
/* 514 */       for (int j = 0; j < (this.blocks[i]).length; j++) {
/*     */         
/* 516 */         for (int k = 0; k < (this.blocks[i][j]).length; k++) {
/*     */           
/* 518 */           if (this.blocks[i][j][k] != null) {
/*     */             
/* 520 */             hardness += (this.blocks[i][j][k].func_177230_c()).field_149782_v;
/* 521 */             count++;
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/* 526 */     return hardness / count;
/*     */   }
/*     */ 
/*     */   
/*     */   public void handleIItemHandlerBreak(IItemHandler var7) {
/* 531 */     if (var7 != null)
/*     */     {
/* 533 */       for (int var8 = 0; var8 < var7.getSlots(); var8++) {
/*     */         
/* 535 */         int tries = 0;
/* 536 */         while (tries < 200) {
/*     */           
/* 538 */           tries++;
/*     */           
/* 540 */           ItemStack var9 = var7.extractItem(var8, 32767, false);
/* 541 */           if (var9.func_190926_b() || var9.func_190916_E() <= 0) {
/*     */             break;
/*     */           }
/*     */ 
/*     */           
/* 546 */           float var10 = this.field_70146_Z.nextFloat() * 0.8F + 0.1F;
/* 547 */           float var11 = this.field_70146_Z.nextFloat() * 0.8F + 0.1F;
/* 548 */           float var12 = this.field_70146_Z.nextFloat() * 0.8F + 0.1F;
/* 549 */           EntityItem var14 = new EntityItem(this.field_70170_p, ((float)this.field_70165_t + var10), ((float)this.field_70163_u + var11), ((float)this.field_70161_v + var12), var9);
/* 550 */           float var15 = 0.05F;
/* 551 */           var14.field_70159_w = ((float)this.field_70146_Z.nextGaussian() * var15);
/* 552 */           var14.field_70181_x = ((float)this.field_70146_Z.nextGaussian() * var15 + 0.2F);
/* 553 */           var14.field_70179_y = ((float)this.field_70146_Z.nextGaussian() * var15);
/*     */           
/* 555 */           if (var9.func_77942_o())
/*     */           {
/* 557 */             var14.func_92059_d().func_77982_d(var9.func_77978_p().func_74737_b());
/*     */           }
/*     */           
/* 560 */           this.field_70170_p.func_72838_d((Entity)var14);
/*     */         } 
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void handleIInventoryBreak(IInventory var7) {
/* 568 */     if (var7 != null)
/*     */     {
/* 570 */       for (int var8 = 0; var8 < var7.func_70302_i_(); var8++) {
/*     */         
/* 572 */         ItemStack var9 = var7.func_70301_a(var8);
/*     */         
/* 574 */         if (!var9.func_190926_b()) {
/*     */           
/* 576 */           float var10 = this.field_70146_Z.nextFloat() * 0.8F + 0.1F;
/* 577 */           float var11 = this.field_70146_Z.nextFloat() * 0.8F + 0.1F;
/*     */ 
/*     */           
/* 580 */           for (float var12 = this.field_70146_Z.nextFloat() * 0.8F + 0.1F; var9.func_190916_E() > 0; this.field_70170_p.func_72838_d((Entity)var14)) {
/*     */             
/* 582 */             int var13 = this.field_70146_Z.nextInt(21) + 10;
/*     */             
/* 584 */             if (var13 > var9.func_190916_E())
/*     */             {
/* 586 */               var13 = var9.func_190916_E();
/*     */             }
/*     */             
/* 589 */             var9.func_190918_g(var13);
/* 590 */             EntityItem var14 = new EntityItem(this.field_70170_p, ((float)this.field_70165_t + var10), ((float)this.field_70163_u + var11), ((float)this.field_70161_v + var12), new ItemStack(var9.func_77973_b(), var13, var9.func_77952_i()));
/* 591 */             float var15 = 0.05F;
/* 592 */             var14.field_70159_w = ((float)this.field_70146_Z.nextGaussian() * var15);
/* 593 */             var14.field_70181_x = ((float)this.field_70146_Z.nextGaussian() * var15 + 0.2F);
/* 594 */             var14.field_70179_y = ((float)this.field_70146_Z.nextGaussian() * var15);
/*     */             
/* 596 */             if (var9.func_77942_o())
/*     */             {
/* 598 */               var14.func_92059_d().func_77982_d(var9.func_77978_p().func_74737_b());
/*     */             }
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void shatter() {
/* 608 */     if ((this.blocks.length != 1 || (this.blocks[0]).length != 1 || (this.blocks[0][0]).length != 1) && !this.field_70128_L) {
/*     */       
/* 610 */       func_70106_y();
/*     */       
/* 612 */       for (int i = 0; i < this.blocks.length; i++) {
/*     */         
/* 614 */         for (int j = 0; j < (this.blocks[i]).length; j++) {
/*     */           
/* 616 */           for (int k = 0; k < (this.blocks[i][j]).length; k++) {
/*     */             
/* 618 */             if (this.blocks[i][j][k] != null) {
/*     */               
/* 620 */               EntityBlock block = new EntityBlock(this.field_70170_p);
/* 621 */               block.creator = this.creator;
/* 622 */               block.blocks = new IBlockState[1][1][1];
/* 623 */               block.tileEntityNBTs = new NBTTagCompound[1][1][1];
/* 624 */               block.blocks[0][0][0] = this.blocks[i][j][k];
/* 625 */               block.tileEntityNBTs[0][0][0] = this.tileEntityNBTs[i][j][k];
/* 626 */               block.setSize();
/* 627 */               block.func_70012_b(this.field_70165_t - (this.field_70130_N / 2.0F) + i, this.field_70163_u + j, this.field_70161_v - (this.field_70130_N / 2.0F) + k, 0.0F, 0.0F);
/* 628 */               block.setCanRotate(block.getCanRotate());
/* 629 */               block.setBehaviour(block.getBehaviour());
/* 630 */               float randMag = 0.1F;
/* 631 */               this.field_70159_w += ((this.field_70146_Z.nextFloat() * 2.0F - 1.0F) * randMag);
/* 632 */               this.field_70181_x += ((this.field_70146_Z.nextFloat() * 2.0F - 1.0F) * randMag);
/* 633 */               this.field_70179_y += ((this.field_70146_Z.nextFloat() * 2.0F - 1.0F) * randMag);
/* 634 */               this.field_70170_p.func_72838_d(block);
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_70067_L() {
/* 645 */     return (this.timeExisting > this.timeout && !this.field_70128_L);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_70104_M() {
/* 651 */     return (this.timeExisting > this.timeout && !this.field_70128_L);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void func_70081_e(int par1) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public AxisAlignedBB func_70114_g(Entity entity) {
/* 662 */     return entity.func_174813_aQ();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public AxisAlignedBB func_70046_E() {
/* 668 */     return func_174813_aQ();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70037_a(NBTTagCompound tag) {
/* 674 */     this.timeExisting = tag.func_74762_e("timeExisting");
/*     */     
/* 676 */     setCanRotate(tag.func_74767_n("canRotate"));
/* 677 */     setBehaviour(tag.func_74762_e("behaviour"));
/*     */     
/* 679 */     if (tag.func_74762_e("lengthX") <= 0 || tag.func_74762_e("lengthY") <= 0 || tag.func_74762_e("lengthZ") <= 0) {
/*     */       
/* 681 */       this.blocks = new IBlockState[][][] { { { Blocks.field_150350_a.func_176223_P() } } };
/* 682 */       this.tileEntityNBTs = new NBTTagCompound[1][1][1];
/*     */     }
/*     */     else {
/*     */       
/* 686 */       this.blocks = new IBlockState[tag.func_74762_e("lengthX")][tag.func_74762_e("lengthY")][tag.func_74762_e("lengthZ")];
/* 687 */       this.tileEntityNBTs = new NBTTagCompound[tag.func_74762_e("lengthX")][tag.func_74762_e("lengthY")][tag.func_74762_e("lengthZ")];
/*     */     } 
/*     */     
/* 690 */     for (int i = 0; i < this.blocks.length; i++) {
/*     */       
/* 692 */       for (int j = 0; j < (this.blocks[i]).length; j++) {
/*     */         
/* 694 */         for (int k = 0; k < (this.blocks[i][j]).length; k++) {
/*     */           
/* 696 */           if (tag.func_74764_b("state_" + Integer.toString(i) + "_" + Integer.toString(j) + "_" + Integer.toString(k))) {
/*     */             
/* 698 */             this.blocks[i][j][k] = Block.func_149684_b(tag.func_74779_i("state_" + Integer.toString(i) + "_" + Integer.toString(j) + "_" + Integer.toString(k))).func_176203_a(tag.func_74771_c("meta_" + Integer.toString(i) + "_" + Integer.toString(j) + "_" + Integer.toString(k)) & 0xFF);
/*     */             
/* 700 */             if (this.blocks[i][j][k] != null && tag.func_74764_b("tileEnt_" + Integer.toString(i) + "_" + Integer.toString(j) + "_" + Integer.toString(k)))
/*     */             {
/* 702 */               this.tileEntityNBTs[i][j][k] = tag.func_74775_l("tileEnt_" + Integer.toString(i) + "_" + Integer.toString(j) + "_" + Integer.toString(k));
/*     */             }
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 709 */     setSize();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70014_b(NBTTagCompound tag) {
/* 715 */     tag.func_74768_a("timeExisting", this.timeExisting);
/*     */     
/* 717 */     tag.func_74757_a("canRotate", getCanRotate());
/* 718 */     tag.func_74768_a("behaviour", getBehaviour());
/*     */     
/* 720 */     tag.func_74768_a("lengthX", this.blocks.length);
/* 721 */     tag.func_74768_a("lengthY", (this.blocks[0]).length);
/* 722 */     tag.func_74768_a("lengthZ", (this.blocks[0][0]).length);
/*     */     
/* 724 */     for (int i = 0; i < this.blocks.length; i++) {
/*     */       
/* 726 */       for (int j = 0; j < (this.blocks[i]).length; j++) {
/*     */         
/* 728 */         for (int k = 0; k < (this.blocks[i][j]).length; k++) {
/*     */           
/* 730 */           if (this.blocks[i][j][k] != null) {
/*     */             
/* 732 */             Block block = this.blocks[i][j][k].func_177230_c();
/* 733 */             ResourceLocation resourcelocation = (ResourceLocation)Block.field_149771_c.func_177774_c(block);
/* 734 */             tag.func_74778_a("state_" + Integer.toString(i) + "_" + Integer.toString(j) + "_" + Integer.toString(k), resourcelocation.toString());
/* 735 */             tag.func_74774_a("meta_" + Integer.toString(i) + "_" + Integer.toString(j) + "_" + Integer.toString(k), (byte)block.func_176201_c(this.blocks[i][j][k]));
/*     */             
/* 737 */             if (this.tileEntityNBTs[i][j][k] != null)
/*     */             {
/* 739 */               tag.func_74782_a("tileEnt_" + Integer.toString(i) + "_" + Integer.toString(j) + "_" + Integer.toString(k), (NBTBase)this.tileEntityNBTs[i][j][k]);
/*     */             }
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean func_90999_ad() {
/* 751 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/entity/EntityBlock.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */