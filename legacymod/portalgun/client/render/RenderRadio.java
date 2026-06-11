/*    */ package portalgun.client.render;
/*    */ 
/*    */ import awt;
/*    */ import bbk;
/*    */ import cpw.mods.fml.common.Side;
/*    */ import cpw.mods.fml.common.asm.SideOnly;
/*    */ import lq;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import org.lwjgl.opengl.GL11;
/*    */ import portalgun.client.model.ModelRadio;
/*    */ import portalgun.common.entity.EntityRadio;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ @SideOnly(Side.CLIENT)
/*    */ public class RenderRadio
/*    */   extends bbk
/*    */ {
/* 21 */   protected awt modelRadio = (awt)new ModelRadio();
/*    */ 
/*    */ 
/*    */   
/*    */   public void renderRadio(EntityRadio radio, double par2, double par4, double par6, float par8, float par9) {
/* 26 */     GL11.glPushMatrix();
/* 27 */     GL11.glTranslatef((float)par2, (float)par4 + (((Minecraft.x()).h == null) ? 0.0F : ((Minecraft.x()).h.M - (Minecraft.x()).h.e())), (float)par6);
/* 28 */     GL11.glRotatef(180.0F - par8, 0.0F, 1.0F, 0.0F);
/* 29 */     a("/portalgun/skin_radio.png");
/* 30 */     GL11.glScalef(-1.0F, -1.0F, 1.0F);
/* 31 */     this.modelRadio.a((lq)radio, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
/* 32 */     GL11.glPopMatrix();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(lq par1Entity, double par2, double par4, double par6, float par8, float par9) {
/* 38 */     renderRadio((EntityRadio)par1Entity, par2, par4, par6, par8, par9);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/render/RenderRadio.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */