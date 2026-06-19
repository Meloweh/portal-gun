package github.meloweh.portalgun.client.model;

import github.meloweh.portalgun.PortalGunMod;
import github.meloweh.portalgun.entity.RadioEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class RadioModel extends HierarchicalModel<RadioEntity> {
  public static final ModelLayerLocation LAYER = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "radio"), "main");

  private final ModelPart root;

  public RadioModel(ModelPart root) {
    this.root = root.getChild("radio");
  }

  public static LayerDefinition createBodyLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition root = mesh.getRoot();
    PartDefinition radio = root.addOrReplaceChild("radio", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

    radio.addOrReplaceChild("body",
        CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -6.0F, -1.5F, 8.0F, 6.0F, 3.0F),
        PartPose.ZERO);
    radio.addOrReplaceChild("base",
        CubeListBuilder.create().texOffs(22, 0).addBox(-4.5F, -1.0F, -2.0F, 9.0F, 1.0F, 4.0F),
        PartPose.ZERO);
    radio.addOrReplaceChild("spout",
        CubeListBuilder.create().texOffs(20, 0).addBox(2.0F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F),
        PartPose.ZERO);

    return LayerDefinition.create(mesh, 64, 32);
  }

  @Override
  public void setupAnim(RadioEntity radio, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
  }

  @Override
  public ModelPart root() {
    return root;
  }
}
