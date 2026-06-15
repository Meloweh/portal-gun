/*     */ package portalgun.common.item;
/*     */ import cpw.mods.fml.common.FMLCommonHandler;
/*     */ import cpw.mods.fml.common.Side;
/*     */ import java.util.List;
/*     */ import lq;
/*     */ import md;
/*     */ import portalgun.common.PortalGun;
/*     */ import portalgun.common.core.EntityHelper;
/*     */ import qx;
/*     */ import th;
/*     */ import uk;
/*     */ import um;
/*     */ import vn;
/*     */ import xv;
/*     */ 
/*     */ public class ItemPortalGun extends uk {
/*     */   public ItemPortalGun(int i) {
/*  18 */     super(i);
/*  19 */     this.ch = 1;
/*  20 */     e(0);
/*  21 */     a(true);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getTextureFile() {
/*  27 */     return "/portalgun/items.png";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onBlockStartBreak(um itemstack, int i, int j, int k, qx player) {
/*  33 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onLeftClickEntity(um stack, qx player, lq entity) {
/*  39 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onItemUseFirst(um stack, qx player, xv world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
/*  45 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void a(int par1, th par2CreativeTabs, List itemList) {}
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void a(um is, qx player, List<String> list, boolean flag) {
/*  57 */     switch (is.j()) {
/*     */ 
/*     */       
/*     */       case 0:
/*  61 */         list.add("Default Portal Gun");
/*     */         break;
/*     */ 
/*     */       
/*     */       case 1:
/*  66 */         list.add("Atlas' Portal Gun");
/*     */         break;
/*     */ 
/*     */       
/*     */       case 2:
/*  71 */         list.add("P-Body's Portal Gun");
/*     */         break;
/*     */ 
/*     */       
/*     */       case 3:
/*  76 */         list.add("Bacon Gun");
/*     */         break;
/*     */ 
/*     */       
/*     */       case 4:
/*  81 */         list.add("Potato Gun");
/*     */         break;
/*     */ 
/*     */       
/*     */       case 5:
/*  86 */         list.add("Single Colored Default Portal Gun");
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public th[] getCreativeTabs() {
/*  95 */     return new th[] { w(), PortalGun.creativeTabPortalGun };
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public vn d_(um par1ItemStack) {
/* 101 */     return vn.e;
/*     */   }
/*     */ 
/*     */   
/*     */   public um a(um is, xv world, qx player) {
/* 106 */     if (!world.J)
/*     */     {
/* 108 */       if (!(FMLCommonHandler.instance().getMinecraftServerInstance().ad()).b.contains(player))
/*     */       {
/* 110 */         EntityHelper.shootPortal((md)player, is, (is.b() instanceof ItemPortalGunBlue) ? 1 : 2);
/*     */       }
/*     */     }
/* 113 */     return is;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/item/ItemPortalGun.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */