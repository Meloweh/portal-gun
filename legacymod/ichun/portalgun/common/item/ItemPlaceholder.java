/*    */ package portalgun.common.item;
/*    */ 
/*    */ import portalgun.common.PortalGun;
/*    */ import qx;
/*    */ import th;
/*    */ import uk;
/*    */ import um;
/*    */ import xv;
/*    */ 
/*    */ public class ItemPlaceholder
/*    */   extends uk {
/*    */   public ItemPlaceholder(int i) {
/* 13 */     super(i);
/*    */   }
/*    */ 
/*    */   
/*    */   public ItemPlaceholder(int i, int j) {
/* 18 */     super(i);
/* 19 */     this.ch = j;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String getTextureFile() {
/* 25 */     return "/portalgun/items.png";
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean a(um itemstack, qx entityplayer, xv world, int i, int j, int k, int l, float f, float f1, float f2) {
/* 31 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public th[] getCreativeTabs() {
/* 37 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemPlaceholder.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */