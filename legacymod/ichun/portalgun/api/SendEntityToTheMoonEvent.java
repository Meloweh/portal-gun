/*    */ package portalgun.api;
/*    */ 
/*    */ import anq;
/*    */ import lq;
/*    */ import net.minecraftforge.event.Cancelable;
/*    */ import net.minecraftforge.event.entity.EntityEvent;
/*    */ import xv;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ @Cancelable
/*    */ public class SendEntityToTheMoonEvent
/*    */   extends EntityEvent
/*    */ {
/*    */   public final int x;
/*    */   public final int y;
/*    */   public final int z;
/*    */   
/*    */   public SendEntityToTheMoonEvent(lq entity, int i, int j, int k) {
/* 27 */     super(entity);
/* 28 */     this.x = i;
/* 29 */     this.y = j;
/* 30 */     this.z = k;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public void spawnPortalAt(xv world, int i, int j, int k, anq portalPair) {
/*    */     try {
/* 45 */       Class.forName("portalgun.common.PortalGun").getMethod("spawnPortalAt", new Class[] { xv.class, Integer.class, Integer.class, Integer.class, anq.class }).invoke(null, new Object[] { world, Integer.valueOf(i), Integer.valueOf(j), Integer.valueOf(k), portalPair });
/* 46 */     } catch (Exception e) {
/* 47 */       throw new RuntimeException(e);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/api/SendEntityToTheMoonEvent.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */