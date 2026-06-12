package github.meloweh.portalgun.entity;

import net.minecraft.nbt.CompoundTag;

public interface PortalGunCarriedBlockData {
  void portalgun$setCarriedBlockEntityData(CompoundTag tag);

  CompoundTag portalgun$getCarriedBlockEntityData();
}
