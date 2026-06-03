/*    */ package me.ichun.mods.ichunutil.common.packet.mod;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import me.ichun.mods.ichunutil.client.module.update.GuiUpdateNotifier;
/*    */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*    */ import me.ichun.mods.ichunutil.common.core.util.EventCalendar;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import me.ichun.mods.ichunutil.common.module.update.UpdateChecker;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ public class PacketUserShouldShowUpdates
/*    */   extends AbstractPacket
/*    */ {
/*    */   public boolean notifyUpdate;
/*    */   
/*    */   public PacketUserShouldShowUpdates() {}
/*    */   
/*    */   public PacketUserShouldShowUpdates(boolean update) {
/* 21 */     this.notifyUpdate = update;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buf) {
/* 27 */     buf.writeBoolean(this.notifyUpdate);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buf) {
/* 33 */     this.notifyUpdate = buf.readBoolean();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 39 */     for (UpdateChecker.ModVersionInfo info : UpdateChecker.getModsWithUpdates()) {
/*    */       
/* 41 */       if (!this.notifyUpdate && !info.isModClientOnly) {
/*    */         continue;
/*    */       }
/*    */       
/* 45 */       iChunUtil.LOGGER.info("[NEW UPDATE AVAILABLE] " + info.modName + " - " + info.modVersionNew);
/*    */     } 
/*    */     
/* 48 */     if (iChunUtil.config.versionNotificationFrequency == 1 || (iChunUtil.config.versionNotificationFrequency == 2 && iChunUtil.config.versionSave != EventCalendar.day))
/*    */     {
/* 50 */       handleClient(this.notifyUpdate);
/*    */     }
/*    */   }
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public void handleClient(boolean notifyAll) {
/* 57 */     GuiUpdateNotifier.notifyAll = notifyAll;
/* 58 */     GuiUpdateNotifier.notifyUpdates();
/*    */     
/* 60 */     if (iChunUtil.config.versionNotificationFrequency == 2) {
/*    */       
/* 62 */       iChunUtil.config.versionSave = EventCalendar.day;
/* 63 */       iChunUtil.config.save();
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public Side receivingSide() {
/* 70 */     return Side.CLIENT;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/packet/mod/PacketUserShouldShowUpdates.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */