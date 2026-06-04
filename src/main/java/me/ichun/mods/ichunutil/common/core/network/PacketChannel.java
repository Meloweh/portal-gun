package me.ichun.mods.ichunutil.common.core.network;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import me.ichun.mods.ichunutil.common.iChunUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.dimension.DimensionType;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import net.minecraftforge.fml.relauncher.Side;

public class PacketChannel
{
  private static final String PROTOCOL = "1";
  private final SimpleChannel channel;

  @SafeVarargs
  public PacketChannel(String modId, Class<? extends AbstractPacket>... packetTypes)
  {
    String namespace = modId.toLowerCase().replaceAll("[^a-z0-9_.-]", "_");
    this.channel = net.minecraftforge.fml.network.NetworkRegistry.newSimpleChannel(new ResourceLocation(namespace, "main"), () -> PROTOCOL, s -> true, s -> true);

    List<Class<? extends AbstractPacket>> list = new ArrayList<>();
    for (Class<? extends AbstractPacket> packetType : packetTypes)
    {
      if (!list.contains(packetType))
      {
        list.add(packetType);
      }
      else
      {
        iChunUtil.LOGGER.warn("Channel " + modId + " is reregistering packet types!");
      }
    }

    for (int i = 0; i < list.size(); i++)
    {
      registerPacket(modId, i, list.get(i));
    }
  }

  public void registerPacket(String modId, int i, Class<? extends AbstractPacket> packetClass)
  {
    @SuppressWarnings("unchecked")
    Class<AbstractPacket> typedPacketClass = (Class<AbstractPacket>)packetClass;
    this.channel.registerMessage(i, typedPacketClass, AbstractPacket::writeTo, buffer -> createPacket(modId, typedPacketClass, buffer), this::handlePacket);
  }

  private AbstractPacket createPacket(String modId, Class<? extends AbstractPacket> packetClass, PacketBuffer buffer)
  {
    try
    {
      AbstractPacket packet = packetClass.newInstance();
      packet.readFrom(buffer);
      return packet;
    }
    catch (Exception e)
    {
      throw new RuntimeException("Could not create packet " + packetClass.getName() + " for channel " + modId, e);
    }
  }

  private void handlePacket(AbstractPacket message, Supplier<NetworkEvent.Context> contextSupplier)
  {
    NetworkEvent.Context context = contextSupplier.get();
    Side side = message.receivingSide();
    if (side == null)
    {
      side = context.getDirection().getReceptionSide() == LogicalSide.SERVER ? Side.SERVER : Side.CLIENT;
    }
    Side finalSide = side;
    Runnable task = () -> message.execute(finalSide, finalSide.isServer() ? context.getSender() : getClientPlayer());
    if (message.requiresMainThread())
    {
      context.enqueueWork(task);
    }
    else
    {
      task.run();
    }
    context.setPacketHandled(true);
  }

  public Packet<?> getPacketFrom(AbstractPacket message)
  {
    return this.channel.toVanillaPacket(message, message.receivingSide() == Side.SERVER ? NetworkDirection.PLAY_TO_SERVER : NetworkDirection.PLAY_TO_CLIENT);
  }

  public void sendToAllExcept(AbstractPacket packet, EntityPlayer player)
  {
    for (EntityPlayerMP player1 : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers())
    {
      if (!player.getName().getString().equalsIgnoreCase(player1.getName().getString()))
      {
        sendTo(packet, player1);
      }
    }
  }

  public void sendToAll(AbstractPacket message)
  {
    this.channel.send(PacketDistributor.ALL.noArg(), message);
  }

  public void sendTo(AbstractPacket message, EntityPlayer player)
  {
    if (player instanceof EntityPlayerMP)
    {
      this.channel.send(PacketDistributor.PLAYER.with(() -> (EntityPlayerMP)player), message);
    }
  }

  public void sendToAllAround(AbstractPacket message, NetworkRegistry.TargetPoint point)
  {
    DimensionType dimensionType = DimensionType.getById(point.dimension);
    if (dimensionType != null)
    {
      this.channel.send(PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(point.x, point.y, point.z, point.range, dimensionType)), message);
    }
  }

  public void sendToDimension(AbstractPacket message, int dimensionId)
  {
    DimensionType dimensionType = DimensionType.getById(dimensionId);
    if (dimensionType != null)
    {
      this.channel.send(PacketDistributor.DIMENSION.with(() -> dimensionType), message);
    }
  }

  public void sendToServer(AbstractPacket message)
  {
    this.channel.sendToServer(message);
  }

  private static EntityPlayer getClientPlayer()
  {
    return Minecraft.getInstance().player;
  }
}
