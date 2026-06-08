package github.meloweh.portalgun.network;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.server.PortalGunServerActions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PortalGunActionPacket(Action action, Vec3 aimOrigin, Vec3 aimDirection) implements CustomPacketPayload {
  public static final Type<PortalGunActionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "action"));
  public static final StreamCodec<RegistryFriendlyByteBuf, PortalGunActionPacket> STREAM_CODEC = StreamCodec.of(
      (buffer, packet) -> packet.write(buffer),
      PortalGunActionPacket::read);

  public PortalGunActionPacket(Action action) {
    this(action, Vec3.ZERO, Vec3.ZERO);
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  private static PortalGunActionPacket read(RegistryFriendlyByteBuf buffer) {
    Action action = Action.byId(buffer.readByte());
    Vec3 aimOrigin = readVec3(buffer);
    Vec3 aimDirection = readVec3(buffer);
    return new PortalGunActionPacket(action, aimOrigin, aimDirection);
  }

  private void write(RegistryFriendlyByteBuf buffer) {
    buffer.writeByte(action.id);
    writeVec3(buffer, aimOrigin);
    writeVec3(buffer, aimDirection);
  }

  private static Vec3 readVec3(RegistryFriendlyByteBuf buffer) {
    return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
  }

  private static void writeVec3(RegistryFriendlyByteBuf buffer, Vec3 vec) {
    buffer.writeDouble(vec.x);
    buffer.writeDouble(vec.y);
    buffer.writeDouble(vec.z);
  }

  public static void handle(PortalGunActionPacket packet, IPayloadContext context) {
    context.enqueueWork(() -> {
      ServerPlayer player = context.player() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
      if (player != null && packet.action != Action.UNKNOWN) {
        PortalGunServerActions.handle(player, packet);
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
