package me.ichun.mods.portalgun.common.tileentity;

import java.util.Iterator;
import java.util.Map;
import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import net.minecraft.client.Minecraft;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class TilePortalMaster
  extends TilePortalBase
  implements ITickable
{
  public TilePortalMaster() {
    super(PortalGun.tilePortalMasterType);
  }

  public void tick() {
    this.iterating = true;
    Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
    while (ite.hasNext()) {

      Map.Entry<EnumFacing, PortalPlacement> e = ite.next();
      ((PortalPlacement)e.getValue()).setWorld(this.world);
      if (!((PortalPlacement)e.getValue()).tick()) {

        ((PortalPlacement)e.getValue()).remove(getPos());
        ite.remove();
      } 
    } 
    clearPortalsForRemoval();
    this.iterating = false;

    if (this.portals.isEmpty()) {

      getWorld().removeBlock(getPos());
      return;
    } 
  }


  public void onLoad() {
    if (!this.world.isRemote) {

      this.iterating = true;
      Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
      while (ite.hasNext()) {

        Map.Entry<EnumFacing, PortalPlacement> e = ite.next();
        ((PortalPlacement)e.getValue()).setWorld(this.world);
        if (!((PortalPlacement)e.getValue()).onLoad()) {

          ((PortalPlacement)e.getValue()).remove(getPos());
          ite.remove();
        } 
      } 
      clearPortalsForRemoval();
      this.iterating = false;
    } 
  }


  public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
    if (this.world != null && this.world.isRemote)
    {
      for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
      {
        WorldPortals.eventHandlerClient.renderGlobalProxy.releaseViewFrustum((WorldPortal)e.getValue());
      }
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
    if (this.world.isRemote)
    {
      for (Map.Entry<EnumFacing, PortalPlacement> enumFacingPortalPlacementEntry : this.portals.entrySet()) {

        PortalPlacement placement = enumFacingPortalPlacementEntry.getValue();
        placement.setWorld(this.world);
        WorldPortals.eventHandlerClient.renderGlobalProxy.releaseViewFrustum((WorldPortal)placement);
      } 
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


  public void onChunkUnload() {
    if (this.world.isRemote)
    {
      for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
      {
        WorldPortals.eventHandlerClient.renderGlobalProxy.releaseViewFrustum((WorldPortal)e.getValue());
      }
    }
  }


  @SideOnly(Side.CLIENT)
  public boolean shouldRenderInPass(int pass) {
    return (((Minecraft.getInstance()).gameSettings.fancyGraphics && PortalGun.config.fancyPortals == 1 && pass == 1) || pass == 0);
  }
}
