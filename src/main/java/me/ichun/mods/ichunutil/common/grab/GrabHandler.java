package me.ichun.mods.ichunutil.common.grab;

import java.util.ArrayList;
import java.util.EnumMap;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.entity.EntityBlock;
import me.ichun.mods.ichunutil.common.grab.handlers.GrabbedEntityBlockHandler;
import me.ichun.mods.ichunutil.common.grab.handlers.GrabbedFallingBlockHandler;
import me.ichun.mods.ichunutil.common.grab.handlers.GrabbedFireballHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.RandomStringUtils;


public class GrabHandler
{
  public String identifier;
  public EntityLivingBase grabber;
  public Entity grabbed;
  public int grabberId;
  public int grabbedId;
  public float grabDistance;
  public float yawTweak;
  public float pitchTweak;
  public boolean forceTerminate;
  public boolean terminated;
  public int time;
  protected Vec3d lastGrabMotion = new Vec3d(0.0D, 0.0D, 0.0D);
  protected Vec3d lastGrabFocus;
  protected Vec3d lastGrabFocusMotion = new Vec3d(0.0D, 0.0D, 0.0D);

  public GrabHandler(EntityLivingBase grabber, Entity grabbed, float distance) {
    this.identifier = RandomStringUtils.randomAscii(20);
    this.grabber = grabber;
    this.grabbed = grabbed;
    this.grabberId = grabber.getEntityId();
    this.grabbedId = grabbed.getEntityId();
    this.grabDistance = distance;
  }


  public GrabHandler(String identifier, int grabberId, int grabbedId, float dist) {
    this.identifier = identifier;
    this.grabberId = grabberId;
    this.grabbedId = grabbedId;
    this.grabDistance = dist;
  }


  public void update() {
    this.time++;

    Vec3d grabPos = getGrabPosition();
    this.lastGrabFocusMotion = this.lastGrabFocus == null ? new Vec3d(0.0D, 0.0D, 0.0D) : grabPos.subtract(this.lastGrabFocus);
    this.lastGrabFocus = grabPos;

    float distTolerance = grabToleranceTillTeleport();
    if (distTolerance > 0.0F && this.grabbed.getDistance(grabPos.x, grabPos.y, grabPos.z) > distTolerance) {

      this.grabbed.lastTickPosX = this.grabbed.prevPosX = this.grabbed.posX = this.grabber.posX;
      this.grabbed.lastTickPosY = this.grabbed.prevPosY = this.grabbed.posY = this.grabber.posY;
      this.grabbed.lastTickPosZ = this.grabbed.prevPosZ = this.grabbed.posZ = this.grabber.posZ;
      this.grabbed.setLocationAndAngles(this.grabbed.posX, this.grabbed.posY, this.grabbed.posZ, this.grabbed.rotationYaw, this.grabbed.rotationPitch);

      EntityHelper.setVelocity(this.grabbed, grabPos.x - this.grabbed.posX, grabPos.y - ((this.grabbed.getEntityBoundingBox()).minY + (this.grabbed.getEntityBoundingBox()).maxY) / 2.0D, grabPos.z - this.grabbed.posZ);
      this.grabbed.move(MoverType.SELF, this.grabbed.motionX, this.grabbed.motionY, this.grabbed.motionZ);
      this.grabbed.setLocationAndAngles(this.grabbed.posX, this.grabbed.posY, this.grabbed.posZ, this.grabbed.rotationYaw, this.grabbed.rotationPitch);
    } 
    Vec3d requestedMotion = getMotionToGrabPosition(grabPos);
    this.lastGrabMotion = requestedMotion;
    double motionX = requestedMotion.x;
    double motionY = requestedMotion.y;
    double motionZ = requestedMotion.z;
    double immediateMoveFactor = immediateGrabMoveFactor();
    if (immediateMoveFactor > 0.0D) {

      if (immediateMoveFactor > 1.0D)
      {
        immediateMoveFactor = 1.0D;
      }
      this.grabbed.move(MoverType.SELF, motionX * immediateMoveFactor, motionY * immediateMoveFactor, motionZ * immediateMoveFactor);

      Vec3d residualMotion = getMotionToGrabPosition(grabPos);
      motionX = residualMotion.x;
      motionY = residualMotion.y;
      motionZ = residualMotion.z;
    }
    EntityHelper.setVelocity(this.grabbed, motionX, motionY, motionZ);
    if (!(this.grabbed instanceof EntityBlock))
    {
      this.grabbed.velocityChanged = true;
    }
    this.grabbed.fallDistance = -((float)(this.grabbed.motionY * this.grabbed.motionY));
    this.grabbed.onGround = false;
    this.grabbed.isAirBorne = true;
    this.grabbed.timeUntilPortal = 5;
    for (GrabbedEntityHandler handler : entityHandlers) {

      if (handler.eligible(this.grabbed))
      {
        handler.handle(this);
      }
    } 
  }


  protected Vec3d getGrabPosition() {
    Vec3d pos = EntityHelper.getEntityPositionEyes((Entity)this.grabber, 1.0F);
    this.grabber.rotationYawHead += this.yawTweak;
    this.grabber.rotationPitch += this.pitchTweak;
    Vec3d look = this.grabber.getLookVec();
    this.grabber.rotationYawHead -= this.yawTweak;
    this.grabber.rotationPitch -= this.pitchTweak;
    return new Vec3d(pos.x + look.x * this.grabDistance, pos.y + look.y * this.grabDistance, pos.z + look.z * this.grabDistance);
  }


  protected Vec3d getMotionToGrabPosition(Vec3d grabPos) {
    return new Vec3d(grabPos.x - this.grabbed.posX, grabPos.y - ((this.grabbed.getEntityBoundingBox()).minY + (this.grabbed.getEntityBoundingBox()).maxY) / 2.0D, grabPos.z - this.grabbed.posZ);
  }


  public void transfer(GrabHandler transfer) {
    transfer.grabDistance = this.grabDistance;
  }


  protected double immediateGrabMoveFactor() {
    return 0.0D;
  }


  public float grabToleranceTillTeleport() {
    return 5.0F;
  }


  public boolean shouldTerminate() {
    return (this.forceTerminate || (this.grabber != null && this.grabbed != null && (this.grabbed.isDead || !this.grabber.isEntityAlive() || this.grabbed == this.grabber.getRidingEntity() || this.grabbed.dimension != this.grabber.dimension || this.grabbed.getDistance((Entity)this.grabber) > this.grabDistance + grabToleranceTillTeleport() * 1.25D)));
  }


  public boolean canSendAcrossDimensions() {
    return true;
  }


  public void terminate() {
    this.terminated = true;
  }


  @SideOnly(Side.CLIENT)
  public void getIDs() {
    WorldClient client = (Minecraft.getMinecraft()).world;
    if (this.grabber == null)
    {
      if (this.grabberId == -1) {

        this.grabber = (EntityLivingBase)(Minecraft.getMinecraft()).player;
      }
      else {

        Entity ent = client.getEntityByID(this.grabberId);
        if (ent instanceof EntityLivingBase)
        {
          this.grabber = (EntityLivingBase)ent;
        }
      } 
    }
    if (this.grabbed == null)
    {
      this.grabbed = client.getEntityByID(this.grabbedId);
    }
  }


  public static EnumMap<Side, ArrayList<GrabHandler>> grabbedEntities = new EnumMap<Side, ArrayList<GrabHandler>>(Side.class)
    {

    };


  public static ArrayList<Integer> dimensionalEntities = new ArrayList<>();

  private static ArrayList<GrabbedEntityHandler> entityHandlers = new ArrayList<GrabbedEntityHandler>();

  static {
    grabbedEntities.put(Side.CLIENT, new ArrayList<GrabHandler>());
    grabbedEntities.put(Side.SERVER, new ArrayList<GrabHandler>());
    registerEntityHandler(new GrabbedEntityBlockHandler());
    registerEntityHandler(new GrabbedFallingBlockHandler());
    registerEntityHandler(new GrabbedFireballHandler());
  }


  public static void tick(Side side) {
    ArrayList<GrabHandler> ents = grabbedEntities.get(side);
    for (int i = ents.size() - 1; i >= 0; i--) {

      GrabHandler handler = ents.get(i);
      if (handler.grabber != null && handler.grabbed != null) {

        if (handler.shouldTerminate())
        {
          handler.terminate();
          ents.remove(i);
        }
        else
        {
          handler.update();
        }

      } else {

        handler.getIDs();
      } 
    } 
  }


  public static void grab(GrabHandler base, Side side) {
    ArrayList<GrabHandler> ents = grabbedEntities.get(side);
    ents.add(base);
  }


  public static GrabHandler release(EntityLivingBase grabber, Side side, Class<? extends GrabHandler> clz) {
    ArrayList<GrabHandler> ents = grabbedEntities.get(side);
    for (int i = ents.size() - 1; i >= 0; i--) {

      GrabHandler handler = ents.get(i);
      if (handler.grabber == grabber && (clz == null || clz.isInstance(handler))) {

        handler.terminate();
        ents.remove(i);
        return handler;
      } 
    } 
    return null;
  }


  public static ArrayList<GrabHandler> getHandlers(EntityLivingBase grabber, Side side) {
    ArrayList<GrabHandler> handlers = new ArrayList<>();

    ArrayList<GrabHandler> ents = grabbedEntities.get(side);
    for (int i = ents.size() - 1; i >= 0; i--) {

      GrabHandler handler = ents.get(i);
      if (handler.grabber == grabber)
      {
        handlers.add(handler);
      }
    } 
    return handlers;
  }


  public static boolean hasHandlerType(EntityLivingBase grabber, Side side, Class<? extends GrabHandler> clz) {
    return (getFirstHandler(grabber, side, clz) != null);
  }


  public static GrabHandler getFirstHandler(EntityLivingBase grabber, Side side, Class<? extends GrabHandler> clz) {
    for (GrabHandler handler : getHandlers(grabber, side)) {

      if (clz == null || clz.isInstance(handler))
      {
        return handler;
      }
    } 
    return null;
  }


  public static boolean isGrabbed(Entity grabbed, Side side) {
    ArrayList<GrabHandler> ents = grabbedEntities.get(side);
    for (int i = ents.size() - 1; i >= 0; i--) {

      GrabHandler handler = ents.get(i);
      if (handler.grabbed == grabbed)
      {
        return true;
      }
    } 
    return false;
  }
  public static void registerEntityHandler(GrabbedEntityHandler handler) {
    entityHandlers.add(handler);
  }

  public static interface GrabbedEntityHandler {
    boolean eligible(Entity param1Entity);

    void handle(GrabHandler param1GrabHandler);
  }
}
