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

  public Optional<MeshPoint> getObjectFaceCenter(String name, MeshAxis axis, boolean positiveSide) {
    loadIfNeeded();
    if (this.meshData == null) {
      return Optional.empty();
    }

    MeshObject object = this.meshData.objectsByName().get(name);
    return object == null ? Optional.empty() : Optional.of(object.faceCenter(axis, positiveSide));
  }

  public Optional<MeshPoint> getObjectCenter(String name) {
    loadIfNeeded();
    if (this.meshData == null) {
      return Optional.empty();
    }

    MeshObject object = this.meshData.objectsByName().get(name);
    return object == null ? Optional.empty() : Optional.of(object.center());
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

  public enum MeshAxis {
    X,
    Y,
    Z
  }

  private record MeshData(Map<String, List<MeshObject>> groups, Map<String, MeshObject> objectsByName) {
  }

  private record MeshObject(float[] data) {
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
  }
}
