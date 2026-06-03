/*    */ package me.ichun.mods.portalgun.common.portal.info;
/*    */ 
/*    */ 
/*    */ public class ChannelIndicator
/*    */   implements Comparable<ChannelIndicator>
/*    */ {
/*    */   public final ChannelInfo info;
/*    */   public final int dimension;
/*    */   public boolean portalAAvailable;
/*    */   public boolean portalBAvailable;
/*    */   
/*    */   public ChannelIndicator(ChannelInfo info, int dimension) {
/* 13 */     this.info = info;
/* 14 */     this.dimension = dimension;
/*    */   }
/*    */ 
/*    */   
/*    */   public ChannelIndicator setPortalAStatus(boolean available) {
/* 19 */     this.portalAAvailable = available;
/* 20 */     return this;
/*    */   }
/*    */ 
/*    */   
/*    */   public ChannelIndicator setPortalBStatus(boolean available) {
/* 25 */     this.portalBAvailable = available;
/* 26 */     return this;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean equals(Object o) {
/* 32 */     return (o instanceof ChannelIndicator && ((ChannelIndicator)o).info.equals(this.info) && ((ChannelIndicator)o).dimension == this.dimension);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public int compareTo(ChannelIndicator o) {
/* 38 */     if (this.info.uuid.equals(o.info.uuid))
/*    */     {
/* 40 */       return this.info.channelName.compareTo(o.info.channelName);
/*    */     }
/* 42 */     return 0;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/portal/info/ChannelIndicator.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */