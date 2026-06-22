package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.client.PortalGunClientState;
import github.meloweh.portalgun.client.model.PortalGunMeshModel;
import github.meloweh.portalgun.client.model.PortalGunMeshModel.MeshAxis;
import github.meloweh.portalgun.client.model.PortalGunMeshModel.MeshFacePoint;
import github.meloweh.portalgun.client.model.PortalGunMeshModel.MeshPoint;
import github.meloweh.portalgun.client.model.PortalGunModel;
import github.meloweh.portalgun.item.PortalGunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.Optional;
import java.util.Random;

public class PortalGunItemRenderer extends BlockEntityWithoutLevelRenderer {
  private static final ResourceLocation PORTAL_GUN_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/model/pg.png");
  private static final ResourceLocation PORTAL_GUN_GLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "textures/model/pg_glow.png");
  private static final Random LIGHTNING_RANDOM = new Random();
  private static final int GRAB_LIGHTNING_COLOR = 0xD9F4FF;
  private static final double GRAB_LIGHTNING_TIP_NODE_SIZE = 0.559D;
  private static final double FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X = 0.0D;
  private static final double FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z = 0.0D;
  private static final double THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X = 0.5D;
  private static final double THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z = 0.0D;
  private static final float GRAB_CLAW_FULL_ANGLE = -0.3F;
  private static final double GRAB_LIGHTNING_SCALE = 0.0455D;
  private static final double FIRST_PERSON_GRAB_LIGHTNING_TRANSLATE_X = 3.8D;
  private static final double FIRST_PERSON_GRAB_LIGHTNING_TRANSLATE_Y = 1.32D;
  private static final double THIRD_PERSON_GRAB_LIGHTNING_TRANSLATE_X = 3.8D * 1.15D;
  private static final double THIRD_PERSON_GRAB_LIGHTNING_TRANSLATE_Y = 1.32D * 1.09D;
  private static final String GRAB_LIGHTNING_CENTER_GROUP = "tube";
  private static final String GRAB_LIGHTNING_CENTER_OBJECT = "pipe8_glass";
  private static final String LEGACY_GRAB_LIGHTNING_CENTER_OBJECT = "glass_pipe";
  private static final String FALLBACK_GRAB_LIGHTNING_CENTER_OBJECT = "muzzle";
  private static final String OLD_FALLBACK_GRAB_LIGHTNING_CENTER_OBJECT = "muzzle1H";
  private static final double FIRST_PERSON_GRAB_LIGHTNING_CENTER_FORWARD_OFFSET = 3.0D;
  private static final float GRAB_LIGHTNING_TIP_SURFACE_OFFSET = -0.0125F*2;
  private static final float GRAB_LIGHTNING_SIDE_TIP_CENTER_OFFSET = 0.0125F*2;
  private static final float GRAB_LIGHTNING_TIP_FACE_CLEARANCE = 0.0125F*5;
  private static final float GRAB_LIGHTNING_TOP_TIP_EXTRA_FACE_OFFSET = 0.0125F*3;
  private static final float CLAW_TOP_PIVOT_X = 9.0F / 16.0F;
  private static final float CLAW_TOP_PIVOT_Y = 9.5F / 16.0F;
  private static final float CLAW_TOP_PIVOT_Z = 0.0F;
  private static final float CLAW_SIDE_PIVOT_X = 9.0F / 16.0F;
  private static final float CLAW_SIDE_PIVOT_Y = 19.742641F / 16.0F;
  private static final float CLAW_RIGHT_PIVOT_Z = -4.242641F / 16.0F;
  private static final float CLAW_LEFT_PIVOT_Z = 4.242641F / 16.0F;
  private static final float DIAGONAL_AXIS = 0.70710677F;
  private static final float BARREL_RECOIL_X = -0.36F;
  private static final float BARREL_RECOIL_Y = 0.0F;

  private final PortalGunMeshModel meshModel = new PortalGunMeshModel();
  private final PortalGunModel fallbackModel = new PortalGunModel();

  public PortalGunItemRenderer() {
    super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
  }

  @Override
  public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
    poseStack.pushPose();
    applyDisplayTransform(displayContext, poseStack);
    float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
    boolean firstPerson = isFirstPerson(displayContext);
    boolean entityView = isEntityView(displayContext);
    LivingEntity holder = PortalGunClientState.getRenderingEntity();
    boolean holdingGrabbedObject = entityView && PortalGunClientState.isGrabLoopActive(holder);
    float grabPoseProgress = entityView ? PortalGunClientState.getGrabPoseProgress(holder, partialTick) : 0.0F;
    boolean grabPoseVisible = entityView && (holdingGrabbedObject || grabPoseProgress > 0.0F);
    float firingOffset = Math.max(entityView ? PortalGunClientState.getFiringOffset(holder, partialTick) : 0.0F, grabPoseProgress);
    if (firstPerson) {
      applyFirstPersonAnimation(displayContext, poseStack, firingOffset, holder, partialTick, grabPoseProgress);
    }
    else if (entityView) {
      applyThirdPersonShake(displayContext, poseStack, holder, partialTick);
    }

    int overlay = packedOverlay == 0 ? OverlayTexture.NO_OVERLAY : packedOverlay;
    float[] color = getCoreColor(stack);
    if (this.meshModel.isAvailable()) {
      renderMeshModel(poseStack, bufferSource, packedLight, overlay, entityView, firingOffset, !grabPoseVisible, color);
    }
    else {
      renderFallbackModel(poseStack, bufferSource, packedLight, overlay, entityView, firingOffset, !grabPoseVisible, color);
    }

    if (holdingGrabbedObject) {
      renderGrabElectricEffect(poseStack, bufferSource.getBuffer(RenderType.lightning()), holder, firstPerson, grabPoseProgress, firingOffset);
    }

    poseStack.popPose();
  }

  private void renderMeshModel(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int overlay, boolean entityView, float firingOffset,
      boolean firingPortal, float[] color) {
    VertexConsumer base = bufferSource.getBuffer(RenderType.entityCutoutNoCull(PORTAL_GUN_TEXTURE));
    this.meshModel.renderGroup("base", poseStack, base, packedLight, overlay);
    this.meshModel.renderGroupWithXGradientTranslation("cable", poseStack, base, packedLight, overlay,
        BARREL_RECOIL_X * firingOffset, BARREL_RECOIL_Y * firingOffset, 0.0F);

    poseStack.pushPose();
    if (entityView) {
      applyBarrelRecoil(poseStack, firingOffset);
    }
    this.meshModel.renderGroup("barrel", poseStack, base, packedLight, overlay);
    renderMeshClaws(firingOffset, firingPortal, poseStack, base, packedLight, overlay);

    VertexConsumer coreGlow = bufferSource.getBuffer(RenderType.eyes(PORTAL_GUN_GLOW_TEXTURE));
    this.meshModel.renderGroup("core", poseStack, coreGlow, LightTexture.FULL_BRIGHT, overlay, color[0], color[1], color[2], 1.0F);
    VertexConsumer tube = bufferSource.getBuffer(RenderType.itemEntityTranslucentCull(PORTAL_GUN_GLOW_TEXTURE));
    this.meshModel.renderGroup("tube", poseStack, tube, packedLight, overlay);
    poseStack.popPose();

    VertexConsumer indicatorGlow = bufferSource.getBuffer(RenderType.eyes(PORTAL_GUN_GLOW_TEXTURE));
    this.meshModel.renderGroup("indicator", poseStack, indicatorGlow, LightTexture.FULL_BRIGHT, overlay, color[0], color[1], color[2], 1.0F);
  }

  private void renderFallbackModel(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int overlay, boolean entityView, float firingOffset,
      boolean firingPortal, float[] color) {
    VertexConsumer base = bufferSource.getBuffer(RenderType.entityCutoutNoCull(PORTAL_GUN_TEXTURE));
    this.fallbackModel.renderBase(poseStack, base, packedLight, overlay);

    poseStack.pushPose();
    if (entityView) {
      applyBarrelRecoil(poseStack, firingOffset);
    }
    this.fallbackModel.renderBarrel(poseStack, base, packedLight, overlay);
    this.fallbackModel.renderClaw(firingOffset, firingPortal, poseStack, base, packedLight, overlay);

    VertexConsumer coreGlow = bufferSource.getBuffer(RenderType.eyes(PORTAL_GUN_GLOW_TEXTURE));
    this.fallbackModel.renderCore(poseStack, coreGlow, LightTexture.FULL_BRIGHT, overlay, color[0], color[1], color[2], 1.0F);
    VertexConsumer tube = bufferSource.getBuffer(RenderType.itemEntityTranslucentCull(PORTAL_GUN_GLOW_TEXTURE));
    this.fallbackModel.renderTube(poseStack, tube, packedLight, overlay);
    poseStack.popPose();

    VertexConsumer indicatorGlow = bufferSource.getBuffer(RenderType.eyes(PORTAL_GUN_GLOW_TEXTURE));
    this.fallbackModel.renderIndicator(poseStack, indicatorGlow, LightTexture.FULL_BRIGHT, overlay, color[0], color[1], color[2], 1.0F);
  }

  private void renderMeshClaws(float progress, boolean firingPortal, PoseStack poseStack, VertexConsumer base, int packedLight, int overlay) {
    float angle = GRAB_CLAW_FULL_ANGLE * (firingPortal ? -progress : progress);
    MeshPoint topPivot = meshObjectCenterOrFallback("claw1", CLAW_TOP_PIVOT_X, CLAW_TOP_PIVOT_Y, CLAW_TOP_PIVOT_Z);
    MeshPoint rightPivot = meshObjectCenterOrFallback("claw2", CLAW_SIDE_PIVOT_X, CLAW_SIDE_PIVOT_Y, CLAW_RIGHT_PIVOT_Z);
    MeshPoint leftPivot = meshObjectCenterOrFallback("claw3", CLAW_SIDE_PIVOT_X, CLAW_SIDE_PIVOT_Y, CLAW_LEFT_PIVOT_Z);
    renderMeshClaw("claw_top", angle, topPivot, 0.0F, 0.0F, 1.0F, poseStack, base, packedLight,
        overlay);
    renderMeshClaw("claw_right", angle, rightPivot, 0.0F, -DIAGONAL_AXIS, -DIAGONAL_AXIS,
        poseStack, base, packedLight, overlay);
    renderMeshClaw("claw_left", angle, leftPivot, 0.0F, DIAGONAL_AXIS, -DIAGONAL_AXIS,
        poseStack, base, packedLight, overlay);
  }

  private static void applyBarrelRecoil(PoseStack poseStack, float progress) {
    poseStack.translate(BARREL_RECOIL_X * progress, BARREL_RECOIL_Y * progress, 0.0F);
  }

  private void renderMeshClaw(String group, float angle, MeshPoint pivot, float axisX, float axisY, float axisZ,
      PoseStack poseStack, VertexConsumer base, int packedLight, int overlay) {
    poseStack.pushPose();
    poseStack.translate(pivot.x(), pivot.y(), pivot.z());
    poseStack.mulPose(new Quaternionf().rotationAxis(angle, axisX, axisY, axisZ));
    poseStack.translate(-pivot.x(), -pivot.y(), -pivot.z());
    this.meshModel.renderGroup(group, poseStack, base, packedLight, overlay);
    poseStack.popPose();
  }

  private static void applyDisplayTransform(ItemDisplayContext displayContext, PoseStack poseStack) {
    poseStack.translate(0.5F, 0.5F, 0.5F);

    switch (displayContext) {
      case GUI -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(37.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-56.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(1.0F));
        poseStack.translate(-0.2575F, 0.0450F, -0.25F);
        poseStack.scale(0.35F, 0.35F, 0.35F);
      }
      case FIRST_PERSON_LEFT_HAND -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(17.6F));
        poseStack.mulPose(Axis.YP.rotationDegrees(92.9F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-8.0F));
        poseStack.translate(-0.07F, 0.48F, 0.06F);
        poseStack.scale(0.32F, 0.5F, 0.5F);
      }
      case FIRST_PERSON_RIGHT_HAND -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(3.8F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-95.9F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-7.0F));
        poseStack.translate(-0.03F, 0.46F, 0.06F);
        poseStack.scale(0.32F, 0.5F, 0.5F);
      }
      case THIRD_PERSON_LEFT_HAND -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.translate(-0.15F, 0.20F, 0F);
        poseStack.scale(0.35F, 0.35F, 0.35F);
      }
      case THIRD_PERSON_RIGHT_HAND -> {
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.translate(-0.15F, 0.20F, 0F);
        poseStack.scale(0.35F, 0.35F, 0.35F);
      }
      case GROUND -> {
        poseStack.mulPose(Axis.ZP.rotationDegrees(-30.0F));
        poseStack.translate(0.08F, 0.28F, 0.0F);
        poseStack.scale(0.13F, 0.13F, 0.13F);
      }
      case FIXED, HEAD, NONE -> {
        poseStack.mulPose(Axis.XP.rotationDegrees(37.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-56.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(1.0F));
        poseStack.translate(0.0F, 0.2F, -0.25F);
        poseStack.scale(0.35F, 0.35F, 0.35F);
      }
    }

    poseStack.scale(-1.0F, -1.0F, 1.0F);
  }

  private static boolean isFirstPerson(ItemDisplayContext displayContext) {
    return displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
  }

  private static boolean isEntityView(ItemDisplayContext displayContext) {
    return isFirstPerson(displayContext)
        || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
        || displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
  }

  private static void applyFirstPersonAnimation(ItemDisplayContext displayContext, PoseStack poseStack, float firingOffset, LivingEntity holder, float partialTick, float grabPoseProgress) {
    float side = isLeftHand(displayContext) ? -1.0F : 1.0F;
    if (grabPoseProgress > 0.0F) {
      poseStack.translate(-0.2F * grabPoseProgress, 0.0F, 0.0F);
    }

    poseStack.mulPose(Axis.YP.rotationDegrees(-5.0F * side * firingOffset));
    poseStack.mulPose(Axis.ZP.rotationDegrees(-10.0F * firingOffset));
    applyGrabFailShake(displayContext, poseStack, holder, partialTick, 1.0F);
  }

  private static void applyThirdPersonShake(ItemDisplayContext displayContext, PoseStack poseStack, LivingEntity holder, float partialTick) {
    applyGrabFailShake(displayContext, poseStack, holder, partialTick, 0.65F);
  }

  private static void applyGrabFailShake(ItemDisplayContext displayContext, PoseStack poseStack, LivingEntity holder, float partialTick, float strength) {
    float side = isLeftHand(displayContext) ? -1.0F : 1.0F;
    float grabFailShake = PortalGunClientState.getGrabFailShakeProgress(holder, partialTick);
    if (grabFailShake > 0.0F) {
      float elapsed = (1.0F - grabFailShake) * PortalGunClientState.GRAB_FAIL_SHAKE_DURATION;
      float wave = (float) Math.sin(elapsed * 3.2F);
      float bounce = (float) Math.sin(elapsed * 5.4F);
      float fade = grabFailShake * grabFailShake;
      poseStack.translate(0.018F * side * wave * fade * strength, 0.006F * bounce * fade * strength, -0.012F * fade * strength);
      poseStack.mulPose(Axis.YP.rotationDegrees(1.8F * side * wave * fade * strength));
      poseStack.mulPose(Axis.XP.rotationDegrees(1.2F * bounce * fade * strength));
      poseStack.mulPose(Axis.ZP.rotationDegrees(-1.3F * side * wave * fade * strength));
    }
  }

  private static boolean isLeftHand(ItemDisplayContext displayContext) {
    return displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
  }

  private void renderGrabElectricEffect(PoseStack poseStack, VertexConsumer vertices, LivingEntity holder, boolean firstPerson, float grabPoseProgress, float firingOffset) {
    Minecraft minecraft = Minecraft.getInstance();
    int tick = holder == null ? (minecraft.player == null ? 0 : minecraft.player.tickCount) : holder.tickCount;
    int bends = 8;
    int spread = 1;
    double heightOfBend = firstPerson ? 2.0D : 2.D;
    int layerCount = 6;
    double layerSize = 0.2D;
    float intensity = 0.4F * Math.max(0.15F, grabPoseProgress);
    float scale = (float) GRAB_LIGHTNING_SCALE;
    double effectTranslateX = firstPerson ? FIRST_PERSON_GRAB_LIGHTNING_TRANSLATE_X : THIRD_PERSON_GRAB_LIGHTNING_TRANSLATE_X;
    double effectTranslateY = firstPerson ? FIRST_PERSON_GRAB_LIGHTNING_TRANSLATE_Y : THIRD_PERSON_GRAB_LIGHTNING_TRANSLATE_Y;
    boolean meshAvailable = this.meshModel.isAvailable();
    boolean attachFirstPersonToMesh = firstPerson && meshAvailable;

    poseStack.pushPose();
    if (!firstPerson || attachFirstPersonToMesh) {
      applyBarrelRecoil(poseStack, firingOffset);
    }
    poseStack.translate(effectTranslateX, effectTranslateY, 0.0D);
    poseStack.scale(scale, scale, scale);

    double centerX = firstPerson ? -71.5D : -72.7D;
    double centerY = firstPerson ? -9.0D : -11.0D;
    double centerZ = firstPerson ? -0.5D : 0.0D;
    if (meshAvailable) {
      LightningTip glowTubeCenter = meshGrabLightningCenter(centerX, centerY, centerZ, effectTranslateX, effectTranslateY);
      centerY = glowTubeCenter.y();
      centerZ = glowTubeCenter.z();
    }
    if (attachFirstPersonToMesh) {
      centerX -= BARREL_RECOIL_X * firingOffset / GRAB_LIGHTNING_SCALE;
      centerY -= BARREL_RECOIL_Y * firingOffset / GRAB_LIGHTNING_SCALE;
    }
    if (firstPerson) {
      centerX += FIRST_PERSON_GRAB_LIGHTNING_CENTER_FORWARD_OFFSET;
    }

    MeshPoint topPivot = meshObjectCenterOrFallback("claw1", CLAW_TOP_PIVOT_X, CLAW_TOP_PIVOT_Y, CLAW_TOP_PIVOT_Z);
    MeshPoint rightPivot = meshObjectCenterOrFallback("claw2", CLAW_SIDE_PIVOT_X, CLAW_SIDE_PIVOT_Y, CLAW_RIGHT_PIVOT_Z);
    MeshPoint leftPivot = meshObjectCenterOrFallback("claw3", CLAW_SIDE_PIVOT_X, CLAW_SIDE_PIVOT_Y, CLAW_LEFT_PIVOT_Z);
    if (firstPerson) {
      double tip1X = -71.0D;
      double tip1Y = 2.017D;
      double tip1Z = -11.973D;
      double tip2X = -72.5D;
      double tip2Y = -27.46D;
      double tip2Z = 0.0D;
      double tip3X = -69.5D;
      double tip3Y = 1.723D;
      double tip3Z = 12.517D;
      LightningTip tip1 = meshNormalFaceTip("claw1C_right_claw", MeshAxis.Z, false, tip1X, tip1Y, tip1Z, effectTranslateX, effectTranslateY, firingOffset,
          rightPivot, 0.0D, -DIAGONAL_AXIS, -DIAGONAL_AXIS, 0.0F, 0.0F, -GRAB_LIGHTNING_SIDE_TIP_CENTER_OFFSET, -GRAB_LIGHTNING_TIP_FACE_CLEARANCE);
      LightningTip tip2 = meshNormalFaceTip("claw1C_top_claw", MeshAxis.Y, false, tip2X, tip2Y, tip2Z, effectTranslateX, effectTranslateY, firingOffset,
          topPivot, 0.0D, 0.0D, 1.0D, 0.0F, 0.0F, 0.0F,
          -GRAB_LIGHTNING_TIP_FACE_CLEARANCE + GRAB_LIGHTNING_TOP_TIP_EXTRA_FACE_OFFSET);
      LightningTip tip3 = meshNormalFaceTip("claw1C_left_claw", MeshAxis.Z, true, tip3X, tip3Y, tip3Z, effectTranslateX, effectTranslateY, firingOffset,
          leftPivot, 0.0D, DIAGONAL_AXIS, -DIAGONAL_AXIS, 0.0F, 0.0F, GRAB_LIGHTNING_SIDE_TIP_CENTER_OFFSET, -GRAB_LIGHTNING_TIP_FACE_CLEARANCE);
      renderGrabLightningBranch(poseStack, vertices, tip1.x(), tip1.y(), tip1.z(), centerX, centerY, centerZ, tick * 1000, bends, spread, layerCount, layerSize, intensity,
          FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningBranch(poseStack, vertices, tip2.x(), tip2.y(), tip2.z(), centerX, centerY, centerZ, tick * 3000, bends, spread, layerCount, layerSize, intensity,
          FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningBranch(poseStack, vertices, tip3.x(), tip3.y(), tip3.z(), centerX, centerY, centerZ, tick * 5000, bends, spread, layerCount, layerSize, intensity,
          FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningTipNode(poseStack, vertices, tip1.x(), tip1.y(), tip1.z(), centerX, centerY, centerZ, tick * 1000, intensity * 2.9F,
          FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningTipNode(poseStack, vertices, tip2.x(), tip2.y(), tip2.z(), centerX, centerY, centerZ, tick * 3000, intensity * 2.9F,
          FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningTipNode(poseStack, vertices, tip3.x(), tip3.y(), tip3.z(), centerX, centerY, centerZ, tick * 5000, intensity * 2.9F,
          FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, FIRST_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
    }
    else {
      LightningTip tip1 = meshNormalFaceTip("claw1C_right_claw", MeshAxis.Z, false, -69.5D, 2.3D, -12.6D, effectTranslateX, effectTranslateY,
          firingOffset, rightPivot, 0.0D, -DIAGONAL_AXIS, -DIAGONAL_AXIS, 0.0F, 0.0F, -GRAB_LIGHTNING_SIDE_TIP_CENTER_OFFSET,
          -GRAB_LIGHTNING_TIP_FACE_CLEARANCE);
      LightningTip tip2 = meshNormalFaceTip("claw1C_top_claw", MeshAxis.Y, false, -69.5D, -28.2D, 0.0D, effectTranslateX, effectTranslateY,
          firingOffset, topPivot, 0.0D, 0.0D, 1.0D, 0.0F, 0.0F, 0.0F,
          -GRAB_LIGHTNING_TIP_FACE_CLEARANCE + GRAB_LIGHTNING_TOP_TIP_EXTRA_FACE_OFFSET);
      LightningTip tip3 = meshNormalFaceTip("claw1C_left_claw", MeshAxis.Z, true, -69.5D, 2.3D, 12.6D, effectTranslateX, effectTranslateY,
          firingOffset, leftPivot, 0.0D, DIAGONAL_AXIS, -DIAGONAL_AXIS, 0.0F, 0.0F, GRAB_LIGHTNING_SIDE_TIP_CENTER_OFFSET,
          -GRAB_LIGHTNING_TIP_FACE_CLEARANCE);
      renderGrabLightningBranch(poseStack, vertices, tip1.x(), tip1.y(), tip1.z(), centerX, centerY, centerZ, tick * 1000, bends, spread, layerCount, layerSize, intensity,
          THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningBranch(poseStack, vertices, tip2.x(), tip2.y(), tip2.z(), centerX, centerY, centerZ, tick * 3000, bends, spread, layerCount, layerSize, intensity,
          THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningBranch(poseStack, vertices, tip3.x(), tip3.y(), tip3.z(), centerX, centerY, centerZ, tick * 3000, bends, spread, layerCount, layerSize, intensity,
          THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningTipNode(poseStack, vertices, tip1.x(), tip1.y(), tip1.z(), centerX, centerY, centerZ, tick * 1000, intensity * 2.9F,
          THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningTipNode(poseStack, vertices, tip2.x(), tip2.y(), tip2.z(), centerX, centerY, centerZ, tick * 3000, intensity * 2.9F,
          THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
      renderGrabLightningTipNode(poseStack, vertices, tip3.x(), tip3.y(), tip3.z(), centerX, centerY, centerZ, tick * 5000, intensity * 2.9F,
          THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_X, THIRD_PERSON_GRAB_LIGHTNING_TIP_FACE_CENTER_Z);
    }

    poseStack.pushPose();
    poseStack.translate(centerX, centerY, centerZ);
    poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
    renderLegacyLightning(poseStack, vertices, -0.5D, -heightOfBend * 0.5D, -0.5D, tick * 3000, 1, 0, heightOfBend, layerCount - 1, 1.0D,
        intensity * 4.0F);
    poseStack.popPose();

    poseStack.popPose();
  }

  private LightningTip meshNormalFaceTip(String objectName, MeshAxis normalAxis, boolean positiveSide, double fallbackX, double fallbackY,
      double fallbackZ, double translateX, double translateY, float progress, MeshPoint pivot,
      double axisX, double axisY, double axisZ) {
    return meshNormalFaceTip(objectName, normalAxis, positiveSide, fallbackX, fallbackY, fallbackZ, translateX, translateY, progress, pivot,
        axisX, axisY, axisZ, 0.0F, 0.0F, 0.0F);
  }

  private LightningTip meshNormalFaceTip(String objectName, MeshAxis normalAxis, boolean positiveSide, double fallbackX, double fallbackY,
      double fallbackZ, double translateX, double translateY, float progress, MeshPoint pivot,
      double axisX, double axisY, double axisZ, float centerOffsetX, float centerOffsetY, float centerOffsetZ) {
    return meshNormalFaceTip(objectName, normalAxis, positiveSide, fallbackX, fallbackY, fallbackZ, translateX, translateY, progress, pivot,
        axisX, axisY, axisZ, centerOffsetX, centerOffsetY, centerOffsetZ, 0.0F);
  }

  private LightningTip meshNormalFaceTip(String objectName, MeshAxis normalAxis, boolean positiveSide, double fallbackX, double fallbackY,
      double fallbackZ, double translateX, double translateY, float progress, MeshPoint pivot,
      double axisX, double axisY, double axisZ, float centerOffsetX, float centerOffsetY, float centerOffsetZ, float normalOffset) {
    Optional<MeshFacePoint> normalFace = this.meshModel.getObjectNormalFace(objectName, normalAxis, positiveSide);
    Optional<MeshPoint> tip = normalFace.map(MeshFacePoint::center);
    if (tip.isEmpty()) {
      tip = this.meshModel.getObjectFaceCenter(objectName, normalAxis, positiveSide);
    }
    float surfaceOffset = positiveSide ? GRAB_LIGHTNING_TIP_SURFACE_OFFSET : -GRAB_LIGHTNING_TIP_SURFACE_OFFSET;
    return tip
        .map(point -> {
          MeshPoint adjusted = offsetMeshPoint(offsetMeshPoint(point, normalAxis, surfaceOffset), centerOffsetX, centerOffsetY, centerOffsetZ);
          if (normalOffset != 0.0F && normalFace.isPresent()) {
            MeshPoint normal = normalFace.get().normal();
            adjusted = offsetMeshPoint(adjusted, normal.x() * normalOffset, normal.y() * normalOffset, normal.z() * normalOffset);
          }
          return animatedGrabLightningTipFromModel(adjusted, translateX, translateY, progress, pivot, axisX, axisY, axisZ);
        })
        .orElseGet(() -> animatedGrabLightningTip(fallbackX, fallbackY, fallbackZ, translateX, translateY, progress, pivot.x(), pivot.y(), pivot.z(),
            axisX, axisY, axisZ));
  }

  private static MeshPoint offsetMeshPoint(MeshPoint point, float offsetX, float offsetY, float offsetZ) {
    return new MeshPoint(point.x() + offsetX, point.y() + offsetY, point.z() + offsetZ);
  }

  private static MeshPoint offsetMeshPoint(MeshPoint point, MeshAxis axis, float offset) {
    return switch (axis) {
      case X -> new MeshPoint(point.x() + offset, point.y(), point.z());
      case Y -> new MeshPoint(point.x(), point.y() + offset, point.z());
      case Z -> new MeshPoint(point.x(), point.y(), point.z() + offset);
    };
  }

  private LightningTip meshGrabLightningCenter(double fallbackX, double fallbackY, double fallbackZ, double translateX,
      double translateY) {
    Optional<MeshPoint> meshCenter = this.meshModel.getGroupCenter(GRAB_LIGHTNING_CENTER_GROUP);
    if (meshCenter.isEmpty()) {
      meshCenter = this.meshModel.getObjectCenter(GRAB_LIGHTNING_CENTER_OBJECT);
    }
    if (meshCenter.isEmpty()) {
      meshCenter = this.meshModel.getObjectCenter(LEGACY_GRAB_LIGHTNING_CENTER_OBJECT);
    }
    if (meshCenter.isEmpty()) {
      meshCenter = this.meshModel.getObjectCenter(FALLBACK_GRAB_LIGHTNING_CENTER_OBJECT);
    }
    if (meshCenter.isEmpty()) {
      meshCenter = this.meshModel.getObjectCenter(OLD_FALLBACK_GRAB_LIGHTNING_CENTER_OBJECT);
    }

    return meshCenter
        .map(center -> modelToLightningTip(center.x(), center.y(), center.z(), translateX, translateY))
        .orElseGet(() -> new LightningTip(fallbackX, fallbackY, fallbackZ));
  }

  private MeshPoint meshObjectCenterOrFallback(String objectName, float fallbackX, float fallbackY, float fallbackZ) {
    return this.meshModel.getObjectCenter(objectName).orElseGet(() -> new MeshPoint(fallbackX, fallbackY, fallbackZ));
  }

  private static LightningTip animatedGrabLightningTipFromModel(MeshPoint tip, double translateX, double translateY, float progress,
      MeshPoint pivot, double axisX, double axisY, double axisZ) {
    LightningTip animatedTip = rotateAroundPivot(tip.x(), tip.y(), tip.z(), pivot.x(), pivot.y(), pivot.z(), axisX, axisY, axisZ,
        GRAB_CLAW_FULL_ANGLE * clamp01(progress));
    return modelToLightningTip(animatedTip.x(), animatedTip.y(), animatedTip.z(), translateX, translateY);
  }

  private static LightningTip animatedGrabLightningTip(double x, double y, double z, double translateX, double translateY, float progress,
      double pivotX, double pivotY, double pivotZ, double axisX, double axisY, double axisZ) {
    double modelX = translateX + x * GRAB_LIGHTNING_SCALE;
    double modelY = translateY + y * GRAB_LIGHTNING_SCALE;
    double modelZ = z * GRAB_LIGHTNING_SCALE;

    LightningTip baseTip = rotateAroundPivot(modelX, modelY, modelZ, pivotX, pivotY, pivotZ, axisX, axisY, axisZ, -GRAB_CLAW_FULL_ANGLE);
    LightningTip animatedTip = rotateAroundPivot(baseTip.x(), baseTip.y(), baseTip.z(), pivotX, pivotY, pivotZ, axisX, axisY, axisZ,
        GRAB_CLAW_FULL_ANGLE * clamp01(progress));
    return new LightningTip(
        (animatedTip.x() - translateX) / GRAB_LIGHTNING_SCALE,
        (animatedTip.y() - translateY) / GRAB_LIGHTNING_SCALE,
        animatedTip.z() / GRAB_LIGHTNING_SCALE);
  }

  private static LightningTip modelToLightningTip(double modelX, double modelY, double modelZ, double translateX, double translateY) {
    return new LightningTip(
        (modelX - translateX) / GRAB_LIGHTNING_SCALE,
        (modelY - translateY) / GRAB_LIGHTNING_SCALE,
        modelZ / GRAB_LIGHTNING_SCALE);
  }

  private static LightningTip rotateAroundPivot(double x, double y, double z, double pivotX, double pivotY, double pivotZ,
      double axisX, double axisY, double axisZ, double angle) {
    double localX = x - pivotX;
    double localY = y - pivotY;
    double localZ = z - pivotZ;
    double length = Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
    if (length <= 1.0E-7D) {
      return new LightningTip(x, y, z);
    }

    double nx = axisX / length;
    double ny = axisY / length;
    double nz = axisZ / length;
    double sin = Math.sin(angle);
    double cos = Math.cos(angle);
    double dot = nx * localX + ny * localY + nz * localZ;
    double rotatedX = localX * cos + (ny * localZ - nz * localY) * sin + nx * dot * (1.0D - cos);
    double rotatedY = localY * cos + (nz * localX - nx * localZ) * sin + ny * dot * (1.0D - cos);
    double rotatedZ = localZ * cos + (nx * localY - ny * localX) * sin + nz * dot * (1.0D - cos);
    return new LightningTip(pivotX + rotatedX, pivotY + rotatedY, pivotZ + rotatedZ);
  }

  private static double clamp01(double value) {
    return Math.max(0.0D, Math.min(1.0D, value));
  }

  private record LightningTip(double x, double y, double z) {
  }

  private static void renderGrabLightningBranch(PoseStack poseStack, VertexConsumer vertices,
      double startX, double startY, double startZ, double endX, double endY, double endZ, int randSeed,
      int bends, int spread, int layerCount, double layerSize, float intensity, double tipCenterX, double tipCenterZ) {
    double deltaX = endX - startX;
    double deltaY = endY - startY;
    double deltaZ = endZ - startZ;
    double length = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
    if (length <= 1.0E-5D) {
      return;
    }

    poseStack.pushPose();
    poseStack.translate(startX, startY, startZ);
    poseStack.mulPose(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, (float) (deltaX / length), (float) (deltaY / length), (float) (deltaZ / length)));
    renderAnchoredLightning(poseStack, vertices, randSeed, bends, spread, length, layerCount, layerSize, intensity, tipCenterX, tipCenterZ);
    poseStack.popPose();
  }

  private static void renderGrabLightningTipNode(PoseStack poseStack, VertexConsumer vertices,
      double startX, double startY, double startZ, double endX, double endY, double endZ, int randSeed, float intensity, double tipCenterX, double tipCenterZ) {
    double deltaX = endX - startX;
    double deltaY = endY - startY;
    double deltaZ = endZ - startZ;
    double length = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
    if (length <= 1.0E-5D) {
      return;
    }

    poseStack.pushPose();
    poseStack.translate(startX, startY, startZ);
    poseStack.mulPose(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, (float) (deltaX / length), (float) (deltaY / length), (float) (deltaZ / length)));
    poseStack.translate(tipCenterX, 0.0D, tipCenterZ);
    Random random = new Random(randSeed + 17);
    float flicker = 0.9F + random.nextFloat() * 0.18F;
    renderLightningBall(poseStack, vertices, GRAB_LIGHTNING_TIP_NODE_SIZE * flicker, intensity * flicker);
    poseStack.popPose();
  }

  private static void renderAnchoredLightning(PoseStack poseStack, VertexConsumer vertices, int randSeed,
      int bends, int spread, double length, int layerCount, double layerSize, float intensity, double tipCenterX, double tipCenterZ) {
    float red = ((GRAB_LIGHTNING_COLOR >> 16) & 0xFF) / 255.0F * intensity;
    float green = ((GRAB_LIGHTNING_COLOR >> 8) & 0xFF) / 255.0F * intensity;
    float blue = (GRAB_LIGHTNING_COLOR & 0xFF) / 255.0F * intensity;
    Matrix4f matrix = poseStack.last().pose();
    double[] offsetsX = new double[bends + 1];
    double[] offsetsZ = new double[bends + 1];
    Random random = new Random(randSeed);

    for (int i = 1; i < bends; i++) {
      double taper = Math.sin(i / (double) bends * Math.PI);
      offsetsX[i] = (random.nextInt(spread * 2 + 1) - spread) * taper;
      offsetsZ[i] = (random.nextInt(spread * 2 + 1) - spread) * taper;
    }

    for (int layer = 0; layer < layerCount; layer++) {
      for (int i = 0; i < bends; i++) {
        double tA = (i + 1) / (double) bends;
        double tB = i / (double) bends;
        double sizeA = anchoredLightningSize(layer, layerSize, tA);
        double sizeB = anchoredLightningSize(layer, layerSize, tB);
        double yA = tA * length;
        double yB = tB * length;
        double[][] ringA = anchoredLightningRing(tA, offsetsX[i + 1], offsetsZ[i + 1], sizeA, tipCenterX, tipCenterZ);
        double[][] ringB = anchoredLightningRing(tB, offsetsX[i], offsetsZ[i], sizeB, tipCenterX, tipCenterZ);
        for (int side = 0; side < 4; side++) {
          int next = (side + 1) & 3;
          drawQuad(vertices, matrix,
              (float) ringB[side][0], (float) yB, (float) ringB[side][1],
              (float) ringB[next][0], (float) yB, (float) ringB[next][1],
              (float) ringA[next][0], (float) yA, (float) ringA[next][1],
              (float) ringA[side][0], (float) yA, (float) ringA[side][1],
              red, green, blue, 0.3F);
        }
      }
    }
  }

  private static double anchoredLightningSize(int layer, double layerSize, double t) {
    if (t <= 0.0D || t >= 1.0D) {
      return 0.0D;
    }
    double endpointTaper = Math.sin(t * Math.PI);
    return (0.04D + layer * layerSize * 0.8D) * endpointTaper;
  }

  private static double[][] anchoredLightningRing(double t, double offsetX, double offsetZ, double size, double tipCenterX, double tipCenterZ) {
    double endpointBlend = 1.0D - t;
    return lightningRingAt(tipCenterX * endpointBlend, tipCenterZ * endpointBlend, offsetX, offsetZ, size);
  }

  private static void renderLegacyLightning(PoseStack poseStack, VertexConsumer vertices, double x, double y, double z, int randSeed,
      int bends, int spread, double heightOfBend, int layerCount, double layerSize, float intensity) {
    float red = ((GRAB_LIGHTNING_COLOR >> 16) & 0xFF) / 255.0F * intensity;
    float green = ((GRAB_LIGHTNING_COLOR >> 8) & 0xFF) / 255.0F * intensity;
    float blue = (GRAB_LIGHTNING_COLOR & 0xFF) / 255.0F * intensity;
    double runningX = 0.0D;
    double runningZ = 0.0D;
    Matrix4f matrix = poseStack.last().pose();

    LIGHTNING_RANDOM.setSeed(randSeed);
    for (int i = bends - 1; i >= 0; i--) {
      runningX += LIGHTNING_RANDOM.nextInt(spread * 2 + 1) - spread;
      runningZ += LIGHTNING_RANDOM.nextInt(spread * 2 + 1) - spread;
    }

    for (int layer = 0; layer < layerCount; layer++) {
      Random random = new Random(randSeed);
      for (int i = bends - 1; i >= 0; i--) {
        double prevX = runningX;
        double prevZ = runningZ;
        runningX += random.nextInt(spread * 2 + 1) - spread;
        runningZ += random.nextInt(spread * 2 + 1) - spread;
        if (i == 0) {
          runningX = 0.0D;
          runningZ = 0.0D;
        }

        double sizeA = (0.1D + layer * layerSize) * (i * 0.1D + 0.5D);
        double sizeB = (0.1D + layer * layerSize) * ((i - 1) * 0.1D + 0.5D);
        double yA = y + (i + 1) * heightOfBend;
        double yB = y + i * heightOfBend;
        double[][] ringA = lightningRing(x, z, prevX, prevZ, sizeA);
        double[][] ringB = lightningRing(x, z, runningX, runningZ, sizeB);
        for (int side = 0; side < 4; side++) {
          int next = (side + 1) & 3;
          drawQuad(vertices, matrix,
              (float) ringB[side][0], (float) yB, (float) ringB[side][1],
              (float) ringB[next][0], (float) yB, (float) ringB[next][1],
              (float) ringA[next][0], (float) yA, (float) ringA[next][1],
              (float) ringA[side][0], (float) yA, (float) ringA[side][1],
              red, green, blue, 0.3F);
        }
      }
    }
  }

  private static double[][] lightningRing(double x, double z, double offsetX, double offsetZ, double size) {
    return new double[][] {
        {x + 0.5D - size + offsetX, z + 0.5D - size + offsetZ},
        {x + 0.5D + size + offsetX, z + 0.5D - size + offsetZ},
        {x + 0.5D + size + offsetX, z + 0.5D + size + offsetZ},
        {x + 0.5D - size + offsetX, z + 0.5D + size + offsetZ}
    };
  }

  private static double[][] lightningRingAt(double centerX, double centerZ, double offsetX, double offsetZ, double size) {
    return new double[][] {
        {centerX - size + offsetX, centerZ - size + offsetZ},
        {centerX + size + offsetX, centerZ - size + offsetZ},
        {centerX + size + offsetX, centerZ + size + offsetZ},
        {centerX - size + offsetX, centerZ + size + offsetZ}
    };
  }

  private static void renderLightningBall(PoseStack poseStack, VertexConsumer vertices, double size, float intensity) {
    float red = Math.min(1.0F, ((GRAB_LIGHTNING_COLOR >> 16) & 0xFF) / 255.0F * intensity);
    float green = Math.min(1.0F, ((GRAB_LIGHTNING_COLOR >> 8) & 0xFF) / 255.0F * intensity);
    float blue = Math.min(1.0F, (GRAB_LIGHTNING_COLOR & 0xFF) / 255.0F * intensity);
    Matrix4f matrix = poseStack.last().pose();
    drawLightningRoundedCubeLayer(vertices, matrix, size * 1.45D, red, green, blue, 0.22F);
    drawLightningRoundedCubeLayer(vertices, matrix, size, red, green, blue, 0.55F);
  }

  private static void drawLightningRoundedCubeLayer(VertexConsumer vertices, Matrix4f matrix, double size, float red, float green, float blue, float alpha) {
    float s = (float) size;
    float c = s * 0.5F;
    for (int sx : new int[] {-1, 1}) {
      for (int sy : new int[] {-1, 1}) {
        drawQuad(vertices, matrix,
            sx * s, 0.0F, 0.0F,
            sx * c, sy * c, c,
            0.0F, sy * s, 0.0F,
            sx * c, sy * c, -c,
            red, green, blue, alpha);
      }
      for (int sz : new int[] {-1, 1}) {
        drawQuad(vertices, matrix,
            sx * s, 0.0F, 0.0F,
            sx * c, c, sz * c,
            0.0F, 0.0F, sz * s,
            sx * c, -c, sz * c,
            red, green, blue, alpha);
      }
    }
    for (int sy : new int[] {-1, 1}) {
      for (int sz : new int[] {-1, 1}) {
        drawQuad(vertices, matrix,
            0.0F, sy * s, 0.0F,
            c, sy * c, sz * c,
            0.0F, 0.0F, sz * s,
            -c, sy * c, sz * c,
            red, green, blue, alpha);
      }
    }
  }

  private static void drawQuad(VertexConsumer vertices, Matrix4f matrix,
      float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4,
      float red, float green, float blue, float alpha) {
    vertex(vertices, matrix, x1, y1, z1, red, green, blue, alpha);
    vertex(vertices, matrix, x2, y2, z2, red, green, blue, alpha);
    vertex(vertices, matrix, x3, y3, z3, red, green, blue, alpha);
    vertex(vertices, matrix, x4, y4, z4, red, green, blue, alpha);
  }

  private static void vertex(VertexConsumer vertices, Matrix4f matrix, float x, float y, float z, float red, float green, float blue, float alpha) {
    vertices.addVertex(matrix, x, y, z).setColor(red, green, blue, alpha);
  }

  private static float[] getCoreColor(ItemStack stack) {
    int color = PortalGunItem.getPortalColour(stack, PortalGunItem.lastFiredBlue(stack));
    return new float[] {
        ((color >> 16) & 0xFF) / 255.0F,
        ((color >> 8) & 0xFF) / 255.0F,
        (color & 0xFF) / 255.0F
    };
  }
}
