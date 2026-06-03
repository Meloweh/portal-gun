package me.ichun.mods.ichunutil.common.module.worldportals.common.portal;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


public class EntityTransformationStack
{
  private final Deque<EntityTransformation> stack = new ArrayDeque<>();

  private final Entity entity;

  public EntityTransformationStack(Entity ent) {
    this.entity = ent;
  }


  public void push() {
    this.stack.push(new EntityTransformationSeparator());
  }


  public void pop() {
    EntityTransformation last;
    while ((last = this.stack.poll()) != null && !(last instanceof EntityTransformationSeparator))
    {
      last.revert();
    }
  }


  public void translate(double x, double y, double z) {
    EntityTransformation transformation = new EntityTransformation(x, y, z, 0.0F, 0.0F, 0.0F);
    this.stack.push(transformation);
    transformation.apply();
  }


  public void rotate(float yaw, float pitch, float roll) {
    EntityTransformation transformation = new EntityTransformation(0.0D, 0.0D, 0.0D, yaw, pitch, roll);
    this.stack.push(transformation);
    transformation.apply();
  }


  private class EntityTransformation
  {
    private double x;
    private double y;
    private double z;

    public EntityTransformation(double x, double y, double z, float yaw, float pitch, float roll) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.yaw = yaw;
      this.pitch = pitch;
      this.roll = roll;
    }

    private float yaw;
    private float pitch;
    private float roll;

    public EntityTransformation() {}

    public void apply() {
      if (EntityTransformationStack.this.entity.world.isRemote) {

        applyClient();
      }
      else {

        applyMain();
      } 
    }


    @SideOnly(Side.CLIENT)
    private void applyClient() {
      float prevYaw = 0.0F;
      float yaw = 0.0F;
      float prevPitch = 0.0F;
      float pitch = 0.0F;

      if (EntityTransformationStack.this.entity instanceof EntityPlayerSP) {

        EntityPlayerSP player = (EntityPlayerSP)EntityTransformationStack.this.entity;
        prevYaw = player.prevRotationYaw - player.prevRenderArmYaw;
        yaw = player.rotationYaw - player.renderArmYaw;
        prevPitch = player.prevRotationPitch - player.prevRenderArmPitch;
        pitch = player.rotationPitch - player.renderArmPitch;
      } 

      applyMain();

      if (EntityTransformationStack.this.entity instanceof EntityPlayerSP) {

        EntityPlayerSP player = (EntityPlayerSP)EntityTransformationStack.this.entity;
        player.prevRenderArmYaw = player.prevRotationYaw;
        player.renderArmYaw = player.rotationYaw;
        player.prevRenderArmPitch = player.prevRotationPitch;
        player.renderArmPitch = player.rotationPitch;
        player.prevRenderArmYaw -= prevYaw;
        player.renderArmYaw -= yaw;
        player.prevRenderArmPitch -= prevPitch;
        player.renderArmPitch -= pitch;
      } 
    }


    private void applyMain() {
      EntityTransformationStack.this.entity.posX += this.x;
      EntityTransformationStack.this.entity.posY += this.y;
      EntityTransformationStack.this.entity.posZ += this.z;
      EntityTransformationStack.this.entity.prevPosX += this.x;
      EntityTransformationStack.this.entity.prevPosY += this.y;
      EntityTransformationStack.this.entity.prevPosZ += this.z;
      EntityTransformationStack.this.entity.lastTickPosX += this.x;
      EntityTransformationStack.this.entity.lastTickPosY += this.y;
      EntityTransformationStack.this.entity.lastTickPosZ += this.z;

      EntityTransformationStack.this.entity.rotationPitch += this.pitch;
      EntityTransformationStack.this.entity.rotationYaw += this.yaw;
      EntityTransformationStack.this.entity.prevRotationPitch += this.pitch;
      EntityTransformationStack.this.entity.prevRotationYaw += this.yaw;
      if (EntityTransformationStack.this.entity instanceof EntityLivingBase) {

        EntityLivingBase living = (EntityLivingBase)EntityTransformationStack.this.entity;
        living.rotationYawHead += this.yaw;
        living.prevRotationYawHead += this.yaw;
        living.renderYawOffset += this.yaw;
        living.prevRenderYawOffset += this.yaw;
      } 
    }


    public void revert() {
      if (EntityTransformationStack.this.entity.world.isRemote) {

        revertClient();
      }
      else {

        revertMain();
      } 
    }


    @SideOnly(Side.CLIENT)
    private void revertClient() {
      float prevYaw = 0.0F;
      float yaw = 0.0F;
      float prevPitch = 0.0F;
      float pitch = 0.0F;

      if (EntityTransformationStack.this.entity instanceof EntityPlayerSP) {

        EntityPlayerSP player = (EntityPlayerSP)EntityTransformationStack.this.entity;
        prevYaw = player.prevRotationYaw - player.prevRenderArmYaw;
        yaw = player.rotationYaw - player.renderArmYaw;
        prevPitch = player.prevRotationPitch - player.prevRenderArmPitch;
        pitch = player.rotationPitch - player.renderArmPitch;
      } 

      revertMain();

      if (EntityTransformationStack.this.entity instanceof EntityPlayerSP) {

        EntityPlayerSP player = (EntityPlayerSP)EntityTransformationStack.this.entity;
        player.prevRenderArmYaw = player.prevRotationYaw;
        player.renderArmYaw = player.rotationYaw;
        player.prevRenderArmPitch = player.prevRotationPitch;
        player.renderArmPitch = player.rotationPitch;
        player.prevRenderArmYaw -= prevYaw;
        player.renderArmYaw -= yaw;
        player.prevRenderArmPitch -= prevPitch;
        player.renderArmPitch -= pitch;
      } 
    }


    private void revertMain() {
      EntityTransformationStack.this.entity.posX -= this.x;
      EntityTransformationStack.this.entity.posY -= this.y;
      EntityTransformationStack.this.entity.posZ -= this.z;
      EntityTransformationStack.this.entity.prevPosX -= this.x;
      EntityTransformationStack.this.entity.prevPosY -= this.y;
      EntityTransformationStack.this.entity.prevPosZ -= this.z;
      EntityTransformationStack.this.entity.lastTickPosX -= this.x;
      EntityTransformationStack.this.entity.lastTickPosY -= this.y;
      EntityTransformationStack.this.entity.lastTickPosZ -= this.z;

      EntityTransformationStack.this.entity.rotationPitch -= this.pitch;
      EntityTransformationStack.this.entity.rotationYaw -= this.yaw;
      EntityTransformationStack.this.entity.prevRotationPitch -= this.pitch;
      EntityTransformationStack.this.entity.prevRotationYaw -= this.yaw;
      if (EntityTransformationStack.this.entity instanceof EntityLivingBase) {

        EntityLivingBase living = (EntityLivingBase)EntityTransformationStack.this.entity;
        living.rotationYawHead -= this.yaw;
        living.prevRotationYawHead -= this.yaw;
        living.renderYawOffset -= this.yaw;
        living.prevRenderYawOffset -= this.yaw;
      } 
    }
  }

  private class EntityTransformationSeparator extends EntityTransformation {
    private EntityTransformationSeparator() {}
  }

  public EntityTransformationStack moveEntity(double destX, double destY, double destZ, float[] pos, float[] rot, float partialTicks) {
    push();

    double ePosX = this.entity.lastTickPosX + (this.entity.posX - this.entity.lastTickPosX) * partialTicks;
    double ePosY = this.entity.lastTickPosY + (this.entity.posY - this.entity.lastTickPosY) * partialTicks + this.entity.getEyeHeight();
    double ePosZ = this.entity.lastTickPosZ + (this.entity.posZ - this.entity.lastTickPosZ) * partialTicks;

    translate(destX - ePosX + pos[0], destY - ePosY + pos[1], destZ - ePosZ + pos[2]);
    rotate(rot[0], rot[1], rot[2]);

    return this;
  }


  public void reset() {
    pop();
  }
}
