package me.ichun.mods.portalgun.common.portal.info;

import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;


public class PortalInfo
{
  public static final BlockPos MOON_POS = new BlockPos(0, -2, 0);

  public String uuid;
  public String channelName;
  public boolean isTypeA;
  public int colour = 16777215;
  private BlockPos pos = new BlockPos(-1, -1, -1);

  private PortalInfo pair;

  public PortalInfo setInfo(String uuid, String channelName, boolean isTypeA) {
    this.uuid = uuid;
    this.channelName = channelName;
    this.isTypeA = isTypeA;
    return this;
  }


  public PortalInfo setColour(int i) {
    this.colour = i;
    return this;
  }


  public PortalInfo setPos(int x, int y, int z) {
    this.pos = new BlockPos(x, y, z);
    return this;
  }


  public PortalInfo setPos(BlockPos pos) {
    this.pos = new BlockPos((Vec3i)pos);
    return this;
  }


  public BlockPos getPos() {
    return this.pos;
  }


  public PortalInfo setMoonPortal() {
    this.pos = MOON_POS;
    return this;
  }


  public boolean isMoonPortal() {
    return this.pos.equals(MOON_POS);
  }


  public void setPair(PortalInfo pair) {
    this.pair = pair;
  }


  public PortalInfo getPair() {
    return this.pair;
  }


  public TilePortalMaster getTileEntity(World world) {
    if (this.pos.getY() >= 0) {

      TileEntity te = world.getTileEntity(this.pos);
      if (te instanceof TilePortalMaster)
      {
        return (TilePortalMaster)te;
      }
    } 
    return null;
  }


  public PortalPlacement getPortalPlacement(World world) {
    if (this.pos.getY() >= 0) {

      TileEntity te = world.getTileEntity(this.pos);
      if (te instanceof TilePortalBase) {

        PortalPlacement pp = ((TilePortalBase)te).getPortalPlacementFromInfo(this);
        if (pp != null && pp.world == null)
        {
          pp.setWorld(world);
        }
        return pp;
      } 
    } 
    return null;
  }


  public PortalInfo readFromNBT(NBTTagCompound tag) {
    this.uuid = tag.getString("uuid");
    this.channelName = tag.getString("channelName");
    this.isTypeA = tag.getBoolean("isTypeA");
    this.colour = tag.getInteger("colour");
    setPos(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));

    return this;
  }


  public NBTTagCompound writeToNBT(NBTTagCompound tag) {
    tag.setString("uuid", this.uuid);
    tag.setString("channelName", this.channelName);
    tag.setBoolean("isTypeA", this.isTypeA);
    tag.setInteger("colour", this.colour);

    tag.setInteger("x", this.pos.getX());
    tag.setInteger("y", this.pos.getY());
    tag.setInteger("z", this.pos.getZ());

    return tag;
  }


  public boolean isPair(PortalInfo info) {
    return (info.uuid.equals(this.uuid) && info.channelName.equals(this.channelName) && info.isTypeA != this.isTypeA);
  }


  public boolean isSameType(PortalInfo info) {
    return (info.uuid.equals(this.uuid) && info.channelName.equals(this.channelName) && info.isTypeA == this.isTypeA);
  }


  public boolean equals(Object o) {
    if (o instanceof PortalInfo) {

      PortalInfo info = (PortalInfo)o;
      return (info.uuid.equals(this.uuid) && info.channelName.equals(this.channelName) && info.isTypeA == this.isTypeA && info.pos.equals(this.pos));
    } 
    return false;
  }


  public int hashCode() {
    return (this.uuid + "_" + this.channelName + "_" + (this.isTypeA ? "A" : "B")).hashCode();
  }
}
