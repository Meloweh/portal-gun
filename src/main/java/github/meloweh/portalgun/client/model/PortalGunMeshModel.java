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

  private Map<String, List<MeshObject>> groups;
  private boolean attemptedLoad;

  public boolean isAvailable() {
    loadIfNeeded();
    return this.groups != null;
  }

  public void renderGroup(String group, PoseStack poseStack, VertexConsumer vertices, int packedLight, int packedOverlay) {
    renderGroup(group, poseStack, vertices, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
  }

  public void renderGroup(String group, PoseStack poseStack, VertexConsumer vertices, int packedLight, int packedOverlay, float red, float green, float blue,
      float alpha) {
    loadIfNeeded();
    if (this.groups == null) {
      return;
    }

    List<MeshObject> objects = this.groups.get(group);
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
        this.groups = parse(JsonParser.parseReader(reader).getAsJsonObject());
      }
    }
    catch (Exception exception) {
      this.groups = null;
      PortalGunMod.LOGGER.error("Failed to load portal gun mesh {}; using legacy cuboid model", MESH_RESOURCE, exception);
    }
  }

  private static Map<String, List<MeshObject>> parse(JsonObject json) {
    Map<String, List<MeshObject>> parsedGroups = new HashMap<>();
    JsonArray objects = json.getAsJsonArray("objects");
    for (JsonElement objectElement : objects) {
      JsonObject objectJson = objectElement.getAsJsonObject();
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

      parsedGroups.computeIfAbsent(group, ignored -> new ArrayList<>()).add(new MeshObject(data));
    }
    return parsedGroups;
  }

  private static int channel(float value) {
    return Math.round(Math.max(0.0F, Math.min(1.0F, value)) * 255.0F);
  }

  private record MeshObject(float[] data) {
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
