package github.meloweh.portalgun.server;

import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;
import net.neoforged.neoforge.common.world.chunk.TicketSet;
import qouteall.imm_ptl.core.chunk_loading.ChunkLoader;
import qouteall.imm_ptl.core.chunk_loading.ImmPtlChunkTracking;

public final class PortalChunkLoader {
  private static final TicketController TICKET_CONTROLLER = new TicketController(
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "portal_endpoints"), PortalChunkLoader::validateTickets);
  private static final Map<EndpointKey, TicketState> ACTIVE_TICKETS = new HashMap<>();
  private static final int LOADED_CHUNKS_PER_PORTAL = 4;

  private PortalChunkLoader() {}

  public static void registerTicketController(RegisterTicketControllersEvent event) {
    event.register(TICKET_CONTROLLER);
  }

  public static void retain(ServerLevel level, PortalEndpoint endpoint) {
    if (endpoint == null || endpoint.positions().isEmpty() || !endpoint.dimension().equals(level.dimension())) {
      return;
    }

    EndpointKey key = new EndpointKey(endpoint.dimension(), endpoint.portalKey());
    TicketState desired = TicketState.from(endpoint);
    TicketState previous = ACTIVE_TICKETS.get(key);
    if (desired.equals(previous)) {
      return;
    }

    if (previous != null) {
      force(level, previous.owner(), previous.chunks(), false);
      removeImmersiveLoaders(level.getServer(), previous.immersiveLoaders());
    }
    force(level, desired.owner(), desired.chunks(), true);
    addImmersiveLoaders(level.getServer(), desired.immersiveLoaders());
    ACTIVE_TICKETS.put(key, desired);
    PortalDebugLog.info("retain key={} dim={} owner={} chunks={} previous={} active={}",
        endpoint.portalKey(), PortalDebugLog.dim(endpoint.dimension()), PortalDebugLog.pos(desired.owner()), chunks(desired.chunks()),
        previous != null, ACTIVE_TICKETS.size());
  }

  public static void release(ServerLevel level, PortalEndpoint endpoint) {
    if (endpoint == null || endpoint.positions().isEmpty() || !endpoint.dimension().equals(level.dimension())) {
      return;
    }

    EndpointKey key = new EndpointKey(endpoint.dimension(), endpoint.portalKey());
    TicketState previous = ACTIVE_TICKETS.remove(key);
    TicketState target = previous == null ? TicketState.from(endpoint) : previous;
    force(level, target.owner(), target.chunks(), false);
    if (previous != null) {
      removeImmersiveLoaders(level.getServer(), previous.immersiveLoaders());
    }
    PortalDebugLog.info("release key={} dim={} owner={} chunks={} hadRuntime={} active={}",
        endpoint.portalKey(), PortalDebugLog.dim(endpoint.dimension()), PortalDebugLog.pos(target.owner()), chunks(target.chunks()),
        previous != null, ACTIVE_TICKETS.size());
  }

  public static void clearRuntime() {
    ACTIVE_TICKETS.clear();
  }

  private static void validateTickets(ServerLevel level, TicketHelper helper) {
    Map<BlockPos, Set<Long>> desiredChunksByOwner = new HashMap<>();
    for (PortalEndpoint endpoint : PortalSavedData.get(level).portals()) {
      if (endpoint.dimension().equals(level.dimension()) && !endpoint.positions().isEmpty()) {
        desiredChunksByOwner.put(owner(endpoint), closestChunks(endpoint.center()));
        TicketState desired = TicketState.from(endpoint);
        if (ACTIVE_TICKETS.putIfAbsent(new EndpointKey(endpoint.dimension(), endpoint.portalKey()), desired) == null) {
          addImmersiveLoaders(level.getServer(), desired.immersiveLoaders());
          PortalDebugLog.info("validate restored runtime key={} dim={} owner={} chunks={} active={}",
              endpoint.portalKey(), PortalDebugLog.dim(endpoint.dimension()), PortalDebugLog.pos(desired.owner()), chunks(desired.chunks()), ACTIVE_TICKETS.size());
        }
      }
    }

    for (Map.Entry<BlockPos, TicketSet> entry : helper.getBlockTickets().entrySet()) {
      BlockPos owner = entry.getKey();
      Set<Long> desiredChunks = desiredChunksByOwner.get(owner);
      if (desiredChunks == null) {
        helper.removeAllTickets(owner);
        PortalDebugLog.info("validate removed stale owner dim={} owner={}", PortalDebugLog.dim(level.dimension()), PortalDebugLog.pos(owner));
        continue;
      }
      int removed = removeUnexpectedTickets(helper, owner, entry.getValue(), desiredChunks);
      if (removed > 0) {
        PortalDebugLog.info("validate pruned tickets dim={} owner={} removed={} desired={}",
            PortalDebugLog.dim(level.dimension()), PortalDebugLog.pos(owner), removed, chunks(desiredChunks));
      }
    }
  }

  private static int removeUnexpectedTickets(TicketHelper helper, BlockPos owner, TicketSet tickets, Set<Long> desiredChunks) {
    int removed = 0;
    LongIterator nonTicking = tickets.nonTicking().iterator();
    while (nonTicking.hasNext()) {
      helper.removeTicket(owner, nonTicking.nextLong(), false);
      removed++;
    }

    LongIterator ticking = tickets.ticking().iterator();
    while (ticking.hasNext()) {
      long chunk = ticking.nextLong();
      if (!desiredChunks.contains(chunk)) {
        helper.removeTicket(owner, chunk, true);
        removed++;
      }
    }
    return removed;
  }

  private static void force(ServerLevel level, BlockPos owner, Set<Long> chunks, boolean add) {
    for (long chunk : chunks) {
      TICKET_CONTROLLER.forceChunk(level, owner, ChunkPos.getX(chunk), ChunkPos.getZ(chunk), add, true);
    }
  }

  private static void addImmersiveLoaders(MinecraftServer server, Set<ChunkLoader> loaders) {
    for (ChunkLoader loader : loaders) {
      ImmPtlChunkTracking.addGlobalAdditionalChunkLoader(server, loader);
    }
  }

  private static void removeImmersiveLoaders(MinecraftServer server, Set<ChunkLoader> loaders) {
    for (ChunkLoader loader : loaders) {
      ImmPtlChunkTracking.removeGlobalAdditionalChunkLoader(server, loader);
    }
  }

  private static BlockPos owner(PortalEndpoint endpoint) {
    return endpoint.positions().getFirst();
  }

  private static Set<Long> closestChunks(Vec3 center) {
    int centerChunkX = blockToChunk(center.x);
    int centerChunkZ = blockToChunk(center.z);
    return java.util.stream.IntStream.rangeClosed(centerChunkX - 1, centerChunkX + 1)
        .boxed()
        .flatMap(x -> java.util.stream.IntStream.rangeClosed(centerChunkZ - 1, centerChunkZ + 1)
            .mapToObj(z -> new ChunkDistance(x, z, distanceToChunkSqr(center, x, z))))
        .sorted(Comparator.comparingDouble(ChunkDistance::distanceSqr))
        .limit(LOADED_CHUNKS_PER_PORTAL)
        .collect(java.util.stream.Collectors.toCollection(HashSet::new))
        .stream()
        .map(chunk -> ChunkPos.asLong(chunk.x(), chunk.z()))
        .collect(java.util.stream.Collectors.toUnmodifiableSet());
  }

  private static String chunks(Set<Long> chunks) {
    return chunks.stream()
        .sorted()
        .map(PortalDebugLog::chunk)
        .collect(java.util.stream.Collectors.joining("|"));
  }

  private static int blockToChunk(double coordinate) {
    return (int)Math.floor(coordinate) >> 4;
  }

  private static double distanceToChunkSqr(Vec3 point, int chunkX, int chunkZ) {
    double minX = chunkX << 4;
    double minZ = chunkZ << 4;
    double maxX = minX + 16.0D;
    double maxZ = minZ + 16.0D;
    double dx = distanceToRange(point.x, minX, maxX);
    double dz = distanceToRange(point.z, minZ, maxZ);
    return dx * dx + dz * dz;
  }

  private static double distanceToRange(double value, double min, double max) {
    if (value < min) {
      return min - value;
    }
    if (value > max) {
      return value - max;
    }
    return 0.0D;
  }

  private record EndpointKey(ResourceKey<Level> dimension, String portalKey) {}

  private record TicketState(BlockPos owner, Set<Long> chunks, Set<ChunkLoader> immersiveLoaders) {
    private static TicketState from(PortalEndpoint endpoint) {
      Set<Long> chunks = closestChunks(endpoint.center());
      Set<ChunkLoader> immersiveLoaders = chunks.stream()
          .map(chunk -> new ChunkLoader(endpoint.dimension(), ChunkPos.getX(chunk), ChunkPos.getZ(chunk), 0))
          .collect(java.util.stream.Collectors.toUnmodifiableSet());
      return new TicketState(PortalChunkLoader.owner(endpoint), chunks, immersiveLoaders);
    }
  }

  private record ChunkDistance(int x, int z, double distanceSqr) {}
}
