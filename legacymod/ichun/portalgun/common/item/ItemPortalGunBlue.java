/*    */ package portalgun.common.item;
/*    */ 
/*    */ import java.util.List;
/*    */ import portalgun.common.PortalGun;
/*    */ import th;
/*    */ import uk;
/*    */ import um;
/*    */ 
/*    */ 
/*    */ public class ItemPortalGunBlue
/*    */   extends ItemPortalGun
/*    */ {
/*    */   public ItemPortalGunBlue(int i) {
/* 14 */     super(i);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public int b(int i) {
/* 20 */     if (i == 1)
/*    */     {
/* 22 */       return 2;
/*    */     }
/* 24 */     if (i == 2)
/*    */     {
/* 26 */       return 4;
/*    */     }
/* 28 */     if (i == 3)
/*    */     {
/* 30 */       return 6;
/*    */     }
/* 32 */     if (i == 4)
/*    */     {
/* 34 */       return 18;
/*    */     }
/* 36 */     return this.ci;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(int par1, th par2CreativeTabs, List<um> itemList) {
/* 42 */     if (PortalGun.isModPartEnabled(PortalGun.EnumModPart.PORTAL) && this.cg != uk.bs.cg && this.cg != uk.bC.cg) {
/*    */       
/* 44 */       itemList.add(new um(this, 1, 0));
/* 45 */       itemList.add(new um(this, 1, 1));
/* 46 */       itemList.add(new um(this, 1, 2));
/* 47 */       itemList.add(new um(this, 1, 3));
/* 48 */       itemList.add(new um(this, 1, 4));
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemPortalGunBlue.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */