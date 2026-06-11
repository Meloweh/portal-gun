/*    */ package portalgun.client.render;
/*    */ 
/*    */ import bao;
/*    */ import bbk;
/*    */ import lq;
/*    */ import org.lwjgl.opengl.GL11;
/*    */ import portalgun.common.entity.EntityPortalBall;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class RenderPortalBall
/*    */   extends bbk
/*    */ {
/*    */   public void renderBall(EntityPortalBall portalball, double d, double d1, double d2, float f, float f1) {
/* 15 */     GL11.glPushMatrix();
/* 16 */     GL11.glTranslatef((float)d, (float)d1, (float)d2);
/* 17 */     GL11.glEnable(32826);
/* 18 */     GL11.glScalef(0.3F, 0.3F, 0.3F);
/*    */     
/* 20 */     GL11.glEnable(3042);
/* 21 */     GL11.glBlendFunc(770, 771);
/*    */     
/* 23 */     int ll = portalball.getRendColour();
/* 24 */     float ff = (ll >> 16 & 0xFF) / 255.0F;
/* 25 */     float ff1 = (ll >> 8 & 0xFF) / 255.0F;
/* 26 */     float ff2 = (ll & 0xFF) / 255.0F;
/* 27 */     float ff3 = 0.5F;
/* 28 */     float ff10 = ff3 * ff;
/* 29 */     float ff13 = ff3 * ff1;
/* 30 */     float ff16 = ff3 * ff2;
/* 31 */     float ff19 = 1.6F;
/* 32 */     a("/portalgun/portalball.png");
/* 33 */     float f2 = 0.0F;
/* 34 */     float f3 = 1.0F;
/* 35 */     float f4 = 0.0F;
/* 36 */     float f5 = 1.0F;
/* 37 */     bao tessellator = bao.a;
/* 38 */     float f6 = 1.0F;
/* 39 */     float f7 = 0.5F;
/* 40 */     float f8 = 0.5F;
/* 41 */     GL11.glRotatef(180.0F - this.b.i, 0.0F, 1.0F, 0.0F);
/* 42 */     GL11.glRotatef(-this.b.j, 1.0F, 0.0F, 0.0F);
/* 43 */     tessellator.b();
/* 44 */     tessellator.a(ff10 * ff19, ff13 * ff19, ff16 * ff19);
/* 45 */     tessellator.b(0.0F, 1.0F, 0.0F);
/* 46 */     tessellator.a((0.0F - f7), (0.0F - f8), 0.0D, f2, f5);
/* 47 */     tessellator.a((f6 - f7), (0.0F - f8), 0.0D, f3, f5);
/* 48 */     tessellator.a((f6 - f7), (1.0F - f8), 0.0D, f3, f4);
/* 49 */     tessellator.a((0.0F - f7), (1.0F - f8), 0.0D, f2, f4);
/* 50 */     tessellator.a();
/*    */     
/* 52 */     GL11.glDisable(3042);
/*    */     
/* 54 */     GL11.glDisable(32826);
/* 55 */     GL11.glPopMatrix();
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(lq entity, double d, double d1, double d2, float f, float f1) {
/* 63 */     renderBall((EntityPortalBall)entity, d, d1, d2, f, f1);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/RenderPortalBall.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */