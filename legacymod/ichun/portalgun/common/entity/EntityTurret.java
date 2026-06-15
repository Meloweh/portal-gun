/*      */ package portalgun.common.entity;
/*      */ 
/*      */ import amj;
/*      */ import amn;
/*      */ import anw;
/*      */ import anz;
/*      */ import aob;
/*      */ import ayh;
/*      */ import bq;
/*      */ import cpw.mods.fml.common.network.PacketDispatcher;
/*      */ import da;
/*      */ import eg;
/*      */ import java.io.ByteArrayOutputStream;
/*      */ import java.io.DataOutputStream;
/*      */ import java.io.IOException;
/*      */ import java.util.List;
/*      */ import java.util.Map;
/*      */ import ke;
/*      */ import lh;
/*      */ import lq;
/*      */ import md;
/*      */ import mi;
/*      */ import ml;
/*      */ import net.minecraftforge.common.ForgeHooks;
/*      */ import portalgun.common.PortalGun;
/*      */ import portalgun.common.tileentity.TileEntityPortalMod;
/*      */ import px;
/*      */ import qx;
/*      */ import uk;
/*      */ import um;
/*      */ import xv;
/*      */ 
/*      */ 
/*      */ 
/*      */ public class EntityTurret
/*      */   extends mi
/*      */ {
/*      */   public int retraction;
/*      */   public int prevRetraction;
/*      */   public int retractTo;
/*      */   public int fizzlerTime;
/*      */   public int ffTime;
/*      */   public int fireTime;
/*      */   public int searchTime;
/*      */   public int singingTime;
/*      */   public int scan;
/*      */   public int bounceCount;
/*      */   public float rotationChangeFactor;
/*      */   public boolean fireBottom;
/*      */   public boolean justDied;
/*      */   
/*      */   public EntityTurret(xv world) {
/*   53 */     super(world);
/*   54 */     this.aF = "/portalgun/skin_turret.png";
/*   55 */     a(0.5F, 1.4F);
/*   56 */     this.al = true;
/*   57 */     this.aQ = 1;
/*   58 */     this.fizzlerTime = 0;
/*   59 */     this.retraction = 0;
/*   60 */     this.prevRetraction = 0;
/*   61 */     this.retractTo = 0;
/*   62 */     this.fireTime = 0;
/*   63 */     this.searchTime = 0;
/*   64 */     this.singingTime = 0;
/*   65 */     this.scan = 0;
/*   66 */     this.bounceCount = this.aa.nextInt(6) + 4;
/*      */     
/*   68 */     this.rotationChangeFactor = 0.0F;
/*      */     
/*   70 */     this.fireBottom = false;
/*   71 */     this.justDied = false;
/*   72 */     this.inFizzler = false;
/*   73 */     this.hasTarget = false;
/*   74 */     this.searching = false;
/*   75 */     this.idle = false;
/*   76 */     this.offLaser = false;
/*   77 */     this.enoughDiff = false;
/*   78 */     this.allReady = false;
/*   79 */     this.singing = false;
/*   80 */     this.entityBehindGlass = false;
/*   81 */     this.launched = false;
/*   82 */     this.justSpawned = true;
/*   83 */     setBouncy(false);
/*   84 */     this.wasCollided = false;
/*      */     
/*   86 */     this.entityAround = null;
/*   87 */     this.lookAt = null;
/*      */     
/*   89 */     this.aw = this.z = this.aa.nextInt(361);
/*   90 */     updateRenderYaw(this.aw);
/*   91 */     this.l = 10.0D;
/*      */   }
/*      */   public boolean inFizzler; public boolean hasTarget; public boolean searching; public boolean idle; public boolean offLaser; public boolean justSpawned; public boolean enoughDiff; public boolean allReady; public boolean singing; public boolean entityBehindGlass; public boolean launched; public boolean wasCollided; public lq entityAround; public TileEntityPortalMod lookAt;
/*      */   
/*      */   public EntityTurret(xv world, double d, double d1, double d2, float orientation, boolean isDifferent, boolean isDefective) {
/*   96 */     this(world);
/*   97 */     while (orientation < 0.0F)
/*      */     {
/*   99 */       orientation += 360.0F;
/*      */     }
/*  101 */     this.aw = this.z = orientation;
/*  102 */     this.ag.b(16, Integer.valueOf((int)this.aw));
/*  103 */     this.ag.b(17, Byte.valueOf((byte)(isDifferent ? 1 : 0)));
/*  104 */     this.ag.b(18, Byte.valueOf((byte)(isDefective ? 1 : 0)));
/*  105 */     b(d, d1, d2);
/*      */   }
/*      */ 
/*      */   
/*      */   public int aT() {
/*  110 */     return 0;
/*      */   }
/*      */ 
/*      */   
/*      */   public float e() {
/*  115 */     return 0.98F;
/*      */   }
/*      */ 
/*      */   
/*      */   protected boolean bj() {
/*  120 */     return false;
/*      */   }
/*      */ 
/*      */   
/*      */   protected void a() {
/*  125 */     super.a();
/*  126 */     this.ag.a(16, Integer.valueOf((int)this.aw));
/*  127 */     this.ag.a(17, Byte.valueOf((byte)0));
/*  128 */     this.ag.a(18, Byte.valueOf((byte)0));
/*  129 */     this.ag.a(19, Byte.valueOf((byte)0));
/*  130 */     this.ag.a(20, Integer.valueOf(-1));
/*      */   }
/*      */ 
/*      */   
/*      */   public int getEntityToAttackID() {
/*  135 */     return this.ag.c(20);
/*      */   }
/*      */ 
/*      */   
/*      */   public void setEntityToAttackID(int i) {
/*  140 */     if (!this.p.J)
/*      */     {
/*  142 */       this.ag.b(20, Integer.valueOf(i));
/*      */     }
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean getBouncy() {
/*  148 */     return ((this.ag.a(19) & 0x1) != 0);
/*      */   }
/*      */ 
/*      */   
/*      */   public void setBouncy(boolean flag) {
/*  153 */     if (flag) {
/*      */       
/*  155 */       this.ag.b(19, Byte.valueOf((byte)1));
/*      */     }
/*      */     else {
/*      */       
/*  159 */       this.ag.b(19, Byte.valueOf((byte)0));
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean isDifferent() {
/*  165 */     return ((this.ag.a(17) & 0x1) != 0);
/*      */   }
/*      */ 
/*      */   
/*      */   public void setDifferent(boolean flag) {
/*  170 */     if (flag) {
/*      */       
/*  172 */       this.ag.b(17, Byte.valueOf((byte)1));
/*      */     }
/*      */     else {
/*      */       
/*  176 */       this.ag.b(17, Byte.valueOf((byte)0));
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean isDefective() {
/*  182 */     return ((this.ag.a(18) & 0x1) != 0);
/*      */   }
/*      */ 
/*      */   
/*      */   public void setDefective(boolean flag) {
/*  187 */     if (flag) {
/*      */       
/*  189 */       this.ag.b(18, Byte.valueOf((byte)1));
/*      */     }
/*      */     else {
/*      */       
/*  193 */       this.ag.b(18, Byte.valueOf((byte)0));
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   protected void bn() {
/*  199 */     if (!this.L) {
/*      */       
/*  201 */       if (Math.abs(this.y) + Math.abs(this.w) > 0.15D && this.E && !PortalGun.isGrabbed((lq)this) && !getBouncy())
/*      */       {
/*  203 */         C();
/*      */       }
/*  205 */       List<lq> list = this.p.b((lq)this, this.D.b(0.05000000298023224D + Math.abs(this.w), 0.0D + Math.abs(this.x), 0.05000000298023224D + Math.abs(this.y)));
/*  206 */       if (list != null && list.size() > 0)
/*      */       {
/*  208 */         for (int iq = 0; iq < list.size(); iq++) {
/*      */           
/*  210 */           lq entity = list.get(iq);
/*  211 */           if (entity instanceof EntityTurret && !PortalGun.isGrabbed(entity))
/*      */           {
/*  213 */             ((EntityTurret)entity).C();
/*      */           }
/*      */         } 
/*      */       }
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void updateRenderYaw(float f) {
/*  223 */     while (f < 0.0F)
/*      */     {
/*  225 */       f += 360.0F;
/*      */     }
/*  227 */     this.aw = f;
/*  228 */     this.ag.b(16, Integer.valueOf((int)this.aw));
/*      */   }
/*      */ 
/*      */   
/*      */   public void d(int i) {
/*  233 */     if (!this.af)
/*      */     {
/*  235 */       if (!af()) {
/*      */         
/*  237 */         c(15);
/*  238 */         a(lh.a, i);
/*      */       } 
/*      */     }
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void j_() {
/*  246 */     super.j_();
/*      */   }
/*      */ 
/*      */   
/*      */   public void c() {
/*  251 */     super.c();
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*  256 */     this.prevRetraction = this.retraction;
/*  257 */     if (this.justSpawned) {
/*      */       
/*  259 */       this.justSpawned = false;
/*  260 */       this.aw = this.ag.c(16);
/*  261 */       if (isDifferent())
/*      */       {
/*  263 */         this.p.a((lq)this, "pg.turret.different_intro", 0.4F, 1.0F);
/*      */       }
/*  265 */       if (isDefective()) {
/*      */         
/*  267 */         this.aF = "/portalgun/skin_turretdefective.png";
/*  268 */         this.p.a((lq)this, "pg.turret.defective_intro", 0.4F, 1.0F);
/*      */       } 
/*      */     } 
/*  271 */     if (this.retraction > 10)
/*      */     {
/*  273 */       this.retraction = 10;
/*      */     }
/*  275 */     if (this.retraction < 0)
/*      */     {
/*  277 */       this.retraction = 0;
/*      */     }
/*  279 */     if (this.retraction == 0)
/*      */     {
/*  281 */       if (this.p.J) {
/*      */         
/*  283 */         this.aw = this.z;
/*  284 */         this.ax = this.B;
/*      */       }
/*      */       else {
/*      */         
/*  288 */         this.z = this.aw;
/*  289 */         this.B = this.ax;
/*      */       } 
/*      */     }
/*  292 */     if (al() < 40)
/*      */     {
/*  294 */       this.inFizzler = true;
/*      */     }
/*  296 */     if (this.z > this.aw + 40.0F)
/*      */     {
/*  298 */       this.z = this.aw + 40.0F;
/*      */     }
/*  300 */     if (this.z < this.aw - 40.0F)
/*      */     {
/*  302 */       this.z = this.aw - 40.0F;
/*      */     }
/*  304 */     if (!this.L && this.aQ > 0)
/*      */     {
/*  306 */       if (this.inFizzler) {
/*      */         
/*  308 */         if (this.fizzlerTime == 0)
/*      */         {
/*  310 */           if (!isDefective())
/*      */           {
/*  312 */             this.p.a((lq)this, "pg.turret.turret_fizzler", 0.4F, 1.0F);
/*      */           }
/*      */         }
/*  315 */         this.fizzlerTime++;
/*  316 */         if (this.fizzlerTime > 40) {
/*      */           
/*  318 */           a(lh.a, 20);
/*  319 */           aR();
/*  320 */           x();
/*      */         } 
/*  322 */         for (int k3 = 0; k3 < 2; k3++) {
/*      */           
/*  324 */           if (k3 > 0)
/*      */           {
/*  326 */             float f3 = 0.25F;
/*  327 */             this.p.a("explode", this.t - this.w * f3, this.u + e(), this.v - this.y * f3, this.w, 0.1D, this.y);
/*      */           }
/*      */         
/*      */         } 
/*  331 */       } else if (getBouncy()) {
/*      */         
/*  333 */         this.fireTime = 0;
/*  334 */         B();
/*  335 */         if (!PortalGun.isGrabbed((lq)this)) {
/*      */           
/*  337 */           this.aw += this.rotationChangeFactor;
/*  338 */           updateRenderYaw(this.aw);
/*  339 */           this.z += this.rotationChangeFactor * 0.2F;
/*  340 */           this.A += this.rotationChangeFactor * 0.05F;
/*  341 */           if (this.H) {
/*      */             
/*  343 */             this.rotationChangeFactor = this.aa.nextInt(23) * ((this.aa.nextInt(2) == 0) ? true : -1);
/*  344 */             if (getBouncy() && !this.p.J) {
/*      */               
/*  346 */               this.x = this.aa.nextFloat() * 1.5D * ((this.aa.nextInt(2) == 0) ? true : -1);
/*  347 */               this.w = this.aa.nextFloat() * Math.sin(this.z);
/*  348 */               this.y = this.aa.nextFloat() * Math.cos(this.z);
/*      */             } 
/*      */           } 
/*  351 */           if (this.wasCollided && !this.H && getBouncy()) {
/*      */             
/*  353 */             if (PortalGun.getSettings("turretIsInvincible") != 1)
/*      */             {
/*  355 */               this.bounceCount--;
/*      */             }
/*  357 */             this.p.a((lq)this, "pg.phys_bouncy_cube_lg_", 0.2F, 1.0F);
/*  358 */             if (this.aa.nextInt(3) == 0)
/*      */             {
/*  360 */               this.p.a((lq)this, isDefective() ? "pg.turret.defective_bounce" : "pg.turret.turretlaunched", 0.4F, 1.0F);
/*      */             }
/*  362 */             if (this.bounceCount <= 0 && !this.p.J)
/*      */             {
/*  364 */               C();
/*      */             }
/*      */           } 
/*      */         } 
/*  368 */         if (I())
/*      */         {
/*  370 */           setBouncy(false);
/*  371 */           this.bounceCount = this.aa.nextInt(6) + 4;
/*      */         
/*      */         }
/*      */ 
/*      */       
/*      */       }
/*  377 */       else if (af()) {
/*      */         
/*  379 */         if (this.fireTime == 5 && !isDefective())
/*      */         {
/*  381 */           this.p.a((lq)this, "pg.turret.turret_onfire", 0.4F, 1.0F);
/*      */         }
/*  383 */         if (this.fireTime > 29) {
/*      */           
/*  385 */           this.p.a((lq)this, this.t, this.u, this.v, (PortalGun.getSettings("turretExplosionMag") / 10), this.p.L().b("mobGriefing"));
/*  386 */           aR();
/*  387 */           x();
/*      */         } 
/*  389 */         this.fireTime++;
/*      */       }
/*      */       else {
/*      */         
/*  393 */         this.fireTime = 0;
/*  394 */         if (isDifferent()) {
/*      */           
/*  396 */           if (this.p.G() % 10L == 0L) {
/*      */             
/*  398 */             this.enoughDiff = sufficientDifferents();
/*  399 */             this.allReady = getAllReady();
/*      */           } 
/*  401 */           if (this.allReady) {
/*      */             
/*  403 */             this.singing = true;
/*  404 */             this.singingTime++;
/*  405 */             if (this.singingTime > 40)
/*      */             {
/*  407 */               if (this.singingTime == 41) {
/*      */                 
/*  409 */                 this.p.a("pg.turret_wife_serenade", (int)Math.floor(this.t), (int)Math.floor(this.u), (int)Math.floor(this.v));
/*      */                 
/*  411 */                 ByteArrayOutputStream bytes = new ByteArrayOutputStream();
/*  412 */                 DataOutputStream dataStream = new DataOutputStream(bytes);
/*      */                 
/*      */                 try {
/*  415 */                   dataStream.writeUTF("Valve - Turret Wife Serenade");
/*      */                   
/*  417 */                   PacketDispatcher.sendPacketToAllAround(this.t, this.u, this.v, 64.0D, this.p.v.h, (eg)new da((short)PortalGun.getNetId(), (short)7, bytes.toByteArray()));
/*      */                 }
/*  419 */                 catch (IOException e) {
/*      */                   
/*  421 */                   e.printStackTrace();
/*      */                 } 
/*      */               } 
/*  424 */               if (this.aa.nextInt(15) == 0 && this.singingTime < 1990)
/*      */               {
/*  426 */                 this.retractTo = this.aa.nextInt(11);
/*      */               }
/*  428 */               if (this.singingTime == 1991)
/*      */               {
/*  430 */                 this.retractTo = 0;
/*      */               }
/*  432 */               if (this.singingTime > 2400)
/*      */               {
/*  434 */                 this.singingTime = 0;
/*      */               }
/*      */             }
/*      */           
/*      */           } else {
/*      */             
/*  440 */             md md = getNearestEntityLivingAround(this.t, this.u, this.v, PortalGun.getSettings("turretRange"));
/*  441 */             if (this.singing) {
/*      */               
/*  443 */               this.p.a(null, (int)Math.floor(this.t), (int)Math.floor(this.u), (int)Math.floor(this.v));
/*  444 */               this.singingTime = 0;
/*  445 */               this.retractTo = 0;
/*  446 */               this.singing = false;
/*      */             } 
/*  448 */             if (this.aa.nextInt(600) == 0 && md != null)
/*      */             {
/*  450 */               this.p.a((lq)this, "pg.turret.different_turret", 0.4F, 1.0F);
/*      */             }
/*      */           } 
/*  453 */           if (this.retractTo > this.retraction)
/*      */           {
/*  455 */             this.retraction++;
/*      */           }
/*  457 */           else if (this.retractTo < this.retraction)
/*      */           {
/*  459 */             this.retraction--;
/*      */           }
/*      */         
/*      */         } else {
/*      */           
/*  464 */           if (isDefective()) {
/*      */             
/*  466 */             this.offLaser = (this.aa.nextInt(11) == 0);
/*      */           }
/*      */           else {
/*      */             
/*  470 */             if (this.ffTime > 0) {
/*      */               
/*  472 */               if (this.ffTime == 60)
/*      */               {
/*  474 */                 this.p.a((lq)this, "pg.turret.turret_shotat", 0.4F, 1.0F);
/*      */               }
/*  476 */               this.ffTime--;
/*      */             } 
/*  478 */             if (this.launched) {
/*      */               
/*  480 */               this.launched = false;
/*  481 */               this.p.a((lq)this, "pg.turret.turretlaunched", 0.4F, 1.0F);
/*      */             } 
/*      */           } 
/*  484 */           if (!PortalGun.isGrabbed((lq)this)) {
/*      */             
/*  486 */             if (this.p.G() % 10L == 0L) {
/*      */               
/*  488 */               this.a_ = j();
/*  489 */               this.entityAround = findPlayerAround();
/*      */             } 
/*  491 */             if (this.entityAround != null && this.idle)
/*      */             {
/*  493 */               if (this.aa.nextInt(600) == 0)
/*      */               {
/*  495 */                 this.p.a((lq)this, isDefective() ? "pg.turret.defective_entityaround" : "pg.turret.turret_autosearch", 0.4F, 1.0F);
/*      */               }
/*      */             }
/*  498 */             if (this.a_ == null && getEntityToAttackID() != -1)
/*      */             {
/*  500 */               setEntityToAttackID(-1);
/*      */             }
/*  502 */             if (this.a_ != null)
/*      */             {
/*  504 */               if (getEntityToAttackID() == -1 && !this.p.J)
/*      */               {
/*  506 */                 setEntityToAttackID(this.a_.k);
/*      */               }
/*  508 */               if (this.hasTarget && !this.b && this.retraction == 10 && this.searching)
/*      */               {
/*  510 */                 this.p.a((lq)this, isDefective() ? "pg.turret.defective_targetfound" : "pg.turret.turret_active", 0.4F, 1.0F);
/*      */               }
/*      */               
/*  513 */               if (this.retraction < 10) {
/*      */                 
/*  515 */                 if (this.retraction == 0) {
/*      */                   
/*  517 */                   this.p.a((lq)this, "pg.turret.deploy", 0.4F, 1.0F);
/*  518 */                   this.p.a((lq)this, isDefective() ? "pg.turret.defective_deploy" : "pg.turret.turret_deploy", 0.4F, 1.0F);
/*      */                 } 
/*  520 */                 this.idle = false;
/*  521 */                 this.retraction++;
/*      */               }
/*      */               else {
/*      */                 
/*  525 */                 this.scan = 0;
/*  526 */                 this.searchTime = 0;
/*  527 */                 this.searching = false;
/*  528 */                 a(this.a_, 10.0F, 10.0F);
/*  529 */                 if ((this.entityBehindGlass && PortalGun.getSettings("turretSeesThroughGlass") == 2) || !this.entityBehindGlass)
/*      */                 {
/*  531 */                   if (isDefective()) {
/*      */                     
/*  533 */                     if (this.aa.nextInt(61) == 0)
/*      */                     {
/*  535 */                       this.p.a((lq)this, "pg.turret.defective_dryfire", 0.4F, 1.0F);
/*      */                     }
/*      */                   }
/*      */                   else {
/*      */                     
/*  540 */                     a(this.a_, PortalGun.getSettings("turretRange"));
/*      */                   } 
/*      */                 }
/*      */               } 
/*  544 */               this.hasTarget = true;
/*      */             }
/*  546 */             else if (this.hasTarget && this.a_ == null)
/*      */             {
/*  548 */               this.b = false;
/*  549 */               if (this.retraction < 10) {
/*      */                 
/*  551 */                 if (this.retraction == 0)
/*      */                 {
/*  553 */                   this.p.a((lq)this, "pg.turret.deploy", 0.4F, 1.0F);
/*      */                 }
/*  555 */                 this.idle = false;
/*  556 */                 this.retraction++;
/*      */               } 
/*  558 */               updateSearch();
/*      */             }
/*  560 */             else if (!this.hasTarget)
/*      */             {
/*  562 */               if (this.retraction == 10) {
/*      */                 
/*  564 */                 this.p.a((lq)this, "pg.turret.retract", 0.4F, 1.0F);
/*  565 */                 this.p.a((lq)this, isDefective() ? "pg.turret.defective_retire" : "pg.turret.turret_retire", 0.4F, 1.0F);
/*      */               } 
/*  567 */               this.retraction--;
/*  568 */               if (this.retraction < 1) {
/*      */                 
/*  570 */                 this.retraction = 0;
/*  571 */                 this.idle = true;
/*  572 */                 this.b = false;
/*      */               } 
/*  574 */               this.z = updateRotation(this.z, 0.0F + this.aw, 10.0F);
/*  575 */               this.A = -updateRotation(-this.A, 0.0F, 10.0F);
/*      */             
/*      */             }
/*      */           
/*      */           }
/*  580 */           else if (!isDifferent()) {
/*      */             
/*  582 */             this.idle = false;
/*  583 */             this.b = false;
/*  584 */             this.hasTarget = false;
/*  585 */             this.a_ = null;
/*  586 */             setEntityToAttackID(-1);
/*  587 */             if (this.retraction < 10) {
/*      */               
/*  589 */               if (this.retraction == 0) {
/*      */                 
/*  591 */                 this.p.a((lq)this, "pg.turret.deploy", 0.4F, 1.0F);
/*  592 */                 if (!isDefective()) {
/*  593 */                   this.p.a((lq)this, "pg.turret.turret_pickup_", 0.4F, 1.0F);
/*      */                 } else {
/*  595 */                   this.p.a((lq)this, "pg.turret.defective_pickup", 0.4F, 1.0F);
/*      */                 } 
/*  597 */               }  this.retraction++;
/*      */             }
/*      */             else {
/*      */               
/*  601 */               updateSearch();
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/*      */     }
/*      */ 
/*      */     
/*  609 */     if ((this.aQ < 1 || (getBouncy() && !PortalGun.isGrabbed((lq)this))) && !isDifferent() && !isDefective() && !this.inFizzler) {
/*      */       
/*  611 */       if (this.retraction == 0)
/*      */       {
/*  613 */         this.p.a((lq)this, "pg.turret.deploy", 0.4F, 1.0F);
/*      */       }
/*  615 */       this.retraction++;
/*  616 */       if (this.retraction > 4)
/*      */       {
/*  618 */         a((lq)null, 0.0F);
/*      */       }
/*  620 */       if (this.retraction > 10)
/*      */       {
/*  622 */         this.retraction = 10;
/*      */       }
/*      */     } 
/*  625 */     this.wasCollided = this.H;
/*      */   }
/*      */ 
/*      */   
/*      */   public void updateSearch() {
/*  630 */     if (this.searchTime == 0)
/*      */     {
/*  632 */       if (!PortalGun.isGrabbed((lq)this))
/*      */       {
/*  634 */         this.p.a((lq)this, isDefective() ? "pg.turret.defective_losttarget" : "pg.turret.turret_search", 0.4F, 1.0F);
/*      */       }
/*      */     }
/*  637 */     this.searching = true;
/*  638 */     this.searchTime++;
/*  639 */     if (this.searchTime % 20 == 0)
/*      */     {
/*  641 */       this.scan++;
/*      */     }
/*  643 */     if (this.scan == 1) {
/*      */       
/*  645 */       this.z = updateRotation(this.z, -15.0F + this.aw, 10.0F);
/*  646 */       this.A = -updateRotation(-this.A, -10.0F, 10.0F);
/*      */     }
/*  648 */     else if (this.scan == 2) {
/*      */       
/*  650 */       this.z = updateRotation(this.z, 20.0F + this.aw, 10.0F);
/*  651 */       this.A = -updateRotation(-this.A, 15.0F, 10.0F);
/*      */     }
/*  653 */     else if (this.scan == 3) {
/*      */       
/*  655 */       this.z = updateRotation(this.z, 15.0F + this.aw, 10.0F);
/*  656 */       this.A = -updateRotation(-this.A, -10.0F, 10.0F);
/*      */     }
/*  658 */     else if (this.scan == 4) {
/*      */       
/*  660 */       this.z = updateRotation(this.z, -20.0F + this.aw, 10.0F);
/*  661 */       this.A = -updateRotation(-this.A, 20.0F, 10.0F);
/*      */     }
/*  663 */     else if (this.scan == 5) {
/*      */       
/*  665 */       if (PortalGun.isGrabbed((lq)this)) {
/*      */         
/*  667 */         this.searching = false;
/*  668 */         this.scan = 0;
/*  669 */         this.hasTarget = false;
/*  670 */         this.searchTime = 19;
/*  671 */         updateSearch();
/*      */         
/*      */         return;
/*      */       } 
/*      */       
/*  676 */       this.z = updateRotation(this.z, 0.0F + this.aw, 10.0F);
/*  677 */       this.A = -updateRotation(-this.A, 0.0F, 10.0F);
/*      */     } 
/*      */     
/*  680 */     if (this.searchTime > 119) {
/*      */       
/*  682 */       this.searching = false;
/*  683 */       this.scan = 0;
/*  684 */       this.hasTarget = false;
/*  685 */       this.searchTime = 0;
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   protected void a(lq entity, float f) {
/*  691 */     if (canAttack(entity) || entity == null) {
/*      */       
/*  693 */       if (this.aY == 0 && this.p != null) {
/*      */         
/*  695 */         if (!this.p.J)
/*      */         {
/*  697 */           if (this.fireBottom) {
/*      */             
/*  699 */             this.p.d(new EntityBullet(this.p, this, 2));
/*  700 */             this.p.d(new EntityBullet(this.p, this, 4));
/*  701 */             this.fireBottom = false;
/*      */           }
/*      */           else {
/*      */             
/*  705 */             this.p.d(new EntityBullet(this.p, this, 1));
/*  706 */             this.p.d(new EntityBullet(this.p, this, 3));
/*  707 */             this.fireBottom = true;
/*      */           } 
/*      */         }
/*  710 */         this.p.a((lq)this, "pg.turret.shoot", 0.4F, 1.0F / (this.aa.nextFloat() * 0.2F + 0.9F));
/*  711 */         this.aY = 2;
/*      */       } 
/*  713 */       this.b = true;
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean canAttack(lq entity) {
/*  719 */     if (!(entity instanceof md))
/*      */     {
/*  721 */       return false;
/*      */     }
/*  723 */     if (PortalGun.getSettings("turretMode") >= 2) {
/*      */       
/*  725 */       if (entity instanceof qx)
/*      */       {
/*  727 */         return false;
/*      */       }
/*  729 */       if (entity instanceof ml) {
/*      */         
/*  731 */         ml tameable = (ml)entity;
/*  732 */         if (tameable.m())
/*      */         {
/*  734 */           return false;
/*      */         }
/*      */       } 
/*  737 */       if (PortalGun.getSettings("turretMode") >= 3) {
/*      */         
/*  739 */         if (entity instanceof ox || entity instanceof qu)
/*      */         {
/*  741 */           return false;
/*      */         }
/*  743 */         if (PortalGun.getSettings("turretMode") >= 4)
/*      */         {
/*  745 */           if (entity instanceof qj)
/*      */           {
/*  747 */             return false;
/*      */           }
/*      */         }
/*      */       } 
/*      */     } 
/*  752 */     if (entity instanceof qx) {
/*      */       
/*  754 */       qx player = (qx)entity;
/*  755 */       if (player.cc.d || this.p.t == 0)
/*      */       {
/*  757 */         return false;
/*      */       }
/*      */     } 
/*  760 */     return !PortalGun.isEntityTurretException((md)entity);
/*      */   }
/*      */ 
/*      */   
/*      */   protected boolean sufficientDifferents() {
/*  765 */     double d = this.t;
/*  766 */     double d1 = this.u;
/*  767 */     double d2 = this.v;
/*  768 */     double d3 = 5.0D;
/*  769 */     double d4 = -1.0D;
/*  770 */     md entityliving = null;
/*  771 */     int differents = 0;
/*  772 */     for (int i = 0; i < this.p.e.size(); i++) {
/*      */       
/*  774 */       lq entity = this.p.e.get(i);
/*  775 */       if (entity instanceof EntityTurret && entity != this) {
/*      */ 
/*      */ 
/*      */         
/*  779 */         double d5 = entity.e(d, d1, d2);
/*  780 */         if ((d3 < 0.0D || d5 < d3 * d3) && (d4 == -1.0D || d5 < d4) && n(entity)) {
/*      */           
/*  782 */           EntityTurret ept2 = (EntityTurret)entity;
/*  783 */           if (ept2.aQ > 0)
/*      */           {
/*  785 */             differents++; } 
/*      */         } 
/*      */       } 
/*      */     } 
/*  789 */     if (differents == 3)
/*      */     {
/*  791 */       return true;
/*      */     }
/*  793 */     return false;
/*      */   }
/*      */ 
/*      */   
/*      */   protected boolean getAllReady() {
/*  798 */     qx entityplayer = this.p.a((lq)this, PortalGun.getSettings("serenadeRange"));
/*  799 */     if (entityplayer == null)
/*      */     {
/*  801 */       return false;
/*      */     }
/*  803 */     if (PortalGun.getSettings("serenadeWhenSeen") == 1)
/*      */     {
/*  805 */       if (!canSee((md)entityplayer))
/*      */       {
/*  807 */         return false;
/*      */       }
/*      */     }
/*  810 */     double d = this.t;
/*  811 */     double d1 = this.u;
/*  812 */     double d2 = this.v;
/*  813 */     double d3 = 5.0D;
/*  814 */     double d4 = -1.0D;
/*  815 */     md entityliving = null;
/*  816 */     int differents = 0;
/*  817 */     for (int i = 0; i < this.p.e.size(); i++) {
/*      */       
/*  819 */       lq entity = this.p.e.get(i);
/*  820 */       if (entity instanceof EntityTurret && entity != this) {
/*      */ 
/*      */ 
/*      */         
/*  824 */         double d5 = entity.e(d, d1, d2);
/*  825 */         if ((d3 < 0.0D || d5 < d3 * d3) && (d4 == -1.0D || d5 < d4) && n(entity)) {
/*      */           
/*  827 */           EntityTurret ept2 = (EntityTurret)entity;
/*  828 */           if (ept2.enoughDiff)
/*      */           {
/*  830 */             differents++; } 
/*      */         } 
/*      */       } 
/*      */     } 
/*  834 */     if (differents == 3)
/*      */     {
/*  836 */       return true;
/*      */     }
/*  838 */     return false;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   protected lq j() {
/*  844 */     if (this.p.J)
/*      */     {
/*  846 */       return (getEntityToAttackID() == -1) ? null : ((ayh)this.p).a(getEntityToAttackID());
/*      */     }
/*  848 */     return (lq)getNearestEntityLivingInRange((lq)this, PortalGun.getSettings("turretRange"));
/*      */   }
/*      */ 
/*      */   
/*      */   public md getNearestEntityLivingInRange(lq entity, double d) {
/*  853 */     return getNearestEntityLivingInRange(entity.t, entity.u, entity.v, d);
/*      */   }
/*      */ 
/*      */   
/*      */   public md getNearestEntityLivingInRange(double d, double d1, double d2, double d3) {
/*  858 */     this.lookAt = null;
/*  859 */     double d4 = -1.0D;
/*  860 */     md entityliving = null;
/*  861 */     for (int i = 0; i < this.p.e.size(); i++) {
/*      */       
/*  863 */       lq entity = this.p.e.get(i);
/*  864 */       if (entity instanceof md && !(entity instanceof EntityTurret) && entity.S()) {
/*      */ 
/*      */ 
/*      */         
/*  868 */         double d5 = entity.e(d, d1, d2);
/*  869 */         if ((d3 < 0.0D || d5 < d3 * d3) && (d4 == -1.0D || d5 < d4) && canAttack(entity) && canSee((md)entity)) {
/*      */           
/*  871 */           d4 = d5;
/*  872 */           entityliving = (md)entity;
/*      */         } 
/*      */       } 
/*  875 */     }  md living = null;
/*  876 */     double dd5 = 0.0D;
/*  877 */     TileEntityPortalMod tep1 = null;
/*  878 */     if (PortalGun.getSettings("turretSeesThroughPortals") == 1)
/*      */     {
/*  880 */       for (Map.Entry e : PortalGun.proxy.tickHandlerServer.portals.entrySet()) {
/*      */         
/*  882 */         if (((String)e.getKey()).startsWith(Integer.toString(this.p.v.h))) {
/*      */           
/*  884 */           TileEntityPortalMod tep = (TileEntityPortalMod)e.getValue();
/*  885 */           double dist = f(tep.l + tep.getXCenter(), tep.m + tep.getYCenter(), tep.n + tep.getZCenter());
/*  886 */           if (tep.tepLink != null && tep.set == 2 && tep.tepLink.set == 2 && dist <= d3 && canSee(tep.l + tep.getXCenter(), tep.m + tep.getYCenter(), tep.n + tep.getZCenter(), 0.8482300164692442D)) {
/*      */             
/*  888 */             List<lq> list = this.p.b((lq)this, anw.a().a(tep.tepLink.l, tep.tepLink.m, tep.tepLink.n, (tep.tepLink.l + 1), (tep.tepLink.m + 1), (tep.tepLink.n + 1)).b(d3 - dist, d3 - dist, d3 - dist));
/*  889 */             double dd4 = -1.0D;
/*  890 */             for (int h = 0; h < list.size(); h++) {
/*      */               
/*  892 */               lq ent = list.get(h);
/*  893 */               if (ent instanceof md && !(ent instanceof EntityTurret) && ent.S() && canAttack(ent)) {
/*      */ 
/*      */ 
/*      */                 
/*  897 */                 double dx1 = tep.l + tep.getXCenter();
/*  898 */                 double dx2 = tep.l + tep.getXCenter();
/*  899 */                 double dy1 = tep.m + tep.getYCenter();
/*  900 */                 double dy2 = tep.m + tep.getYCenter();
/*  901 */                 double dz1 = tep.n + tep.getZCenter();
/*  902 */                 double dz2 = tep.n + tep.getZCenter();
/*      */                 
/*  904 */                 double tdx1 = tep.tepLink.l + tep.tepLink.getXCenter();
/*  905 */                 double tdx2 = tep.tepLink.l + tep.tepLink.getXCenter();
/*  906 */                 double tdy1 = tep.tepLink.m + tep.tepLink.getYCenter();
/*  907 */                 double tdy2 = tep.tepLink.m + tep.tepLink.getYCenter();
/*  908 */                 double tdz1 = tep.tepLink.n + tep.tepLink.getZCenter();
/*  909 */                 double tdz2 = tep.tepLink.n + tep.tepLink.getZCenter();
/*      */                 
/*  911 */                 if (tep.type == 1) {
/*      */                   
/*  913 */                   dx1 += 0.4D;
/*  914 */                   dx2 -= 0.4D;
/*      */                 }
/*  916 */                 else if (tep.type == 2) {
/*      */                   
/*  918 */                   dz1 += 0.4D;
/*  919 */                   dz2 -= 0.4D;
/*      */                 }
/*  921 */                 else if (tep.type == 3) {
/*      */                   
/*  923 */                   dx1 -= 0.4D;
/*  924 */                   dx2 += 0.4D;
/*      */                 }
/*  926 */                 else if (tep.type == 4) {
/*      */                   
/*  928 */                   dz1 -= 0.4D;
/*  929 */                   dz2 += 0.4D;
/*      */                 } 
/*      */                 
/*  932 */                 if (tep.tepLink.type == 1) {
/*      */                   
/*  934 */                   tdx1 -= 0.4D;
/*  935 */                   tdx2 += 0.4D;
/*      */                 }
/*  937 */                 else if (tep.tepLink.type == 2) {
/*      */                   
/*  939 */                   tdz1 -= 0.4D;
/*  940 */                   tdz2 += 0.4D;
/*      */                 }
/*  942 */                 else if (tep.tepLink.type == 3) {
/*      */                   
/*  944 */                   tdx1 += 0.4D;
/*  945 */                   tdx2 -= 0.4D;
/*      */                 }
/*  947 */                 else if (tep.tepLink.type == 4) {
/*      */                   
/*  949 */                   tdz1 += 0.4D;
/*  950 */                   tdz2 -= 0.4D;
/*      */                 } 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */                 
/*  958 */                 double tan1 = 0.0D;
/*  959 */                 double tan2 = 0.0D;
/*      */                 
/*  961 */                 if (tep.type == 1 || tep.type == 3) {
/*      */                   
/*  963 */                   tan1 = Math.atan((dx1 - this.t) / (dz1 - this.v));
/*  964 */                   tan2 = Math.atan((dx2 - this.t) / (dz2 - this.v));
/*      */                 }
/*  966 */                 else if (tep.type == 2 || tep.type == 4) {
/*      */                   
/*  968 */                   tan1 = Math.atan((dz1 - this.v) / (dx1 - this.t));
/*  969 */                   tan2 = Math.atan((dz2 - this.v) / (dx2 - this.t));
/*      */                 } 
/*  971 */                 double entDist = 0.0D;
/*  972 */                 if (tep.tepLink.type == 1 || tep.tepLink.type == 3) {
/*      */                   
/*  974 */                   entDist = tdz1 - ent.v;
/*      */                 }
/*  976 */                 else if (tep.tepLink.type == 2 || tep.tepLink.type == 4) {
/*      */                   
/*  978 */                   entDist = tdx1 - ent.t;
/*      */                 } 
/*      */                 
/*  981 */                 double unknown1 = Math.tan(tan1) * entDist;
/*  982 */                 double unknown2 = Math.tan(tan2) * entDist;
/*  983 */                 double border1 = 0.0D;
/*  984 */                 double border2 = 0.0D;
/*      */                 
/*  986 */                 if (tep.type % 2 == 0) {
/*      */                   
/*  988 */                   if (tep.tepLink.type == 1)
/*      */                   {
/*  990 */                     border1 = tdx1 + unknown1;
/*  991 */                     border2 = tdx2 + unknown2;
/*      */                   }
/*  993 */                   else if (tep.tepLink.type == 2)
/*      */                   {
/*  995 */                     border1 = tdz1 - unknown1;
/*  996 */                     border2 = tdz2 - unknown2;
/*      */                   }
/*  998 */                   else if (tep.tepLink.type == 3)
/*      */                   {
/* 1000 */                     border1 = tdx1 + unknown1;
/* 1001 */                     border2 = tdx2 + unknown2;
/*      */                   }
/* 1003 */                   else if (tep.tepLink.type == 4)
/*      */                   {
/* 1005 */                     border1 = tdz1 - unknown1;
/* 1006 */                     border2 = tdz2 - unknown2;
/*      */                   
/*      */                   }
/*      */                 
/*      */                 }
/* 1011 */                 else if (tep.tepLink.type == 1) {
/*      */                   
/* 1013 */                   border1 = tdx1 - unknown1;
/* 1014 */                   border2 = tdx2 - unknown2;
/*      */                 }
/* 1016 */                 else if (tep.tepLink.type == 2) {
/*      */                   
/* 1018 */                   border1 = tdz1 + unknown1;
/* 1019 */                   border2 = tdz2 + unknown2;
/*      */                 }
/* 1021 */                 else if (tep.tepLink.type == 3) {
/*      */                   
/* 1023 */                   border1 = tdx1 - unknown1;
/* 1024 */                   border2 = tdx2 - unknown2;
/*      */                 }
/* 1026 */                 else if (tep.tepLink.type == 4) {
/*      */                   
/* 1028 */                   border1 = tdz1 + unknown1;
/* 1029 */                   border2 = tdz2 + unknown2;
/*      */                 } 
/*      */ 
/*      */ 
/*      */                 
/* 1034 */                 if (((tep.tepLink.type == 1 || tep.tepLink.type == 3) && ((ent.t <= border1 && ent.t >= border2) || (ent.t <= border2 && ent.t >= border1))) || ((tep.tepLink.type == 2 || tep.tepLink.type == 4) && ((ent.v <= border1 && ent.v >= border2) || (ent.v <= border2 && ent.v >= border1)))) {
/*      */ 
/*      */                   
/* 1037 */                   double y1 = (tep.m - this.u + e()) / dist * ent.f(tep.tepLink.l + tep.tepLink.getXCenter(), tep.tepLink.m + tep.tepLink.getYCenter(), tep.tepLink.n + tep.tepLink.getZCenter());
/* 1038 */                   double y2 = ((tep.m + 2) - this.u + e()) / dist * ent.f(tep.tepLink.l + tep.tepLink.getXCenter(), tep.tepLink.m + tep.tepLink.getYCenter(), tep.tepLink.n + tep.tepLink.getZCenter());
/*      */                   
/* 1040 */                   double yPos1 = tep.tepLink.m + y1;
/* 1041 */                   double yPos2 = (tep.tepLink.m + 2) + y2;
/*      */                   
/* 1043 */                   if (ent.D.e >= yPos1 && ent.D.b <= yPos2)
/*      */                   {
/* 1045 */                     if (rayTrace(this.p.S().a(tep.tepLink.l + tep.tepLink.getXCenter(), tep.tepLink.m + tep.tepLink.getYCenter(), tep.tepLink.n + tep.tepLink.getZCenter()), this.p.S().a(ent.t, ent.u + ent.e(), ent.v), true, false, (PortalGun.getSettings("turretSeesThroughGlass") >= 1)) == null) {
/*      */                       
/* 1047 */                       dd5 = dist + ent.f(tep.tepLink.l + tep.tepLink.getXCenter(), tep.tepLink.m + tep.tepLink.getYCenter(), tep.tepLink.n + tep.tepLink.getZCenter());
/* 1048 */                       if (dd4 == -1.0D || dd5 < dd4) {
/*      */                         
/* 1050 */                         tep1 = tep;
/* 1051 */                         living = (md)ent;
/* 1052 */                         dd4 = dd5;
/*      */                       } 
/*      */                     }  } 
/*      */                 } 
/*      */               } 
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/*      */     }
/* 1062 */     if (living != null && (entityliving == null || dd5 < entityliving.d((lq)this))) {
/*      */       
/* 1064 */       this.lookAt = tep1;
/* 1065 */       if (!this.entityBehindGlass && PortalGun.getSettings("turretSeesThroughGlass") >= 1)
/*      */       {
/* 1067 */         rayTrace(this.p.S().a(this.lookAt.l + this.lookAt.getXCenter(), this.lookAt.m + this.lookAt.getYCenter(), this.lookAt.n + this.lookAt.getZCenter()), this.p.S().a(this.t, this.u + e(), this.v), true, false, (PortalGun.getSettings("turretSeesThroughGlass") >= 1));
/*      */       }
/* 1069 */       entityliving = living;
/*      */     } 
/* 1071 */     return entityliving;
/*      */   }
/*      */ 
/*      */   
/*      */   protected lq findPlayerAround() {
/* 1076 */     return (lq)getNearestEntityLivingAround(this.t, this.u, this.v, 5.0D);
/*      */   }
/*      */ 
/*      */   
/*      */   public md getNearestEntityLivingAround(double d, double d1, double d2, double d3) {
/* 1081 */     double d4 = -1.0D;
/* 1082 */     md entityliving = null;
/* 1083 */     for (int i = 0; i < this.p.e.size(); i++) {
/*      */       
/* 1085 */       lq entity = this.p.e.get(i);
/* 1086 */       if (entity instanceof md && !(entity instanceof EntityTurret) && entity.S()) {
/*      */ 
/*      */ 
/*      */         
/* 1090 */         double d5 = entity.e(d, d1, d2);
/* 1091 */         if ((d3 < 0.0D || d5 < d3 * d3) && (d4 == -1.0D || d5 < d4) && n(entity) && canAttack(entity)) {
/*      */           
/* 1093 */           d4 = d5;
/* 1094 */           entityliving = (md)entity;
/*      */         } 
/*      */       } 
/*      */     } 
/* 1098 */     return entityliving;
/*      */   }
/*      */   
/*      */   public boolean canSee(md ent) {
/* 1102 */     double viewThreshold = 0.9424777960769379D;
/* 1103 */     return canSee(ent, viewThreshold);
/*      */   }
/*      */   
/*      */   public boolean canSee(md ent, double viewThreshold) {
/* 1107 */     if (ent == null)
/*      */     {
/* 1109 */       return false;
/*      */     }
/* 1111 */     return (getAngle((md)this, ent) < viewThreshold && rayTrace(this.p.S().a(this.t, this.u + e(), this.v), this.p.S().a(ent.t, ent.u + ent.e(), ent.v), true, false, (PortalGun.getSettings("turretSeesThroughGlass") >= 1)) == null);
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean canSee(double d, double d1, double d2, double viewThreshold) {
/* 1116 */     return (getAngle((md)this, d, d1, d2) < viewThreshold && rayTrace(this.p.S().a(this.t, this.u + e(), this.v), this.p.S().a(d, d1, d2), true, false, (PortalGun.getSettings("turretSeesThroughGlass") >= 1)) == null);
/*      */   }
/*      */ 
/*      */   
/*      */   public static double getAngle(md ent1, md ent2) {
/* 1121 */     return getAngle(ent1, ent2.t, ent2.u + ent2.e(), ent2.v);
/*      */   }
/*      */ 
/*      */   
/*      */   public static double getAngle(md ent1, double d, double d1, double d2) {
/* 1126 */     float f1 = ke.b(-ent1.aw * 0.01745329F - 3.141593F);
/* 1127 */     float f3 = ke.a(-ent1.aw * 0.01745329F - 3.141593F);
/* 1128 */     float f5 = -ke.b(-ent1.A * 0.01745329F);
/* 1129 */     float f7 = ke.a(-ent1.A * 0.01745329F);
/*      */     
/* 1131 */     double lookx = (f3 * f5);
/* 1132 */     double looky = f7;
/* 1133 */     double lookz = (f1 * f5);
/*      */ 
/*      */     
/* 1136 */     double dx = d - ent1.t;
/* 1137 */     double dy = d1 - ent1.u - ent1.e();
/* 1138 */     double dz = d2 - ent1.v;
/*      */ 
/*      */     
/* 1141 */     double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
/*      */ 
/*      */     
/* 1144 */     double dot = dx / len * lookx + dy / len * looky + dz / len * lookz;
/*      */ 
/*      */ 
/*      */ 
/*      */     
/* 1149 */     double angle = Math.acos(dot);
/*      */     
/* 1151 */     return angle;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   protected void a(float f) {
/* 1157 */     if (getBouncy()) {
/*      */       return;
/*      */     }
/*      */     
/* 1161 */     super.a(f);
/* 1162 */     int i = (int)Math.ceil((f - 1.05F));
/* 1163 */     if (i > 0) {
/*      */       
/* 1165 */       a(lh.h, i);
/* 1166 */       int j = this.p.a(ke.c(this.t), ke.c(this.u - 0.20000000298023224D - this.M), ke.c(this.v));
/* 1167 */       if (j > 0) {
/*      */         
/* 1169 */         amn stepsound = (amj.p[j]).cz;
/* 1170 */         this.p.a((lq)this, stepsound.e(), stepsound.c() * 0.5F, stepsound.d() * 0.75F);
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void a(lq entity, float f, float f1) {
/* 1178 */     if (!canAttack(entity)) {
/*      */       return;
/*      */     }
/*      */ 
/*      */     
/* 1183 */     double d = entity.t - this.t;
/* 1184 */     double d1 = entity.v - this.v;
/* 1185 */     double d2 = (entity.D.b + entity.D.e) / 2.0D - this.u + e();
/* 1186 */     if (this.lookAt != null) {
/*      */       
/* 1188 */       d = this.lookAt.l + this.lookAt.getXCenter() - this.t;
/* 1189 */       d1 = this.lookAt.n + this.lookAt.getZCenter() - this.v;
/* 1190 */       d2 = (this.lookAt.m + 1) - this.u + e();
/*      */     } 
/* 1192 */     double d3 = ke.a(d * d + d1 * d1);
/* 1193 */     float f2 = (float)(Math.atan2(d1, d) * 180.0D / 3.1415927410125732D) - 90.0F;
/* 1194 */     float f3 = (float)(Math.atan2(d2, d3) * 180.0D / 3.1415927410125732D);
/* 1195 */     this.A = -updateRotation(-this.A, f3 + 1.0F, f1);
/* 1196 */     this.z = updateRotation(this.z, f2 - 0.1F, f);
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private float updateRotation(float f, float f1, float f2) {
/*      */     float f3;
/* 1204 */     for (f3 = f1 - f; f3 < -180.0F; f3 += 360.0F);
/* 1205 */     for (; f3 >= 180.0F; f3 -= 360.0F);
/* 1206 */     if (f3 > f2)
/*      */     {
/* 1208 */       f3 = f2;
/*      */     }
/* 1210 */     if (f3 < -f2)
/*      */     {
/* 1212 */       f3 = -f2;
/*      */     }
/* 1214 */     return f + f3;
/*      */   }
/*      */ 
/*      */   
/*      */   public void x() {
/* 1219 */     super.x();
/* 1220 */     this.a_ = null;
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean a(lh damagesource, int i) {
/* 1225 */     if (ForgeHooks.onLivingAttack((md)this, damagesource, i))
/*      */     {
/* 1227 */       return false;
/*      */     }
/* 1229 */     if (i <= 0 || PortalGun.getSettings("turretIsInvincible") == 1)
/*      */     {
/* 1231 */       return false;
/*      */     }
/* 1233 */     if (damagesource.k())
/*      */     {
/* 1235 */       c(8);
/*      */     }
/* 1237 */     if (af())
/*      */     {
/* 1239 */       return super.a(damagesource, 0);
/*      */     }
/* 1241 */     if (!this.justDied) {
/*      */       
/* 1243 */       this.justDied = true;
/* 1244 */       if (!this.inFizzler) {
/*      */         
/* 1246 */         if (isDifferent()) {
/*      */           
/* 1248 */           this.p.a(this.t, this.u, this.v, "pg.turret.different_death", 0.4F, 1.0F);
/*      */         }
/* 1250 */         else if (!isDefective()) {
/*      */           
/* 1252 */           this.p.a(this.t, this.u, this.v, "pg.turret.turret_disabled", 0.4F, 1.0F);
/*      */         } 
/* 1254 */         if (!this.p.J)
/*      */         {
/* 1256 */           if (PortalGun.getSettings("turretDrops") == 1) {
/*      */             
/* 1258 */             float f1 = 0.7F;
/* 1259 */             double d = (this.p.u.nextFloat() * f1) + (1.0F - f1) * 0.5D;
/* 1260 */             double d1 = (this.p.u.nextFloat() * f1) + (1.0F - f1) * 0.5D;
/* 1261 */             double d2 = (this.p.u.nextFloat() * f1) + (1.0F - f1) * 0.5D;
/* 1262 */             px entityitem = new px(this.p, this.t + d, this.u + d1, this.v + d2, new um(PortalGun.itemTurret, 1, isDifferent() ? 1 : (isDefective() ? 2 : 0)));
/* 1263 */             entityitem.c = 10;
/* 1264 */             this.p.d((lq)entityitem);
/*      */           } 
/*      */         }
/*      */       } 
/*      */     } 
/* 1269 */     return super.a(damagesource, i);
/*      */   }
/*      */ 
/*      */   
/*      */   public float a(int i, int j, int k) {
/* 1274 */     return 0.0F;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public um getPickedResult(anz target) {
/* 1280 */     return new um(PortalGun.itemTurret, 1, isDifferent() ? 1 : (isDefective() ? 2 : 0));
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public void a(md entityliving) {}
/*      */ 
/*      */ 
/*      */   
/*      */   public void a(lq entity, int i, double d, double d1) {}
/*      */ 
/*      */ 
/*      */   
/*      */   public void b(bq nbttagcompound) {
/* 1294 */     super.b(nbttagcompound);
/* 1295 */     nbttagcompound.a("renderYawOffset", this.aw);
/* 1296 */     nbttagcompound.a("different", (byte)(isDifferent() ? 1 : 0));
/* 1297 */     nbttagcompound.a("defective", (byte)(isDefective() ? 1 : 0));
/* 1298 */     nbttagcompound.a("bouncy", (byte)(getBouncy() ? 1 : 0));
/*      */   }
/*      */ 
/*      */   
/*      */   public void a(bq nbttagcompound) {
/* 1303 */     super.a(nbttagcompound);
/* 1304 */     updateRenderYaw(nbttagcompound.g("renderYawOffset"));
/* 1305 */     this.z = nbttagcompound.g("renderYawOffset");
/* 1306 */     setDifferent((nbttagcompound.c("different") == 1));
/* 1307 */     setDefective((nbttagcompound.c("defective") == 1));
/* 1308 */     setBouncy((nbttagcompound.c("bouncy") == 1));
/*      */   }
/*      */ 
/*      */   
/*      */   protected String aY() {
/* 1313 */     return null;
/*      */   }
/*      */ 
/*      */   
/*      */   protected String aZ() {
/* 1318 */     return null;
/*      */   }
/*      */ 
/*      */   
/*      */   protected String ba() {
/* 1323 */     return null;
/*      */   }
/*      */ 
/*      */   
/*      */   protected float aX() {
/* 1328 */     return 0.4F;
/*      */   }
/*      */ 
/*      */   
/*      */   protected int bb() {
/* 1333 */     return PortalGun.itemTurret.cg;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   protected void a(boolean flag, int i) {}
/*      */ 
/*      */   
/*      */   public boolean a(qx entityplayer) {
/* 1342 */     um is = entityplayer.bI.g();
/* 1343 */     if (is != null && is.c == uk.aW.cg && is.j() == 6) {
/*      */       
/* 1345 */       setBouncy(true);
/* 1346 */       entityplayer.bH();
/* 1347 */       if (!entityplayer.cc.d && !this.p.J) {
/*      */         
/* 1349 */         is.a--;
/* 1350 */         if (is.a == 0 && entityplayer.bI.c < 9 && entityplayer.bI.c >= 0)
/*      */         {
/* 1352 */           entityplayer.bI.a[entityplayer.bI.c] = null;
/*      */         }
/*      */       } 
/* 1355 */       return true;
/*      */     } 
/* 1357 */     return false;
/*      */   }
/*      */ 
/*      */   
/*      */   public anz rayTrace(aob vec3d, aob vec3d1, boolean flag, boolean flag1, boolean ignoreGlass) {
/* 1362 */     return rayTrace(vec3d, vec3d1, flag, flag1, ignoreGlass, false);
/*      */   }
/*      */ 
/*      */   
/*      */   public anz rayTrace(aob vec3d, aob vec3d1, boolean flag, boolean flag1, boolean ignoreGlass, boolean renderTick) {
/* 1367 */     if (Double.isNaN(vec3d.c) || Double.isNaN(vec3d.d) || Double.isNaN(vec3d.e))
/*      */     {
/* 1369 */       return null;
/*      */     }
/* 1371 */     if (Double.isNaN(vec3d1.c) || Double.isNaN(vec3d1.d) || Double.isNaN(vec3d1.e))
/*      */     {
/* 1373 */       return null;
/*      */     }
/* 1375 */     if (!renderTick)
/* 1376 */       this.entityBehindGlass = false; 
/* 1377 */     int i = ke.c(vec3d1.c);
/* 1378 */     int j = ke.c(vec3d1.d);
/* 1379 */     int k = ke.c(vec3d1.e);
/* 1380 */     int l = ke.c(vec3d.c);
/* 1381 */     int i1 = ke.c(vec3d.d);
/* 1382 */     int j1 = ke.c(vec3d.e);
/* 1383 */     int k1 = this.p.a(l, i1, j1);
/* 1384 */     int i2 = this.p.h(l, i1, j1);
/* 1385 */     amj block = amj.p[k1];
/* 1386 */     if ((!flag1 || block == null || block.e(this.p, l, i1, j1) != null) && k1 > 0 && block.a(i2, flag)) {
/*      */       
/* 1388 */       anz movingobjectposition = block.a(this.p, l, i1, j1, vec3d, vec3d1);
/* 1389 */       if (movingobjectposition != null)
/*      */       {
/* 1391 */         return movingobjectposition;
/*      */       }
/*      */     } 
/* 1394 */     for (int l1 = 200; l1-- >= 0; ) {
/*      */       
/* 1396 */       if (Double.isNaN(vec3d.c) || Double.isNaN(vec3d.d) || Double.isNaN(vec3d.e))
/*      */       {
/* 1398 */         return null;
/*      */       }
/* 1400 */       if (l == i && i1 == j && j1 == k)
/*      */       {
/* 1402 */         return null;
/*      */       }
/* 1404 */       boolean flag2 = true;
/* 1405 */       boolean flag3 = true;
/* 1406 */       boolean flag4 = true;
/* 1407 */       double d = 999.0D;
/* 1408 */       double d1 = 999.0D;
/* 1409 */       double d2 = 999.0D;
/* 1410 */       if (i > l) {
/*      */         
/* 1412 */         d = l + 1.0D;
/*      */       }
/* 1414 */       else if (i < l) {
/*      */         
/* 1416 */         d = l + 0.0D;
/*      */       } else {
/*      */         
/* 1419 */         flag2 = false;
/*      */       } 
/* 1421 */       if (j > i1) {
/*      */         
/* 1423 */         d1 = i1 + 1.0D;
/*      */       }
/* 1425 */       else if (j < i1) {
/*      */         
/* 1427 */         d1 = i1 + 0.0D;
/*      */       } else {
/*      */         
/* 1430 */         flag3 = false;
/*      */       } 
/* 1432 */       if (k > j1) {
/*      */         
/* 1434 */         d2 = j1 + 1.0D;
/*      */       }
/* 1436 */       else if (k < j1) {
/*      */         
/* 1438 */         d2 = j1 + 0.0D;
/*      */       } else {
/*      */         
/* 1441 */         flag4 = false;
/*      */       } 
/* 1443 */       double d3 = 999.0D;
/* 1444 */       double d4 = 999.0D;
/* 1445 */       double d5 = 999.0D;
/* 1446 */       double d6 = vec3d1.c - vec3d.c;
/* 1447 */       double d7 = vec3d1.d - vec3d.d;
/* 1448 */       double d8 = vec3d1.e - vec3d.e;
/* 1449 */       if (flag2)
/*      */       {
/* 1451 */         d3 = (d - vec3d.c) / d6;
/*      */       }
/* 1453 */       if (flag3)
/*      */       {
/* 1455 */         d4 = (d1 - vec3d.d) / d7;
/*      */       }
/* 1457 */       if (flag4)
/*      */       {
/* 1459 */         d5 = (d2 - vec3d.e) / d8;
/*      */       }
/* 1461 */       byte byte0 = 0;
/* 1462 */       if (d3 < d4 && d3 < d5) {
/*      */         
/* 1464 */         if (i > l) {
/*      */           
/* 1466 */           byte0 = 4;
/*      */         } else {
/*      */           
/* 1469 */           byte0 = 5;
/*      */         } 
/* 1471 */         vec3d.c = d;
/* 1472 */         vec3d.d += d7 * d3;
/* 1473 */         vec3d.e += d8 * d3;
/*      */       }
/* 1475 */       else if (d4 < d5) {
/*      */         
/* 1477 */         if (j > i1) {
/*      */           
/* 1479 */           byte0 = 0;
/*      */         } else {
/*      */           
/* 1482 */           byte0 = 1;
/*      */         } 
/* 1484 */         vec3d.c += d6 * d4;
/* 1485 */         vec3d.d = d1;
/* 1486 */         vec3d.e += d8 * d4;
/*      */       } else {
/*      */         
/* 1489 */         if (k > j1) {
/*      */           
/* 1491 */           byte0 = 2;
/*      */         } else {
/*      */           
/* 1494 */           byte0 = 3;
/*      */         } 
/* 1496 */         vec3d.c += d6 * d5;
/* 1497 */         vec3d.d += d7 * d5;
/* 1498 */         vec3d.e = d2;
/*      */       } 
/* 1500 */       aob vec3d2 = this.p.S().a(vec3d.c, vec3d.d, vec3d.e);
/* 1501 */       l = (int)(vec3d2.c = ke.c(vec3d.c));
/* 1502 */       if (byte0 == 5) {
/*      */         
/* 1504 */         l--;
/* 1505 */         vec3d2.c++;
/*      */       } 
/* 1507 */       i1 = (int)(vec3d2.d = ke.c(vec3d.d));
/* 1508 */       if (byte0 == 1) {
/*      */         
/* 1510 */         i1--;
/* 1511 */         vec3d2.d++;
/*      */       } 
/* 1513 */       j1 = (int)(vec3d2.e = ke.c(vec3d.e));
/* 1514 */       if (byte0 == 3) {
/*      */         
/* 1516 */         j1--;
/* 1517 */         vec3d2.e++;
/*      */       } 
/* 1519 */       int j2 = this.p.a(l, i1, j1);
/* 1520 */       if (j2 == amj.P.cm || j2 == amj.bt.cm)
/*      */       {
/* 1522 */         if (ignoreGlass) {
/*      */           
/* 1524 */           if (!renderTick)
/*      */           {
/* 1526 */             this.entityBehindGlass = true;
/*      */           }
/*      */           continue;
/*      */         } 
/*      */       }
/* 1531 */       if (j2 == amj.bs.cm) {
/*      */         continue;
/*      */       }
/*      */       
/* 1535 */       int k2 = this.p.h(l, i1, j1);
/* 1536 */       amj block1 = amj.p[j2];
/* 1537 */       if ((!flag1 || block1 == null || block1.e(this.p, l, i1, j1) != null) && j2 > 0 && block1.a(k2, flag)) {
/*      */         
/* 1539 */         anz movingobjectposition1 = block1.a(this.p, l, i1, j1, vec3d, vec3d1);
/* 1540 */         if (movingobjectposition1 != null)
/*      */         {
/* 1542 */           return movingobjectposition1;
/*      */         }
/*      */       } 
/*      */     } 
/*      */     
/* 1547 */     return null;
/*      */   }
/*      */ 
/*      */   
/*      */   public void C() {
/* 1552 */     super.C();
/*      */   }
/*      */ 
/*      */   
/*      */   public boolean isTransparent(int i) {
/* 1557 */     return (amj.r[i] != 255);
/*      */   }
/*      */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/entity/EntityTurret.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */