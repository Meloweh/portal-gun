package net.minecraftforge.fml.common.network;

import net.minecraftforge.eventbus.api.Event;

public class FMLNetworkEvent extends Event
{
  public static class ClientDisconnectionFromServerEvent extends FMLNetworkEvent {}
}
