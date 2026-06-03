/*    */ package me.ichun.mods.ichunutil.common.packet;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraftforge.fml.common.network.ByteBufUtils;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public abstract class PacketDataFragment
/*    */   extends AbstractPacket
/*    */ {
/*    */   public String fileName;
/*    */   public short packetTotal;
/*    */   public short packetNumber;
/*    */   public int fragmentSize;
/*    */   public byte[] data;
/*    */   
/*    */   public PacketDataFragment() {}
/*    */   
/*    */   public PacketDataFragment(String fileName, int packetTotal, int packetNumber, int fragmentSize, byte[] data) {
/* 25 */     this.fileName = fileName;
/* 26 */     this.packetTotal = (short)packetTotal;
/* 27 */     this.packetNumber = (short)packetNumber;
/* 28 */     this.fragmentSize = fragmentSize;
/* 29 */     this.data = data;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buffer) {
/* 35 */     ByteBufUtils.writeUTF8String(buffer, this.fileName);
/* 36 */     buffer.writeShort(this.packetTotal);
/* 37 */     buffer.writeShort(this.packetNumber);
/* 38 */     buffer.writeInt(this.fragmentSize);
/* 39 */     buffer.writeBytes(this.data);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buffer) {
/* 45 */     this.fileName = ByteBufUtils.readUTF8String(buffer);
/* 46 */     this.packetTotal = buffer.readShort();
/* 47 */     this.packetNumber = buffer.readShort();
/* 48 */     this.fragmentSize = buffer.readInt();
/*    */     
/* 50 */     this.data = new byte[this.fragmentSize];
/*    */     
/* 52 */     buffer.readBytes(this.data);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 58 */     execution(side, player);
/*    */   }
/*    */   
/*    */   public abstract void execution(Side paramSide, EntityPlayer paramEntityPlayer);
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/packet/PacketDataFragment.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */