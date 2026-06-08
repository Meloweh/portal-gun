package github.meloweh.portalgun.network;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.PortalGunClientState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PortalGunAnimationPacket(int entityId, Animation animation) implements CustomPacketPayload {
  public static final Type<PortalGunAnimationPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "animation"));
  public static final StreamCodec<RegistryFriendlyByteBuf, PortalGunAnimationPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      PortalGunAnimationPacket::entityId,
      ByteBufCodecs.BYTE,
      packet -> (byte) packet.animation.id,
      (entityId, id) -> new PortalGunAnimationPacket(entityId, Animation.byId(id)));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(PortalGunAnimationPacket packet, IPayloadContext context) {
    context.enqueueWork(() -> {
      switch (packet.animation) {
        case GRAB_FAIL -> PortalGunClientState.startGrabFailShake(packet.entityId);
        case FIRE -> PortalGunClientState.startFiringAnimation(packet.entityId);
        case UNKNOWN -> {
        }
      }
    });
  }

  public enum Animation {
    GRAB_FAIL(0),
    FIRE(1),
    UNKNOWN(-1);

    private final int id;

    Animation(int id) {
      this.id = id;
    }

    private static Animation byId(int id) {
      for (Animation animation : values()) {
        if (animation.id == id) {
          return animation;
        }
      }
      return UNKNOWN;
    }
  }
}
