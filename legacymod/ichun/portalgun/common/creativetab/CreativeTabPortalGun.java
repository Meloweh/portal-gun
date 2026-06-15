/*    */ package portalgun.common.creativetab;
/*    */ 
/*    */ import cpw.mods.fml.common.Side;
/*    */ import cpw.mods.fml.common.asm.SideOnly;
/*    */ import portalgun.common.PortalGun;
/*    */ import th;
/*    */ 
/*    */ public class CreativeTabPortalGun
/*    */   extends th
/*    */ {
/*    */   public CreativeTabPortalGun(String par2Str) {
/* 12 */     super(par2Str);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public int e() {
/* 22 */     return PortalGun.itemPGBlue.cg;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/creativetab/CreativeTabPortalGun.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */