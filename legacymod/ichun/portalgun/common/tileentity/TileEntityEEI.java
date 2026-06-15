/*    */ package portalgun.common.tileentity;
/*    */ 
/*    */ import amj;
/*    */ import anq;
/*    */ import bq;
/*    */ import ce;
/*    */ import eg;
/*    */ import fh;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class TileEntityEEI
/*    */   extends anq
/*    */ {
/* 20 */   public int type = 2;
/*    */ 
/*    */   
/*    */   public boolean powered = false;
/*    */ 
/*    */ 
/*    */   
/*    */   public void g() {
/* 28 */     boolean poweredOri = this.powered;
/*    */ 
/*    */     
/* 31 */     int i = this.l;
/* 32 */     int j = this.m;
/* 33 */     int k = this.n;
/*    */     
/* 35 */     if (this.type == 0 && this.k.s(i, j, k + 1))
/*    */     {
/* 37 */       k++;
/*    */     }
/* 39 */     if (this.type == 1 && this.k.s(i, j, k - 1))
/*    */     {
/* 41 */       k--;
/*    */     }
/* 43 */     if (this.type == 2 && this.k.s(i + 1, j, k))
/*    */     {
/* 45 */       i++;
/*    */     }
/* 47 */     if (this.type == 3 && this.k.s(i - 1, j, k))
/*    */     {
/* 49 */       i--;
/*    */     }
/* 51 */     this.powered = (this.k.B(i, j, k) || (this.k.a(i, j - 1, k) == amj.bg.cm && this.k.A(i, j - 1, k)));
/*    */     
/* 53 */     if (poweredOri != this.powered)
/*    */     {
/* 55 */       this.k.i(this.l, this.m, this.n);
/*    */     }
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean isPowered() {
/* 61 */     return this.k.B(this.l, this.m, this.n);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void onDataPacket(ce net, fh pkt) {
/* 67 */     a(pkt.e);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public eg l() {
/* 73 */     bq tag = new bq();
/* 74 */     b(tag);
/* 75 */     return (eg)new fh(this.l, this.m, this.n, 0, tag);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void b(bq nbttagcompound) {
/* 81 */     super.b(nbttagcompound);
/* 82 */     nbttagcompound.a("type", this.type);
/*    */     
/* 84 */     nbttagcompound.a("powered", this.powered);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(bq nbttagcompound) {
/* 90 */     super.a(nbttagcompound);
/* 91 */     this.type = nbttagcompound.e("type");
/*    */     
/* 93 */     this.powered = nbttagcompound.n("powered");
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/tileentity/TileEntityEEI.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */