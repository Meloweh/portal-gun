package me.ichun.mods.portalgun.network;

import java.util.function.Supplier;
import me.ichun.mods.portalgun.client.PortalGunClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public record PortalAvailabilityPacket(String portalKey, boolean available) {
  public static void encode(PortalAvailabilityPacket packet, FriendlyByteBuf buffer) {
    buffer.writeUtf(packet.portalKey);
    buffer.writeBoolean(packet.available);
  }

  public static PortalAvailabilityPacket decode(FriendlyByteBuf buffer) {
    return new PortalAvailabilityPacket(buffer.readUtf(32767), buffer.readBoolean());
  }

  public static void handle(PortalAvailabilityPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
    NetworkEvent.Context context = contextSupplier.get();
    context.enqueueWork(() -> PortalGunClientState.setPortalAvailable(packet.portalKey, packet.available));
    context.setPacketHandled(true);
  }
}
