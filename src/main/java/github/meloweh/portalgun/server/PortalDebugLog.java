package github.meloweh.portalgun.server;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.config.PortalGunConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public final class PortalDebugLog {
  private static final String PREFIX = "[PortalChunkDebug] ";

  private PortalDebugLog() {}

  public static boolean enabled() {
    try {
      return PortalGunConfig.DEBUG_PORTAL_CHUNK_LOADING.get();
    }
    catch (IllegalStateException ignored) {
      return false;
    }
  }

  public static void info(String message, Object... args) {
    if (enabled()) {
      PortalGunMod.LOGGER.info(PREFIX + message + " heap={}", appendHeap(args));
    }
  }

  public static String dim(ResourceKey<Level> dimension) {
    return dimension == null ? "null" : dimension.location().toString();
  }

  public static String pos(BlockPos pos) {
    return pos == null ? "null" : pos.getX() + "," + pos.getY() + "," + pos.getZ();
  }

  public static String chunk(long chunk) {
    return ChunkPos.getX(chunk) + "," + ChunkPos.getZ(chunk);
  }

  private static Object[] appendHeap(Object[] args) {
    Object[] expanded = new Object[args.length + 1];
    System.arraycopy(args, 0, expanded, 0, args.length);
    Runtime runtime = Runtime.getRuntime();
    long usedMiB = (runtime.totalMemory() - runtime.freeMemory()) / 1024L / 1024L;
    long totalMiB = runtime.totalMemory() / 1024L / 1024L;
    expanded[args.length] = usedMiB + "/" + totalMiB + "MiB";
    return expanded;
  }
}
