/*     */ package me.ichun.mods.portalgun.common.portal.world;
/*     */ 
/*     */ import java.util.HashSet;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
/*     */ import me.ichun.mods.portalgun.client.sound.PortalAmbienceSound;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.core.SoundIndex;
/*     */ import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.audio.ISound;
/*     */ import net.minecraft.client.entity.EntityPlayerSP;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.SoundCategory;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ import net.minecraft.world.IBlockAccess;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class PortalPlacement
/*     */   extends WorldPortal
/*     */ {
/*     */   private PortalInfo portal;
/*     */   public BlockPos[] portalSpots;
/*     */   public HashSet<BlockPos> compensatedSpots;
/*     */   public int pairTime;
/*     */   public boolean setup;
/*     */   public boolean destroyed;
/*     */   public boolean playedAmbience;
/*     */   public boolean playerIsIn;
/*     */   
/*     */   public PortalPlacement(World world) {
/*  45 */     super(world);
/*  46 */     this.portal = (new PortalInfo()).setInfo("Unknown", "Unknown", false);
/*  47 */     this.portalSpots = new BlockPos[0];
/*  48 */     this.compensatedSpots = new HashSet<>();
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalPlacement(World world, Vec3d position, EnumFacing faceOn, EnumFacing upDir, float width, float height, PortalInfo info, BlockPos[] portalSpots) {
/*  53 */     super(world, position, faceOn, upDir, width, height);
/*  54 */     this.portal = info;
/*  55 */     this.portalSpots = portalSpots;
/*  56 */     this.compensatedSpots = new HashSet<>();
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalInfo getPortal() {
/*  61 */     return this.portal;
/*     */   }
/*     */ 
/*     */   
/*     */   public void setPortal(PortalInfo info) {
/*  66 */     this.portal = info;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float getPlaneOffset() {
/*  72 */     return -0.5F;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean canCollideWithBorders() {
/*  78 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String owner() {
/*  84 */     return "PortalGun";
/*     */   }
/*     */ 
/*     */   
/*     */   public void setWorld(World world) {
/*  89 */     this.world = world;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean onLoad() {
/*  94 */     if (this.portal == null || this.portal.uuid.equals("Unknown") || this.portalSpots.length == 0)
/*     */     {
/*  96 */       return false;
/*     */     }
/*  98 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public void setPortalPair(PortalInfo info) {
/* 103 */     this.pairTime = 0;
/* 104 */     this.portal.setPair(info);
/* 105 */     if (this.portal.getPair() != null) {
/*     */       
/* 107 */       this.portal.getPair().setPair(this.portal);
/*     */       
/* 109 */       PortalPlacement pp = this.portal.getPair().getPortalPlacement(this.world);
/* 110 */       if (pp != null)
/*     */       {
/* 112 */         setPair(pp);
/* 113 */         pp.setPair(this);
/*     */       }
/*     */     
/*     */     }
/*     */     else {
/*     */       
/* 119 */       setPair(null);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean tick() {
/* 125 */     if (!this.setup || this.destroyed)
/*     */     {
/* 127 */       return true;
/*     */     }
/* 129 */     if (isFirstUpdate()) {
/*     */       
/* 131 */       for (BlockPos pos : this.portalSpots) {
/*     */         
/* 133 */         if (!pos.equals(this.portal.getPos())) {
/*     */           
/* 135 */           boolean flag = false;
/* 136 */           for (BlockPos compensated : this.compensatedSpots) {
/*     */             
/* 138 */             if (compensated.equals(pos)) {
/*     */ 
/*     */               
/* 141 */               flag = true;
/*     */               break;
/*     */             } 
/*     */           } 
/* 145 */           if (!flag) {
/*     */ 
/*     */ 
/*     */ 
/*     */             
/* 150 */             TileEntity te = this.world.func_175625_s(pos);
/* 151 */             if (te != null)
/*     */             {
/* 153 */               te.func_145834_a(this.world);
/*     */             }
/* 155 */             if (!(te instanceof TilePortalBase) || !((TilePortalBase)te).addPortal(this))
/*     */             {
/* 157 */               return false; } 
/*     */           } 
/*     */         } 
/*     */       } 
/* 161 */       if (this.world.field_72995_K) {
/*     */         
/* 163 */         firstUpdateClient();
/* 164 */         if (this.portal.getPair() != null)
/*     */         {
/* 166 */           PortalPlacement pp = this.portal.getPair().getPortalPlacement(this.world);
/* 167 */           if (pp != null)
/*     */           {
/* 169 */             setPortalPair(pp.getPortal());
/*     */           }
/*     */         }
/*     */       
/*     */       } else {
/*     */         
/* 175 */         setPortalPair(PortalGun.eventHandlerServer.getWorldSaveData(this.world.field_73011_w.getDimension()).findPair(this.portal));
/*     */       } 
/*     */     } 
/* 178 */     if (this.time == 0)
/*     */     {
/* 180 */       this.world.func_184148_a(null, (getPosition()).field_72450_a, (getPosition()).field_72448_b, (getPosition()).field_72449_c, this.portal.isTypeA ? SoundIndex.p_portal_open_blue : SoundIndex.p_portal_open_red, SoundCategory.BLOCKS, 0.4F, 1.0F + (this.world.field_73012_v.nextFloat() - this.world.field_73012_v.nextFloat()) * 0.1F);
/*     */     }
/* 182 */     updateWorldPortal();
/* 183 */     if (hasPair())
/*     */     {
/* 185 */       this.pairTime++;
/*     */     }
/* 187 */     for (BlockPos pos : this.compensatedSpots) {
/*     */       
/* 189 */       if (!this.world.isSideSolid(pos.func_177967_a(getFaceOn(), -1), getFaceOn()) || this.world.func_180495_p(pos).func_185904_a() instanceof net.minecraft.block.material.MaterialLiquid || this.world.func_180495_p(pos).func_185890_d((IBlockAccess)this.world, pos) != null)
/*     */       {
/* 191 */         remove(BlockPos.field_177992_a);
/*     */       }
/*     */     } 
/* 194 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean canEntityTeleport(Entity ent) {
/* 200 */     return !(ent instanceof me.ichun.mods.portalgun.common.entity.EntityPortalProjectile);
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void firstUpdateClient() {
/* 206 */     if (!this.playedAmbience) {
/*     */       
/* 208 */       this.playedAmbience = true;
/* 209 */       Minecraft.func_71410_x().func_147118_V().func_147682_a((ISound)new PortalAmbienceSound(SoundIndex.p_wpn_portal_ambient_lp, SoundCategory.BLOCKS, 0.003F, 1.0F, this));
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void handleClient() {
/* 217 */     super.handleClient();
/* 218 */     EntityPlayerSP entityPlayerSP = (Minecraft.func_71410_x()).field_71439_g;
/* 219 */     float offset = Math.min(0.325F, (float)Math.abs(((getFlatPlane()).field_72340_a - ((EntityPlayer)entityPlayerSP).field_70165_t) * getFaceOn().func_82601_c() + ((getFlatPlane()).field_72338_b - ((EntityPlayer)entityPlayerSP).field_70163_u) * getFaceOn().func_96559_d() + ((getFlatPlane()).field_72339_c - ((EntityPlayer)entityPlayerSP).field_70161_v) * getFaceOn().func_82599_e()));
/* 220 */     boolean playerIn = this.portalInsides.func_72317_d((getFaceOn().func_82601_c() * offset), (getFaceOn().func_96559_d() * offset), (getFaceOn().func_82599_e() * offset)).func_72326_a(entityPlayerSP.func_174813_aQ());
/* 221 */     if (playerIn != this.playerIsIn) {
/*     */       
/* 223 */       this.playerIsIn = playerIn;
/* 224 */       double motion = Math.sqrt(((EntityPlayer)entityPlayerSP).field_70159_w * ((EntityPlayer)entityPlayerSP).field_70159_w + ((EntityPlayer)entityPlayerSP).field_70181_x * ((EntityPlayer)entityPlayerSP).field_70181_x + ((EntityPlayer)entityPlayerSP).field_70179_y * ((EntityPlayer)entityPlayerSP).field_70179_y) * 0.1D;
/* 225 */       if (this.playerIsIn) {
/*     */         
/* 227 */         EntityHelper.playSoundAtEntity((Entity)entityPlayerSP, SoundIndex.p_portal_enter, entityPlayerSP.func_184176_by(), 0.01F, 1.0F + ((entityPlayerSP.func_130014_f_()).field_73012_v.nextFloat() - (entityPlayerSP.func_130014_f_()).field_73012_v.nextFloat()) * 0.1F + (float)motion);
/*     */       }
/*     */       else {
/*     */         
/* 231 */         EntityHelper.playSoundAtEntity((Entity)entityPlayerSP, SoundIndex.p_portal_exit, entityPlayerSP.func_184176_by(), 0.01F, 1.0F + ((entityPlayerSP.func_130014_f_()).field_73012_v.nextFloat() - (entityPlayerSP.func_130014_f_()).field_73012_v.nextFloat()) * 0.1F + (float)motion);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void handleClientEntityTeleport(Entity ent, float[] rotations) {
/* 240 */     if (ent == (Minecraft.func_71410_x()).field_71439_g) {
/*     */       
/* 242 */       PortalPlacement pp = this.portal.getPair().getPortalPlacement(this.world);
/* 243 */       if (pp != null)
/*     */       {
/* 245 */         pp.playerIsIn = true;
/*     */       }
/* 247 */       this.playerIsIn = false;
/*     */     } 
/* 249 */     super.handleClientEntityTeleport(ent, rotations);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean create() {
/* 254 */     for (BlockPos pos : this.portalSpots) {
/*     */       
/* 256 */       if (this.world.func_180495_p(pos).func_177230_c() == PortalGun.blockPortal) {
/*     */         
/* 258 */         TileEntity te = this.world.func_175625_s(pos);
/* 259 */         if (te instanceof TilePortalBase) {
/*     */           
/* 261 */           TilePortalBase portalBase = (TilePortalBase)te;
/* 262 */           if (portalBase.portals.get(getFaceOn()) != this)
/*     */           {
/* 264 */             portalBase.removePortal((PortalPlacement)portalBase.portals.get(getFaceOn()));
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/* 269 */     this.compensatedSpots.clear();
/* 270 */     for (BlockPos pos : this.portalSpots) {
/*     */       
/* 272 */       if (this.world.func_180495_p(pos).func_177230_c() != PortalGun.blockPortal)
/*     */       {
/* 274 */         if (this.world.func_190527_a(PortalGun.blockPortal, pos, true, getFaceOn(), null)) {
/*     */           
/* 276 */           this.world.func_180501_a(pos, PortalGun.blockPortal.func_176203_a(pos.equals(this.portalSpots[0]) ? 1 : 0), 2);
/*     */         } else {
/* 278 */           if (pos.equals(this.portalSpots[0]))
/*     */           {
/* 280 */             return false;
/*     */           }
/*     */ 
/*     */           
/* 284 */           this.compensatedSpots.add(pos);
/*     */         } 
/*     */       }
/* 287 */       TileEntity te = this.world.func_175625_s(pos);
/* 288 */       if (te instanceof TilePortalBase) {
/*     */         
/* 290 */         ((TilePortalBase)te).addPortal(this);
/*     */       }
/* 292 */       else if (!this.compensatedSpots.contains(pos)) {
/*     */         
/* 294 */         this.setup = true;
/* 295 */         remove(BlockPos.field_177992_a);
/* 296 */         return false;
/*     */       } 
/*     */     } 
/* 299 */     for (BlockPos pos : this.portalSpots)
/*     */     {
/* 301 */       this.world.func_175722_b(pos, PortalGun.blockPortal, false);
/*     */     }
/*     */     
/* 304 */     PortalGun.eventHandlerServer.updatePortalInfo(this.world, this.portal, false);
/* 305 */     this.setup = true;
/* 306 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public void addCompensationIfRequired(BlockPos pos) {
/* 311 */     if (!(this.world.func_175625_s(pos) instanceof TilePortalBase) && !this.compensatedSpots.contains(pos) && this.world.isSideSolid(pos.func_177967_a(getFaceOn(), -1), getFaceOn()) && !(this.world.func_180495_p(pos).func_185904_a() instanceof net.minecraft.block.material.MaterialLiquid) && this.world.func_180495_p(pos).func_185890_d((IBlockAccess)this.world, pos) == null)
/*     */     {
/* 313 */       this.compensatedSpots.add(pos);
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void remove(BlockPos callPos) {
/* 319 */     if (this.setup && !this.destroyed) {
/*     */       
/* 321 */       this.destroyed = true;
/* 322 */       if (this.portalSpots != null)
/*     */       {
/* 324 */         for (BlockPos pos : this.portalSpots) {
/*     */           
/* 326 */           if (!pos.equals(callPos)) {
/*     */ 
/*     */ 
/*     */ 
/*     */             
/* 331 */             TileEntity te = this.world.func_175625_s(pos);
/* 332 */             if (te instanceof TilePortalBase)
/*     */             {
/* 334 */               ((TilePortalBase)te).removePortal(this); } 
/*     */           } 
/*     */         } 
/*     */       }
/* 338 */       terminate();
/* 339 */       this.world.func_184148_a(null, (getPosition()).field_72450_a, (getPosition()).field_72448_b, (getPosition()).field_72449_c, SoundIndex.p_portal_fizzle, SoundCategory.BLOCKS, 0.4F, 1.0F + (this.world.field_73012_v.nextFloat() - this.world.field_73012_v.nextFloat()) * 0.1F);
/* 340 */       PortalGun.eventHandlerServer.updatePortalInfo(this.world, this.portal, true);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean isAgainstWall() {
/* 347 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean isValid() {
/* 353 */     if (this.setup && !this.destroyed) {
/*     */       
/* 355 */       boolean valid = (this.portalSpots != null);
/* 356 */       if (valid)
/*     */       {
/* 358 */         for (BlockPos pos : this.portalSpots) {
/*     */           
/* 360 */           if (!this.world.isSideSolid(pos.func_177967_a(getFaceOn(), -1), getFaceOn())) {
/*     */             
/* 362 */             valid = false;
/*     */             break;
/*     */           } 
/* 365 */           TileEntity te = this.world.func_175625_s(pos);
/* 366 */           if ((!(te instanceof TilePortalBase) || ((TilePortalBase)te).portals.get(getFaceOn()) != this) && !this.compensatedSpots.contains(pos)) {
/*     */             
/* 368 */             valid = false;
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       }
/* 373 */       return (valid && super.isValid());
/*     */     } 
/* 375 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public PortalPlacement createFakeInstance(NBTTagCompound tag) {
/* 382 */     PortalPlacement portal = new PortalPlacement(this.world);
/* 383 */     portal.readFromNBT(tag, true);
/* 384 */     return portal;
/*     */   }
/*     */ 
/*     */   
/*     */   public NBTTagCompound writeToNBT(NBTTagCompound tag) {
/* 389 */     write(tag);
/*     */     
/* 391 */     tag.func_74782_a("portal", (NBTBase)this.portal.writeToNBT(new NBTTagCompound()));
/* 392 */     if (hasPair()) {
/*     */       
/* 394 */       tag.func_74757_a("hasPair", true);
/* 395 */       tag.func_74782_a("infoPair", (NBTBase)this.portal.getPair().writeToNBT(new NBTTagCompound()));
/*     */     } 
/*     */     
/* 398 */     tag.func_74768_a("portalSpotsSize", this.portalSpots.length); int i;
/* 399 */     for (i = 0; i < this.portalSpots.length; i++) {
/*     */       
/* 401 */       tag.func_74768_a("portalSpot_" + i + "_X", this.portalSpots[i].func_177958_n());
/* 402 */       tag.func_74768_a("portalSpot_" + i + "_Y", this.portalSpots[i].func_177956_o());
/* 403 */       tag.func_74768_a("portalSpot_" + i + "_Z", this.portalSpots[i].func_177952_p());
/*     */     } 
/*     */     
/* 406 */     tag.func_74768_a("compensatedSpotsSize", this.compensatedSpots.size());
/* 407 */     i = 0;
/* 408 */     for (BlockPos com : this.compensatedSpots) {
/*     */       
/* 410 */       tag.func_74768_a("compensatedSpot_" + i + "_X", com.func_177958_n());
/* 411 */       tag.func_74768_a("compensatedSpot_" + i + "_Y", com.func_177956_o());
/* 412 */       tag.func_74768_a("compensatedSpot_" + i + "_Z", com.func_177952_p());
/* 413 */       i++;
/*     */     } 
/*     */     
/* 416 */     tag.func_74757_a("setup", this.setup);
/* 417 */     tag.func_74757_a("destroyed", this.destroyed);
/*     */     
/* 419 */     return tag;
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalPlacement readFromNBT(NBTTagCompound tag, boolean fake) {
/* 424 */     if (fake) {
/*     */       
/* 426 */       readSelf(tag);
/*     */     }
/*     */     else {
/*     */       
/* 430 */       read(tag);
/*     */     } 
/*     */     
/* 433 */     this.portal = (new PortalInfo()).readFromNBT(tag.func_74775_l("portal"));
/* 434 */     if (tag.func_74767_n("hasPair")) {
/*     */       
/* 436 */       this.portal.setPair((new PortalInfo()).readFromNBT(tag.func_74775_l("infoPair")));
/*     */     }
/*     */     else {
/*     */       
/* 440 */       this.portal.setPair(null);
/*     */     } 
/*     */     
/* 443 */     this.portalSpots = new BlockPos[tag.func_74762_e("portalSpotsSize")];
/* 444 */     for (int i = 0; i < this.portalSpots.length; i++)
/*     */     {
/* 446 */       this.portalSpots[i] = new BlockPos(tag.func_74762_e("portalSpot_" + i + "_X"), tag.func_74762_e("portalSpot_" + i + "_Y"), tag.func_74762_e("portalSpot_" + i + "_Z"));
/*     */     }
/*     */     
/* 449 */     this.compensatedSpots = new HashSet<>();
/* 450 */     int compensatedLength = tag.func_74762_e("compensatedSpotsSize");
/* 451 */     for (int j = 0; j < compensatedLength; j++)
/*     */     {
/* 453 */       this.compensatedSpots.add(new BlockPos(tag.func_74762_e("compensatedSpot_" + j + "_X"), tag.func_74762_e("compensatedSpot_" + j + "_Y"), tag.func_74762_e("compensatedSpot_" + j + "_Z")));
/*     */     }
/*     */     
/* 456 */     this.setup = tag.func_74767_n("setup");
/* 457 */     this.destroyed = tag.func_74767_n("destroyed");
/* 458 */     return this;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean equals(Object o) {
/* 464 */     if (o instanceof PortalPlacement) {
/*     */       
/* 466 */       PortalPlacement portal = (PortalPlacement)o;
/* 467 */       return (this.portalSpots.length == portal.portalSpots.length && this.portalSpots.length > 0 && this.portalSpots[0].equals(portal.portalSpots[0]) && this.portal.equals(portal.portal) && getWidth() == portal.getWidth() && getHeight() == portal.getHeight() && getFaceOn() == portal.getFaceOn());
/*     */     } 
/* 469 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void drawPlane(float partialTick) {
/* 476 */     GlStateManager.func_179094_E();
/* 477 */     float sizeProg = MathHelper.func_76131_a(((this.time - 1) + partialTick) / 5.0F, 0.0F, 1.0F);
/*     */     
/* 479 */     float scaleX = 0.5F * getWidth() * 0.95F * sizeProg;
/* 480 */     float scaleY = 0.5F * getHeight() * 0.95F * sizeProg;
/* 481 */     float scaleZ = 0.475F;
/* 482 */     double pushback = -0.491D;
/*     */     
/* 484 */     int horiOrient = ((getFaceOn().func_176740_k() == EnumFacing.Axis.Y) ? getUpDir() : getFaceOn()).func_176734_d().func_176736_b();
/* 485 */     GlStateManager.func_179114_b(((getFaceOn().func_176745_a() > 0) ? 180.0F : 0.0F) + -horiOrient * 90.0F, 0.0F, 1.0F, 0.0F);
/* 486 */     if (getFaceOn().func_176740_k() == EnumFacing.Axis.Y)
/*     */     {
/* 488 */       GlStateManager.func_179114_b((getFaceOn() == EnumFacing.UP) ? -90.0F : 90.0F, 1.0F, 0.0F, 0.0F);
/*     */     }
/* 490 */     GlStateManager.func_179137_b(0.0D, 0.0D, pushback);
/* 491 */     GlStateManager.func_179152_a(scaleX, scaleY, scaleZ);
/*     */     
/* 493 */     GlStateManager.func_187447_r(6);
/* 494 */     GlStateManager.func_187435_e(0.0F, 0.0F, 0.0F);
/* 495 */     double divisions = 50.0D;
/* 496 */     for (int i = 0; i <= divisions; i++) {
/*     */       
/* 498 */       double angle = 6.283185307179586D * i / divisions;
/* 499 */       GlStateManager.func_187435_e((float)Math.cos(angle), (float)Math.sin(angle), 0.0F);
/*     */     } 
/* 501 */     GlStateManager.func_187437_J();
/* 502 */     GlStateManager.func_179121_F();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/portal/world/PortalPlacement.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */