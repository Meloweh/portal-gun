/*    */ package portalgun.client.render;
/*    */ 
/*    */ import amj;
/*    */ import bao;
/*    */ import baq;
/*    */ import bbk;
/*    */ import bes;
/*    */ import lq;
/*    */ import org.lwjgl.opengl.GL11;
/*    */ import portalgun.common.entity.EntityCube;
/*    */ 
/*    */ public class RenderCube
/*    */   extends bbk {
/* 14 */   private baq c = new baq();
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void renderCube(EntityCube entBlock, double d, double d1, double d2, float f, float f1) {
/* 20 */     amj block = amj.p[amj.C.cm];
/* 21 */     GL11.glEnable(32826);
/* 22 */     GL11.glPushMatrix();
/* 23 */     GL11.glTranslatef((float)d, (float)d1, (float)d2);
/* 24 */     GL11.glRotatef(entBlock.z, 0.0F, -1.0F, 0.0F);
/* 25 */     GL11.glRotatef(entBlock.A, 1.0F, 0.0F, 1.0F);
/* 26 */     int i = entBlock.b(f);
/* 27 */     int j = i % 65536;
/* 28 */     int k = i / 65536;
/* 29 */     bes.a(bes.b, j / 1.0F, k / 1.0F);
/* 30 */     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/* 31 */     GL11.glScaled(0.95D, 0.95D, 0.95D);
/* 32 */     a("/portalgun/blocks.png");
/*    */     
/* 34 */     GL11.glEnable(3042);
/* 35 */     GL11.glBlendFunc(770, 771);
/*    */     
/* 37 */     bao tessellator = bao.a;
/*    */     
/* 39 */     if (entBlock.getBouncy()) {
/*    */ 
/*    */       
/* 42 */       int ll = 2724563;
/* 43 */       float ff = (ll >> 16 & 0xFF) / 255.0F;
/* 44 */       float ff1 = (ll >> 8 & 0xFF) / 255.0F;
/* 45 */       float ff2 = (ll & 0xFF) / 255.0F;
/*    */       
/* 47 */       float ff3 = 1.5F;
/* 48 */       float ff10 = ff3 * ff;
/* 49 */       float ff13 = ff3 * ff1;
/* 50 */       float ff16 = ff3 * ff2;
/*    */       
/* 52 */       float ff19 = 1.0F;
/*    */       
/* 54 */       GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.98F);
/*    */     } 
/*    */     
/* 57 */     int sideTexture = (entBlock.getType() == 1) ? 16 : ((entBlock.getType() == 2) ? 17 : (entBlock.active ? 35 : 34));
/* 58 */     int frontTexture = entBlock.active ? 37 : 36;
/*    */     
/* 60 */     this.c.a(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
/*    */     
/* 62 */     GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
/* 63 */     tessellator.b();
/* 64 */     tessellator.b(0.0F, -1.0F, 0.0F);
/* 65 */     this.c.t = false;
/* 66 */     this.c.a(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 67 */     tessellator.a();
/* 68 */     tessellator.b();
/* 69 */     tessellator.b(0.0F, 1.0F, 0.0F);
/* 70 */     this.c.b(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 71 */     tessellator.a();
/* 72 */     tessellator.b();
/* 73 */     tessellator.b(0.0F, 0.0F, -1.0F);
/* 74 */     this.c.c(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 75 */     tessellator.a();
/* 76 */     tessellator.b();
/* 77 */     tessellator.b(0.0F, 0.0F, 1.0F);
/* 78 */     this.c.d(block, 0.0D, 0.0D, 0.0D, (entBlock.getType() == 3) ? frontTexture : sideTexture);
/* 79 */     tessellator.a();
/* 80 */     tessellator.b();
/* 81 */     tessellator.b(-1.0F, 0.0F, 0.0F);
/* 82 */     this.c.e(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 83 */     tessellator.a();
/* 84 */     tessellator.b();
/* 85 */     tessellator.b(1.0F, 0.0F, 0.0F);
/* 86 */     this.c.f(block, 0.0D, 0.0D, 0.0D, sideTexture);
/* 87 */     tessellator.a();
/* 88 */     GL11.glTranslatef(0.5F, 0.5F, 0.5F);
/* 89 */     GL11.glDisable(3042);
/*    */ 
/*    */     
/* 92 */     GL11.glPopMatrix();
/* 93 */     GL11.glDisable(32826);
/*    */   }
/*    */ 
/*    */   
/*    */   public void a(lq entity, double d, double d1, double d2, float f, float f1) {
/* 98 */     renderCube((EntityCube)entity, d, d1, d2, f, f1);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/RenderCube.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */