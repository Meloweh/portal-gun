package me.ichun.mods.portalgun.common.portal.world;

import java.util.HashSet;
import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
import me.ichun.mods.portalgun.client.sound.PortalAmbienceSound;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.block.BlockPortal;
import me.ichun.mods.portalgun.common.core.SoundIndex;
import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.INBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;


public class PortalPlacement
  extends WorldPortal
{
  private PortalInfo portal;
  public BlockPos[] portalSpots;
  public HashSet<BlockPos> compensatedSpots;
  public int pairTime;
  public boolean setup;
  public boolean destroyed;
  public boolean playedAmbience;
  public boolean playerIsIn;

  public PortalPlacement(World world) {
    super(world);
    this.portal = (new PortalInfo()).setInfo("Unknown", "Unknown", false);
    this.portalSpots = new BlockPos[0];
    this.compensatedSpots = new HashSet<>();
  }


  public PortalPlacement(World world, Vec3d position, EnumFacing faceOn, EnumFacing upDir, float width, float height, PortalInfo info, BlockPos[] portalSpots) {
    super(world, position, faceOn, upDir, width, height);
    this.portal = info;
    this.portalSpots = portalSpots;
    this.compensatedSpots = new HashSet<>();
  }


  public PortalInfo getPortal() {
    return this.portal;
  }


  public void setPortal(PortalInfo info) {
    this.portal = info;
  }


  public float getPlaneOffset() {
    return -0.5F;
  }


  public boolean canCollideWithBorders() {
    return true;
  }


  public String owner() {
    return "PortalGun";
  }


  public void setWorld(World world) {
    this.world = world;
  }


  public boolean onLoad() {
    if (this.portal == null || this.portal.uuid.equals("Unknown") || this.portalSpots.length == 0)
    {
      return false;
    }
    return true;
  }


  public void setPortalPair(PortalInfo info) {
    this.pairTime = 0;
    this.portal.setPair(info);
    if (this.portal.getPair() != null) {

      this.portal.getPair().setPair(this.portal);

      PortalPlacement pp = this.portal.getPair().getPortalPlacement(this.world);
      if (pp != null)
      {
        setPair(pp);
        pp.setPair(this);
      }

    }
    else {

      setPair(null);
    } 
  }


  public boolean tick() {
    if (!this.setup || this.destroyed)
    {
      return true;
    }
    if (isFirstUpdate()) {

      for (BlockPos pos : this.portalSpots) {

        if (!pos.equals(this.portal.getPos())) {

          boolean flag = false;
          for (BlockPos compensated : this.compensatedSpots) {

            if (compensated.equals(pos)) {


              flag = true;
              break;
            } 
          } 
          if (!flag) {


            TileEntity te = this.world.getTileEntity(pos);
            if (te != null)
            {
              te.setWorld(this.world);
            }
            if (!(te instanceof TilePortalBase) || !((TilePortalBase)te).addPortal(this))
            {
              return false; } 
          } 
        } 
      } 
      if (this.world.isRemote) {

        firstUpdateClient();
        resolveClientPortalPair();

      } else {

        setPortalPair(PortalGun.eventHandlerServer.getWorldSaveData(this.world.dimension.getType().getId()).findPair(this.portal));
      } 
    } 
    if (this.world.isRemote && !hasPair())
    {
      resolveClientPortalPair();
    }
    if (this.time == 0)
    {
      this.world.playSound(null, (getPosition()).x, (getPosition()).y, (getPosition()).z, this.portal.isTypeA ? SoundIndex.p_portal_open_blue : SoundIndex.p_portal_open_red, SoundCategory.BLOCKS, 0.4F, 1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.1F);
    }
    updateWorldPortal();
    if (hasPair())
    {
      this.pairTime++;
    }
    for (BlockPos pos : this.compensatedSpots) {

      BlockPos backingPos = pos.offset(getFaceOn(), -1);
      if (this.world.getBlockState(backingPos).getCollisionShape(this.world, backingPos).isEmpty() || this.world.getBlockState(pos).getMaterial().isLiquid() || !this.world.getBlockState(pos).getCollisionShape(this.world, pos).isEmpty())
      {
        remove(BlockPos.ORIGIN);
      }
    } 
    return true;
  }

  private void resolveClientPortalPair() {
    if (this.portal.getPair() != null)
    {
      PortalPlacement pp = this.portal.getPair().getPortalPlacement(this.world);
      if (pp != null)
      {
        setPortalPair(pp.getPortal());
      }
    }
  }


  public boolean canEntityTeleport(Entity ent) {
    return !(ent instanceof me.ichun.mods.portalgun.common.entity.EntityPortalProjectile);
  }


  @SideOnly(Side.CLIENT)
  public void firstUpdateClient() {
    if (!this.playedAmbience) {

      this.playedAmbience = true;
      Minecraft.getInstance().getSoundHandler().play((ISound)new PortalAmbienceSound(SoundIndex.p_wpn_portal_ambient_lp, SoundCategory.BLOCKS, 0.003F, 1.0F, this));
    } 
  }


  @SideOnly(Side.CLIENT)
  public void handleClient() {
    super.handleClient();
    EntityPlayerSP entityPlayerSP = (Minecraft.getInstance()).player;
    float offset = Math.min(0.325F, (float)Math.abs(((getFlatPlane()).minX - ((EntityPlayer)entityPlayerSP).posX) * getFaceOn().getXOffset() + ((getFlatPlane()).minY - ((EntityPlayer)entityPlayerSP).posY) * getFaceOn().getYOffset() + ((getFlatPlane()).minZ - ((EntityPlayer)entityPlayerSP).posZ) * getFaceOn().getZOffset()));
    boolean playerIn = this.portalInsides.offset((getFaceOn().getXOffset() * offset), (getFaceOn().getYOffset() * offset), (getFaceOn().getZOffset() * offset)).intersects(entityPlayerSP.getBoundingBox());
    if (playerIn != this.playerIsIn) {

      this.playerIsIn = playerIn;
      double motion = Math.sqrt(((EntityPlayer)entityPlayerSP).motionX * ((EntityPlayer)entityPlayerSP).motionX + ((EntityPlayer)entityPlayerSP).motionY * ((EntityPlayer)entityPlayerSP).motionY + ((EntityPlayer)entityPlayerSP).motionZ * ((EntityPlayer)entityPlayerSP).motionZ) * 0.1D;
      if (this.playerIsIn) {

        EntityHelper.playSoundAtEntity((Entity)entityPlayerSP, SoundIndex.p_portal_enter, entityPlayerSP.getSoundCategory(), 0.01F, 1.0F + ((entityPlayerSP.getEntityWorld()).rand.nextFloat() - (entityPlayerSP.getEntityWorld()).rand.nextFloat()) * 0.1F + (float)motion);
      }
      else {

        EntityHelper.playSoundAtEntity((Entity)entityPlayerSP, SoundIndex.p_portal_exit, entityPlayerSP.getSoundCategory(), 0.01F, 1.0F + ((entityPlayerSP.getEntityWorld()).rand.nextFloat() - (entityPlayerSP.getEntityWorld()).rand.nextFloat()) * 0.1F + (float)motion);
      } 
    } 
  }


  @SideOnly(Side.CLIENT)
  public void handleClientEntityTeleport(Entity ent, float[] rotations) {
    if (ent == (Minecraft.getInstance()).player) {

      PortalPlacement pp = this.portal.getPair().getPortalPlacement(this.world);
      if (pp != null)
      {
        pp.playerIsIn = true;
      }
      this.playerIsIn = false;
    } 
    super.handleClientEntityTeleport(ent, rotations);
  }


  public boolean create() {
    for (BlockPos pos : this.portalSpots) {

      if (this.world.getBlockState(pos).getBlock() == PortalGun.blockPortal) {

        TileEntity te = this.world.getTileEntity(pos);
        if (te instanceof TilePortalBase) {

          TilePortalBase portalBase = (TilePortalBase)te;
          if (portalBase.portals.get(getFaceOn()) != this)
          {
            portalBase.removePortal((PortalPlacement)portalBase.portals.get(getFaceOn()));
          }
        } 
      } 
    } 
    this.compensatedSpots.clear();
    for (BlockPos pos : this.portalSpots) {

      if (this.world.getBlockState(pos).getBlock() != PortalGun.blockPortal)
      {
        if (this.world.getBlockState(pos).getMaterial().isReplaceable()) {

          this.world.setBlockState(pos, ((BlockPortal)PortalGun.blockPortal).getStateFromMeta(pos.equals(this.portalSpots[0]) ? 1 : 0), 2);
        } else {
          if (pos.equals(this.portalSpots[0]))
          {
            return false;
          }


          this.compensatedSpots.add(pos);
        } 
      }
      TileEntity te = this.world.getTileEntity(pos);
      if (pos.equals(this.portalSpots[0]) && !(te instanceof TilePortalMaster)) {

        TilePortalMaster master = new TilePortalMaster();
        this.world.setTileEntity(pos, (TileEntity)master);
        te = master;
      }
      if (te instanceof TilePortalBase) {

        ((TilePortalBase)te).addPortal(this);
      }
      else if (!this.compensatedSpots.contains(pos)) {

        this.setup = true;
        remove(BlockPos.ORIGIN);
        return false;
      } 
    } 
    for (BlockPos pos : this.portalSpots)
    {
      this.world.notifyNeighbors(pos, PortalGun.blockPortal);
    }

    PortalGun.eventHandlerServer.updatePortalInfo(this.world, this.portal, false);
    this.setup = true;
    return true;
  }


  public void addCompensationIfRequired(BlockPos pos) {
    BlockPos backingPos = pos.offset(getFaceOn(), -1);
    if (!(this.world.getTileEntity(pos) instanceof TilePortalBase) && !this.compensatedSpots.contains(pos) && !this.world.getBlockState(backingPos).getCollisionShape(this.world, backingPos).isEmpty() && !this.world.getBlockState(pos).getMaterial().isLiquid() && this.world.getBlockState(pos).getCollisionShape(this.world, pos).isEmpty())
    {
      this.compensatedSpots.add(pos);
    }
  }


  public void remove(BlockPos callPos) {
    if (this.setup && !this.destroyed) {

      this.destroyed = true;
      if (this.portalSpots != null)
      {
        for (BlockPos pos : this.portalSpots) {

          if (!pos.equals(callPos)) {


            TileEntity te = this.world.getTileEntity(pos);
            if (te instanceof TilePortalBase)
            {
              ((TilePortalBase)te).removePortal(this); } 
          } 
        } 
      }
      terminate();
      this.world.playSound(null, (getPosition()).x, (getPosition()).y, (getPosition()).z, SoundIndex.p_portal_fizzle, SoundCategory.BLOCKS, 0.4F, 1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.1F);
      PortalGun.eventHandlerServer.updatePortalInfo(this.world, this.portal, true);
    } 
  }


  public boolean isAgainstWall() {
    return true;
  }


  public boolean isValid() {
    if (this.setup && !this.destroyed) {

      boolean valid = (this.portalSpots != null);
      if (valid)
      {
        for (BlockPos pos : this.portalSpots) {

          BlockPos backingPos = pos.offset(getFaceOn(), -1);
          if (this.world.getBlockState(backingPos).getCollisionShape(this.world, backingPos).isEmpty()) {

            valid = false;
            break;
          } 
          TileEntity te = this.world.getTileEntity(pos);
          if ((!(te instanceof TilePortalBase) || ((TilePortalBase)te).portals.get(getFaceOn()) != this) && !this.compensatedSpots.contains(pos)) {

            valid = false;
            break;
          } 
        } 
      }
      return (valid && super.isValid());
    } 
    return true;
  }


  public PortalPlacement createFakeInstance(NBTTagCompound tag) {
    PortalPlacement portal = new PortalPlacement(this.world);
    portal.readFromNBT(tag, true);
    return portal;
  }


  public NBTTagCompound writeToNBT(NBTTagCompound tag) {
    write(tag);

    tag.setTag("portal", (INBTBase)this.portal.writeToNBT(new NBTTagCompound()));
    if (hasPair()) {

      tag.setBoolean("hasPair", true);
      tag.setTag("infoPair", (INBTBase)this.portal.getPair().writeToNBT(new NBTTagCompound()));
    } 

    tag.setInt("portalSpotsSize", this.portalSpots.length); int i;
    for (i = 0; i < this.portalSpots.length; i++) {

      tag.setInt("portalSpot_" + i + "_X", this.portalSpots[i].getX());
      tag.setInt("portalSpot_" + i + "_Y", this.portalSpots[i].getY());
      tag.setInt("portalSpot_" + i + "_Z", this.portalSpots[i].getZ());
    } 

    tag.setInt("compensatedSpotsSize", this.compensatedSpots.size());
    i = 0;
    for (BlockPos com : this.compensatedSpots) {

      tag.setInt("compensatedSpot_" + i + "_X", com.getX());
      tag.setInt("compensatedSpot_" + i + "_Y", com.getY());
      tag.setInt("compensatedSpot_" + i + "_Z", com.getZ());
      i++;
    } 

    tag.setBoolean("setup", this.setup);
    tag.setBoolean("destroyed", this.destroyed);

    return tag;
  }


  public PortalPlacement readFromNBT(NBTTagCompound tag, boolean fake) {
    if (fake) {

      readSelf(tag);
    }
    else {

      // Real tile packets carry PortalInfo pair data below. Avoid installing
      // a temporary fake WorldPortal pair that can allocate a one-frame frustum.
      readSelf(tag);
      setPair(null);
    } 

    this.portal = (new PortalInfo()).readFromNBT(tag.getCompound("portal"));
    if (tag.getBoolean("hasPair")) {

      this.portal.setPair((new PortalInfo()).readFromNBT(tag.getCompound("infoPair")));
    }
    else {

      this.portal.setPair(null);
    } 

    this.portalSpots = new BlockPos[tag.getInt("portalSpotsSize")];
    for (int i = 0; i < this.portalSpots.length; i++)
    {
      this.portalSpots[i] = new BlockPos(tag.getInt("portalSpot_" + i + "_X"), tag.getInt("portalSpot_" + i + "_Y"), tag.getInt("portalSpot_" + i + "_Z"));
    }

    this.compensatedSpots = new HashSet<>();
    int compensatedLength = tag.getInt("compensatedSpotsSize");
    for (int j = 0; j < compensatedLength; j++)
    {
      this.compensatedSpots.add(new BlockPos(tag.getInt("compensatedSpot_" + j + "_X"), tag.getInt("compensatedSpot_" + j + "_Y"), tag.getInt("compensatedSpot_" + j + "_Z")));
    }

    this.setup = tag.getBoolean("setup");
    this.destroyed = tag.getBoolean("destroyed");
    return this;
  }


  public boolean equals(Object o) {
    if (o instanceof PortalPlacement) {

      PortalPlacement portal = (PortalPlacement)o;
      return (this.portalSpots.length == portal.portalSpots.length && this.portalSpots.length > 0 && this.portalSpots[0].equals(portal.portalSpots[0]) && this.portal.equals(portal.portal) && getWidth() == portal.getWidth() && getHeight() == portal.getHeight() && getFaceOn() == portal.getFaceOn());
    } 
    return false;
  }


  @SideOnly(Side.CLIENT)
  public void drawPlane(float partialTick) {
    GlStateManager.pushMatrix();
    float sizeProg = MathHelper.clamp(((this.time - 1) + partialTick) / 5.0F, 0.0F, 1.0F);

    float scaleX = 0.5F * getWidth() * 0.95F * sizeProg;
    float scaleY = 0.5F * getHeight() * 0.95F * sizeProg;
    float scaleZ = 0.475F;
    double pushback = -0.491D;

    int horiOrient = ((getFaceOn().getAxis() == EnumFacing.Axis.Y) ? getUpDir() : getFaceOn()).getOpposite().getHorizontalIndex();
    GlStateManager.rotatef(((getFaceOn().getIndex() > 0) ? 180.0F : 0.0F) + -horiOrient * 90.0F, 0.0F, 1.0F, 0.0F);
    if (getFaceOn().getAxis() == EnumFacing.Axis.Y)
    {
      GlStateManager.rotatef((getFaceOn() == EnumFacing.UP) ? -90.0F : 90.0F, 1.0F, 0.0F, 0.0F);
    }
    GlStateManager.translated(0.0D, 0.0D, pushback);
    GlStateManager.scaled(scaleX, scaleY, scaleZ);

    GL11.glBegin(6);
    GL11.glVertex3f(0.0F, 0.0F, 0.0F);
    double divisions = 50.0D;
    for (int i = 0; i <= divisions; i++) {

      double angle = 6.283185307179586D * i / divisions;
      GL11.glVertex3f((float)Math.cos(angle), (float)Math.sin(angle), 0.0F);
    } 
    GL11.glEnd();
    GlStateManager.popMatrix();
  }
}
