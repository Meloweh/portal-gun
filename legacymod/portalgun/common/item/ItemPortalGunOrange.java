/*    */ package portalgun.common.item;
/*    */ 
/*    */ 
/*    */ public class ItemPortalGunOrange
/*    */   extends ItemPortalGun
/*    */ {
/*    */   public ItemPortalGunOrange(int i) {
/*  8 */     super(i);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public int b(int i) {
/* 14 */     if (i == 1)
/*    */     {
/* 16 */       return 3;
/*    */     }
/* 18 */     if (i == 2)
/*    */     {
/* 20 */       return 5;
/*    */     }
/* 22 */     if (i == 3)
/*    */     {
/* 24 */       return 7;
/*    */     }
/* 26 */     if (i == 4)
/*    */     {
/* 28 */       return 19;
/*    */     }
/* 30 */     return this.ci;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemPortalGunOrange.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */