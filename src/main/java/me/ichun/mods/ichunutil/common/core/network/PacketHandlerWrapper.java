package me.ichun.mods.ichunutil.common.core.network;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;

/** Retained for source compatibility. PacketChannel uses SimpleChannel now. */
public class PacketHandlerWrapper<REQ extends AbstractPacket>
{
  private final Side side;

  public PacketHandlerWrapper(Side side, Class<REQ> requestType)
  {
    this.side = side;
  }

  public void executeMessage(AbstractPacket msg, EntityPlayer player, Side side)
  {
    msg.execute(side, player);
  }
}
