package me.ichun.mods.portalgun.server;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.ichun.mods.portalgun.server.PortalLinkManager.MoonEndpoint;
import me.ichun.mods.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

public final class PortalSavedData extends SavedData {
  private static final String DATA_ID = "portalgun_portals";
  private static final SavedData.Factory<PortalSavedData> FACTORY = new SavedData.Factory<>(PortalSavedData::new, PortalSavedData::load);
  private final Map<String, PortalEndpoint> portals = new HashMap<>();
  private final Map<String, MoonEndpoint> moonPortals = new HashMap<>();

  public static PortalSavedData get(ServerLevel level) {
    return level.getDataStorage().computeIfAbsent(FACTORY, DATA_ID);
  }

  private static PortalSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
    PortalSavedData data = new PortalSavedData();
    ListTag portalList = tag.getList("portals", Tag.TAG_COMPOUND);
    for (int i = 0; i < portalList.size(); i++) {
      PortalEndpoint endpoint = readPortal(portalList.getCompound(i));
      if (endpoint != null) {
        data.portals.put(endpoint.portalKey(), endpoint);
      }
    }

    ListTag moonList = tag.getList("moonPortals", Tag.TAG_COMPOUND);
    for (int i = 0; i < moonList.size(); i++) {
      MoonEndpoint endpoint = readMoonPortal(moonList.getCompound(i));
      if (endpoint != null) {
        data.moonPortals.put(endpoint.portalKey(), endpoint);
      }
    }
    return data;
  }

  public Collection<PortalEndpoint> portals() {
    return List.copyOf(portals.values());
  }

  public Collection<MoonEndpoint> moonPortals() {
    return List.copyOf(moonPortals.values());
  }

  public void putPortal(PortalEndpoint endpoint) {
    portals.put(endpoint.portalKey(), endpoint);
    moonPortals.remove(endpoint.portalKey());
    setDirty();
  }

  public void putMoonPortal(MoonEndpoint endpoint) {
    portals.remove(endpoint.portalKey());
    moonPortals.put(endpoint.portalKey(), endpoint);
    setDirty();
  }

  public void removePortal(String portalKey) {
    boolean removedPhysical = portals.remove(portalKey) != null;
    boolean removedMoon = moonPortals.remove(portalKey) != null;
    if (removedPhysical || removedMoon) {
      setDirty();
    }
  }

  @Override
  public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
    ListTag portalList = new ListTag();
    for (PortalEndpoint endpoint : portals.values()) {
      portalList.add(writePortal(endpoint));
    }
    tag.put("portals", portalList);

    ListTag moonList = new ListTag();
    for (MoonEndpoint endpoint : moonPortals.values()) {
      moonList.add(writeMoonPortal(endpoint));
    }
    tag.put("moonPortals", moonList);
    return tag;
  }

  private static CompoundTag writePortal(PortalEndpoint endpoint) {
    CompoundTag tag = new CompoundTag();
    tag.putString("dimension", endpoint.dimension().location().toString());
    tag.putString("portalKey", endpoint.portalKey());
    tag.putBoolean("typeA", endpoint.typeA());
    tag.putInt("colour", endpoint.colour());
    tag.putString("facing", endpoint.facing().getName());
    tag.putString("extension", endpoint.extension().getName());

    ListTag positions = new ListTag();
    for (BlockPos pos : endpoint.positions()) {
      CompoundTag posTag = new CompoundTag();
      posTag.putInt("x", pos.getX());
      posTag.putInt("y", pos.getY());
      posTag.putInt("z", pos.getZ());
      positions.add(posTag);
    }
    tag.put("positions", positions);
    return tag;
  }

  private static PortalEndpoint readPortal(CompoundTag tag) {
    String portalKey = tag.getString("portalKey");
    if (portalKey.isBlank() || portalKey.startsWith("unknown:")) {
      return null;
    }

    ListTag positionList = tag.getList("positions", Tag.TAG_COMPOUND);
    if (positionList.isEmpty()) {
      return null;
    }

    List<BlockPos> positions = new ArrayList<>(positionList.size());
    for (int i = 0; i < positionList.size(); i++) {
      CompoundTag posTag = positionList.getCompound(i);
      positions.add(new BlockPos(posTag.getInt("x"), posTag.getInt("y"), posTag.getInt("z")));
    }

    Direction facing = readDirection(tag.getString("facing"), Direction.NORTH);
    Direction extension = readDirection(tag.getString("extension"), Direction.UP);
    ResourceLocation dimensionId = ResourceLocation.tryParse(tag.getString("dimension"));
    ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, dimensionId == null ? Level.OVERWORLD.location() : dimensionId);
    return new PortalEndpoint(dimension, portalKey, tag.getBoolean("typeA"), tag.getInt("colour"), facing, extension, List.copyOf(positions), averageCenter(positions));
  }

  private static CompoundTag writeMoonPortal(MoonEndpoint endpoint) {
    CompoundTag tag = new CompoundTag();
    tag.putString("portalKey", endpoint.portalKey());
    tag.putBoolean("typeA", endpoint.typeA());
    tag.putInt("colour", endpoint.colour());
    return tag;
  }

  private static MoonEndpoint readMoonPortal(CompoundTag tag) {
    String portalKey = tag.getString("portalKey");
    if (portalKey.isBlank() || portalKey.startsWith("unknown:")) {
      return null;
    }
    return new MoonEndpoint(portalKey, tag.getBoolean("typeA"), tag.getInt("colour"));
  }

  private static Direction readDirection(String name, Direction fallback) {
    Direction direction = Direction.byName(name);
    return direction == null ? fallback : direction;
  }

  private static Vec3 averageCenter(List<BlockPos> positions) {
    double x = 0.0D;
    double y = 0.0D;
    double z = 0.0D;
    for (BlockPos pos : positions) {
      x += pos.getX() + 0.5D;
      y += pos.getY() + 0.5D;
      z += pos.getZ() + 0.5D;
    }
    double count = Math.max(1, positions.size());
    return new Vec3(x / count, y / count, z / count);
  }
}
