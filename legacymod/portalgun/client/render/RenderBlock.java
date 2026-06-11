/*    */ package portalgun.client.render;
/*    */ 
/*    */ import amj;
/*    */ import baq;
/*    */ import bbk;
/*    */ import bes;
/*    */ import lq;
/*    */ import net.minecraftforge.client.ForgeHooksClient;
/*    */ import org.lwjgl.opengl.GL11;
/*    */ import portalgun.common.entity.EntityBlock;
/*    */ 
/*    */ public class RenderBlock extends bbk {
/* 13 */   private baq c = new baq();
/*    */ 
/*    */   
/*    */   public RenderBlock() {
/* 17 */     this.d = 0.5F;
/*    */   }
/*    */ 
/*    */   
/*    */   public void renderBlock(EntityBlock entBlock, double d, double d1, double d2, float f, float f1) {
/* 22 */     amj block = amj.p[entBlock.getBlockID()];
/* 23 */     if (block == null) {
/*    */       return;
/*    */     }
/*    */     
/* 27 */     GL11.glEnable(32826);
/* 28 */     GL11.glPushMatrix();
/* 29 */     GL11.glTranslatef((float)d, (float)d1, (float)d2);
/* 30 */     int i = entBlock.b(f);
/* 31 */     int j = i % 65536;
/* 32 */     int k = i / 65536;
/* 33 */     bes.a(bes.b, j / 1.0F, k / 1.0F);
/* 34 */     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/* 35 */     a("/terrain.png");
/* 36 */     ForgeHooksClient.beforeBlockRender(block, this.c);
/* 37 */     this.c.a(block, entBlock.getMeta(), 1.0F);
/* 38 */     ForgeHooksClient.afterBlockRender(block, this.c);
/* 39 */     GL11.glPopMatrix();
/* 40 */     GL11.glDisable(32826);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(lq ent, double d, double d1, double d2, float f, float f1) {
/* 46 */     renderBlock((EntityBlock)ent, d, d1, d2, f, f1);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/RenderBlock.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */