/*    */ package portalgun.client.model;
/*    */ 
/*    */ import awt;
/*    */ import axx;
/*    */ import lq;
/*    */ 
/*    */ public class ModelRadio
/*    */   extends awt {
/*    */   public axx body;
/*    */   
/*    */   public ModelRadio() {
/* 12 */     this.body = new axx(this, 0, 0);
/* 13 */     this.body.a(-4.0F, 0.0F, -1.5F, 8, 6, 3, 0.0F);
/* 14 */     this.body.a(0.0F, 18.0F, 0.0F);
/*    */     
/* 16 */     this.body.f = 0.0F;
/* 17 */     this.body.g = 0.0F;
/* 18 */     this.body.h = 0.0F;
/*    */     
/* 20 */     this.base = new axx(this, 22, 0);
/* 21 */     this.base.a(-4.5F, 0.0F, -2.0F, 9, 1, 4, 0.0F);
/* 22 */     this.base.a(0.0F, 23.0F, 0.0F);
/*    */     
/* 24 */     this.base.f = 0.0F;
/* 25 */     this.base.g = 0.0F;
/* 26 */     this.base.h = 0.0F;
/*    */     
/* 28 */     this.spout = new axx(this, 20, 0);
/* 29 */     this.spout.a(2.0F, 0.0F, -0.5F, 1, 1, 1, 0.0F);
/* 30 */     this.spout.a(0.0F, 17.5F, 0.0F);
/*    */     
/* 32 */     this.spout.f = 0.0F;
/* 33 */     this.spout.g = 0.0F;
/* 34 */     this.spout.h = 0.0F;
/*    */   }
/*    */   public axx base; public axx spout;
/*    */   public void a(lq entity, float f, float f1, float f2, float f3, float f4, float f5) {
/* 38 */     setRotationAngles(f, f1, f2, f3, f4, f5);
/* 39 */     this.body.a(f5);
/* 40 */     this.base.a(f5);
/* 41 */     this.spout.a(f5);
/*    */   }
/*    */ 
/*    */   
/*    */   public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
/* 46 */     this.body.g = f3 / 57.29578F;
/* 47 */     this.base.g = f3 / 57.29578F;
/* 48 */     this.spout.g = f3 / 57.29578F;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/model/ModelRadio.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */