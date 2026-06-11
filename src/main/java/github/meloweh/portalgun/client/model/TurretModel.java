package github.meloweh.portalgun.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.entity.TurretEntity;
import github.meloweh.portalgun.entity.TurretEntity.TurretState;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class TurretModel extends HierarchicalModel<TurretEntity> {
  public static final ModelLayerLocation LAYER = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "sentry_turret"), "main");

  private final ModelPart root;
  private final ModelPart body;
  private final ModelPart eye;
  private final ModelPart aiming;
  private final ModelPart leftArm;
  private final ModelPart rightArm;
  private final ModelPart leftSupport;
  private final ModelPart rightSupport;

  public TurretModel(ModelPart root) {
    this.root = root;
    body = root.getChild("body");
    eye = body.getChild("eye");
    aiming = body.getChild("aiming");
    leftArm = aiming.getChild("left_arm");
    rightArm = aiming.getChild("right_arm");
    leftSupport = aiming.getChild("left_support");
    rightSupport = aiming.getChild("right_support");
  }

  public static LayerDefinition createBodyLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition root = mesh.getRoot();
    PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

    body.addOrReplaceChild("body_right_outer",
        CubeListBuilder.create().mirror().texOffs(10, 13)
            .addBox(-1.5F, -19.0F, -5.0F, 1.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false),
        PartPose.ZERO);
    body.addOrReplaceChild("body_right_inner",
        CubeListBuilder.create().mirror().texOffs(0, 0)
            .addBox(-1.03F, -19.0F, -5.0F, 1.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false),
        PartPose.ZERO);
    body.addOrReplaceChild("body_left_outer",
        CubeListBuilder.create().texOffs(10, 13)
            .addBox(0.5F, -19.0F, -5.0F, 1.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)),
        PartPose.ZERO);
    body.addOrReplaceChild("body_left_inner",
        CubeListBuilder.create().texOffs(0, 0)
            .addBox(0.03F, -19.0F, -5.0F, 1.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)),
        PartPose.ZERO);
    body.addOrReplaceChild("body_front",
        CubeListBuilder.create().texOffs(24, 0)
            .addBox(-0.5F, -18.5F, -4.5F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)),
        PartPose.ZERO);
    body.addOrReplaceChild("eye",
        CubeListBuilder.create().texOffs(9, 0).addBox(-0.5F, -0.5F, -0.2F, 1.0F, 1.0F, 1.0F),
        PartPose.offsetAndRotation(0.0F, -13.5F, -5.0F, 0.0F, 0.0F, Mth.PI / 4.0F));

    PartDefinition aiming = body.addOrReplaceChild("aiming", CubeListBuilder.create(), PartPose.offset(0.0F, -13.5F, -2.0F));
    PartDefinition rightArm = aiming.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(1.3F, 0.0F, 0.0F));
    rightArm.addOrReplaceChild("shell",
        CubeListBuilder.create().texOffs(14, 0).addBox(-3.8F, -4.5F, -2.0F, 1.0F, 9.0F, 4.0F),
        PartPose.ZERO);
    rightArm.addOrReplaceChild("gun",
        CubeListBuilder.create().texOffs(24, 15).addBox(-3.5F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F),
        PartPose.ZERO);
    rightArm.addOrReplaceChild("barrel_top",
        CubeListBuilder.create().texOffs(19, 14).addBox(-2.65F, -1.4F, -1.8F, 1.0F, 1.0F, 1.0F),
        PartPose.ZERO);
    rightArm.addOrReplaceChild("barrel_bottom",
        CubeListBuilder.create().texOffs(19, 14).addBox(-2.65F, 0.3F, -1.8F, 1.0F, 1.0F, 1.0F),
        PartPose.ZERO);

    PartDefinition leftArm = aiming.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(-1.3F, 0.0F, 0.0F));
    leftArm.addOrReplaceChild("shell",
        CubeListBuilder.create().mirror().texOffs(14, 0).addBox(2.8F, -4.5F, -2.0F, 1.0F, 9.0F, 4.0F).mirror(false),
        PartPose.ZERO);
    leftArm.addOrReplaceChild("gun",
        CubeListBuilder.create().texOffs(24, 15).addBox(1.5F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F),
        PartPose.ZERO);
    leftArm.addOrReplaceChild("barrel_top",
        CubeListBuilder.create().texOffs(19, 14).addBox(1.65F, -1.4F, -1.8F, 1.0F, 1.0F, 1.0F),
        PartPose.ZERO);
    leftArm.addOrReplaceChild("barrel_bottom",
        CubeListBuilder.create().texOffs(19, 14).addBox(1.65F, 0.3F, -1.8F, 1.0F, 1.0F, 1.0F),
        PartPose.ZERO);

    aiming.addOrReplaceChild("right_support",
        CubeListBuilder.create().texOffs(21, 0).addBox(-1.5F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F),
        PartPose.offset(-0.5F, 0.0F, 0.0F));
    aiming.addOrReplaceChild("left_support",
        CubeListBuilder.create().texOffs(21, 0).addBox(-0.5F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F),
        PartPose.offset(0.5F, 0.0F, 0.0F));

    body.addOrReplaceChild("front_right_leg",
        CubeListBuilder.create()
            .texOffs(0, 17).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F)
            .texOffs(6, 17).addBox(-0.5F, 3.5F, -0.53F, 1.0F, 7.0F, 1.0F),
        PartPose.offsetAndRotation(-1.5F, -9.0F, -2.5F, -0.18F, 0.45F, 0.0F));
    body.addOrReplaceChild("front_left_leg",
        CubeListBuilder.create()
            .texOffs(0, 17).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F)
            .texOffs(6, 17).addBox(-0.5F, 3.5F, -0.53F, 1.0F, 7.0F, 1.0F),
        PartPose.offsetAndRotation(1.5F, -9.0F, -2.5F, -0.18F, -0.45F, 0.0F));
    body.addOrReplaceChild("back_leg",
        CubeListBuilder.create()
            .texOffs(0, 17).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F)
            .texOffs(6, 17).addBox(-0.5F, 3.5F, -0.53F, 1.0F, 8.0F, 1.0F),
        PartPose.offsetAndRotation(0.0F, -10.0F, 2.0F, 0.35F, 0.0F, 0.0F));

    return LayerDefinition.create(mesh, 64, 32);
  }

  @Override
  public void setupAnim(TurretEntity turret, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    root().getAllParts().forEach(ModelPart::resetPose);
    float deployment = turret.getDeploymentProgress(0.0F);
    float retraction = deployment * 2.8F - 1.3F;
    rightArm.x = -retraction;
    leftArm.x = retraction;
    rightSupport.x = retraction < 0.5F ? -0.5F : -retraction;
    leftSupport.x = retraction < 0.5F ? 0.5F : retraction;

    float yaw = turret.getRelativeAimYaw() * Mth.DEG_TO_RAD;
    float pitch = headPitch * Mth.DEG_TO_RAD;
    rightArm.yRot = yaw;
    rightArm.xRot = pitch;
    leftArm.yRot = yaw;
    leftArm.xRot = pitch;
    rightSupport.yRot = yaw;
    rightSupport.xRot = pitch;
    leftSupport.yRot = yaw;
    leftSupport.xRot = pitch;

    TurretState state = turret.getTurretState();
    if (state == TurretState.TIPPED || state == TurretState.BURNING) {
      body.zRot = 1.48F;
    }
  }

  @Override
  public ModelPart root() {
    return root;
  }

  public void renderEye(PoseStack poseStack, VertexConsumer vertices, int packedLight, int packedOverlay) {
    poseStack.pushPose();
    body.translateAndRotate(poseStack);
    eye.render(poseStack, vertices, packedLight, packedOverlay);
    poseStack.popPose();
  }
}
