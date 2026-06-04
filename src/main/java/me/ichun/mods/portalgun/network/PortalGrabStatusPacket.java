package me.ichun.mods.portalgun.network;

import java.util.function.Supplier;
import me.ichun.mods.portalgun.client.PortalGunClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public record PortalGrabStatusPacket(boolean active) {
  public static void encode(PortalGrabStatusPacket packet, FriendlyByteBuf buffer) {
    buffer.writeBoolean(packet.active);
  }

  public static PortalGrabStatusPacket decode(FriendlyByteBuf buffer) {
    return new PortalGrabStatusPacket(buffer.readBoolean());
  }

  public static void handle(PortalGrabStatusPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
    NetworkEvent.Context context = contextSupplier.get();
    context.enqueueWork(() -> PortalGunClientState.setGrabLoopActive(packet.active));
    context.setPacketHandled(true);
  }
}
