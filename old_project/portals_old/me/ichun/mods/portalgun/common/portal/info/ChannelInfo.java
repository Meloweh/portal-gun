/*    */ package me.ichun.mods.portalgun.common.portal.info;
/*    */ 
/*    */ import net.minecraft.nbt.NBTTagCompound;
/*    */ 
/*    */ 
/*    */ public class ChannelInfo
/*    */ {
/*    */   public String uuid;
/*    */   public String channelName;
/*    */   public int colourA;
/*    */   public int colourB;
/*    */   
/*    */   public ChannelInfo(String uuid, String channelName) {
/* 14 */     this.uuid = uuid;
/* 15 */     this.channelName = channelName;
/* 16 */     this.colourA = -1;
/* 17 */     this.colourB = -1;
/*    */   }
/*    */ 
/*    */   
/*    */   public ChannelInfo setColour(int a, int b) {
/* 22 */     this.colourA = a;
/* 23 */     this.colourB = b;
/* 24 */     return this;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean equals(Object o) {
/* 30 */     return (o instanceof ChannelInfo && ((ChannelInfo)o).uuid.equals(this.uuid) && ((ChannelInfo)o).channelName.equals(this.channelName));
/*    */   }
/*    */ 
/*    */   
/*    */   public ChannelInfo readFromNBT(NBTTagCompound tag) {
/* 35 */     this.uuid = tag.func_74779_i("uuid");
/* 36 */     this.channelName = tag.func_74779_i("channelName");
/* 37 */     this.colourA = tag.func_74762_e("colourA");
/* 38 */     this.colourB = tag.func_74762_e("colourB");
/* 39 */     return this;
/*    */   }
/*    */ 
/*    */   
/*    */   public NBTTagCompound writeToNBT(NBTTagCompound tag) {
/* 44 */     tag.func_74778_a("uuid", this.uuid);
/* 45 */     tag.func_74778_a("channelName", this.channelName);
/* 46 */     tag.func_74768_a("colourA", this.colourA);
/* 47 */     tag.func_74768_a("colourB", this.colourB);
/*    */     
/* 49 */     return tag;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/portal/info/ChannelInfo.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */