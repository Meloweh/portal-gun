/*    */ package portalgun.client.render;
/*    */ 
/*    */ import bao;
/*    */ import bbk;
/*    */ import lq;
/*    */ import org.lwjgl.opengl.GL11;
/*    */ import portalgun.common.entity.EntityBullet;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class RenderBullet
/*    */   extends bbk
/*    */ {
/*    */   public void renderBullet(EntityBullet entityportalbullet, double d, double d1, double d2, float f, float f1) {
/* 19 */     a("/portalgun/turretBullet.png");
/* 20 */     GL11.glPushMatrix();
/* 21 */     GL11.glTranslatef((float)d, (float)d1, (float)d2);
/* 22 */     GL11.glRotatef(entityportalbullet.B + (entityportalbullet.z - entityportalbullet.B) * f1 - 90.0F, 0.0F, 1.0F, 0.0F);
/* 23 */     GL11.glRotatef(entityportalbullet.C + (entityportalbullet.A - entityportalbullet.C) * f1, 0.0F, 0.0F, 1.0F);
/* 24 */     bao tessellator = bao.a;
/* 25 */     int i = 0;
/* 26 */     float f2 = 0.0F;
/* 27 */     float f3 = 0.5F;
/* 28 */     float f4 = (0 + i * 10) / 32.0F;
/* 29 */     float f5 = (5 + i * 10) / 32.0F;
/* 30 */     float f6 = 0.0F;
/* 31 */     float f7 = 0.15625F;
/* 32 */     float f8 = (5 + i * 10) / 32.0F;
/* 33 */     float f9 = (10 + i * 10) / 32.0F;
/* 34 */     float f10 = 0.05625F;
/* 35 */     GL11.glEnable(32826);
/* 36 */     GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
/* 37 */     GL11.glScalef(f10, f10, f10);
/* 38 */     GL11.glTranslatef(-4.0F, 0.0F, 0.0F);
/* 39 */     GL11.glNormal3f(f10, 0.0F, 0.0F);
/* 40 */     tessellator.b();
/* 41 */     tessellator.a(-7.0D, -2.0D, -2.0D, f6, f8);
/* 42 */     tessellator.a(-7.0D, -2.0D, 2.0D, f7, f8);
/* 43 */     tessellator.a(-7.0D, 2.0D, 2.0D, f7, f9);
/* 44 */     tessellator.a(-7.0D, 2.0D, -2.0D, f6, f9);
/* 45 */     tessellator.a();
/* 46 */     GL11.glNormal3f(-f10, 0.0F, 0.0F);
/* 47 */     tessellator.b();
/* 48 */     tessellator.a(-7.0D, 2.0D, -2.0D, f6, f8);
/* 49 */     tessellator.a(-7.0D, 2.0D, 2.0D, f7, f8);
/* 50 */     tessellator.a(-7.0D, -2.0D, 2.0D, f7, f9);
/* 51 */     tessellator.a(-7.0D, -2.0D, -2.0D, f6, f9);
/* 52 */     tessellator.a();
/* 53 */     for (int j = 0; j < 4; j++) {
/*    */       
/* 55 */       GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
/* 56 */       GL11.glNormal3f(0.0F, 0.0F, f10);
/* 57 */       tessellator.b();
/* 58 */       tessellator.a(-8.0D, -2.0D, 0.0D, f2, f4);
/* 59 */       tessellator.a(8.0D, -2.0D, 0.0D, f3, f4);
/* 60 */       tessellator.a(8.0D, 2.0D, 0.0D, f3, f5);
/* 61 */       tessellator.a(-8.0D, 2.0D, 0.0D, f2, f5);
/* 62 */       tessellator.a();
/*    */     } 
/*    */     
/* 65 */     GL11.glDisable(32826);
/* 66 */     GL11.glPopMatrix();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(lq entity, double d, double d1, double d2, float f, float f1) {
/* 72 */     renderBullet((EntityBullet)entity, d, d1, d2, f, f1);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/RenderBullet.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */