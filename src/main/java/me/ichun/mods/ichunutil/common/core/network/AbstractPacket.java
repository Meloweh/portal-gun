package me.ichun.mods.ichunutil.common.core.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;


public abstract class AbstractPacket
{
  public abstract void writeTo(ByteBuf paramByteBuf);

  public abstract void readFrom(ByteBuf paramByteBuf);

  public abstract void execute(Side paramSide, EntityPlayer paramEntityPlayer);

  public abstract Side receivingSide();

  public boolean requiresMainThread() {
    return true;
  }
}
