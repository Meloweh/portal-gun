/*    */ package portalgun.common.item;
/*    */ 
/*    */ import cpw.mods.fml.common.Side;
/*    */ import cpw.mods.fml.common.asm.SideOnly;
/*    */ import java.util.List;
/*    */ import net.minecraftforge.common.IArmorTextureProvider;
/*    */ import portalgun.common.PortalGun;
/*    */ import st;
/*    */ import su;
/*    */ import th;
/*    */ import uk;
/*    */ import um;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ItemArmour
/*    */   extends st
/*    */   implements IArmorTextureProvider
/*    */ {
/*    */   public ItemArmour(int i, su enumarmormaterial, int j, int k) {
/* 22 */     super(i, enumarmormaterial, j, k);
/* 23 */     e(0);
/* 24 */     a(true);
/* 25 */     this.ch = 1;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public String getArmorTextureFile(um itemstack) {
/* 32 */     return "/portalgun/skin_lfb.png";
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String getTextureFile() {
/* 38 */     return "/portalgun/items.png";
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(int par1, th par2CreativeTabs, List<um> itemList) {
/* 44 */     if (PortalGun.isModPartEnabled(PortalGun.EnumModPart.LONGFALLBOOTS) && this.cg != uk.bs.cg && this.cg != uk.bC.cg)
/*    */     {
/* 46 */       itemList.add(new um((uk)this, 1));
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public th[] getCreativeTabs() {
/* 53 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemArmour.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */