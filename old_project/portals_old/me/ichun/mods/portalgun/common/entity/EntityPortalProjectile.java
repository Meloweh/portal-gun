/*     */ package me.ichun.mods.portalgun.common.entity;
/*     */ 
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.core.ChunkLoadHandler;
/*     */ import me.ichun.mods.portalgun.common.core.SoundIndex;
/*     */ import me.ichun.mods.portalgun.common.portal.PortalGunHelper;
/*     */ import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.material.Material;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.inventory.EntityEquipmentSlot;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.network.datasync.DataParameter;
/*     */ import net.minecraft.network.datasync.DataSerializers;
/*     */ import net.minecraft.network.datasync.EntityDataManager;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.EnumHand;
/*     */ import net.minecraft.util.EnumParticleTypes;
/*     */ import net.minecraft.util.SoundCategory;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.RayTraceResult;
/*     */ import net.minecraft.util.math.Rotations;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ public class EntityPortalProjectile extends Entity {
/*  36 */   private static final DataParameter<Integer> COLOUR = EntityDataManager.func_187226_a(EntityPortalProjectile.class, DataSerializers.field_187192_b);
/*  37 */   private static final DataParameter<Integer> SHOOTER = EntityDataManager.func_187226_a(EntityPortalProjectile.class, DataSerializers.field_187192_b);
/*  38 */   private static final DataParameter<Integer> DISTANCE = EntityDataManager.func_187226_a(EntityPortalProjectile.class, DataSerializers.field_187192_b);
/*  39 */   private static final DataParameter<BlockPos> SPAWN_POS = EntityDataManager.func_187226_a(EntityPortalProjectile.class, DataSerializers.field_187200_j);
/*  40 */   private static final DataParameter<Rotations> VELOCITY = EntityDataManager.func_187226_a(EntityPortalProjectile.class, DataSerializers.field_187199_i);
/*     */   
/*     */   public int age;
/*     */   
/*     */   public int portalWidth;
/*     */   
/*     */   public int portalHeight;
/*     */   
/*     */   public PortalInfo portalInfo;
/*     */   
/*     */   public EntityLivingBase shooter;
/*     */ 
/*     */   
/*     */   public EntityPortalProjectile(World worldIn) {
/*  54 */     super(worldIn);
/*     */     
/*  56 */     func_70105_a(0.3F, 0.3F);
/*     */     
/*  58 */     this.portalWidth = 1;
/*  59 */     this.portalHeight = 2;
/*  60 */     this.portalInfo = null;
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityPortalProjectile(World worldIn, Entity shooter, int width, int height, PortalInfo info, int distance) {
/*  65 */     this(worldIn);
/*     */     
/*  67 */     if (shooter instanceof EntityLivingBase) {
/*     */       
/*  69 */       func_184212_Q().func_187227_b(SHOOTER, Integer.valueOf(shooter.func_145782_y()));
/*  70 */       this.shooter = (EntityLivingBase)shooter;
/*     */     } 
/*     */     
/*  73 */     this.portalWidth = width;
/*  74 */     this.portalHeight = height;
/*  75 */     this.portalInfo = info;
/*     */     
/*  77 */     func_184212_Q().func_187227_b(COLOUR, Integer.valueOf(this.portalInfo.colour));
/*  78 */     func_184212_Q().func_187227_b(DISTANCE, Integer.valueOf(distance));
/*     */     
/*  80 */     Vec3d location = EntityHelper.getEntityPositionEyes(shooter, 1.0F);
/*  81 */     Vec3d look = shooter.func_70676_i(1.0F).func_72432_b();
/*  82 */     func_70012_b(location.field_72450_a, location.field_72448_b, location.field_72449_c, shooter.field_70177_z, 0.0F);
/*  83 */     double velo = 4.98D + Math.random() * 0.02D;
/*  84 */     EntityHelper.setVelocity(this, look.field_72450_a * velo, look.field_72448_b * velo, look.field_72449_c * velo);
/*  85 */     func_184212_Q().func_187227_b(SPAWN_POS, new BlockPos((float)this.field_70165_t, (float)this.field_70163_u, (float)this.field_70161_v));
/*  86 */     func_184212_Q().func_187227_b(VELOCITY, new Rotations((float)this.field_70159_w, (float)this.field_70181_x, (float)this.field_70179_y));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70088_a() {
/*  92 */     func_184212_Q().func_187214_a(COLOUR, Integer.valueOf(16777215));
/*  93 */     func_184212_Q().func_187214_a(SHOOTER, Integer.valueOf(-1));
/*  94 */     func_184212_Q().func_187214_a(DISTANCE, Integer.valueOf(10000));
/*  95 */     func_184212_Q().func_187214_a(SPAWN_POS, BlockPos.field_177992_a);
/*  96 */     func_184212_Q().func_187214_a(VELOCITY, new Rotations(0.0F, 0.0F, 0.0F));
/*     */   }
/*     */ 
/*     */   
/*     */   public void setColour(int i) {
/* 101 */     func_184212_Q().func_187227_b(COLOUR, Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public int getColour() {
/* 106 */     return ((Integer)func_184212_Q().func_187225_a(COLOUR)).intValue();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean func_70112_a(double distance) {
/* 113 */     double d0 = func_174813_aQ().func_72320_b() * 20.0D;
/*     */     
/* 115 */     if (Double.isNaN(d0))
/*     */     {
/* 117 */       d0 = 1.0D;
/*     */     }
/*     */     
/* 120 */     d0 = d0 * 64.0D * func_184183_bd();
/* 121 */     return (distance < d0 * d0);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70071_h_() {
/* 127 */     super.func_70071_h_();
/* 128 */     if (this.age > PortalGun.config.maxShootDistance / 5.0D + 10.0D || func_70011_f(((BlockPos)func_184212_Q().func_187225_a(SPAWN_POS)).func_177958_n(), ((BlockPos)func_184212_Q().func_187225_a(SPAWN_POS)).func_177956_o(), ((BlockPos)func_184212_Q().func_187225_a(SPAWN_POS)).func_177952_p()) > (PortalGun.config.maxShootDistance + 5)) {
/*     */       
/* 130 */       func_70106_y();
/*     */       return;
/*     */     } 
/* 133 */     if (this.field_70170_p.field_72995_K) {
/*     */       
/* 135 */       if (this.age == 0) {
/*     */         
/* 137 */         func_70012_b(((BlockPos)func_184212_Q().func_187225_a(SPAWN_POS)).func_177958_n(), ((BlockPos)func_184212_Q().func_187225_a(SPAWN_POS)).func_177956_o(), ((BlockPos)func_184212_Q().func_187225_a(SPAWN_POS)).func_177952_p(), this.field_70177_z, this.field_70125_A);
/* 138 */         this.field_70159_w = ((Rotations)func_184212_Q().func_187225_a(VELOCITY)).func_179415_b();
/* 139 */         this.field_70181_x = ((Rotations)func_184212_Q().func_187225_a(VELOCITY)).func_179416_c();
/* 140 */         this.field_70179_y = ((Rotations)func_184212_Q().func_187225_a(VELOCITY)).func_179413_d();
/*     */       } 
/* 142 */       if (this.shooter == null && ((Integer)func_184212_Q().func_187225_a(SHOOTER)).intValue() >= 0) {
/*     */         
/* 144 */         Entity ent = this.field_70170_p.func_73045_a(((Integer)func_184212_Q().func_187225_a(SHOOTER)).intValue());
/* 145 */         if (ent instanceof EntityLivingBase) {
/*     */           
/* 147 */           this.shooter = (EntityLivingBase)ent;
/*     */         }
/*     */         else {
/*     */           
/* 151 */           func_184212_Q().func_187227_b(SHOOTER, Integer.valueOf(-1));
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 156 */     Vec3d vec31 = new Vec3d(this.field_70165_t, this.field_70163_u, this.field_70161_v);
/* 157 */     Vec3d vec3 = new Vec3d(this.field_70165_t + this.field_70159_w, this.field_70163_u + this.field_70181_x, this.field_70161_v + this.field_70179_y);
/* 158 */     RayTraceResult mop = EntityHelper.rayTraceBlocks(this.field_70170_p, 5.0D, vec31, vec3, (PortalGun.config.canFireThroughLiquid == 0), false, true, false);
/*     */     
/* 160 */     if (mop != null && mop.field_72313_a == RayTraceResult.Type.BLOCK) {
/*     */       
/* 162 */       BlockPos pos = mop.func_178782_a();
/* 163 */       IBlockState iblockstate1 = this.field_70170_p.func_180495_p(pos);
/* 164 */       Block block = iblockstate1.func_177230_c();
/*     */       
/* 166 */       if (iblockstate1.func_185904_a() != Material.field_151579_a)
/*     */       {
/* 168 */         block.func_180634_a(this.field_70170_p, pos, iblockstate1, this);
/*     */       }
/* 170 */       if (iblockstate1.func_185904_a() == Material.field_151592_s && PortalGun.config.canFireThroughGlass == 1) {
/*     */         
/* 172 */         func_70107_b(mop.field_72307_f.field_72450_a - this.field_70159_w * 0.9800000190734863D, mop.field_72307_f.field_72448_b - this.field_70181_x * 0.9800000190734863D, mop.field_72307_f.field_72449_c - this.field_70179_y * 0.9800000190734863D);
/*     */       
/*     */       }
/*     */       else {
/*     */         
/* 177 */         Vec3d lookDir = new Vec3d(EnumFacing.func_176733_a(this.field_70177_z).func_176730_m());
/* 178 */         EnumFacing lookEF = EnumFacing.func_176737_a((float)lookDir.field_72450_a, 0.0F, (float)lookDir.field_72449_c);
/* 179 */         if (!this.field_70170_p.field_72995_K)
/*     */         {
/* 181 */           if (PortalGunHelper.spawnPortal(this.field_70170_p, pos, mop.field_178784_b, lookEF, this.portalInfo, this.portalWidth, this.portalHeight, (PortalGun.config.canPortalsResizeWhenCreated == 1))) {
/*     */             
/* 183 */             if (this.shooter != null)
/*     */             {
/* 185 */               ItemStack is = ItemHandler.getUsableDualHandedItem(this.shooter);
/* 186 */               if (is.func_77978_p() != null) {
/*     */                 
/* 188 */                 NBTTagCompound tag = is.func_77978_p();
/* 189 */                 tag.func_74757_a("lastFired", this.portalInfo.isTypeA);
/* 190 */                 if (this.shooter instanceof EntityPlayer) {
/*     */                   
/* 192 */                   ((EntityPlayer)this.shooter).field_71071_by.func_70296_d();
/*     */                 }
/*     */                 else {
/*     */                   
/* 196 */                   this.shooter.func_184201_a((this.shooter.func_184586_b(EnumHand.MAIN_HAND) == is) ? EntityEquipmentSlot.MAINHAND : EntityEquipmentSlot.OFFHAND, is);
/*     */                 } 
/*     */               } 
/* 199 */               EntityHelper.playSoundAtEntity((Entity)this.shooter, this.portalInfo.isTypeA ? SoundIndex.p_portal_open_blue : SoundIndex.p_portal_open_red, this.shooter.func_184176_by(), 0.2F, 1.0F + (this.shooter.func_70681_au().nextFloat() - this.shooter.func_70681_au().nextFloat()) * 0.1F);
/*     */             }
/*     */           
/*     */           } else {
/*     */             
/* 204 */             if (this.shooter != null)
/*     */             {
/* 206 */               EntityHelper.playSoundAtEntity((Entity)this.shooter, SoundIndex.pg_portal_invalid_surface_swt, this.shooter.func_184176_by(), 0.2F, 1.0F + (this.shooter.func_70681_au().nextFloat() - this.shooter.func_70681_au().nextFloat()) * 0.1F);
/*     */             }
/* 208 */             EntityHelper.playSoundAtEntity(this, SoundIndex.p_portal_invalid_surface, SoundCategory.BLOCKS, 0.4F, 1.0F + (this.field_70146_Z.nextFloat() - this.field_70146_Z.nextFloat()) * 0.1F);
/*     */           } 
/*     */         }
/*     */         
/* 212 */         func_70106_y();
/*     */         
/*     */         return;
/*     */       } 
/*     */     } 
/* 217 */     this.field_70165_t += this.field_70159_w;
/* 218 */     this.field_70163_u += this.field_70181_x;
/* 219 */     this.field_70161_v += this.field_70179_y;
/*     */     
/* 221 */     if (func_70090_H())
/*     */     {
/* 223 */       for (int i1 = 0; i1 < 4; i1++) {
/*     */         
/* 225 */         float f8 = 0.25F;
/* 226 */         this.field_70170_p.func_175688_a(EnumParticleTypes.WATER_BUBBLE, this.field_70165_t - this.field_70159_w * f8, this.field_70163_u - this.field_70181_x * f8, this.field_70161_v - this.field_70179_y * f8, this.field_70159_w, this.field_70181_x, this.field_70179_y, new int[0]);
/*     */       } 
/*     */     }
/*     */     
/* 230 */     func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
/* 231 */     func_145775_I();
/*     */     
/* 233 */     this.age++;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70106_y() {
/* 239 */     super.func_70106_y();
/* 240 */     if (!this.field_70170_p.field_72995_K)
/*     */     {
/* 242 */       ChunkLoadHandler.removeTicket(this);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70037_a(NBTTagCompound tag) {
/* 249 */     setColour(tag.func_74762_e("colour"));
/*     */     
/* 251 */     this.portalWidth = tag.func_74762_e("portalWidth");
/* 252 */     this.portalHeight = tag.func_74762_e("portalHeight");
/* 253 */     this.portalInfo = (new PortalInfo()).readFromNBT(tag.func_74775_l("portalInfo"));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_70014_b(NBTTagCompound tag) {
/* 259 */     tag.func_74768_a("colour", getColour());
/*     */     
/* 261 */     tag.func_74768_a("portalWidth", this.portalWidth);
/* 262 */     tag.func_74768_a("portalHeight", this.portalHeight);
/* 263 */     tag.func_74782_a("portalInfo", (NBTBase)this.portalInfo.writeToNBT(new NBTTagCompound()));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean func_90999_ad() {
/* 270 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/entity/EntityPortalProjectile.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */