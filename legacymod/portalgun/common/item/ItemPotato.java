/*    */ package portalgun.common.item;
/*    */ 
/*    */ import cpw.mods.fml.common.Side;
/*    */ import cpw.mods.fml.common.asm.SideOnly;
/*    */ import org.lwjgl.opengl.GL11;
/*    */ import portalgun.common.PortalGun;
/*    */ import qx;
/*    */ import th;
/*    */ import uk;
/*    */ import um;
/*    */ 
/*    */ 
/*    */ public class ItemPotato
/*    */   extends uk
/*    */ {
/*    */   public int renderPass;
/*    */   
/*    */   public ItemPotato(int i) {
/* 19 */     super(i);
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 72 */     this.renderPass = 0;
/*    */     this.ch = 1;
/*    */   }
/*    */   
/*    */   public String getTextureFile() {
/*    */     return "/portalgun/items.png";
/*    */   }
/*    */   
/*    */   public int b(int par1) {
/*    */     if (this.renderPass == -1)
/*    */       return super.b(par1); 
/*    */     return a(par1, this.renderPass);
/*    */   }
/*    */   
/*    */   public int getIconIndex(um stack, int renderPass, qx player, um usingItem, int useRemaining) {
/*    */     return a(usingItem.j(), renderPass);
/*    */   }
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public boolean b() {
/*    */     return true;
/*    */   }
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public int a(int par1, int par2) {
/*    */     if (par2 == 1)
/*    */       GL11.glTranslatef(-0.04F, 0.0F, 0.0F); 
/*    */     return (par2 == 0) ? 21 : ((PortalGun.getSettings("christmasPotatOS") == 1) ? 24 : 20);
/*    */   }
/*    */   
/*    */   public th[] getCreativeTabs() {
/*    */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemPotato.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */