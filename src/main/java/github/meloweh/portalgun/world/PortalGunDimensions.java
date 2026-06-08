package github.meloweh.portalgun.world;

import github.meloweh.portalgun.PortalGunMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public final class PortalGunDimensions {
  public static final ResourceLocation MOON_EFFECTS = ResourceLocation.fromNamespaceAndPath(PortalGunMod.MOD_ID, "moon");
  public static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION, MOON_EFFECTS);
  public static final ResourceKey<DimensionType> MOON_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, MOON_EFFECTS);

  private PortalGunDimensions() {}
}
