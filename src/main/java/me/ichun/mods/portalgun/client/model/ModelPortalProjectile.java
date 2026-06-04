package me.ichun.mods.portalgun.client.model;

import me.ichun.mods.portalgun.common.entity.EntityPortalProjectile;
import net.minecraft.client.renderer.entity.model.ModelBase;
import net.minecraft.client.renderer.entity.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelPortalProjectile
  extends ModelBase {
  public static final float FORTY_FIVE_DEGS_IN_RAD = 0.7853982F;
  public ModelRenderer inner1;
  public ModelRenderer inner2;
  public ModelRenderer inner3;
  public ModelRenderer outer1;
  public ModelRenderer outer2;
  public ModelRenderer outer3;

  public ModelPortalProjectile() {
    this.textureWidth = 64;
    this.textureHeight = 32;

    this.inner1 = new ModelRenderer(this, 0, 0);
    this.inner1.setRotationPoint(0.0F, 0.0F, 0.0F);
    this.inner1.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);

    this.inner2 = new ModelRenderer(this, 0, 0);
    this.inner2.setRotationPoint(0.0F, 0.0F, 0.0F);
    this.inner2.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
    setRotateAngle(this.inner2, 0.0F, 0.7853982F, 0.7853982F);

    this.inner3 = new ModelRenderer(this, 0, 0);
    this.inner3.setRotationPoint(0.0F, 0.0F, 0.0F);
    this.inner3.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
    setRotateAngle(this.inner3, 0.7853982F, 0.0F, 0.7853982F);

    this.outer1 = new ModelRenderer(this, 0, 0);
    this.outer1.setRotationPoint(0.0F, 0.0F, 0.0F);
    this.outer1.addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2, 0.0F);

    this.outer2 = new ModelRenderer(this, 0, 0);
    this.outer2.setRotationPoint(0.0F, 0.0F, 0.0F);
    this.outer2.addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
    setRotateAngle(this.outer2, 0.7853982F, 0.0F, 0.7853982F);

    this.outer3 = new ModelRenderer(this, 0, 0);
    this.outer3.setRotationPoint(0.0F, 0.0F, 0.0F);
    this.outer3.addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
    setRotateAngle(this.outer3, 0.0F, 0.7853982F, 0.7853982F);
  }


  public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {}


  public void render(EntityPortalProjectile epp, float partialTick, float f5) {
    float currentTick = (epp.ticksExisted + partialTick) / 2.0F;

    this.inner1.rotateAngleX = 0.0F + currentTick * 1.2F;
    this.inner1.rotateAngleY = 0.0F + currentTick * 1.4F;
    this.inner1.rotateAngleZ = 0.0F + currentTick * 1.1F;

    this.inner2.rotateAngleX = 0.0F + currentTick * 0.8F;
    this.inner2.rotateAngleY = 0.7853982F + currentTick * 0.4F;
    this.inner2.rotateAngleZ = 0.7853982F + currentTick * 0.6F;

    this.inner3.rotateAngleX = 0.7853982F + currentTick * 1.5F;
    this.inner3.rotateAngleY = 0.0F + currentTick * 1.2F;
    this.inner3.rotateAngleZ = 0.7853982F + currentTick * 1.3F;

    this.outer1.rotateAngleX = 0.0F + currentTick * 0.7F;
    this.outer1.rotateAngleY = 0.0F + currentTick * 0.5F;
    this.outer1.rotateAngleZ = 0.0F + currentTick * 0.6F;

    this.outer2.rotateAngleX = 0.7853982F + currentTick * 0.9F;
    this.outer2.rotateAngleY = 0.0F + currentTick * 1.0F;
    this.outer2.rotateAngleZ = 0.7853982F + currentTick * 0.4F;

    this.outer3.rotateAngleX = 0.0F + currentTick * 0.3F;
    this.outer3.rotateAngleY = 0.7853982F + currentTick * 0.1F;
    this.outer3.rotateAngleZ = 0.7853982F + currentTick * 0.4F;

    this.inner1.render(f5);
    this.inner2.render(f5);
    this.inner3.render(f5);

    this.outer1.render(f5);
    this.outer2.render(f5);
    this.outer3.render(f5);
  }


  public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
    modelRenderer.rotateAngleX = x;
    modelRenderer.rotateAngleY = y;
    modelRenderer.rotateAngleZ = z;
  }
}
