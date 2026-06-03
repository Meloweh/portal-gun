/*     */ package me.ichun.mods.ichunutil.common.core.network;
/*     */ 
/*     */ import com.google.common.base.Throwables;
/*     */ import io.netty.buffer.ByteBuf;
/*     */ import io.netty.channel.ChannelFutureListener;
/*     */ import io.netty.channel.ChannelHandler;
/*     */ import io.netty.channel.ChannelHandlerContext;
/*     */ import io.netty.channel.ChannelPipeline;
/*     */ import io.netty.util.concurrent.GenericFutureListener;
/*     */ import java.lang.reflect.Method;
/*     */ import java.util.ArrayList;
/*     */ import java.util.EnumMap;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import net.minecraft.crash.CrashReport;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.entity.player.EntityPlayerMP;
/*     */ import net.minecraft.network.Packet;
/*     */ import net.minecraft.util.ReportedException;
/*     */ import net.minecraftforge.fml.common.FMLCommonHandler;
/*     */ import net.minecraftforge.fml.common.FMLLog;
/*     */ import net.minecraftforge.fml.common.network.FMLEmbeddedChannel;
/*     */ import net.minecraftforge.fml.common.network.FMLIndexedMessageToMessageCodec;
/*     */ import net.minecraftforge.fml.common.network.FMLOutboundHandler;
/*     */ import net.minecraftforge.fml.common.network.NetworkRegistry;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import org.apache.logging.log4j.Level;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class PacketChannel
/*     */ {
/*     */   private EnumMap<Side, FMLEmbeddedChannel> channels;
/*     */   private AbstractPacketCodec packetCodec;
/*     */   private static Class<?> defaultChannelPipeline;
/*     */   private static Method generateName;
/*     */   
/*     */   public class AbstractPacketCodec
/*     */     extends FMLIndexedMessageToMessageCodec<AbstractPacket>
/*     */   {
/*     */     public void encodeInto(ChannelHandlerContext ctx, AbstractPacket msg, ByteBuf target) throws Exception {
/*  62 */       msg.writeTo(target);
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public void decodeInto(ChannelHandlerContext ctx, ByteBuf source, AbstractPacket msg) {
/*  68 */       msg.readFrom(source);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String generateName(ChannelPipeline pipeline, ChannelHandler handler) {
/*     */     try {
/*  77 */       return (String)generateName.invoke(defaultChannelPipeline.cast(pipeline), new Object[] { handler });
/*     */     }
/*  79 */     catch (Exception e) {
/*     */       
/*  81 */       FMLLog.log(Level.FATAL, e, "It appears we somehow have a not-standard pipeline. Huh", new Object[0]);
/*  82 */       throw Throwables.propagate(e);
/*     */     }  } public PacketChannel(String modId, Class<? extends AbstractPacket>... packetTypes) { try {
/*     */       defaultChannelPipeline = Class.forName("io.netty.channel.DefaultChannelPipeline"); generateName = defaultChannelPipeline.getDeclaredMethod("generateName", new Class[] { ChannelHandler.class }); generateName.setAccessible(true);
/*     */     } catch (Exception e) {
/*     */       FMLLog.log(Level.FATAL, e, "What? Netty isn't installed, what magic is this?", new Object[0]); throw Throwables.propagate(e);
/*     */     } 
/*  88 */     if (modId.length() > 20)
/*     */     {
/*  90 */       throw new ReportedException(new CrashReport("Mod " + modId + " has a channel name that's too long!", new Throwable()));
/*     */     }
/*  92 */     if (packetTypes.length == 0)
/*     */     {
/*  94 */       throw new ReportedException(new CrashReport("Mod " + modId + " is not registering any packets with its channel handlers.", new Throwable()));
/*     */     }
/*     */     
/*  97 */     this.packetCodec = new AbstractPacketCodec();
/*  98 */     this.channels = NetworkRegistry.INSTANCE.newChannel(modId, new ChannelHandler[] { (ChannelHandler)this.packetCodec });
/*     */     
/* 100 */     ArrayList<Class<? extends AbstractPacket>> list = new ArrayList<>();
/* 101 */     for (Class<? extends AbstractPacket> packetType : packetTypes) {
/*     */       
/* 103 */       if (!list.contains(packetType)) {
/*     */         
/* 105 */         list.add(packetType);
/*     */       }
/*     */       else {
/*     */         
/* 109 */         iChunUtil.LOGGER.warn("Channel " + modId + " is reregistering packet types!");
/*     */       } 
/*     */     } 
/*     */     
/* 113 */     for (int i = 0; i < list.size(); i++)
/*     */     {
/* 115 */       registerPacket(modId, i, list.get(i));
/*     */     } }
/*     */ 
/*     */ 
/*     */   
/*     */   public void registerPacket(String modId, int i, Class<? extends AbstractPacket> packetClass) {
/* 121 */     this.packetCodec.addDiscriminator(i, packetClass);
/*     */     
/*     */     try {
/* 124 */       Side side = ((AbstractPacket)packetClass.newInstance()).receivingSide();
/* 125 */       if (side == null)
/*     */       {
/* 127 */         FMLEmbeddedChannel channelServer = this.channels.get(Side.SERVER);
/* 128 */         String typeServer = channelServer.findChannelHandlerNameForType(AbstractPacketCodec.class);
/* 129 */         PacketHandlerWrapper<AbstractPacket> handlerServer = new PacketHandlerWrapper<>(Side.SERVER, packetClass);
/* 130 */         channelServer.pipeline().addAfter(typeServer, generateName(channelServer.pipeline(), (ChannelHandler)handlerServer), (ChannelHandler)handlerServer);
/*     */         
/* 132 */         FMLEmbeddedChannel channelClient = this.channels.get(Side.CLIENT);
/* 133 */         String typeClient = channelClient.findChannelHandlerNameForType(AbstractPacketCodec.class);
/* 134 */         PacketHandlerWrapper<AbstractPacket> handlerClient = new PacketHandlerWrapper<>(Side.CLIENT, packetClass);
/* 135 */         channelClient.pipeline().addAfter(typeClient, generateName(channelClient.pipeline(), (ChannelHandler)handlerClient), (ChannelHandler)handlerClient);
/*     */       }
/*     */       else
/*     */       {
/* 139 */         FMLEmbeddedChannel channel = this.channels.get(side);
/* 140 */         String type = channel.findChannelHandlerNameForType(AbstractPacketCodec.class);
/* 141 */         PacketHandlerWrapper<AbstractPacket> handler = new PacketHandlerWrapper<>(side, packetClass);
/* 142 */         channel.pipeline().addAfter(type, generateName(channel.pipeline(), (ChannelHandler)handler), (ChannelHandler)handler);
/*     */       }
/*     */     
/* 145 */     } catch (Exception e) {
/*     */       
/* 147 */       iChunUtil.LOGGER.warn("Could not create packet for class " + packetClass.getName() + " for channel " + modId + ". Is there a default constructor in that class?");
/* 148 */       throw Throwables.propagate(e);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public Packet<?> getPacketFrom(AbstractPacket message) {
/* 161 */     return ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).generatePacketFrom(message);
/*     */   }
/*     */ 
/*     */   
/*     */   public void sendToAllExcept(AbstractPacket packet, EntityPlayer player) {
/* 166 */     for (int i = 0; i < FMLCommonHandler.instance().getMinecraftServerInstance().func_184103_al().func_181057_v().size(); i++) {
/*     */       
/* 168 */       EntityPlayerMP player1 = FMLCommonHandler.instance().getMinecraftServerInstance().func_184103_al().func_181057_v().get(i);
/* 169 */       if (!player.func_70005_c_().equalsIgnoreCase(player1.func_70005_c_()))
/*     */       {
/*     */ 
/*     */         
/* 173 */         sendTo(packet, (EntityPlayer)player1);
/*     */       }
/*     */     } 
/*     */   }
/*     */   
/*     */   public void sendToAll(AbstractPacket message) {
/* 179 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALL);
/* 180 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
/*     */   }
/*     */ 
/*     */   
/*     */   public void sendTo(AbstractPacket message, EntityPlayer player) {
/* 185 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.PLAYER);
/* 186 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(player);
/* 187 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
/*     */   }
/*     */ 
/*     */   
/*     */   public void sendToAllAround(AbstractPacket message, NetworkRegistry.TargetPoint point) {
/* 192 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALLAROUNDPOINT);
/* 193 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(point);
/* 194 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
/*     */   }
/*     */ 
/*     */   
/*     */   public void sendToDimension(AbstractPacket message, int dimensionId) {
/* 199 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.DIMENSION);
/* 200 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(Integer.valueOf(dimensionId));
/* 201 */     ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
/*     */   }
/*     */ 
/*     */   
/*     */   public void sendToServer(AbstractPacket message) {
/* 206 */     ((FMLEmbeddedChannel)this.channels.get(Side.CLIENT)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.TOSERVER);
/* 207 */     ((FMLEmbeddedChannel)this.channels.get(Side.CLIENT)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/network/PacketChannel.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */