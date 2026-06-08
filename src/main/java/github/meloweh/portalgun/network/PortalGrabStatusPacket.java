package github.meloweh.portalgun.network;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.PortalGunClientState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PortalGrabStatusPacket(int entityId, int targetId, float distance, boolean blockEntity, boolean active) implements CustomPacketPayload {
  public static final Type<PortalGrabStatusPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "grab_status"));
  public static final StreamCodec<RegistryFriendlyByteBuf, PortalGrabStatusPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      PortalGrabStatusPacket::entityId,
      ByteBufCodecs.VAR_INT,
      PortalGrabStatusPacket::targetId,
      ByteBufCodecs.FLOAT,
      PortalGrabStatusPacket::distance,
      ByteBufCodecs.BOOL,
      PortalGrabStatusPacket::blockEntity,
      ByteBufCodecs.BOOL,
      PortalGrabStatusPacket::active,
      PortalGrabStatusPacket::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(PortalGrabStatusPacket packet, IPayloadContext context) {
    context.enqueueWork(() -> PortalGunClientState.setGrabStatus(packet.entityId, packet.targetId, packet.distance, packet.blockEntity, packet.active));
  }
}
