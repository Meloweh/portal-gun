/*    */ package me.ichun.mods.ichunutil.common.packet.mod;
/*    */ 
/*    */ import io.netty.buffer.ByteBuf;
/*    */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*    */ import me.ichun.mods.ichunutil.common.entity.EntityBlock;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.nbt.NBTTagCompound;
/*    */ import net.minecraftforge.fml.common.network.ByteBufUtils;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ 
/*    */ public class PacketBlockEntityData
/*    */   extends AbstractPacket
/*    */ {
/*    */   public int id;
/*    */   public NBTTagCompound tag;
/*    */   
/*    */   public PacketBlockEntityData() {}
/*    */   
/*    */   public PacketBlockEntityData(int id, NBTTagCompound tag) {
/* 21 */     this.id = id;
/* 22 */     this.tag = tag;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void writeTo(ByteBuf buffer) {
/* 28 */     buffer.writeInt(this.id);
/* 29 */     ByteBufUtils.writeTag(buffer, this.tag);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void readFrom(ByteBuf buffer) {
/* 35 */     this.id = buffer.readInt();
/* 36 */     this.tag = ByteBufUtils.readTag(buffer);
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void execute(Side side, EntityPlayer player) {
/* 42 */     Entity ent = player.func_130014_f_().func_73045_a(this.id);
/* 43 */     if (ent instanceof EntityBlock) {
/*    */       
/* 45 */       EntityBlock block = (EntityBlock)ent;
/* 46 */       block.func_70020_e(this.tag);
/* 47 */       block.setup = true;
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public Side receivingSide() {
/* 54 */     return Side.CLIENT;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/packet/mod/PacketBlockEntityData.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */