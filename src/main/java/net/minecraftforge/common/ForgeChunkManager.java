package net.minecraftforge.common;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public final class ForgeChunkManager {
  private ForgeChunkManager() {}

  public enum Type { ENTITY }

  public interface LoadingCallback {
    void ticketsLoaded(List<Ticket> tickets, World world);
  }

  public static final class Ticket {
    private Entity entity;

    public void bindEntity(Entity entity) {
      this.entity = entity;
    }

    public Entity getEntity() {
      return this.entity;
    }
  }

  public static void setForcedChunkLoadingCallback(Object mod, LoadingCallback callback) {}

  public static Ticket requestTicket(Object mod, World world, Type type) {
    return new Ticket();
  }

  public static void forceChunk(Ticket ticket, ChunkPos pos) {}

  public static void unforceChunk(Ticket ticket, ChunkPos pos) {}

  public static void releaseTicket(Ticket ticket) {}
}
