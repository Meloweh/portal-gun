package me.ichun.mods.portalgun.network;

import me.ichun.mods.portalgun.PortalGunMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class PortalGunNetwork {
  private static final String PROTOCOL_VERSION = "1";
  private static int nextPacketId;
  private static boolean registered;

  public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
      new ResourceLocation(PortalGunMod.MOD_ID, "main"),
      () -> PROTOCOL_VERSION,
      PROTOCOL_VERSION::equals,
      PROTOCOL_VERSION::equals);

  private PortalGunNetwork() {}

  public static void register() {
    if (registered) {
      return;
    }

    CHANNEL.registerMessage(nextPacketId++,
        PortalGunActionPacket.class,
        PortalGunActionPacket::encode,
        PortalGunActionPacket::decode,
        PortalGunActionPacket::handle,
        Optional.of(NetworkDirection.PLAY_TO_SERVER));

    CHANNEL.registerMessage(nextPacketId++,
        PortalAvailabilityPacket.class,
        PortalAvailabilityPacket::encode,
        PortalAvailabilityPacket::decode,
        PortalAvailabilityPacket::handle,
        Optional.of(NetworkDirection.PLAY_TO_CLIENT));

    CHANNEL.registerMessage(nextPacketId++,
        PortalGrabStatusPacket.class,
        PortalGrabStatusPacket::encode,
        PortalGrabStatusPacket::decode,
        PortalGrabStatusPacket::handle,
        Optional.of(NetworkDirection.PLAY_TO_CLIENT));

    registered = true;
  }

  public static void sendToServer(PortalGunActionPacket packet) {
    CHANNEL.sendToServer(packet);
  }

  public static void sendToPlayer(ServerPlayer player, PortalAvailabilityPacket packet) {
    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
  }

  public static void sendToPlayer(ServerPlayer player, PortalGrabStatusPacket packet) {
    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
  }

  public static void sendToAll(PortalAvailabilityPacket packet) {
    CHANNEL.send(PacketDistributor.ALL.noArg(), packet);
  }
}
