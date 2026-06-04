package net.minecraftforge.fml.common;

import net.minecraft.network.INetHandler;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.IThreadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.thread.SidedThreadGroup;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

public final class FMLCommonHandler
{
  private static final FMLCommonHandler INSTANCE = new FMLCommonHandler();

  public static FMLCommonHandler instance()
  {
    return INSTANCE;
  }

  public Side getSide()
  {
    return FMLEnvironment.dist == Dist.CLIENT ? Side.CLIENT : Side.SERVER;
  }

  public Side getEffectiveSide()
  {
    ThreadGroup group = Thread.currentThread().getThreadGroup();
    while (group != null)
    {
      if (group instanceof SidedThreadGroup)
      {
        return ((SidedThreadGroup)group).getSide() == LogicalSide.CLIENT ? Side.CLIENT : Side.SERVER;
      }
      group = group.getParent();
    }
    return getSide();
  }

  public MinecraftServer getMinecraftServerInstance()
  {
    return ServerLifecycleHooks.getCurrentServer();
  }

  public IThreadListener getWorldThread(INetHandler handler)
  {
    if (handler instanceof NetHandlerPlayServer)
    {
      return ((NetHandlerPlayServer)handler).player.getServerWorld();
    }
    return getMinecraftServerInstance();
  }
}
