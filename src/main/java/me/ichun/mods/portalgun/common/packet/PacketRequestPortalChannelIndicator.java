package me.ichun.mods.portalgun.common.packet;

import io.netty.buffer.ByteBuf;
import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class PacketRequestPortalChannelIndicator
  extends AbstractPacket
{
  public String uuid;
  public String channel;
  public int dimension;

  public PacketRequestPortalChannelIndicator() {}

  public PacketRequestPortalChannelIndicator(String user, String chan, int dim) {
    this.uuid = user;
    this.channel = chan;
    this.dimension = dim;
  }


  public void writeTo(ByteBuf buf) {
    PacketBuffer packetBuffer = new PacketBuffer(buf);
    packetBuffer.writeString(this.uuid);
    packetBuffer.writeString(this.channel);
    buf.writeInt(this.dimension);
  }


  public void readFrom(ByteBuf buf) {
    PacketBuffer packetBuffer = new PacketBuffer(buf);
    this.uuid = packetBuffer.readString(32767);
    this.channel = packetBuffer.readString(32767);
    this.dimension = buf.readInt();
  }


  public void execute(Side side, EntityPlayer player) {
    ChannelIndicator indicator = PortalGun.eventHandlerServer.getPortalChannelIndicator(player, this.uuid, this.channel, this.dimension);
    PortalGun.channel.sendTo(new PacketPortalChannelIndicator(indicator.info.uuid, indicator.info.channelName, indicator.dimension, indicator.info.colourA, indicator.portalAAvailable, indicator.info.colourB, indicator.portalBAvailable), player);
  }


  public Side receivingSide() {
    return Side.SERVER;
  }
}
