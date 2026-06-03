/*    */ package me.ichun.mods.ichunutil.common.core.network;
/*    */ 
/*    */ import io.netty.channel.ChannelHandlerContext;
/*    */ import io.netty.channel.SimpleChannelInboundHandler;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.entity.player.EntityPlayerMP;
/*    */ import net.minecraft.network.INetHandler;
/*    */ import net.minecraft.network.NetHandlerPlayServer;
/*    */ import net.minecraft.util.IThreadListener;
/*    */ import net.minecraftforge.fml.common.FMLCommonHandler;
/*    */ import net.minecraftforge.fml.common.FMLLog;
/*    */ import net.minecraftforge.fml.common.network.NetworkRegistry;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ import org.apache.logging.log4j.Level;
/*    */ 
/*    */ public class PacketHandlerWrapper<REQ extends AbstractPacket>
/*    */   extends SimpleChannelInboundHandler<REQ> {
/*    */   private final Side side;
/*    */   
/*    */   public PacketHandlerWrapper(Side side, Class<REQ> requestType) {
/* 23 */     super(requestType);
/* 24 */     this.side = side;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   protected void channelRead0(ChannelHandlerContext ctx, REQ msg) throws Exception {
/*    */     EntityPlayer player;
/* 31 */     if (this.side.isServer()) {
/*    */       
/* 33 */       INetHandler netHandler = (INetHandler)ctx.channel().attr(NetworkRegistry.NET_HANDLER).get();
/* 34 */       EntityPlayerMP entityPlayerMP = ((NetHandlerPlayServer)netHandler).field_147369_b;
/*    */     }
/*    */     else {
/*    */       
/* 38 */       player = getClientPlayer();
/*    */     } 
/*    */     
/* 41 */     if (!msg.requiresMainThread()) {
/*    */       
/* 43 */       executeMessage((AbstractPacket)msg, player, this.side, ctx);
/*    */     }
/*    */     else {
/*    */       
/* 47 */       IThreadListener thread = FMLCommonHandler.instance().getWorldThread((INetHandler)ctx.channel().attr(NetworkRegistry.NET_HANDLER).get());
/* 48 */       if (thread.func_152345_ab()) {
/*    */         
/* 50 */         executeMessage((AbstractPacket)msg, player, this.side, ctx);
/*    */       }
/*    */       else {
/*    */         
/* 54 */         thread.func_152344_a(() -> executeMessage(msg, player, this.side, ctx));
/*    */       } 
/*    */     } 
/*    */   }
/*    */ 
/*    */   
/*    */   public void executeMessage(AbstractPacket msg, EntityPlayer player, Side side, ChannelHandlerContext ctx) {
/* 61 */     msg.execute(side, player);
/*    */   }
/*    */ 
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public EntityPlayer getClientPlayer() {
/* 67 */     return (EntityPlayer)(Minecraft.func_71410_x()).field_71439_g;
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
/* 73 */     FMLLog.log(Level.ERROR, cause, "iChunUtil Packet exception", new Object[0]);
/* 74 */     super.exceptionCaught(ctx, cause);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/network/PacketHandlerWrapper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */