package me.ichun.mods.portalgun.network;

import me.ichun.mods.portalgun.server.PortalGunServerActions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record PortalGunActionPacket(Action action) {
  public static PortalGunActionPacket decode(FriendlyByteBuf buffer) {
    return new PortalGunActionPacket(Action.byId(buffer.readByte()));
  }

  public static void encode(PortalGunActionPacket packet, FriendlyByteBuf buffer) {
    buffer.writeByte(packet.action.id);
  }

  public static void handle(PortalGunActionPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
    NetworkEvent.Context context = contextSupplier.get();
    context.enqueueWork(() -> {
      ServerPlayer player = context.getSender();
      if (player != null && packet.action != Action.UNKNOWN) {
        PortalGunServerActions.handle(player, packet.action);
      }
    });
    context.setPacketHandled(true);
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
