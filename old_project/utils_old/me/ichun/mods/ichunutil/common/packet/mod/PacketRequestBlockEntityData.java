/*    */ package me.ichun.mods.ichunutil.common.packet.mod;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*    */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*    */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.nbt.NBTTagCompound;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ public class PacketRequestBlockEntityData
/*    */   extends AbstractPacket
/*    */ {
/*    */   public int id;
/*    */   
/*    */   public PacketRequestBlockEntityData() {}
/*    */   
/*    */   public PacketRequestBlockEntityData(EntityBlock block) {
/* 20 */     this.id = block.func_145782_y();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buffer) {
/* 26 */     buffer.writeInt(this.id);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buffer) {
/* 32 */     this.id = buffer.readInt();
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 38 */     Entity ent = player.func_130014_f_().func_73045_a(this.id);
/* 39 */     if (ent instanceof EntityBlock) {
/*    */       
/* 41 */       NBTTagCompound tag = new NBTTagCompound();
/* 42 */       ent.func_189511_e(tag);
/* 43 */       iChunUtil.channel.sendTo(new PacketBlockEntityData(this.id, tag), player);
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public Side receivingSide() {
/* 50 */     return Side.SERVER;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/packet/mod/PacketRequestBlockEntityData.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */