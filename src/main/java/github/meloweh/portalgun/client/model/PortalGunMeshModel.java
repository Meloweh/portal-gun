package github.meloweh.portalgun.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.PortalGunMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Matrix4f;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PortalGunMeshModel {
  private static final ResourceLocation MESH_RESOURCE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "models/entity/portal_gun_mesh.json");
  private static final int STRIDE = 8;
  private static final int CABLE_DEFORMATION_SLICES = 32;
  private static final float CABLE_MIN_COMPRESSION = 0.45F;
  private static final float CABLE_MAX_DIAMETER_SCALE = 1.35F;

  private MeshData meshData;
  private boolean attemptedLoad;

  public boolean isAvailable() {
    loadIfNeeded();
    return this.meshData != null;
  }

  public void renderGroup(String group, PoseStack poseStack, VertexConsumer vertices, int packedLight, int packedOverlay) {
    renderGroup(group, poseStack, vertices, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
  }

  public void renderGroup(String group, PoseStack poseStack, VertexConsumer vertices, int packedLight, int packedOverlay, float red, float green, float blue,
      float alpha) {
    loadIfNeeded();
    if (this.meshData == null) {
      return;
    }

    List<MeshObject> objects = this.meshData.groups().get(group);
    if (objects == null) {
      return;
    }

    PoseStack.Pose pose = poseStack.last();
    Matrix4f matrix = pose.pose();
    int overlay = packedOverlay == 0 ? OverlayTexture.NO_OVERLAY : packedOverlay;
    int r = channel(red);
    int g = channel(green);
    int b = channel(blue);
    int a = channel(alpha);
    for (MeshObject object : objects) {
      object.render(vertices, pose, matrix, packedLight, overlay, r, g, b, a);
    }
  }

  public void renderGroupWithXGradientTranslation(String group, PoseStack poseStack, VertexConsumer vertices, int packedLight, int packedOverlay,
      float translateX, float translateY, float translateZ) {
    loadIfNeeded();
    if (this.meshData == null) {
      return;
    }

    List<MeshObject> objects = this.meshData.groups().get(group);
    if (objects == null) {
      return;
    }

    PoseStack.Pose pose = poseStack.last();
    Matrix4f matrix = pose.pose();
    int overlay = packedOverlay == 0 ? OverlayTexture.NO_OVERLAY : packedOverlay;
    for (MeshObject object : objects) {
      object.renderWithXGradientTranslation(vertices, pose, matrix, packedLight, overlay, translateX, translateY, translateZ);
    }
  }

  public Optional<MeshPoint> getObjectFaceCenter(String name, MeshAxis axis, boolean positiveSide) {
    loadIfNeeded();
    if (this.meshData == null) {
      return Optional.empty();
    }

    MeshObject object = this.meshData.objectsByName().get(name);
    return object == null ? Optional.empty() : Optional.of(object.faceCenter(axis, positiveSide));
  }

  public Optional<MeshPoint> getObjectNormalFaceCenter(String name, MeshAxis normalAxis, boolean positiveSide) {
    loadIfNeeded();
    if (this.meshData == null) {
      return Optional.empty();
    }

    MeshObject object = this.meshData.objectsByName().get(name);
    return object == null ? Optional.empty() : object.normalFace(normalAxis, positiveSide).map(MeshFacePoint::center);
  }

  public Optional<MeshFacePoint> getObjectNormalFace(String name, MeshAxis normalAxis, boolean positiveSide) {
    loadIfNeeded();
    if (this.meshData == null) {
      return Optional.empty();
    }

    MeshObject object = this.meshData.objectsByName().get(name);
    return object == null ? Optional.empty() : object.normalFace(normalAxis, positiveSide);
  }

  public Optional<MeshPoint> getObjectCenter(String name) {
    loadIfNeeded();
    if (this.meshData == null) {
      return Optional.empty();
    }

    MeshObject object = this.meshData.objectsByName().get(name);
    return object == null ? Optional.empty() : Optional.of(object.center());
  }

  public Optional<MeshPoint> getGroupCenter(String group) {
    loadIfNeeded();
    if (this.meshData == null) {
      return Optional.empty();
    }

    List<MeshObject> objects = this.meshData.groups().get(group);
    return objects == null || objects.isEmpty() ? Optional.empty() : Optional.of(MeshObject.centerOf(objects));
  }

  private void loadIfNeeded() {
    if (this.attemptedLoad) {
      return;
    }

    this.attemptedLoad = true;
    try {
      Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(MESH_RESOURCE);
      if (resource.isEmpty()) {
        PortalGunMod.LOGGER.warn("Portal gun mesh resource {} is missing; using legacy cuboid model", MESH_RESOURCE);
        return;
      }

      try (Reader reader = resource.get().openAsReader()) {
        this.meshData = parse(JsonParser.parseReader(reader).getAsJsonObject());
      }
    }
    catch (Exception exception) {
      this.meshData = null;
      PortalGunMod.LOGGER.error("Failed to load portal gun mesh {}; using legacy cuboid model", MESH_RESOURCE, exception);
    }
  }

  private static MeshData parse(JsonObject json) {
    Map<String, List<MeshObject>> parsedGroups = new HashMap<>();
    Map<String, MeshObject> parsedObjectsByName = new HashMap<>();
    JsonArray objects = json.getAsJsonArray("objects");
    for (JsonElement objectElement : objects) {
      JsonObject objectJson = objectElement.getAsJsonObject();
      String name = objectJson.get("name").getAsString();
      String group = objectJson.get("group").getAsString();
      int stride = objectJson.get("vertexStride").getAsInt();
      if (stride != STRIDE) {
        throw new IllegalArgumentException("Unsupported portal gun mesh vertex stride: " + stride);
      }

      JsonArray vertexJson = objectJson.getAsJsonArray("vertices");
      float[] data = new float[vertexJson.size()];
      for (int i = 0; i < vertexJson.size(); i++) {
        data[i] = vertexJson.get(i).getAsFloat();
      }

      MeshObject object = new MeshObject(data);
      parsedGroups.computeIfAbsent(group, ignored -> new ArrayList<>()).add(object);
      parsedObjectsByName.put(name, object);
    }
    return new MeshData(parsedGroups, parsedObjectsByName);
  }

  private static int channel(float value) {
    return Math.round(Math.max(0.0F, Math.min(1.0F, value)) * 255.0F);
  }

  public record MeshPoint(float x, float y, float z) {
  }

  public record MeshFacePoint(MeshPoint center, MeshPoint normal) {
  }

  public enum MeshAxis {
    X,
    Y,
    Z
  }

  private record MeshData(Map<String, List<MeshObject>> groups, Map<String, MeshObject> objectsByName) {
  }

  private record MeshObject(float[] data) {
    private static MeshPoint centerOf(List<MeshObject> objects) {
      float minX = Float.MAX_VALUE;
      float minY = Float.MAX_VALUE;
      float minZ = Float.MAX_VALUE;
      float maxX = -Float.MAX_VALUE;
      float maxY = -Float.MAX_VALUE;
      float maxZ = -Float.MAX_VALUE;
      boolean foundVertex = false;
      for (MeshObject object : objects) {
        for (int i = 0; i + STRIDE - 1 < object.data.length; i += STRIDE) {
          minX = Math.min(minX, object.data[i]);
          minY = Math.min(minY, object.data[i + 1]);
          minZ = Math.min(minZ, object.data[i + 2]);
          maxX = Math.max(maxX, object.data[i]);
          maxY = Math.max(maxY, object.data[i + 1]);
          maxZ = Math.max(maxZ, object.data[i + 2]);
          foundVertex = true;
        }
      }

      return foundVertex ? new MeshPoint((minX + maxX) * 0.5F, (minY + maxY) * 0.5F, (minZ + maxZ) * 0.5F) : new MeshPoint(0.0F, 0.0F, 0.0F);
    }

    private MeshPoint center() {
      float minX = Float.MAX_VALUE;
      float minY = Float.MAX_VALUE;
      float minZ = Float.MAX_VALUE;
      float maxX = -Float.MAX_VALUE;
      float maxY = -Float.MAX_VALUE;
      float maxZ = -Float.MAX_VALUE;
      for (int i = 0; i + STRIDE - 1 < this.data.length; i += STRIDE) {
        minX = Math.min(minX, this.data[i]);
        minY = Math.min(minY, this.data[i + 1]);
        minZ = Math.min(minZ, this.data[i + 2]);
        maxX = Math.max(maxX, this.data[i]);
        maxY = Math.max(maxY, this.data[i + 1]);
        maxZ = Math.max(maxZ, this.data[i + 2]);
      }

      return new MeshPoint((minX + maxX) * 0.5F, (minY + maxY) * 0.5F, (minZ + maxZ) * 0.5F);
    }

    private MeshPoint faceCenter(MeshAxis axis, boolean positiveSide) {
      int coordinate = axis.ordinal();
      float target = positiveSide ? -Float.MAX_VALUE : Float.MAX_VALUE;
      for (int i = 0; i + STRIDE - 1 < this.data.length; i += STRIDE) {
        float value = this.data[i + coordinate];
        target = positiveSide ? Math.max(target, value) : Math.min(target, value);
      }

      float x = 0.0F;
      float y = 0.0F;
      float z = 0.0F;
      int count = 0;
      for (int i = 0; i + STRIDE - 1 < this.data.length; i += STRIDE) {
        float value = this.data[i + coordinate];
        boolean onFace = positiveSide ? value >= target - 1.0E-5F : value <= target + 1.0E-5F;
        if (onFace) {
          x += this.data[i];
          y += this.data[i + 1];
          z += this.data[i + 2];
          count++;
        }
      }

      if (count == 0) {
        return switch (axis) {
          case X -> new MeshPoint(target, 0.0F, 0.0F);
          case Y -> new MeshPoint(0.0F, target, 0.0F);
          case Z -> new MeshPoint(0.0F, 0.0F, target);
        };
      }

      return new MeshPoint(x / count, y / count, z / count);
    }

    private Optional<MeshFacePoint> normalFace(MeshAxis axis, boolean positiveSide) {
      int normalCoordinate = STRIDE - 3 + axis.ordinal();
      float sign = positiveSide ? 1.0F : -1.0F;
      Map<NormalBucketKey, NormalFaceBucket> buckets = new HashMap<>();
      for (int i = 0; i + STRIDE * 4 - 1 < this.data.length; i += STRIDE * 4) {
        float normalComponent = this.data[i + normalCoordinate];
        if (normalComponent * sign <= 0.2F) {
          continue;
        }

        float x1 = this.data[i];
        float y1 = this.data[i + 1];
        float z1 = this.data[i + 2];
        float x2 = this.data[i + STRIDE];
        float y2 = this.data[i + STRIDE + 1];
        float z2 = this.data[i + STRIDE + 2];
        float x3 = this.data[i + STRIDE * 2];
        float y3 = this.data[i + STRIDE * 2 + 1];
        float z3 = this.data[i + STRIDE * 2 + 2];
        float area = triangleArea(x1, y1, z1, x2, y2, z2, x3, y3, z3);
        if (area <= 1.0E-7F) {
          continue;
        }

        NormalBucketKey key = NormalBucketKey.of(this.data[i + STRIDE - 3], this.data[i + STRIDE - 2], this.data[i + STRIDE - 1]);
        NormalFaceBucket bucket = buckets.computeIfAbsent(key, ignored -> new NormalFaceBucket());
        bucket.add(area, (x1 + x2 + x3) / 3.0F, (y1 + y2 + y3) / 3.0F, (z1 + z2 + z3) / 3.0F,
            this.data[i + STRIDE - 3], this.data[i + STRIDE - 2], this.data[i + STRIDE - 1]);
      }

      NormalFaceBucket best = null;
      for (NormalFaceBucket bucket : buckets.values()) {
        if (best == null || bucket.area > best.area) {
          best = bucket;
        }
      }
      return best == null ? Optional.empty() : Optional.of(best.face());
    }

    private static float triangleArea(float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3) {
      float ax = x2 - x1;
      float ay = y2 - y1;
      float az = z2 - z1;
      float bx = x3 - x1;
      float by = y3 - y1;
      float bz = z3 - z1;
      float cx = ay * bz - az * by;
      float cy = az * bx - ax * bz;
      float cz = ax * by - ay * bx;
      return (float)Math.sqrt(cx * cx + cy * cy + cz * cz) * 0.5F;
    }

    private void render(VertexConsumer vertices, PoseStack.Pose pose, Matrix4f matrix, int packedLight, int packedOverlay, int red, int green, int blue,
        int alpha) {
      for (int i = 0; i + STRIDE - 1 < this.data.length; i += STRIDE) {
        vertices.addVertex(matrix, this.data[i], this.data[i + 1], this.data[i + 2])
            .setColor(red, green, blue, alpha)
            .setUv(this.data[i + 3], this.data[i + 4])
            .setOverlay(packedOverlay)
            .setLight(packedLight)
            .setNormal(pose, this.data[i + 5], this.data[i + 6], this.data[i + 7]);
      }
    }

    private void renderWithXGradientTranslation(VertexConsumer vertices, PoseStack.Pose pose, Matrix4f matrix, int packedLight, int packedOverlay,
        float translateX, float translateY, float translateZ) {
      float minX = Float.MAX_VALUE;
      float maxX = -Float.MAX_VALUE;
      for (int i = 0; i + STRIDE - 1 < this.data.length; i += STRIDE) {
        minX = Math.min(minX, this.data[i]);
        maxX = Math.max(maxX, this.data[i]);
      }

      float range = maxX - minX;
      float[] centerX = new float[CABLE_DEFORMATION_SLICES];
      float[] centerY = new float[CABLE_DEFORMATION_SLICES];
      float[] centerZ = new float[CABLE_DEFORMATION_SLICES];
      int[] centerCount = new int[CABLE_DEFORMATION_SLICES];
      if (range > 1.0E-6F) {
        for (int i = 0; i + STRIDE - 1 < this.data.length; i += STRIDE) {
          int slice = xGradientSlice(this.data[i], minX, range);
          centerX[slice] += this.data[i];
          centerY[slice] += this.data[i + 1];
          centerZ[slice] += this.data[i + 2];
          centerCount[slice]++;
        }
        for (int slice = 0; slice < CABLE_DEFORMATION_SLICES; slice++) {
          if (centerCount[slice] > 0) {
            centerX[slice] /= centerCount[slice];
            centerY[slice] /= centerCount[slice];
            centerZ[slice] /= centerCount[slice];
          }
        }
      }

      float compression = range <= 1.0E-6F ? 1.0F : Math.max(CABLE_MIN_COMPRESSION, Math.min(1.0F, (range + translateX) / range));
      float diameterScale = translateX < 0.0F ? Math.min(CABLE_MAX_DIAMETER_SCALE, (float)(1.0D / Math.sqrt(compression))) : 1.0F;
      for (int i = 0; i + STRIDE - 1 < this.data.length; i += STRIDE) {
        int slice = range <= 1.0E-6F ? 0 : xGradientSlice(this.data[i], minX, range);
        float sliceCenterX = range <= 1.0E-6F || centerCount[slice] == 0 ? this.data[i] : centerX[slice];
        float sliceCenterY = range <= 1.0E-6F || centerCount[slice] == 0 ? this.data[i + 1] : centerY[slice];
        float sliceCenterZ = range <= 1.0E-6F || centerCount[slice] == 0 ? this.data[i + 2] : centerZ[slice];
        float recoilWeight = range <= 1.0E-6F ? 1.0F : Math.max(0.0F, Math.min(1.0F, (sliceCenterX - minX) / range));
        vertices.addVertex(matrix,
                sliceCenterX + (this.data[i] - sliceCenterX) * diameterScale + translateX * recoilWeight,
                sliceCenterY + (this.data[i + 1] - sliceCenterY) * diameterScale + translateY * recoilWeight,
                sliceCenterZ + (this.data[i + 2] - sliceCenterZ) * diameterScale + translateZ * recoilWeight)
            .setColor(255, 255, 255, 255)
            .setUv(this.data[i + 3], this.data[i + 4])
            .setOverlay(packedOverlay)
            .setLight(packedLight)
            .setNormal(pose, this.data[i + 5], this.data[i + 6], this.data[i + 7]);
      }
    }

    private static int xGradientSlice(float x, float minX, float range) {
      float normalized = Math.max(0.0F, Math.min(1.0F, (x - minX) / range));
      return Math.min(CABLE_DEFORMATION_SLICES - 1, (int)(normalized * CABLE_DEFORMATION_SLICES));
    }
  }

  private record NormalBucketKey(int x, int y, int z) {
    private static NormalBucketKey of(float x, float y, float z) {
      return new NormalBucketKey(Math.round(x * 1000.0F), Math.round(y * 1000.0F), Math.round(z * 1000.0F));
    }
  }

  private static final class NormalFaceBucket {
    private float area;
    private float x;
    private float y;
    private float z;
    private float normalX;
    private float normalY;
    private float normalZ;

    private void add(float triangleArea, float centerX, float centerY, float centerZ, float normalX, float normalY, float normalZ) {
      this.area += triangleArea;
      this.x += centerX * triangleArea;
      this.y += centerY * triangleArea;
      this.z += centerZ * triangleArea;
      this.normalX += normalX * triangleArea;
      this.normalY += normalY * triangleArea;
      this.normalZ += normalZ * triangleArea;
    }

    private MeshFacePoint face() {
      if (this.area <= 0.0F) {
        return new MeshFacePoint(new MeshPoint(0.0F, 0.0F, 0.0F), new MeshPoint(0.0F, 1.0F, 0.0F));
      }

      float x = this.normalX / this.area;
      float y = this.normalY / this.area;
      float z = this.normalZ / this.area;
      float length = (float)Math.sqrt(x * x + y * y + z * z);
      MeshPoint normal = length <= 1.0E-7F ? new MeshPoint(0.0F, 1.0F, 0.0F) : new MeshPoint(x / length, y / length, z / length);
      return new MeshFacePoint(new MeshPoint(this.x / this.area, this.y / this.area, this.z / this.area), normal);
    }
  }
}
