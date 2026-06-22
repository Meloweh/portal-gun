package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.item.PortalGunItem;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

public final class PortalGunArmRenderState {
  private static final int SKIN_TEXTURE_SIZE = 64;
  private static final float ARM_MIN_Y = -2.0F;
  private static final float ARM_MAX_Y = 10.0F;
  private static final float ARM_DEPTH = 4.0F;
  private static final float TAPER_START_Y = 3.5F;
  private static final float HAND_WIDTH_SCALE = 0.32F;
  private static final float HAND_DEPTH_SCALE = 0.30F;
  private static final float SLEEVE_INFLATION = 0.25F;
  private static final float SLEEVE_HAND_WIDTH_SCALE = 0.42F;
  private static final float SLEEVE_HAND_DEPTH_SCALE = 0.40F;
  private static final Map<Object, VisibilityState> PLAYER_VISIBILITY = new IdentityHashMap<>();

  private PortalGunArmRenderState() {}

  public static void hidePortalGunPlayerArm(RenderPlayerEvent.Pre event) {
    restorePortalGunPlayerArm(event.getRenderer());
    ArmMask mask = portalGunArmMask(event.getEntity());
    if (!mask.any()) {
      return;
    }

    PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
    PLAYER_VISIBILITY.put(event.getRenderer(), VisibilityState.capture(model));
    if (mask.right()) {
      model.rightArm.visible = false;
      model.rightSleeve.visible = false;
    }
    if (mask.left()) {
      model.leftArm.visible = false;
      model.leftSleeve.visible = false;
    }
  }

  public static void restorePortalGunPlayerArm(RenderPlayerEvent.Post event) {
    restorePortalGunPlayerArm(event.getRenderer());
  }

  public static void renderTaperedHeldArm(LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext, HumanoidArm arm,
      EntityModel<?> parentModel, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
    if (!PortalGunItem.isPortalGun(stack) || !isThirdPerson(displayContext) || entity.isInvisible()
        || !(entity instanceof AbstractClientPlayer player) || !(parentModel instanceof PlayerModel<?> model)
        || !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
      return;
    }

    VertexConsumer vertices = bufferSource.getBuffer(model.renderType(player.getSkin().texture()));
    boolean slim = player.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
    if (arm == HumanoidArm.RIGHT) {
      renderTaperedArmPart(model.rightArm, poseStack, vertices, packedLight, ArmGeometry.base(HumanoidArm.RIGHT, slim));
      if (player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE)) {
        renderTaperedArmPart(model.rightSleeve, poseStack, vertices, packedLight, ArmGeometry.sleeve(HumanoidArm.RIGHT, slim));
      }
    }
    else {
      renderTaperedArmPart(model.leftArm, poseStack, vertices, packedLight, ArmGeometry.base(HumanoidArm.LEFT, slim));
      if (player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE)) {
        renderTaperedArmPart(model.leftSleeve, poseStack, vertices, packedLight, ArmGeometry.sleeve(HumanoidArm.LEFT, slim));
      }
    }
  }

  private static void restorePortalGunPlayerArm(Object renderer) {
    VisibilityState state = PLAYER_VISIBILITY.remove(renderer);
    if (state != null) {
      state.restore();
    }
  }

  private static void renderTaperedArmPart(ModelPart part, PoseStack poseStack, VertexConsumer vertices, int packedLight, ArmGeometry geometry) {
    boolean previousVisible = part.visible;
    part.visible = true;
    poseStack.pushPose();
    part.translateAndRotate(poseStack);
    renderTaperedArmMesh(poseStack.last(), vertices, packedLight, geometry);
    poseStack.popPose();
    part.visible = previousVisible;
  }

  private static void renderTaperedArmMesh(PoseStack.Pose pose, VertexConsumer vertices, int packedLight, ArmGeometry geometry) {
    ArmRing shoulder = geometry.ring(geometry.minY(), 1.0F, 1.0F);
    ArmRing taperStart = geometry.ring(TAPER_START_Y, 1.0F, 1.0F);
    ArmRing hand = geometry.ring(geometry.maxY(), geometry.handWidthScale(), geometry.handDepthScale());
    float topV = geometry.sideV(ARM_MIN_Y);
    float middleV = geometry.sideV(TAPER_START_Y);
    float bottomV = geometry.sideV(ARM_MAX_Y);

    renderArmSegment(pose, vertices, packedLight, geometry, shoulder, taperStart, topV, middleV);
    renderArmSegment(pose, vertices, packedLight, geometry, taperStart, hand, middleV, bottomV);
    renderArmEndCap(pose, vertices, packedLight, geometry, shoulder, true);
    renderArmEndCap(pose, vertices, packedLight, geometry, hand, false);
  }

  private static void renderArmSegment(PoseStack.Pose pose, VertexConsumer vertices, int packedLight, ArmGeometry geometry, ArmRing top,
      ArmRing bottom, float topV, float bottomV) {
    float u0 = geometry.textureU();
    float u1 = u0 + geometry.uvDepth();
    float u2 = u1 + geometry.uvWidth();
    float u3 = u2 + geometry.uvDepth();
    float u4 = u3 + geometry.uvWidth();

    quad(pose, vertices, top.minX(), top.y(), top.minZ(), top.minX(), top.y(), top.maxZ(), bottom.minX(), bottom.y(), bottom.maxZ(),
        bottom.minX(), bottom.y(), bottom.minZ(), u0, topV, u1, topV, u1, bottomV, u0, bottomV, -1.0F, 0.0F, 0.0F, packedLight);
    quad(pose, vertices, top.maxX(), top.y(), top.minZ(), top.minX(), top.y(), top.minZ(), bottom.minX(), bottom.y(), bottom.minZ(),
        bottom.maxX(), bottom.y(), bottom.minZ(), u1, topV, u2, topV, u2, bottomV, u1, bottomV, 0.0F, 0.0F, -1.0F, packedLight);
    quad(pose, vertices, top.maxX(), top.y(), top.maxZ(), top.maxX(), top.y(), top.minZ(), bottom.maxX(), bottom.y(), bottom.minZ(),
        bottom.maxX(), bottom.y(), bottom.maxZ(), u2, topV, u3, topV, u3, bottomV, u2, bottomV, 1.0F, 0.0F, 0.0F, packedLight);
    quad(pose, vertices, top.minX(), top.y(), top.maxZ(), top.maxX(), top.y(), top.maxZ(), bottom.maxX(), bottom.y(), bottom.maxZ(),
        bottom.minX(), bottom.y(), bottom.maxZ(), u3, topV, u4, topV, u4, bottomV, u3, bottomV, 0.0F, 0.0F, 1.0F, packedLight);
  }

  private static void renderArmEndCap(PoseStack.Pose pose, VertexConsumer vertices, int packedLight, ArmGeometry geometry, ArmRing ring,
      boolean shoulder) {
    float u0 = geometry.textureU() + geometry.uvDepth();
    float u1 = u0 + geometry.uvWidth();
    float v0 = geometry.textureV();
    float v1 = v0 + geometry.uvDepth();
    if (shoulder) {
      quad(pose, vertices, ring.maxX(), ring.y(), ring.maxZ(), ring.minX(), ring.y(), ring.maxZ(), ring.minX(), ring.y(), ring.minZ(),
          ring.maxX(), ring.y(), ring.minZ(), u0, v0, u1, v0, u1, v1, u0, v1, 0.0F, -1.0F, 0.0F, packedLight);
    }
    else {
      quad(pose, vertices, ring.maxX(), ring.y(), ring.minZ(), ring.minX(), ring.y(), ring.minZ(), ring.minX(), ring.y(), ring.maxZ(),
          ring.maxX(), ring.y(), ring.maxZ(), u0, v0, u1, v0, u1, v1, u0, v1, 0.0F, 1.0F, 0.0F, packedLight);
    }
  }

  private static void quad(PoseStack.Pose pose, VertexConsumer vertices, float x1, float y1, float z1, float x2, float y2, float z2,
      float x3, float y3, float z3, float x4, float y4, float z4, float u1, float v1, float u2, float v2, float u3, float v3, float u4,
      float v4, float normalX, float normalY, float normalZ, int packedLight) {
    vertex(pose, vertices, x1, y1, z1, u1, v1, normalX, normalY, normalZ, packedLight);
    vertex(pose, vertices, x2, y2, z2, u2, v2, normalX, normalY, normalZ, packedLight);
    vertex(pose, vertices, x3, y3, z3, u3, v3, normalX, normalY, normalZ, packedLight);
    vertex(pose, vertices, x4, y4, z4, u4, v4, normalX, normalY, normalZ, packedLight);
  }

  private static void vertex(PoseStack.Pose pose, VertexConsumer vertices, float x, float y, float z, float u, float v, float normalX,
      float normalY, float normalZ, int packedLight) {
    vertices.addVertex(pose, x / 16.0F, y / 16.0F, z / 16.0F)
        .setColor(255, 255, 255, 255)
        .setUv(u / SKIN_TEXTURE_SIZE, v / SKIN_TEXTURE_SIZE)
        .setOverlay(OverlayTexture.NO_OVERLAY)
        .setLight(packedLight)
        .setNormal(pose, normalX, normalY, normalZ);
  }

  private static boolean isThirdPerson(ItemDisplayContext displayContext) {
    return displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
  }

  private static ArmMask portalGunArmMask(LivingEntity entity) {
    boolean mainHand = PortalGunItem.isPortalGun(entity.getMainHandItem());
    boolean offHand = PortalGunItem.isPortalGun(entity.getOffhandItem());
    if (!mainHand && !offHand) {
      return ArmMask.NONE;
    }

    HumanoidArm mainArm = entity.getMainArm();
    boolean right = mainHand && mainArm == HumanoidArm.RIGHT || offHand && mainArm == HumanoidArm.LEFT;
    boolean left = mainHand && mainArm == HumanoidArm.LEFT || offHand && mainArm == HumanoidArm.RIGHT;
    return new ArmMask(right, left);
  }

  private record ArmMask(boolean right, boolean left) {
    private static final ArmMask NONE = new ArmMask(false, false);

    private boolean any() {
      return right || left;
    }
  }

  private record ArmGeometry(float minX, float maxX, float minY, float maxY, float minZ, float maxZ, float textureU, float textureV,
      float uvWidth, float uvDepth, float handWidthScale, float handDepthScale) {
    private static ArmGeometry base(HumanoidArm arm, boolean slim) {
      float width = slim ? 3.0F : 4.0F;
      float minX = arm == HumanoidArm.RIGHT ? 1.0F - width : -1.0F;
      int textureU = arm == HumanoidArm.RIGHT ? 40 : 32;
      int textureV = arm == HumanoidArm.RIGHT ? 16 : 48;
      return create(minX, minX + width, 0.0F, textureU, textureV, width, HAND_WIDTH_SCALE, HAND_DEPTH_SCALE);
    }

    private static ArmGeometry sleeve(HumanoidArm arm, boolean slim) {
      float width = slim ? 3.0F : 4.0F;
      float minX = arm == HumanoidArm.RIGHT ? 1.0F - width : -1.0F;
      int textureU = arm == HumanoidArm.RIGHT ? 40 : 48;
      int textureV = arm == HumanoidArm.RIGHT ? 32 : 48;
      return create(minX, minX + width, SLEEVE_INFLATION, textureU, textureV, width, SLEEVE_HAND_WIDTH_SCALE, SLEEVE_HAND_DEPTH_SCALE);
    }

    private static ArmGeometry create(float minX, float maxX, float inflation, int textureU, int textureV, float uvWidth,
        float handWidthScale, float handDepthScale) {
      return new ArmGeometry(minX - inflation, maxX + inflation, ARM_MIN_Y - inflation, ARM_MAX_Y + inflation,
          -ARM_DEPTH / 2.0F - inflation, ARM_DEPTH / 2.0F + inflation, textureU, textureV, uvWidth, ARM_DEPTH, handWidthScale,
          handDepthScale);
    }

    private ArmRing ring(float y, float widthScale, float depthScale) {
      float centerX = (minX + maxX) / 2.0F;
      float centerZ = (minZ + maxZ) / 2.0F;
      float halfWidth = (maxX - minX) * widthScale / 2.0F;
      float halfDepth = (maxZ - minZ) * depthScale / 2.0F;
      return new ArmRing(centerX - halfWidth, centerX + halfWidth, y, centerZ - halfDepth, centerZ + halfDepth);
    }

    private float sideV(float y) {
      float clampedY = Math.max(ARM_MIN_Y, Math.min(ARM_MAX_Y, y));
      return textureV + uvDepth + clampedY - ARM_MIN_Y;
    }
  }

  private record ArmRing(float minX, float maxX, float y, float minZ, float maxZ) {}

  private record VisibilityState(PlayerModel<?> model, boolean rightArm, boolean leftArm, boolean rightSleeve, boolean leftSleeve) {
    private static VisibilityState capture(PlayerModel<?> model) {
      return new VisibilityState(model, model.rightArm.visible, model.leftArm.visible, model.rightSleeve.visible, model.leftSleeve.visible);
    }

    private void restore() {
      model.rightArm.visible = rightArm;
      model.leftArm.visible = leftArm;
      model.rightSleeve.visible = rightSleeve;
      model.leftSleeve.visible = leftSleeve;
    }
  }
}
