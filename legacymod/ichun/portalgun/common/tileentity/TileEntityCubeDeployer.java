/*     */ package portalgun.common.tileentity;
/*     */ 
/*     */ import anq;
/*     */ import bq;
/*     */ import ce;
/*     */ import eg;
/*     */ import fh;
/*     */ import lq;
/*     */ import portalgun.common.entity.EntityCube;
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
/*     */ public class TileEntityCubeDeployer
/*     */   extends anq
/*     */ {
/*  27 */   public int type = 1;
/*     */   
/*  29 */   public int deployingTimer = 0;
/*     */   
/*     */   public boolean powered = false;
/*     */   
/*     */   public boolean deploying = false;
/*     */   
/*     */   public boolean firstUpdate = true;
/*     */   
/*  37 */   public EntityCube entCubeDeployed = null;
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void g() {
/*  43 */     if (this.firstUpdate) {
/*     */       
/*  45 */       this.firstUpdate = false;
/*     */       return;
/*     */     } 
/*  48 */     if (this.powered) {
/*     */       
/*  50 */       if (!isPowered())
/*     */       {
/*  52 */         if (!this.deploying)
/*     */         {
/*  54 */           this.powered = false;
/*     */         }
/*     */       }
/*  57 */       else if (!this.deploying && (this.entCubeDeployed == null || !this.entCubeDeployed.S()) && !this.k.J)
/*     */       {
/*  59 */         this.deploying = true;
/*  60 */         this.deployingTimer = 0;
/*  61 */         this.k.i(this.l, this.m, this.n);
/*     */       }
/*     */     
/*  64 */     } else if (isPowered() && !this.deploying) {
/*     */       
/*  66 */       if (this.entCubeDeployed != null) {
/*     */         
/*  68 */         this.entCubeDeployed.x();
/*  69 */         for (int k2 = 0; k2 < 5; k2++) {
/*     */           
/*  71 */           float f3 = 0.25F;
/*  72 */           this.k.a("explode", this.entCubeDeployed.t - this.entCubeDeployed.w * f3, this.entCubeDeployed.u - this.entCubeDeployed.x * f3, this.entCubeDeployed.v - this.entCubeDeployed.y * f3, this.entCubeDeployed.w, this.entCubeDeployed.x, this.entCubeDeployed.y);
/*     */         } 
/*     */       } 
/*  75 */       this.powered = true;
/*  76 */       this.deploying = true;
/*  77 */       this.deployingTimer = 0;
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/*  82 */     if (this.deploying) {
/*     */       
/*  84 */       if (this.deployingTimer == 0) {
/*     */         
/*  86 */         this.k.i(this.l, this.m, this.n);
/*  87 */         this.k.a(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D, "pg.dropper_iris_open_", 0.1F, 1.0F);
/*     */       }
/*  89 */       else if (this.deployingTimer == 10) {
/*     */         
/*  91 */         if (!this.k.J)
/*     */         {
/*  93 */           EntityCube entBlock = new EntityCube(this.k, (this.l + 0.5F), (this.m + 0.4F), (this.n + 0.5F), this.type, this);
/*  94 */           this.k.d((lq)entBlock);
/*  95 */           this.entCubeDeployed = entBlock;
/*     */         }
/*     */         else
/*     */         {
/*  99 */           this.k.i(this.l, this.m, this.n);
/*     */         }
/*     */       
/* 102 */       } else if (this.deployingTimer == 25) {
/*     */         
/* 104 */         this.k.a(this.l + 0.5D, this.m + 0.5D, this.n + 0.5D, "pg.dropper_iris_close_", 0.1F, 1.0F);
/*     */       }
/* 106 */       else if (this.deployingTimer == 40) {
/*     */         
/* 108 */         this.k.i(this.l, this.m, this.n);
/*     */       } 
/* 110 */       if (this.deployingTimer >= 50) {
/*     */         
/* 112 */         this.deployingTimer = 0;
/* 113 */         this.deploying = false;
/*     */       } 
/* 115 */       this.deployingTimer++;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean isPowered() {
/* 123 */     return this.k.B(this.l, this.m, this.n);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onDataPacket(ce net, fh pkt) {
/* 129 */     a(pkt.e);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public eg l() {
/* 135 */     bq tag = new bq();
/* 136 */     b(tag);
/* 137 */     return (eg)new fh(this.l, this.m, this.n, 0, tag);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void b(bq nbttagcompound) {
/* 143 */     super.b(nbttagcompound);
/* 144 */     nbttagcompound.a("type", this.type);
/*     */     
/* 146 */     nbttagcompound.a("powered", this.powered);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(bq nbttagcompound) {
/* 152 */     super.a(nbttagcompound);
/* 153 */     this.type = nbttagcompound.e("type");
/*     */     
/* 155 */     this.powered = nbttagcompound.n("powered");
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/tileentity/TileEntityCubeDeployer.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */