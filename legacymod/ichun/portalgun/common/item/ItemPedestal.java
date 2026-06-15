/*    */ package portalgun.common.item;
/*    */ import amj;
/*    */ import java.util.List;
/*    */ import lq;
/*    */ import net.minecraftforge.common.ForgeDirection;
/*    */ import portalgun.common.PortalGun;
/*    */ import portalgun.common.entity.EntityPedestal;
/*    */ import qx;
/*    */ import th;
/*    */ import uk;
/*    */ import um;
/*    */ import xv;
/*    */ 
/*    */ public class ItemPedestal extends uk {
/*    */   public ItemPedestal(int i) {
/* 16 */     super(i);
/* 17 */     this.ch = 16;
/* 18 */     e(0);
/* 19 */     a(true);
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
/*    */   public boolean a(um is, qx player, xv world, int i, int j, int k, int l, float f, float f1, float f2) {
/* 31 */     if (l != 1)
/*    */     {
/* 33 */       return false;
/*    */     }
/* 35 */     int bId = world.a(i, j, k);
/* 36 */     int meta = world.h(i, j, k);
/* 37 */     if (bId == amj.aV.cm) {
/*    */       
/* 39 */       j--;
/* 40 */       bId = world.a(i, j, k);
/*    */     } 
/* 42 */     if (world.isBlockSolidOnSide(i, j, k, ForgeDirection.UP) || bId == amj.bg.cm || (bId == PortalGun.blockMulti.cm && meta == 10))
/*    */     {
/* 44 */       if (world.a(1, i, j + 1, k, false, l, (lq)null) && world.a(1, i, j + 2, k, false, l, (lq)null)) {
/*    */         
/* 46 */         if (!world.J) {
/*    */           
/* 48 */           int l1 = ke.c((player.z * 4.0F / 360.0F) + 0.5D) & 0x3;
/* 49 */           world.d((lq)new EntityPedestal(world, i + 0.5D, (j + 1), k + 0.5D, l1));
/*    */         } 
/* 51 */         is.a--;
/* 52 */         return true;
/*    */       } 
/*    */     }
/* 55 */     return false;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public th[] getCreativeTabs() {
/* 61 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(int par1, th par2CreativeTabs, List<um> itemList) {
/* 67 */     if (PortalGun.isModPartEnabled(PortalGun.EnumModPart.PORTAL) && this.cg != uk.bs.cg && this.cg != uk.bC.cg)
/*    */     {
/* 69 */       itemList.add(new um(this, 1, 0));
/*    */     }
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemPedestal.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */