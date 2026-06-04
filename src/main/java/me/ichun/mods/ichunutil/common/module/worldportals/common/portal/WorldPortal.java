package me.ichun.mods.ichunutil.common.module.worldportals.common.portal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import me.ichun.mods.ichunutil.client.render.RendererHelper;
import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.entity.EntityBlock;
import me.ichun.mods.ichunutil.common.iChunUtil;
import me.ichun.mods.ichunutil.common.module.worldportals.client.render.WorldPortalRenderer;
import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
import me.ichun.mods.ichunutil.common.module.worldportals.common.packet.PacketEntityLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


public abstract class WorldPortal
{
  private EnumFacing faceOn;
  private EnumFacing upDir;
  private QuaternionFormula quaternionFormula;
  private AxisAlignedBB plane;
  private AxisAlignedBB flatPlane;
  public AxisAlignedBB scanRange;
  public AxisAlignedBB portalInsides;
  private float width;
  private float height;
  private Vec3d position;
  private BlockPos posBlock;
  private HashSet<AxisAlignedBB> collisions;
  private WorldPortal pair;
  public World world;
  public int time;
  public List<Entity> lastScanEntities = new ArrayList<>();
  public HashMap<Entity, Integer> teleportCooldown = new HashMap<>();


  private boolean firstUpdate;


  public boolean renderAll = false;


  public WorldPortal(World world) {
    this.world = world;
    this.position = new Vec3d(0.0D, 0.0D, 0.0D);
    this.posBlock = new BlockPos(this.position);

    this.faceOn = EnumFacing.NORTH;
    this.upDir = EnumFacing.UP;

    this.time = 0;
    this.firstUpdate = true;
  }


  public WorldPortal(World world, Vec3d position, EnumFacing faceOn, EnumFacing upDir, float width, float height) {
    this.world = world;
    this.position = position;
    this.posBlock = new BlockPos(this.position);

    this.faceOn = faceOn;
    this.upDir = upDir;

    this.width = width;
    this.height = height;

    setupAABBs();

    this.time = 0;
    this.firstUpdate = true;
  }


  public abstract float getPlaneOffset();

  public abstract boolean canCollideWithBorders();

  public abstract String owner();

  @SideOnly(Side.CLIENT)
  public abstract void drawPlane(float paramFloat);

  public void setFace(EnumFacing faceOut, EnumFacing upDir) {
    this.faceOn = faceOut;
    this.upDir = upDir;
    setupAABBs();
  }


  public EnumFacing getFaceOn() {
    return this.faceOn;
  }


  public EnumFacing getUpDir() {
    return this.upDir;
  }


  public BlockPos getPos() {
    return this.posBlock;
  }


  public float getWidth() {
    return this.width;
  }


  public float getHeight() {
    return this.height;
  }


  public void setSize(float width, float height) {
    this.width = width;
    this.height = height;
    setupAABBs();
  }


  public float getScanDistance() {
    return 3.0F;
  }


  public void updateWorldPortal() {
    if (this.firstUpdate)
    {
      this.firstUpdate = false;
    }
    this.time++;
    if (!canTeleportEntities()) {
      return;
    }

    Iterator<Map.Entry<Entity, Integer>> ite = this.teleportCooldown.entrySet().iterator();
    while (ite.hasNext()) {

      Map.Entry<Entity, Integer> e = ite.next();
      e.setValue(Integer.valueOf(((Integer)e.getValue()).intValue() - 1));
      if (((Integer)e.getValue()).intValue() < 0) {

        WorldPortals.eventHandler.removeMonitoredEntity(e.getKey(), this);
        ite.remove();
      } 
    } 
    if (!hasPair()) {
      return;
    }


    EnumFacing faceOn = getFaceOn();
    List<Entity> entitiesInRange = this.world.getEntitiesWithinAABB(Entity.class, this.scanRange);
    for (int i = entitiesInRange.size() - 1; i >= 0; i--) {

      Entity ent = entitiesInRange.get(i);

      if (isAgainstWall())
      {
        WorldPortals.eventHandler.addMonitoredEntity(ent, this);
      }
      if (!canEntityTeleport(ent)) {

        entitiesInRange.remove(i);

      }
      else if (!this.teleportCooldown.containsKey(ent) && (!(ent instanceof net.minecraft.entity.player.EntityPlayerMP) || (ent.getEntityWorld()).isRemote)) {


        double[] motions = EntityHelper.simulateMoveEntity(ent, ent.motionX, ent.motionY, ent.motionZ);
        Vec3d newEntPos = new Vec3d(ent.posX + motions[0], ent.posY + ent.getEyeHeight() + motions[1], ent.posZ + motions[2]);
        boolean teleport = false;
        AxisAlignedBB teleportPlane = this.flatPlane;
        float offset = 0.0F;
        if (isAgainstWall() && ent instanceof net.minecraft.entity.player.EntityPlayer) {

          offset = Math.min(0.05F, (float)Math.abs((this.flatPlane.minX - ent.posX) * faceOn.getFrontOffsetX() + (this.flatPlane.minY - ent.posY) * faceOn.getFrontOffsetY() + (this.flatPlane.minZ - ent.posZ) * faceOn.getFrontOffsetZ()));
          if (!this.scanRange.offset((faceOn.getFrontOffsetX() * offset), (faceOn.getFrontOffsetY() * offset), (faceOn.getFrontOffsetZ() * offset)).contains(newEntPos) && this.portalInsides
            .offset((faceOn.getFrontOffsetX() * offset), (faceOn.getFrontOffsetY() * offset), (faceOn.getFrontOffsetZ() * offset)).contains(newEntPos) && ((faceOn
            .getAxis().isHorizontal() && (ent.getEntityBoundingBox()).minY >= this.flatPlane.minY && (ent.getEntityBoundingBox()).maxY <= this.flatPlane.maxY) || (faceOn.getAxis().isVertical() && (ent.getEntityBoundingBox()).minX >= this.flatPlane.minX && (ent.getEntityBoundingBox()).maxX <= this.flatPlane.maxX && (ent.getEntityBoundingBox()).minZ >= this.flatPlane.minZ && (ent.getEntityBoundingBox()).maxZ <= this.flatPlane.maxZ)))
          {

            teleportPlane = getTeleportPlane(offset);
            teleport = true;

          }

        }
        else if (!this.scanRange.contains(newEntPos) && this.portalInsides.contains(newEntPos)) {

          teleport = true;
        } 


        if (teleport) {

          double centerX = (teleportPlane.maxX + teleportPlane.minX) / 2.0D;
          double centerY = (teleportPlane.maxY + teleportPlane.minY) / 2.0D;
          double centerZ = (teleportPlane.maxZ + teleportPlane.minZ) / 2.0D;

          if (this.pair != null) {

            float[] appliedOffset = getQuaternionFormula().applyPositionalRotation(new float[] { (float)(newEntPos.x - centerX), (float)(newEntPos.y - centerY), (float)(newEntPos.z - centerZ) });
            float[] appliedMotion = getQuaternionFormula().applyPositionalRotation(new float[] { (float)motions[0], (float)motions[1], (float)motions[2] });
            float[] appliedRotation = getQuaternionFormula().applyRotationalRotation(new float[] { ent.rotationYaw, ent.rotationPitch, (ent.getEntityWorld()).isRemote ? getRoll(ent) : 0.0F });

            AxisAlignedBB pairTeleportPlane = this.pair.getTeleportPlane(offset);

            double destX = (pairTeleportPlane.maxX + pairTeleportPlane.minX) / 2.0D;
            double destY = (pairTeleportPlane.maxY + pairTeleportPlane.minY) / 2.0D;
            double destZ = (pairTeleportPlane.maxZ + pairTeleportPlane.minZ) / 2.0D;

            EntityTransformationStack ets = new EntityTransformationStack(ent);
            ets.translate(destX - ent.posX + appliedOffset[0], destY - ent.posY - ent.getEyeHeight() + appliedOffset[1], destZ - ent.posZ + appliedOffset[2]);
            ets.rotate(appliedRotation[0], appliedRotation[1], appliedRotation[2]);

            ent.setPosition(ent.posX, ent.posY, ent.posZ);
            double maxWidthHeight = Math.max(ent.width, ent.height);
            EntityHelper.putEntityWithinAABB(ent, this.pair.scanRange.expand(this.pair.getFaceOn().getFrontOffsetX() * -maxWidthHeight, this.pair.getFaceOn().getFrontOffsetY() * -maxWidthHeight, this.pair.getFaceOn().getFrontOffsetZ() * -maxWidthHeight));

            ent.motionX = appliedMotion[0];
            ent.motionY = appliedMotion[1];
            ent.motionZ = appliedMotion[2];


            if (Math.abs(ent.motionX) > 0.99D)
            {
              ent.motionX /= Math.abs(ent.motionX) + 0.001D;
            }
            if (Math.abs(ent.motionY) > 0.99D)
            {
              ent.motionY /= Math.abs(ent.motionY) + 0.001D;
            }
            if (Math.abs(ent.motionZ) > 0.99D)
            {
              ent.motionZ /= Math.abs(ent.motionZ) + 0.001D;
            }
            ent.fallDistance = 0.1F * (float)ent.motionY / -0.1F * (float)ent.motionY / -0.1F;
            ent.setPosition(ent.posX, ent.posY, ent.posZ);


            this.pair.teleportCooldown.put(ent, Integer.valueOf(3));
            this.pair.lastScanEntities.add(ent);
            if (this.pair.isAgainstWall())
            {
              WorldPortals.eventHandler.addMonitoredEntity(ent, this.pair);
            }
            this.teleportCooldown.put(ent, Integer.valueOf(3));
            this.lastScanEntities.remove(ent);


            handleSpecialEntities(ent);

            if ((ent.getEntityWorld()).isRemote) {

              handleClientEntityTeleport(ent, appliedRotation);
            }
            else {

              WorldPortals.channel.sendToAllAround((AbstractPacket)new PacketEntityLocation(ent), new NetworkRegistry.TargetPoint(ent.dimension, ent.posX, ent.posY, ent.posZ, 256.0D));
            } 
          } 
        } 
      } 
    } 
    if (this.world.isRemote)
    {
      handleClient();
    }

    if (isAgainstWall()) {

      this.lastScanEntities.removeAll(entitiesInRange);
      for (Entity ent : this.lastScanEntities) {

        if (!this.teleportCooldown.containsKey(ent))
        {
          WorldPortals.eventHandler.removeMonitoredEntity(ent, this);
        }
      } 

      this.lastScanEntities = entitiesInRange;
    } 
  }


  @SideOnly(Side.CLIENT)
  public float getRoll(Entity ent) {
    if (ent == Minecraft.getMinecraft().getRenderViewEntity())
    {
      return WorldPortals.eventHandlerClient.cameraRoll;
    }
    return 0.0F;
  }


  public boolean canEntityTeleport(Entity ent) {
    return true;
  }


  public void handleSpecialEntities(Entity ent) {
    if (ent instanceof EntityBlock) {

      ((EntityBlock)ent).timeExisting = 2;
    }
    else if (ent instanceof EntityFallingBlock) {

      ((EntityFallingBlock)ent).fallTime = 2;
    }
    else if (ent instanceof EntityFireball) {

      EntityFireball fireball = (EntityFireball)ent;
      float[] appliedAcceleration = getQuaternionFormula().applyPositionalRotation(new float[] { (float)fireball.accelerationX, (float)fireball.accelerationY, (float)fireball.accelerationZ });
      fireball.accelerationX = appliedAcceleration[0];
      fireball.accelerationY = appliedAcceleration[1];
      fireball.accelerationZ = appliedAcceleration[2];
    }
    else if (ent instanceof EntityArrow) {

      ((EntityArrow)ent).inGround = false;
    } 
  }


  @SideOnly(Side.CLIENT)
  public void handleClient() {
    Minecraft mc = Minecraft.getMinecraft();


    EnumFacing faceOn = getFaceOn();
    for (int i = 0; i < 4; i++) {

      for (int j = 0; j < 2; j++) {

        for (Particle particle : mc.effectRenderer.fxLayers[i][j]) {

          Vec3d particlePos = new Vec3d(particle.prevPosX, particle.prevPosY, particle.prevPosZ);
          Vec3d newParticlePos = new Vec3d(particle.posX, particle.posY, particle.posZ);

          float offset = (float)Math.abs((particle.prevPosX - particle.posX) * faceOn.getFrontOffsetX() * 1.5D + (particle.prevPosY - particle.posY) * faceOn.getFrontOffsetY() * 1.5D + (particle.prevPosZ - particle.posZ) * faceOn.getFrontOffsetZ() * 1.5D);
          boolean isRain = (particle instanceof net.minecraft.client.particle.ParticleRain && faceOn == EnumFacing.UP && this.scanRange.contains(particlePos));
          if (isRain || (!this.portalInsides.offset((faceOn.getFrontOffsetX() * offset), (faceOn.getFrontOffsetY() * offset), (faceOn.getFrontOffsetZ() * offset)).intersects(particle.getBoundingBox()) && this.portalInsides.offset((faceOn.getFrontOffsetX() * offset), (faceOn.getFrontOffsetY() * offset), (faceOn.getFrontOffsetZ() * offset)).intersects(particle.getBoundingBox().offset(particle.motionX, particle.motionY, particle.motionZ)))) {

            AxisAlignedBB teleportPlane = getTeleportPlane(offset);

            double centerX = (teleportPlane.maxX + teleportPlane.minX) / 2.0D;
            double centerY = (teleportPlane.maxY + teleportPlane.minY) / 2.0D;
            double centerZ = (teleportPlane.maxZ + teleportPlane.minZ) / 2.0D;

            if (this.pair != null) {

              float[] appliedOffset = getQuaternionFormula().applyPositionalRotation(new float[] { (float)(newParticlePos.x - centerX), (float)(newParticlePos.y - centerY), (float)(newParticlePos.z - centerZ) });
              float[] appliedMotion = getQuaternionFormula().applyPositionalRotation(new float[] { (float)(newParticlePos.x - particlePos.x), (float)(newParticlePos.y - particlePos.y), (float)(newParticlePos.z - particlePos.z) });

              AxisAlignedBB pairTeleportPlane = this.pair.getTeleportPlane(offset);

              double destX = (pairTeleportPlane.maxX + pairTeleportPlane.minX) / 2.0D;
              double destY = (pairTeleportPlane.maxY + pairTeleportPlane.minY) / 2.0D;
              double destZ = (pairTeleportPlane.maxZ + pairTeleportPlane.minZ) / 2.0D;

              double x = destX - particle.posX + appliedOffset[0];
              double y = destY - particle.posY + appliedOffset[1];
              double z = destZ - particle.posZ + appliedOffset[2];
              particle.posX += x;
              particle.posY += y;
              particle.posZ += z;
              particle.prevPosX += x;
              particle.prevPosY += y;
              particle.prevPosZ += z;
              particle.setPosition(particle.posX, particle.posY, particle.posZ);
              particle.motionX = appliedMotion[0];
              particle.motionY = appliedMotion[1];
              particle.motionZ = appliedMotion[2];
              if (isRain) {

                particle.motionX *= 5.0D;
                particle.motionY *= 5.0D;
                particle.motionZ *= 5.0D;
              } 
            } 
          } 
        } 
      } 
    } 
  }


  public void terminate() {
    if (isAgainstWall())
    {
      for (Entity ent : this.lastScanEntities) {

        if (ent.getEntityBoundingBox().intersects(this.portalInsides)) {

          EnumFacing faceOn = getFaceOn();
          EntityHelper.putEntityWithinAABB(ent, this.flatPlane.offset(faceOn.getFrontOffsetX() * 0.5D, faceOn.getFrontOffsetY() * 0.5D, faceOn.getFrontOffsetZ() * 0.5D));
          ent.setPosition(ent.posX, ent.posY, ent.posZ);
        } 
        WorldPortals.eventHandler.removeMonitoredEntity(ent, this);
      } 
    }
    if (hasPair()) {

      this.pair.setPair(null);
      setPair(null);
    } 
  }


  public boolean isValid() {
    return !this.firstUpdate;
  }


  public boolean isFirstUpdate() {
    return this.firstUpdate;
  }


  public void forceFirstUpdate() {
    this.firstUpdate = true;
  }


  public boolean isAgainstWall() {
    return false;
  }


  private AxisAlignedBB createPlaneAround(double size) {
    return createPlaneAround(getPosition(), size);
  }


  private AxisAlignedBB createPlaneAround(Vec3d pos, double size) {
    double halfW = this.width / 2.0D;
    double halfH = this.height / 2.0D;

    AxisAlignedBB plane = new AxisAlignedBB(pos.x - halfW, pos.y - halfH, pos.z - size, pos.x + halfW, pos.y + halfH, pos.z + size);
    EnumFacing faceOn = getFaceOn();
    if (faceOn.getAxis() == EnumFacing.Axis.Y)
    {
      plane = EntityHelper.rotateAABB(EnumFacing.Axis.X, plane, (faceOn == EnumFacing.UP) ? -90.0D : 90.0D, pos.x, pos.y, pos.z);
    }
    plane = EntityHelper.rotateAABB(EnumFacing.Axis.Y, plane, (faceOn.getAxis() == EnumFacing.Axis.X) ? 90.0D : ((faceOn.getAxis() == EnumFacing.Axis.Y && getUpDir().getAxis() == EnumFacing.Axis.X) ? 90.0D : 0.0D), pos.x, pos.y, pos.z).offset((faceOn.getFrontOffsetX() * getPlaneOffset()), (faceOn.getFrontOffsetY() * getPlaneOffset()), (faceOn.getFrontOffsetZ() * getPlaneOffset()));
    return plane;
  }


  public AxisAlignedBB getCollisionRemovalAabbForEntity(Entity ent) {
    double max = Math.max(Math.max(ent.width, ent.height) + Math.sqrt(ent.motionX * ent.motionX + ent.motionY * ent.motionY + ent.motionZ * ent.motionZ), 1.0D);
    EnumFacing faceOn = getFaceOn();
    return this.flatPlane.expand(faceOn.getFrontOffsetX() * -max, faceOn.getFrontOffsetY() * -max, faceOn.getFrontOffsetZ() * -max);
  }


  public AxisAlignedBB getPortalInsides(Entity ent) {
    if (isAgainstWall() && ent instanceof net.minecraft.entity.player.EntityPlayer) {

      EnumFacing faceOn = getFaceOn();
      float offset = Math.min(0.05F, (float)Math.abs((this.flatPlane.minX - ent.posX) * faceOn.getFrontOffsetX() + (this.flatPlane.minY - ent.posY) * faceOn.getFrontOffsetY() + (this.flatPlane.minZ - ent.posZ) * faceOn.getFrontOffsetZ()));
      return this.portalInsides.offset((faceOn.getFrontOffsetX() * offset), (faceOn.getFrontOffsetY() * offset), (faceOn.getFrontOffsetZ() * offset));
    } 
    return this.portalInsides;
  }


  public AxisAlignedBB getPlane() {
    return this.plane;
  }


  private void setupAABBs() {
    EnumFacing faceOn = getFaceOn();
    this.plane = createPlaneAround(0.0125D);
    this.flatPlane = createPlaneAround(0.0D);
    this.scanRange = this.flatPlane.expand((faceOn.getFrontOffsetX() * getScanDistance()), (faceOn.getFrontOffsetY() * getScanDistance()), (faceOn.getFrontOffsetZ() * getScanDistance()));
    this.portalInsides = this.flatPlane.expand(faceOn.getFrontOffsetX() * -100.0D, faceOn.getFrontOffsetY() * -100.0D, faceOn.getFrontOffsetZ() * -100.0D);
  }


  public AxisAlignedBB getFlatPlane() {
    return this.flatPlane;
  }


  public AxisAlignedBB getTeleportPlane(float offset) {
    if (offset != 0.0F) {

      EnumFacing faceOn = getFaceOn();
      return this.flatPlane.offset((faceOn.getFrontOffsetX() * offset), (faceOn.getFrontOffsetY() * offset), (faceOn.getFrontOffsetZ() * offset));
    } 
    return this.flatPlane;
  }


  public boolean getCullRender() {
    return !this.renderAll;
  }


  public void setCullRender(boolean flag) {
    this.renderAll = !flag;
  }


  public boolean canTeleportEntities() {
    return true;
  }


  public HashSet<AxisAlignedBB> getCollisionBoundaries() {
    if (this.collisions == null) {

      this.collisions = new HashSet<>(4);

      if (canCollideWithBorders()) {

        double size = 0.0125D;
        AxisAlignedBB plane = this.flatPlane;

        if (plane.maxX - plane.minX > size * 3.0D) {

          this.collisions.add(new AxisAlignedBB(plane.maxX, plane.minY, plane.minZ, plane.maxX + size, plane.maxY, plane.maxZ));
          this.collisions.add(new AxisAlignedBB(plane.minX - size, plane.minY, plane.minZ, plane.minX, plane.maxY, plane.maxZ));
        } 
        if (plane.maxY - plane.minY > size * 3.0D) {

          this.collisions.add(new AxisAlignedBB(plane.minX, plane.maxY, plane.minZ, plane.maxX, plane.maxY + size, plane.maxZ));
          this.collisions.add(new AxisAlignedBB(plane.minX, plane.minY - size, plane.minZ, plane.maxX, plane.minY, plane.maxZ));
        } 
        if (plane.maxZ - plane.minZ > size * 3.0D) {

          this.collisions.add(new AxisAlignedBB(plane.minX, plane.minY, plane.maxZ, plane.maxX, plane.maxY, plane.maxZ + size));
          this.collisions.add(new AxisAlignedBB(plane.minX, plane.minY, plane.minZ - size, plane.maxX, plane.maxY, plane.minZ));
        } 
      } 
    } 
    return this.collisions;
  }


  public boolean hasPair() {
    return (this.pair != null && this.pair.position.y > 0.0D);
  }


  public void setPair(WorldPortal portal) {
    if (this.pair != portal) {

      releasePairViewFrustum(this.pair);
      this.pair = portal;
      if (this.pair != null)
      {
        this.quaternionFormula = QuaternionFormula.createFromPlanes(getFaceOn(), getUpDir(), this.pair.getFaceOn(), this.pair.getUpDir());
      }
    } 
  }

  private void releasePairViewFrustum(WorldPortal portal) {
    if (portal != null && this.world != null && this.world.isRemote && WorldPortals.eventHandlerClient != null && WorldPortals.eventHandlerClient.renderGlobalProxy != null)
    {
      WorldPortals.eventHandlerClient.renderGlobalProxy.releaseViewFrustum(portal);
    }
  }


  public WorldPortal getPair() {
    return this.pair;
  }


  public void setPosition(Vec3d v) {
    this.position = v;
    this.posBlock = new BlockPos(v);
    setupAABBs();
  }


  public Vec3d getPosition() {
    return this.position;
  }


  public QuaternionFormula getQuaternionFormula() {
    return (this.pair != null) ? this.quaternionFormula : QuaternionFormula.NO_ROTATION;
  }


  public NBTTagCompound write(NBTTagCompound tag) {
    return writePair(writeSelf(tag));
  }


  public NBTTagCompound writeSelf(NBTTagCompound tag) {
    tag.setFloat("width", this.width);
    tag.setFloat("height", this.height);

    tag.setInteger("faceOn", this.faceOn.getIndex());
    tag.setInteger("up", this.upDir.getIndex());

    tag.setDouble("posX", this.position.x);
    tag.setDouble("posY", this.position.y);
    tag.setDouble("posZ", this.position.z);

    tag.setInteger("time", this.time);

    return tag;
  }


  public NBTTagCompound writePair(NBTTagCompound tag) {
    if (hasPair())
    {
      tag.setTag("pair", (NBTBase)this.pair.writeSelf(new NBTTagCompound()));
    }
    return tag;
  }


  public void read(NBTTagCompound tag) {
    readSelf(tag);
    readPair(tag);
  }


  public void readSelf(NBTTagCompound tag) {
    setSize(tag.getFloat("width"), tag.getFloat("height"));
    setFace(EnumFacing.getFront(tag.getInteger("faceOn")), EnumFacing.getFront(tag.getInteger("up")));
    setPosition(new Vec3d(tag.getDouble("posX"), tag.getDouble("posY"), tag.getDouble("posZ")));

    this.time = tag.getInteger("time");

    this.firstUpdate = true;
  }


  public void readPair(NBTTagCompound tag) {
    if (tag.hasKey("pair"))
    {
      setPair(createFakeInstance(tag.getCompoundTag("pair")));
    }
  }


  public abstract <T extends WorldPortal> T createFakeInstance(NBTTagCompound paramNBTTagCompound);

  @SideOnly(Side.CLIENT)
  public void handleClientEntityTeleport(Entity ent, float[] rotations) {
    if (ent == (Minecraft.getMinecraft()).player) {

      WorldPortals.eventHandlerClient.prevCameraRoll = WorldPortals.eventHandlerClient.cameraRoll = rotations[2];
      WorldPortals.channel.sendToServer((AbstractPacket)new PacketEntityLocation(ent));
    } 
  }


  @SideOnly(Side.CLIENT)
  public boolean shouldRenderFront(Entity viewer, float partialTicks) {
    Vec3d position = RendererHelper.getCameraPosition(viewer, partialTicks, WorldPortalRenderer.getActiveThirdPersonDistance(viewer, partialTicks));
    return (!getCullRender() || (this.faceOn.getFrontOffsetX() < 0 && position.x < this.flatPlane.minX) || (this.faceOn.getFrontOffsetX() > 0 && position.x > this.flatPlane.minX) || (this.faceOn
      .getFrontOffsetY() < 0 && position.y < this.flatPlane.minY) || (this.faceOn.getFrontOffsetY() > 0 && position.y > this.flatPlane.minY) || (this.faceOn
      .getFrontOffsetZ() < 0 && position.z < this.flatPlane.minZ) || (this.faceOn.getFrontOffsetZ() > 0 && position.z > this.flatPlane.minZ));
  }


  @SideOnly(Side.CLIENT)
  public int getRenderDistanceChunks() {
    return (iChunUtil.config.renderDistanceChunks == 0) ? (Minecraft.getMinecraft()).gameSettings.renderDistanceChunks : iChunUtil.config.renderDistanceChunks;
  }
}
