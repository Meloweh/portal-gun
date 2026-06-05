package me.ichun.mods.portalgun.network;

import me.ichun.mods.portalgun.PortalGunMod;
import me.ichun.mods.portalgun.server.PortalGunServerActions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PortalGunActionPacket(Action action) implements CustomPacketPayload {
  public static final Type<PortalGunActionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "action"));
  public static final StreamCodec<RegistryFriendlyByteBuf, PortalGunActionPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.BYTE,
      packet -> (byte) packet.action.id,
      id -> new PortalGunActionPacket(Action.byId(id)));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(PortalGunActionPacket packet, IPayloadContext context) {
    context.enqueueWork(() -> {
      ServerPlayer player = context.player() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
      if (player != null && packet.action != Action.UNKNOWN) {
        PortalGunServerActions.handle(player, packet.action);
      }
    });
  }

  public enum Action {
    RESET_BOTH(0),
    RESET_BLUE(1),
    RESET_ORANGE(2),
    SHOOT_BLUE(3),
    SHOOT_ORANGE(4),
    GRAB(5),
    UNKNOWN(-1);

    private final int id;

    Action(int id) {
      this.id = id;
    }

    private static Action byId(int id) {
      for (Action action : values()) {
        if (action.id == id) {
          return action;
        }
      }
      return UNKNOWN;
    }
  }
}
