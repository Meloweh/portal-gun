/*     */ package portalgun.common.entity;
/*     */ 
/*     */ import amj;
/*     */ import anz;
/*     */ import bq;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.asm.SideOnly;
/*     */ import lh;
/*     */ import lq;
/*     */ import net.minecraftforge.common.ForgeDirection;
/*     */ import portalgun.common.PortalGun;
/*     */ import px;
/*     */ import qx;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ 
/*     */ public class EntityPedestal
/*     */   extends lq
/*     */ {
/*     */   public int prevUseTimer;
/*     */   public int pickupTimeout;
/*     */   public int firingTimeout;
/*     */   public int lastHit;
/*     */   public int timesHit;
/*     */   public double spawnX;
/*     */   public double spawnY;
/*     */   public double spawnZ;
/*     */   public byte yawLock;
/*     */   
/*     */   public EntityPedestal(xv world) {
/*  32 */     super(world);
/*     */     
/*  34 */     a(0.4F, 1.6F);
/*  35 */     this.al = true;
/*     */     
/*  37 */     this.prevUseTimer = -60;
/*     */     
/*  39 */     this.pickupTimeout = 0;
/*  40 */     this.firingTimeout = 0;
/*     */     
/*  42 */     this.lastHit = 0;
/*  43 */     this.timesHit = 0;
/*     */     
/*  45 */     this.spawnX = this.spawnY = this.spawnZ = 0.0D;
/*     */     
/*  47 */     this.yawLock = 0;
/*     */   }
/*     */ 
/*     */   
/*     */   public EntityPedestal(xv world, double d, double d1, double d2, int yawDir) {
/*  52 */     this(world);
/*  53 */     yawDir++;
/*  54 */     yawDir %= 4;
/*  55 */     float f = yawDir * 90.0F;
/*  56 */     this.spawnX = d;
/*  57 */     this.spawnY = d1;
/*  58 */     this.spawnZ = d2;
/*     */     
/*  60 */     b(d, d1, d2, f, 0.0F);
/*  61 */     setIsAimed();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a() {
/*  67 */     this.ag.a(16, new um(amj.y));
/*  68 */     this.ag.a(17, Integer.valueOf(0));
/*  69 */     this.ag.a(18, String.valueOf(""));
/*  70 */     this.ag.a(19, Integer.valueOf(-60));
/*  71 */     this.ag.a(20, Byte.valueOf((byte)1));
/*     */   }
/*     */ 
/*     */   
/*     */   public void setPortalGun(um is, qx player) {
/*  76 */     if (is != null && player != null) {
/*     */       
/*  78 */       this.ag.b(17, Integer.valueOf(PortalGun.getCHex(PortalGun.getOwnerName(player, player.bI.c) + ((is.b() instanceof portalgun.common.item.ItemPortalGunBlue) ? "1" : "2"))));
/*  79 */       this.ag.b(18, PortalGun.getOwnerName(player, player.bI.c));
/*     */     } 
/*  81 */     if (is == null) {
/*     */       
/*  83 */       is = new um(amj.y);
/*     */     }
/*     */     else {
/*     */       
/*  87 */       this.pickupTimeout = 5;
/*     */     } 
/*  89 */     this.ag.b(16, is);
/*     */   }
/*     */ 
/*     */   
/*     */   public um getPortalGun() {
/*  94 */     um is = this.ag.f(16);
/*  95 */     return (is.c == amj.y.cm) ? null : is;
/*     */   }
/*     */ 
/*     */   
/*     */   public void setColour(int i) {
/* 100 */     this.ag.b(17, Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public int getColour() {
/* 105 */     return this.ag.c(17);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setOwner(String own) {
/* 110 */     this.ag.b(18, own);
/*     */   }
/*     */ 
/*     */   
/*     */   public String getOwner() {
/* 115 */     return this.ag.e(18);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setUseTimer(int i) {
/* 120 */     this.ag.b(19, Integer.valueOf(i));
/*     */   }
/*     */ 
/*     */   
/*     */   public int getUseTimer() {
/* 125 */     return this.ag.c(19);
/*     */   }
/*     */ 
/*     */   
/*     */   public void setIsAimed() {
/* 130 */     float yaw = this.z;
/* 131 */     while (yaw < 0.0F)
/*     */     {
/* 133 */       yaw += 360.0F;
/*     */     }
/* 135 */     yaw %= 360.0F;
/* 136 */     this.ag.b(20, Byte.valueOf((byte)(int)(yaw / 90.0F)));
/*     */   }
/*     */ 
/*     */   
/*     */   public byte getAim() {
/* 141 */     return this.ag.a(20);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a(bq tag) {
/* 147 */     setPortalGun(um.a(tag.l("gun")), (qx)null);
/* 148 */     setColour(tag.e("rendColour"));
/* 149 */     setOwner(tag.i("owner"));
/* 150 */     setUseTimer(tag.e("useTimer"));
/*     */     
/* 152 */     this.firingTimeout = tag.e("firingTimeout");
/*     */     
/* 154 */     this.spawnX = tag.h("spawnX");
/* 155 */     this.spawnY = tag.h("spawnY");
/* 156 */     this.spawnZ = tag.h("spawnZ");
/*     */     
/* 158 */     this.z -= this.z % 90.0F;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void b(bq tag) {
/* 164 */     bq gunTag = new bq();
/* 165 */     if (getPortalGun() != null)
/*     */     {
/* 167 */       getPortalGun().b(gunTag);
/*     */     }
/* 169 */     tag.a("gun", gunTag);
/* 170 */     tag.a("rendColour", getColour());
/* 171 */     tag.a("owner", getOwner());
/*     */     
/* 173 */     tag.a("useTimer", getUseTimer());
/*     */     
/* 175 */     tag.a("firingTimeout", this.firingTimeout);
/*     */     
/* 177 */     tag.a("spawnX", this.spawnX);
/* 178 */     tag.a("spawnY", this.spawnY);
/* 179 */     tag.a("spawnZ", this.spawnZ);
/*     */   }
/*     */ 
/*     */   
/*     */   public void dropAsItem() {
/* 184 */     if (!this.p.J && PortalGun.getSettings("apgDrops") == 1) {
/*     */       
/* 186 */       double f1 = 0.5D;
/* 187 */       double d = (this.aa.nextDouble() - this.aa.nextDouble()) * f1;
/* 188 */       double d1 = this.aa.nextDouble() * f1;
/* 189 */       double d2 = (this.aa.nextDouble() - this.aa.nextDouble()) * f1;
/* 190 */       px entityitem = new px(this.p, this.t + d, this.u + d1, this.v + d2, new um(PortalGun.itemPedestal, 1));
/* 191 */       entityitem.c = 10;
/* 192 */       this.p.d((lq)entityitem);
/* 193 */       if (getPortalGun() != null) {
/*     */         
/* 195 */         f1 = 0.5D;
/* 196 */         d = (this.aa.nextDouble() - this.aa.nextDouble()) * f1;
/* 197 */         d1 = this.aa.nextDouble() * f1;
/* 198 */         d2 = (this.aa.nextDouble() - this.aa.nextDouble()) * f1;
/* 199 */         entityitem = new px(this.p, this.t + d, this.u + d1, this.v + d2, getPortalGun().l());
/* 200 */         entityitem.c = 10;
/* 201 */         this.p.d((lq)entityitem);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean a(lh damagesource, int i) {
/* 209 */     if (!this.p.J && this.pickupTimeout <= 0 && (PortalGun.getSettings("apgGiveMode") == 1 || PortalGun.getSettings("apgGiveMode") == 2) && getPortalGun() != null && damagesource.g() instanceof qx && !(damagesource instanceof lj)) {
/*     */       
/* 211 */       qx player = (qx)damagesource.g();
/* 212 */       boolean add = true;
/* 213 */       if (PortalGun.getSettings("autoMergeGuns") >= 1)
/*     */       {
/* 215 */         for (int i1 = 0; i1 < player.bI.a.length; i1++) {
/*     */           
/* 217 */           um is2 = player.bI.a[i1];
/* 218 */           if (is2 != null) {
/*     */             
/* 220 */             if (is2.c == PortalGun.itemPGBlue.cg && is2.j() == 5 && getPortalGun().b() instanceof portalgun.common.item.ItemPortalGunOrange && getPortalGun().j() == 5) {
/*     */               
/* 222 */               add = false;
/*     */             }
/* 224 */             else if (is2.c == PortalGun.itemPGOrange.cg && is2.j() == 5 && getPortalGun().b() instanceof portalgun.common.item.ItemPortalGunBlue && getPortalGun().j() == 5) {
/*     */               
/* 226 */               add = false;
/*     */             } 
/* 228 */             if (!add) {
/*     */               
/* 230 */               um is = new um(PortalGun.itemPGBlue, 1, 0);
/* 231 */               is.d(getPortalGun().p());
/* 232 */               player.bI.a[i1] = is;
/*     */               break;
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       }
/* 238 */       if (add && player.bI.a(getPortalGun().l()))
/*     */       {
/* 240 */         player.bI.d();
/* 241 */         setPortalGun((um)null, (qx)null);
/* 242 */         if (PortalGun.getSettings("apgSingleUse") == 1)
/*     */         {
/* 244 */           setUseTimer(1);
/*     */         }
/* 246 */         return true;
/*     */       }
/*     */     
/* 249 */     } else if (i > 0 && PortalGun.getSettings("apgIsInvincible") != 1) {
/*     */       
/* 251 */       this.lastHit = 20;
/* 252 */       this.timesHit++;
/* 253 */       if (this.timesHit >= 5 && !this.p.J) {
/*     */         
/* 255 */         dropAsItem();
/* 256 */         x();
/*     */       }
/* 258 */       else if (damagesource.g() != null && d(damagesource.g()) <= 3.0D) {
/*     */         
/* 260 */         this.p.a("largesmoke", this.t, this.u + 1.0D, this.v, 0.0D, 0.0D, 0.0D);
/*     */       } 
/* 262 */       return true;
/*     */     } 
/* 264 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void j_() {
/* 270 */     super.j_();
/* 271 */     f(300);
/* 272 */     this.A = 0.0F;
/* 273 */     this.B = this.z %= 360.0F;
/*     */     
/* 275 */     this.prevUseTimer = getUseTimer();
/*     */ 
/*     */ 
/*     */     
/* 279 */     if (this.spawnX == 0.0D && this.spawnY == 0.0D && this.spawnZ == 0.0D) {
/*     */       
/* 281 */       x();
/*     */       return;
/*     */     } 
/* 284 */     this.w = this.x = this.y = 0.0D;
/* 285 */     b(this.spawnX, this.spawnY, this.spawnZ);
/*     */ 
/*     */ 
/*     */     
/* 289 */     if (this.yawLock != getAim()) {
/*     */       
/* 291 */       this.yawLock = getAim();
/* 292 */       this.B = this.z = getAim() * 90.0F;
/* 293 */       this.firingTimeout = 80;
/*     */     } 
/*     */ 
/*     */     
/* 297 */     if (Math.abs(getUseTimer()) > 0) {
/*     */       
/* 299 */       setUseTimer(getUseTimer() + 1);
/*     */ 
/*     */     
/*     */     }
/* 303 */     else if (this.pickupTimeout > 0) {
/*     */       
/* 305 */       this.pickupTimeout--;
/*     */ 
/*     */     
/*     */     }
/* 309 */     else if (this.p.isBlockSolidOnSide((int)Math.floor(this.t), (int)Math.floor(this.u) - 1, (int)Math.floor(this.v), ForgeDirection.UP, false)) {
/*     */       
/* 311 */       if (this.p.B((int)Math.floor(this.t), (int)Math.floor(this.u) - 1, (int)Math.floor(this.v)) || this.firingTimeout > 0) {
/*     */         
/* 313 */         if (getPortalGun() != null) {
/*     */           
/* 315 */           if (this.firingTimeout > 0) {
/*     */             
/* 317 */             if (this.firingTimeout == 80) {
/*     */               
/* 319 */               this.p.a(this, "pg.apg_firing", 0.3F, 1.0F);
/*     */             }
/* 321 */             else if (this.firingTimeout == 60 && this.p.B((int)Math.floor(this.t), (int)Math.floor(this.u) - 1, (int)Math.floor(this.v)) && !this.p.J) {
/*     */               
/* 323 */               EntityPortalBall ball = new EntityPortalBall(this.p, this, (getPortalGun().b() instanceof portalgun.common.item.ItemPortalGunBlue) ? 1 : 2, getOwner());
/* 324 */               this.p.d(ball);
/*     */             }
/* 326 */             else if (this.firingTimeout == 1 && this.p.B((int)Math.floor(this.t), (int)Math.floor(this.u) - 1, (int)Math.floor(this.v))) {
/*     */               
/* 328 */               this.p.a(this, "pg.apg_turn", 0.2F, 1.0F);
/* 329 */               this.z += 1.5F;
/*     */             } 
/* 331 */             this.firingTimeout--;
/*     */           }
/*     */           else {
/*     */             
/* 335 */             this.z += 1.5F;
/* 336 */             if (this.z % 90.0F == 0.0F)
/*     */             {
/* 338 */               setIsAimed();
/* 339 */               this.firingTimeout = 90;
/*     */             }
/*     */           
/*     */           } 
/* 343 */         } else if (this.z % 90.0F != 0.0F) {
/*     */           
/* 345 */           this.z += 1.5F;
/*     */         }
/*     */       
/* 348 */       } else if (this.z % 90.0F != 0.0F) {
/*     */         
/* 350 */         this.z += 1.5F;
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 355 */       dropAsItem();
/* 356 */       x();
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 362 */     if (this.p.s((int)Math.floor(this.t), (int)Math.floor(this.u), (int)Math.floor(this.v)) || this.p.s((int)Math.floor(this.t), (int)Math.floor(this.u) + 1, (int)Math.floor(this.v))) {
/*     */       
/* 364 */       dropAsItem();
/* 365 */       x();
/*     */     } 
/*     */     
/* 368 */     if (this.lastHit > 0) {
/*     */       
/* 370 */       this.lastHit--;
/* 371 */       if (this.lastHit == 0)
/*     */       {
/* 373 */         this.timesHit = 0;
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void c_(qx player) {
/* 381 */     if (!this.p.J && getPortalGun() != null && (PortalGun.getSettings("apgGiveMode") == 1 || PortalGun.getSettings("apgGiveMode") == 3) && this.pickupTimeout <= 0 && d((lq)player) < 1.25F) {
/*     */       
/* 383 */       boolean add = true;
/* 384 */       if (PortalGun.getSettings("autoMergeGuns") >= 1)
/*     */       {
/* 386 */         for (int i1 = 0; i1 < player.bI.a.length; i1++) {
/*     */           
/* 388 */           um is2 = player.bI.a[i1];
/* 389 */           if (is2 != null) {
/*     */             
/* 391 */             if (is2.c == PortalGun.itemPGBlue.cg && is2.j() == 5 && getPortalGun().b() instanceof portalgun.common.item.ItemPortalGunOrange && getPortalGun().j() == 5) {
/*     */               
/* 393 */               add = false;
/*     */             }
/* 395 */             else if (is2.c == PortalGun.itemPGOrange.cg && is2.j() == 5 && getPortalGun().b() instanceof portalgun.common.item.ItemPortalGunBlue && getPortalGun().j() == 5) {
/*     */               
/* 397 */               add = false;
/*     */             } 
/* 399 */             if (!add) {
/*     */               
/* 401 */               um is = new um(PortalGun.itemPGBlue, 1, 0);
/* 402 */               is.d(getPortalGun().p());
/* 403 */               player.bI.a[i1] = is;
/*     */               
/*     */               break;
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       }
/* 410 */       if (add && player.bI.a(getPortalGun().l())) {
/*     */         
/* 412 */         setPortalGun((um)null, (qx)null);
/* 413 */         if (PortalGun.getSettings("apgSingleUse") == 1)
/*     */         {
/* 415 */           setUseTimer(1);
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean L() {
/* 424 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean M() {
/* 430 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float e() {
/* 436 */     return 1.3F;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void d(int i) {
/* 443 */     B();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a(float f) {}
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public um getPickedResult(anz target) {
/* 455 */     return new um(PortalGun.itemPedestal, 1);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean a(qx player) {
/* 460 */     if (!this.p.J)
/*     */     {
/* 462 */       if (((PortalGun.getSettings("apgSingleUse") == 1 && getUseTimer() == 0) || (PortalGun.getSettings("apgSingleUse") != 1 && getUseTimer() >= 0)) && getPortalGun() == null) {
/*     */         
/* 464 */         um is = player.bT();
/* 465 */         if (is != null && is.b() instanceof portalgun.common.item.ItemPortalGun) {
/*     */           
/* 467 */           setPortalGun(is, player);
/* 468 */           player.bI.a[player.bI.c] = null;
/* 469 */           player.bI.d();
/* 470 */           return true;
/*     */         } 
/*     */       } 
/*     */     }
/* 474 */     return a(lh.a(player), 0);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean av() {
/* 481 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/entity/EntityPedestal.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */