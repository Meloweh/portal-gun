package me.ichun.mods.ichunutil.common.core.network;

import com.google.common.base.Throwables;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.util.concurrent.GenericFutureListener;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumMap;
import me.ichun.mods.ichunutil.common.iChunUtil;
import net.minecraft.crash.CrashReport;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.util.ReportedException;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.FMLLog;
import net.minecraftforge.fml.common.network.FMLEmbeddedChannel;
import net.minecraftforge.fml.common.network.FMLIndexedMessageToMessageCodec;
import net.minecraftforge.fml.common.network.FMLOutboundHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.Level;


public class PacketChannel
{
  private EnumMap<Side, FMLEmbeddedChannel> channels;
  private AbstractPacketCodec packetCodec;
  private static Class<?> defaultChannelPipeline;
  private static Method generateName;

  public class AbstractPacketCodec
    extends FMLIndexedMessageToMessageCodec<AbstractPacket>
  {
    public void encodeInto(ChannelHandlerContext ctx, AbstractPacket msg, ByteBuf target) throws Exception {
      msg.writeTo(target);
    }


    public void decodeInto(ChannelHandlerContext ctx, ByteBuf source, AbstractPacket msg) {
      msg.readFrom(source);
    }
  }


  private String generateName(ChannelPipeline pipeline, ChannelHandler handler) {
    try {
      return (String)generateName.invoke(defaultChannelPipeline.cast(pipeline), new Object[] { handler });
    }
    catch (Exception e) {

      FMLLog.log(Level.FATAL, e, "It appears we somehow have a not-standard pipeline. Huh", new Object[0]);
      throw Throwables.propagate(e);
    }  } public PacketChannel(String modId, Class<? extends AbstractPacket>... packetTypes) { try {
      defaultChannelPipeline = Class.forName("io.netty.channel.DefaultChannelPipeline"); generateName = defaultChannelPipeline.getDeclaredMethod("generateName", new Class[] { ChannelHandler.class }); generateName.setAccessible(true);
    } catch (Exception e) {
      FMLLog.log(Level.FATAL, e, "What? Netty isn't installed, what magic is this?", new Object[0]); throw Throwables.propagate(e);
    } 
    if (modId.length() > 20)
    {
      throw new ReportedException(new CrashReport("Mod " + modId + " has a channel name that's too long!", new Throwable()));
    }
    if (packetTypes.length == 0)
    {
      throw new ReportedException(new CrashReport("Mod " + modId + " is not registering any packets with its channel handlers.", new Throwable()));
    }

    this.packetCodec = new AbstractPacketCodec();
    this.channels = NetworkRegistry.INSTANCE.newChannel(modId, new ChannelHandler[] { (ChannelHandler)this.packetCodec });

    ArrayList<Class<? extends AbstractPacket>> list = new ArrayList<>();
    for (Class<? extends AbstractPacket> packetType : packetTypes) {

      if (!list.contains(packetType)) {

        list.add(packetType);
      }
      else {

        iChunUtil.LOGGER.warn("Channel " + modId + " is reregistering packet types!");
      } 
    } 

    for (int i = 0; i < list.size(); i++)
    {
      registerPacket(modId, i, list.get(i));
    } }


  public void registerPacket(String modId, int i, Class<? extends AbstractPacket> packetClass) {
    this.packetCodec.addDiscriminator(i, packetClass);

    try {
      Side side = ((AbstractPacket)packetClass.newInstance()).receivingSide();
      if (side == null)
      {
        FMLEmbeddedChannel channelServer = this.channels.get(Side.SERVER);
        String typeServer = channelServer.findChannelHandlerNameForType(AbstractPacketCodec.class);
        PacketHandlerWrapper handlerServer = new PacketHandlerWrapper(Side.SERVER, (Class)packetClass);
        channelServer.pipeline().addAfter(typeServer, generateName(channelServer.pipeline(), (ChannelHandler)handlerServer), (ChannelHandler)handlerServer);

        FMLEmbeddedChannel channelClient = this.channels.get(Side.CLIENT);
        String typeClient = channelClient.findChannelHandlerNameForType(AbstractPacketCodec.class);
        PacketHandlerWrapper handlerClient = new PacketHandlerWrapper(Side.CLIENT, (Class)packetClass);
        channelClient.pipeline().addAfter(typeClient, generateName(channelClient.pipeline(), (ChannelHandler)handlerClient), (ChannelHandler)handlerClient);
      }
      else
      {
        FMLEmbeddedChannel channel = this.channels.get(side);
        String type = channel.findChannelHandlerNameForType(AbstractPacketCodec.class);
        PacketHandlerWrapper handler = new PacketHandlerWrapper(side, (Class)packetClass);
        channel.pipeline().addAfter(type, generateName(channel.pipeline(), (ChannelHandler)handler), (ChannelHandler)handler);
      }

    } catch (Exception e) {

      iChunUtil.LOGGER.warn("Could not create packet for class " + packetClass.getName() + " for channel " + modId + ". Is there a default constructor in that class?");
      throw Throwables.propagate(e);
    } 
  }


  public Packet<?> getPacketFrom(AbstractPacket message) {
    return ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).generatePacketFrom(message);
  }


  public void sendToAllExcept(AbstractPacket packet, EntityPlayer player) {
    for (int i = 0; i < FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers().size(); i++) {

      EntityPlayerMP player1 = FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers().get(i);
      if (!player.getName().equalsIgnoreCase(player1.getName()))
      {


        sendTo(packet, (EntityPlayer)player1);
      }
    } 
  }

  public void sendToAll(AbstractPacket message) {
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALL);
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
  }


  public void sendTo(AbstractPacket message, EntityPlayer player) {
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.PLAYER);
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(player);
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
  }


  public void sendToAllAround(AbstractPacket message, NetworkRegistry.TargetPoint point) {
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALLAROUNDPOINT);
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(point);
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
  }


  public void sendToDimension(AbstractPacket message, int dimensionId) {
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.DIMENSION);
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(Integer.valueOf(dimensionId));
    ((FMLEmbeddedChannel)this.channels.get(Side.SERVER)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
  }


  public void sendToServer(AbstractPacket message) {
    ((FMLEmbeddedChannel)this.channels.get(Side.CLIENT)).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.TOSERVER);
    ((FMLEmbeddedChannel)this.channels.get(Side.CLIENT)).writeAndFlush(message).addListener((GenericFutureListener)ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
  }
}
