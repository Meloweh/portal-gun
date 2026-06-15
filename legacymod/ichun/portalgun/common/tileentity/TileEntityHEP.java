/*     */ package portalgun.common.tileentity;
/*     */ 
/*     */ import anq;
/*     */ import bq;
/*     */ import ce;
/*     */ import eg;
/*     */ import fh;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.entity.EntityHEP;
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
/*     */ public class TileEntityHEP
/*     */   extends anq
/*     */ {
/*  33 */   public int sideOn = 1;
/*  34 */   public int activeTime = 0;
/*  35 */   public int hepReleaseTimer = 0;
/*     */   
/*     */   public boolean isCatcher = false;
/*     */   
/*     */   public boolean active = false;
/*     */   
/*     */   public boolean powered = false;
/*     */   public boolean firstUpdate = true;
/*  43 */   public TileEntityHEP hepOrigin = null;
/*  44 */   public bq nbt = null;
/*     */ 
/*     */ 
/*     */   
/*     */   public String getInvName() {
/*  49 */     return "High Energy Pellet";
/*     */   }
/*     */ 
/*     */   
/*     */   public void setupType(int side, boolean beCatcher) {
/*  54 */     this.sideOn = side;
/*  55 */     this.isCatcher = beCatcher;
/*     */   }
/*     */ 
/*     */   
/*     */   public void g() {
/*  60 */     if (this.firstUpdate) {
/*     */       
/*  62 */       this.firstUpdate = false;
/*  63 */       this.k.i(this.l, this.m, this.n);
/*  64 */       this.k.h(this.l, this.m, this.n, PortalGun.blockMulti.cm);
/*     */       
/*  66 */       if (this.isCatcher && this.active && this.nbt != null) {
/*     */         
/*  68 */         anq te = this.k.q(this.nbt.e("hepOriginX"), this.nbt.e("hepOriginY"), this.nbt.e("hepOriginZ"));
/*  69 */         if (te != null && te instanceof TileEntityHEP) {
/*     */           
/*  71 */           TileEntityHEP hep1 = (TileEntityHEP)te;
/*  72 */           if (!hep1.isCatcher)
/*     */           {
/*  74 */             this.hepOrigin = hep1;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*  79 */     if (!this.isCatcher) {
/*     */       
/*  81 */       if (!this.powered && isPowered()) {
/*     */         
/*  83 */         this.powered = true;
/*  84 */         releaseHEP();
/*     */       }
/*  86 */       else if (this.powered && !isPowered()) {
/*     */         
/*  88 */         this.powered = false;
/*     */       } 
/*  90 */       if (this.hepReleaseTimer > 0) {
/*     */         
/*  92 */         this.hepReleaseTimer--;
/*  93 */         if (this.hepReleaseTimer == 0)
/*     */         {
/*  95 */           releaseHEP();
/*     */         }
/*     */       } 
/*  98 */       if (this.active) {
/*     */         
/* 100 */         if (this.activeTime == 0) {
/*     */           
/* 102 */           this.k.i(this.l, this.m, this.n);
/* 103 */           this.k.a((this.l + 0.5F), (this.m + 0.5F), (this.n + 0.5F), "pg.energy_sing_flyby", 0.5F, 1.0F);
/*     */         }
/* 105 */         else if (this.activeTime == 10 && !this.k.J) {
/*     */           
/* 107 */           EntityHEP hep = new EntityHEP(this.k, this);
/* 108 */           this.k.d((lq)hep);
/*     */         }
/* 110 */         else if (this.activeTime >= 20) {
/*     */           
/* 112 */           this.active = false;
/* 113 */           this.activeTime = -1;
/* 114 */           this.k.i(this.l, this.m, this.n);
/*     */         } 
/* 116 */         this.activeTime++;
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void releaseHEP() {
/* 125 */     if (!this.isCatcher && !this.active && this.powered) {
/*     */       
/* 127 */       this.active = true;
/* 128 */       this.activeTime = 0;
/*     */     }
/* 130 */     else if (this.isCatcher && this.active) {
/*     */       
/* 132 */       if (!this.k.J) {
/*     */         
/* 134 */         EntityHEP hep = new EntityHEP(this.k, this);
/* 135 */         hep.hep = this.hepOrigin;
/* 136 */         this.k.d((lq)hep);
/*     */       } 
/* 138 */       this.active = false;
/*     */       
/* 140 */       int xTile = this.l;
/* 141 */       int yTile = this.m;
/* 142 */       int zTile = this.n;
/*     */       
/* 144 */       if (this.sideOn == 0) {
/*     */         
/* 146 */         yTile++;
/*     */       }
/* 148 */       else if (this.sideOn == 1) {
/*     */         
/* 150 */         yTile--;
/*     */       }
/* 152 */       else if (this.sideOn == 2) {
/*     */         
/* 154 */         zTile++;
/*     */       }
/* 156 */       else if (this.sideOn == 3) {
/*     */         
/* 158 */         zTile--;
/*     */       }
/* 160 */       else if (this.sideOn == 4) {
/*     */         
/* 162 */         xTile++;
/*     */       }
/* 164 */       else if (this.sideOn == 5) {
/*     */         
/* 166 */         xTile--;
/*     */       } 
/* 168 */       this.k.i(this.l, this.m, this.n);
/* 169 */       this.k.h(this.l, this.m, this.n, PortalGun.blockMulti.cm);
/* 170 */       this.k.h(xTile, yTile, zTile, this.k.a(xTile, yTile, zTile));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isPowered() {
/* 176 */     return this.k.B(this.l, this.m, this.n);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onDataPacket(ce net, fh pkt) {
/* 182 */     a(pkt.e);
/* 183 */     this.firstUpdate = true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public eg l() {
/* 189 */     bq tag = new bq();
/* 190 */     b(tag);
/* 191 */     return (eg)new fh(this.l, this.m, this.n, 0, tag);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void b(bq nbt1) {
/* 197 */     super.b(nbt1);
/* 198 */     nbt1.a("sideOn", this.sideOn);
/* 199 */     nbt1.a("activeTime", this.activeTime);
/* 200 */     nbt1.a("hepReleaseTimer", this.hepReleaseTimer);
/*     */     
/* 202 */     nbt1.a("isCatcher", this.isCatcher);
/* 203 */     nbt1.a("active", this.active);
/* 204 */     nbt1.a("powered", this.powered);
/*     */     
/* 206 */     if (this.isCatcher && this.active && this.hepOrigin != null && !this.hepOrigin.isCatcher) {
/*     */       
/* 208 */       nbt1.a("hepOriginX", this.hepOrigin.l);
/* 209 */       nbt1.a("hepOriginY", this.hepOrigin.m);
/* 210 */       nbt1.a("hepOriginZ", this.hepOrigin.n);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(bq nbt1) {
/* 217 */     super.a(nbt1);
/* 218 */     this.sideOn = nbt1.e("sideOn");
/* 219 */     this.activeTime = nbt1.e("activeTime");
/* 220 */     this.hepReleaseTimer = nbt1.e("hepReleaseTimer");
/*     */     
/* 222 */     this.isCatcher = nbt1.n("isCatcher");
/* 223 */     this.active = nbt1.n("active");
/* 224 */     this.powered = nbt1.n("powered");
/*     */     
/* 226 */     this.nbt = nbt1;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/tileentity/TileEntityHEP.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */