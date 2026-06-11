/*    */ package portalgun.common.behavior;
/*    */ 
/*    */ import ax;
/*    */ import az;
/*    */ import bd;
/*    */ import md;
/*    */ import net.minecraft.server.MinecraftServer;
/*    */ import portalgun.common.core.EntityHelper;
/*    */ import qr;
/*    */ import um;
/*    */ import xv;
/*    */ 
/*    */ public class BehaviorDispensePortalGun
/*    */   extends az {
/*    */   public BehaviorDispensePortalGun(MinecraftServer server) {
/* 16 */     this.mcServer = server;
/* 17 */     this.defaultItemDispenseBehavior = new az();
/*    */   }
/*    */   private final az defaultItemDispenseBehavior;
/*    */   final MinecraftServer mcServer;
/*    */   
/*    */   public um b(ax iblocksource, um is) {
/* 23 */     if (is.j() == 3 || is.j() == 4)
/*    */     {
/* 25 */       return this.defaultItemDispenseBehavior.a(iblocksource, is);
/*    */     }
/* 27 */     xv world = iblocksource.k();
/* 28 */     qr zombie = new qr(world);
/* 29 */     bd facing = bd.a(iblocksource.h());
/* 30 */     zombie.b(iblocksource.a() + (facing.c() * 1.125F), iblocksource.b() - 1.45D, iblocksource.c() + (facing.e() * 1.125F), (facing == bd.e) ? 90.0F : ((facing == bd.c) ? 180.0F : ((facing == bd.f) ? 270.0F : 0.0F)), (facing == bd.b) ? -90.0F : ((facing == bd.a) ? 90.0F : 0.0F));
/* 31 */     zombie.b(0, is);
/* 32 */     EntityHelper.shootPortal((md)zombie, is, (is.b() instanceof portalgun.common.item.ItemPortalGunBlue) ? 1 : 2);
/* 33 */     return is;
/*    */   }
/*    */   
/*    */   protected void a(ax par1IBlockSource) {}
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/common/behavior/BehaviorDispensePortalGun.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */