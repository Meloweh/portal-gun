/*     */ package portalgun.common.entity;
/*     */ 
/*     */ import aju;
/*     */ import amj;
/*     */ import anq;
/*     */ import anw;
/*     */ import bq;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import cpw.mods.fml.common.asm.SideOnly;
/*     */ import lq;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.tileentity.TileEntityAFP;
/*     */ import um;
/*     */ import xv;
/*     */ 
/*     */ public class EntityBlock
/*     */   extends lq {
/*     */   public int age;
/*     */   public int xOri;
/*     */   public int yOri;
/*     */   
/*     */   public EntityBlock(xv world) {
/*  23 */     super(world);
/*  24 */     this.age = 0;
/*  25 */     this.xOri = 0;
/*  26 */     this.yOri = 0;
/*  27 */     this.zOri = 0;
/*     */     
/*  29 */     this.tileEntity = null;
/*     */     
/*  31 */     this.dummy = false;
/*     */     
/*  33 */     this.l = 10.0D;
/*  34 */     this.m = true;
/*  35 */     this.af = true;
/*     */     
/*  37 */     a(0.925F, 0.925F);
/*     */     
/*  39 */     this.M = this.O / 2.0F;
/*     */   }
/*     */   public int zOri; public anq tileEntity; public boolean dummy;
/*     */   
/*     */   public EntityBlock(xv world, int i, int j, int k, boolean isDummy) {
/*  44 */     this(world);
/*  45 */     this.xOri = i;
/*  46 */     this.yOri = j;
/*  47 */     this.zOri = k;
/*     */     
/*  49 */     if (amj.p[this.p.a(i, j, k)] != null) {
/*     */       
/*  51 */       setBlockIdAndMeta(this.p.a(i, j, k), this.p.h(i, j, k));
/*  52 */       this.tileEntity = world.q(i, j, k);
/*  53 */       if (this.tileEntity != null && amj.p[getBlockID()] instanceof aju) {
/*     */         
/*  55 */         world.a(i, j, k, ((aju)amj.p[getBlockID()]).createNewTileEntity(world, getMeta()));
/*  56 */         this.tileEntity.w_();
/*     */       } 
/*     */       
/*  59 */       world.d(i, j, k, 0, 0);
/*     */     } 
/*     */     
/*  62 */     this.dummy = isDummy;
/*  63 */     b(i + 0.5D, (j + this.O / 2.0F), k + 0.5D, 0.0F, 0.0F);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean L() {
/*  69 */     return !this.L;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean M() {
/*  75 */     return !this.L;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void d(int i) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public anw g(lq entity) {
/*  86 */     return entity.D;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public anw E() {
/*  92 */     return this.D;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a() {
/*  98 */     this.ag.a(16, Integer.valueOf(amj.C.cm));
/*  99 */     this.ag.a(17, Integer.valueOf(0));
/*     */   }
/*     */ 
/*     */   
/*     */   public void setBlockIdAndMeta(int i, int j) {
/* 104 */     this.ag.b(16, Integer.valueOf(i));
/* 105 */     this.ag.b(17, Integer.valueOf(j));
/*     */   }
/*     */ 
/*     */   
/*     */   public int getBlockID() {
/* 110 */     return this.ag.c(16);
/*     */   }
/*     */ 
/*     */   
/*     */   public int getMeta() {
/* 115 */     return this.ag.c(17);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void x() {
/* 121 */     super.x();
/* 122 */     if (this.p.J && amj.p[getBlockID()] == null)
/*     */     {
/* 124 */       for (int k2 = 0; k2 < 5; k2++) {
/*     */         
/* 126 */         float f3 = 0.25F;
/* 127 */         this.p.a("explode", this.t - this.w * f3, this.u - this.x * f3, this.v - this.y * f3, this.w, this.x, this.y);
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void j_() {
/* 135 */     if (amj.p[getBlockID()] == null) {
/*     */       
/* 137 */       x();
/*     */       return;
/*     */     } 
/* 140 */     this.ab++;
/* 141 */     this.age++;
/* 142 */     B();
/*     */     
/* 144 */     int i = (int)Math.floor(this.t);
/* 145 */     int j = (int)Math.floor(this.u);
/* 146 */     int k = (int)Math.floor(this.v);
/*     */     
/* 148 */     this.q = this.t;
/* 149 */     this.r = this.u;
/* 150 */     this.s = this.v;
/* 151 */     d(this.w, this.x, this.y);
/*     */     
/* 153 */     if (!PortalGun.isGrabbed(this) && !this.dummy) {
/*     */       
/* 155 */       this.x -= 0.04D;
/*     */       
/* 157 */       if (PortalGun.getSettings("grabBlockMode") == 3 || (PortalGun.getSettings("grabBlockMode") == 2 && this.E) || (PortalGun.getSettings("grabBlockMode") == 1 && this.H)) {
/*     */         
/* 159 */         this.w *= 0.699999988079071D;
/* 160 */         this.y *= 0.699999988079071D;
/*     */         
/* 162 */         i = (int)Math.floor(this.t);
/* 163 */         j = (int)Math.floor(this.u);
/* 164 */         k = (int)Math.floor(this.v);
/*     */         
/* 166 */         int blockID = this.p.a(i, j, k);
/* 167 */         if (blockID != amj.af.cm && !this.p.J && (blockID != PortalGun.blockMulti.cm || this.p.q(i, j, k) == null || !(this.p.q(i, j, k) instanceof TileEntityAFP) || !((TileEntityAFP)this.p.q(i, j, k)).isSuitable(this))) {
/*     */           
/* 169 */           x();
/*     */           
/* 171 */           if (blockID == getBlockID() || !this.p.d(i, j, k, getBlockID(), getMeta())) {
/*     */             
/* 173 */             a(new um(getBlockID(), 1, getMeta()), 0.0F);
/*     */           }
/*     */           else {
/*     */             
/* 177 */             if (amj.p[blockID] instanceof ajq)
/*     */             {
/* 179 */               this.p.d(i, j, k, getBlockID(), getMeta());
/*     */             }
/* 181 */             if (this.tileEntity != null) {
/*     */               
/* 183 */               this.tileEntity.l = i;
/* 184 */               this.tileEntity.m = i;
/* 185 */               this.tileEntity.n = i;
/* 186 */               this.tileEntity.k = this.p;
/*     */               
/* 188 */               this.tileEntity.s();
/* 189 */               this.p.a(i, j, k, this.tileEntity);
/*     */             } 
/* 191 */             this.p.c(i, j, k, getMeta());
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/* 196 */     this.w *= 0.98D;
/* 197 */     this.x *= 0.98D;
/* 198 */     this.y *= 0.98D;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean af() {
/* 204 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void a(bq nbt) {
/* 211 */     if (amj.p[nbt.c("block")] == null)
/*     */     {
/* 213 */       x();
/*     */     }
/* 215 */     setBlockIdAndMeta(nbt.c("block"), nbt.c("meta"));
/* 216 */     this.tileEntity = null;
/*     */     
/* 218 */     if (amj.p[getBlockID()] instanceof aju) {
/*     */       
/* 220 */       this.tileEntity = ((aju)amj.p[getBlockID()]).createNewTileEntity(this.p, getMeta());
/* 221 */       this.tileEntity.a(nbt.l("tileEntity"));
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected void b(bq nbt) {
/* 228 */     nbt.a("block", (byte)getBlockID());
/* 229 */     nbt.a("meta", (byte)getMeta());
/*     */     
/* 231 */     bq tag = new bq();
/* 232 */     if (this.tileEntity != null)
/*     */     {
/* 234 */       this.tileEntity.b(tag);
/*     */     }
/*     */     
/* 237 */     nbt.a("tileEntity", tag);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public float R() {
/* 243 */     return 0.0F;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean av() {
/* 250 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/entity/EntityBlock.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */