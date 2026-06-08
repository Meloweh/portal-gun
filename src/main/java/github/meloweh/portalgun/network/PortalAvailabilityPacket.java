package github.meloweh.portalgun.network;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.PortalGunClientState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PortalAvailabilityPacket(String portalKey, boolean available) implements CustomPacketPayload {
  public static final Type<PortalAvailabilityPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "portal_availability"));
  public static final StreamCodec<RegistryFriendlyByteBuf, PortalAvailabilityPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.stringUtf8(32767),
      PortalAvailabilityPacket::portalKey,
      ByteBufCodecs.BOOL,
      PortalAvailabilityPacket::available,
      PortalAvailabilityPacket::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(PortalAvailabilityPacket packet, IPayloadContext context) {
    context.enqueueWork(() -> PortalGunClientState.setPortalAvailable(packet.portalKey, packet.available));
  }
}
