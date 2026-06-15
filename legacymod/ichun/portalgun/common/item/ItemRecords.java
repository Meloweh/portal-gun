/*    */ package portalgun.common.item;
/*    */ 
/*    */ import cpw.mods.fml.common.Side;
/*    */ import cpw.mods.fml.common.asm.SideOnly;
/*    */ import java.util.List;
/*    */ import portalgun.common.PortalGun;
/*    */ import qx;
/*    */ import th;
/*    */ import uk;
/*    */ import um;
/*    */ import uw;
/*    */ import ux;
/*    */ 
/*    */ public class ItemRecords
/*    */   extends ux
/*    */ {
/*    */   public String recordInfo;
/*    */   
/*    */   public ItemRecords(int par1, String par2Str, String info) {
/* 20 */     super(par1, par2Str);
/* 21 */     this.recordInfo = info;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public String getTextureFile() {
/* 27 */     return "/portalgun/items.png";
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public void a(um is, qx par2EntityPlayer, List<String> list, boolean par4) {
/* 34 */     list.add(g());
/* 35 */     if (this.recordInfo.equalsIgnoreCase("Still Alive") || this.recordInfo.equals("Want You Gone")) {
/*    */       
/* 37 */       list.add("Written by Jonathan Coulton");
/* 38 */       list.add("Performed by Ellen McLain");
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public String g() {
/* 46 */     return "Valve - " + this.recordInfo;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public uw e(um par1ItemStack) {
/* 53 */     return uw.c;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void a(int par1, th par2CreativeTabs, List<um> itemList) {
/* 59 */     if (PortalGun.isModPartEnabled(PortalGun.EnumModPart.STORAGECUBES) && this.cg != uk.bs.cg && this.cg != uk.bC.cg)
/*    */     {
/* 61 */       itemList.add(new um((uk)this, 1, 0));
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public th[] getCreativeTabs() {
/* 68 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemRecords.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */