package me.ichun.mods.ichunutil.common.core.event;

import me.ichun.mods.ichunutil.common.grab.GrabHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

public class EventHandlerServer {
  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.END)
    {
      GrabHandler.tick(Side.SERVER);
    }
  }
}
