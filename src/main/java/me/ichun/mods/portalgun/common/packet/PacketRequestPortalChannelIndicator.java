package me.ichun.mods.portalgun.common.packet;

import io.netty.buffer.ByteBuf;
import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.ByteBufUtils;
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
    ByteBufUtils.writeUTF8String(buf, this.uuid);
    ByteBufUtils.writeUTF8String(buf, this.channel);
    buf.writeInt(this.dimension);
  }


  public void readFrom(ByteBuf buf) {
    this.uuid = ByteBufUtils.readUTF8String(buf);
    this.channel = ByteBufUtils.readUTF8String(buf);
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
