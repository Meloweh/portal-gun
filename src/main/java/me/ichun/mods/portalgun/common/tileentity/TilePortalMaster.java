package me.ichun.mods.portalgun.common.tileentity;

import java.util.Iterator;
import java.util.Map;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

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
}
