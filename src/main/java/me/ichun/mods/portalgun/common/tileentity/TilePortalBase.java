package me.ichun.mods.portalgun.common.tileentity;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import net.minecraft.client.Minecraft;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.INBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class TilePortalBase
  extends TileEntity {
  public EnumMap<EnumFacing, PortalPlacement> portals = new EnumMap<>(EnumFacing.class);
  public HashSet<PortalPlacement> portalsToRemove = new HashSet<>();

  public boolean iterating;

  public TilePortalBase() {
    this(PortalGun.tilePortalBaseType);
  }

  protected TilePortalBase(TileEntityType<?> type) {
    super(type != null ? type : TileEntityType.CHEST);
  }

  public boolean onBlockRemoval() {
    if (this.world.getTileEntity(getPos()) != this)
    {
      return true;
    }

    this.iterating = true;
    Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
    while (ite.hasNext()) {

      PortalPlacement placement = (PortalPlacement)((Map.Entry)ite.next()).getValue();
      placement.setWorld(this.world);
      placement.remove(getPos());
      ite.remove();
    } 
    clearPortalsForRemoval();
    this.iterating = false;

    return true;
  }


  public void checkValidity() {
    this.iterating = true;
    Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
    while (ite.hasNext()) {

      Map.Entry<EnumFacing, PortalPlacement> e = ite.next();
      ((PortalPlacement)e.getValue()).setWorld(this.world);
      ((PortalPlacement)e.getValue()).addCompensationIfRequired(getPos());
      if (!((PortalPlacement)e.getValue()).isValid()) {

        ((PortalPlacement)e.getValue()).remove(getPos());
        ite.remove();
      } 
    } 
    clearPortalsForRemoval();
    this.iterating = false;

    if (this.portals.isEmpty())
    {
      getWorld().removeBlock(getPos());
    }
  }


  public void clearPortalsForRemoval() {
    Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
    while (ite.hasNext()) {

      if (this.portalsToRemove.contains(((Map.Entry)ite.next()).getValue()))
      {
        ite.remove();
      }
    } 
    this.portalsToRemove.clear();
  }


  public void removePortal(PortalPlacement portal) {
    if (portal == null) {
      return;
    }

    if (portal.equals(this.portals.get(portal.getFaceOn())))
    {
      if (this.iterating) {

        this.portalsToRemove.add(portal);
      }
      else {

        this.portals.remove(portal.getFaceOn());
      } 
    }
    if (this.portals.isEmpty()) {

      getWorld().removeBlock(getPos());
    }
    else {

      IBlockState state = this.world.getBlockState(this.pos);
      this.world.notifyBlockUpdate(this.pos, state, state, 3);
      markDirty();
    } 
  }


  public boolean addPortal(PortalPlacement portal) {
    if (portal == null || (this.portals.containsKey(portal.getFaceOn()) && !((PortalPlacement)this.portals.get(portal.getFaceOn())).getPortal().isSameType(portal.getPortal())))
    {
      return false;
    }
    this.portals.put(portal.getFaceOn(), portal);
    markDirty();
    IBlockState state = this.world.getBlockState(this.pos);
    this.world.notifyBlockUpdate(this.pos, state, state, 3);
    return true;
  }


  public PortalPlacement getPortalPlacementFromInfo(PortalInfo info) {
    for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet()) {

      if (((PortalPlacement)e.getValue()).getPortal().equals(info))
      {
        return e.getValue();
      }
    } 
    return null;
  }


  public NBTTagCompound write(NBTTagCompound tag) {
    super.write(tag);

    for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
    {
      tag.setTag("face_" + ((PortalPlacement)e.getValue()).getFaceOn().getIndex(), (INBTBase)((PortalPlacement)e.getValue()).writeToNBT(new NBTTagCompound()));
    }
    return tag;
  }


  public NBTTagCompound getUpdateTag() {
    return write(new NBTTagCompound());
  }


  public void read(NBTTagCompound tag) {
    super.read(tag);
    for (int i = 0; i < 6; i++) {

      if (tag.hasKey("face_" + i)) {

        EnumFacing face = EnumFacing.byIndex(i);
        PortalPlacement portal = (new PortalPlacement(null)).readFromNBT(tag.getCompound("face_" + i), false);
        portal.setWorld(this.world);
        if (!portal.equals(this.portals.get(portal.getFaceOn())))
        {
          this.portals.put(face, portal);
        }
      } 
    } 
  }


  public SPacketUpdateTileEntity getUpdatePacket() {
    return new SPacketUpdateTileEntity(getPos(), 0, getUpdateTag());
  }


  public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
    if (this.world != null && this.world.isRemote)
    {
      releaseClientViewFrustums();
    }
    this.portals.clear();
    read(pkt.getNbtCompound());
    triggerFirstUpdate();
  }


  public void validate() {
    super.validate();
    triggerFirstUpdate();
  }


  public void remove() {
    super.remove();
    if (this.world != null && this.world.isRemote)
    {
      releaseClientViewFrustums();
    }
  }


  public void onChunkUnload() {
    if (this.world != null && this.world.isRemote)
    {
      releaseClientViewFrustums();
    }
  }


  public void triggerFirstUpdate() {
    for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
    {
      ((PortalPlacement)e.getValue()).forceFirstUpdate();
    }
  }


  @SideOnly(Side.CLIENT)
  public AxisAlignedBB getRenderBoundingBox() {
    AxisAlignedBB aabb = null;

    for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet()) {

      if (aabb == null) {

        aabb = ((PortalPlacement)e.getValue()).getPlane();

        continue;
      } 
      aabb = aabb.union(((PortalPlacement)e.getValue()).getPlane());
    } 


    if (aabb == null)
    {
      aabb = new AxisAlignedBB(getPos().getX() + 0.5D, getPos().getY() + 0.5D, getPos().getZ() + 0.5D, getPos().getX() + 0.5D, getPos().getY() + 0.5D, getPos().getZ() + 0.5D);
    }

    return aabb;
  }


  @SideOnly(Side.CLIENT)
  public boolean shouldRenderInPass(int pass) {
    return (((Minecraft.getInstance()).gameSettings.fancyGraphics && PortalGun.config.fancyPortals == 1 && pass == 1) || pass == 0);
  }


  private void releaseClientViewFrustums() {
    if (WorldPortals.eventHandlerClient == null || WorldPortals.eventHandlerClient.renderGlobalProxy == null)
    {
      return;
    }
    for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
    {
      WorldPortals.eventHandlerClient.renderGlobalProxy.releaseViewFrustum((WorldPortal)e.getValue());
    }
  }
}
