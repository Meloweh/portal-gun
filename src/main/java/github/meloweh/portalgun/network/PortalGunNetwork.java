package github.meloweh.portalgun.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class PortalGunNetwork {
  private static final String PROTOCOL_VERSION = "4";

  private PortalGunNetwork() {}

  public static void register(RegisterPayloadHandlersEvent event) {
    PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
    registrar.playToServer(PortalGunActionPacket.TYPE, PortalGunActionPacket.STREAM_CODEC, PortalGunActionPacket::handle);
    registrar.playToClient(PortalAvailabilityPacket.TYPE, PortalAvailabilityPacket.STREAM_CODEC, PortalAvailabilityPacket::handle);
    registrar.playToClient(PortalGunAnimationPacket.TYPE, PortalGunAnimationPacket.STREAM_CODEC, PortalGunAnimationPacket::handle);
    registrar.playToClient(PortalGrabStatusPacket.TYPE, PortalGrabStatusPacket.STREAM_CODEC, PortalGrabStatusPacket::handle);
  }

  public static void sendToServer(PortalGunActionPacket packet) {
    PacketDistributor.sendToServer(packet);
  }

  public static void sendToPlayer(ServerPlayer player, PortalAvailabilityPacket packet) {
    PacketDistributor.sendToPlayer(player, packet);
  }

  public static void sendToPlayer(ServerPlayer player, PortalGrabStatusPacket packet) {
    PacketDistributor.sendToPlayer(player, packet);
  }

  public static void sendToPlayer(ServerPlayer player, PortalGunAnimationPacket packet) {
    PacketDistributor.sendToPlayer(player, packet);
  }

  public static void sendToTrackingAndSelf(Entity entity, PortalGrabStatusPacket packet) {
    PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, packet);
  }

  public static void sendToTrackingAndSelf(Entity entity, PortalGunAnimationPacket packet) {
    PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, packet);
  }

  public static void sendToAll(PortalAvailabilityPacket packet) {
    PacketDistributor.sendToAllPlayers(packet);
  }
}
