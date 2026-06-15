/*    */ package portalgun.common.item;
/*    */ 
/*    */ import java.util.List;
/*    */ import portalgun.common.PortalGun;
/*    */ import qx;
/*    */ import th;
/*    */ import uk;
/*    */ import um;
/*    */ import xv;
/*    */ 
/*    */ public class ItemEnderDust extends uk {
/*    */   public ItemEnderDust(int i, int j) {
/* 13 */     super(i);
/* 14 */     this.ch = j;
/* 15 */     e(0);
/* 16 */     a(true);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String getTextureFile() {
/* 22 */     return "/portalgun/items.png";
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean a(um itemstack, qx entityplayer, xv world, int i, int j, int k, int l, float f, float f1, float f2) {
/* 28 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(int par1, th par2CreativeTabs, List<um> itemList) {
/* 34 */     if (PortalGun.isModPartEnabled(PortalGun.EnumModPart.PORTAL) && this.cg != uk.bs.cg && this.cg != uk.bC.cg)
/*    */     {
/* 36 */       itemList.add(new um(this, 1));
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public th[] getCreativeTabs() {
/* 43 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemEnderDust.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */