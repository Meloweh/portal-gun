package me.ichun.mods.ichunutil.common.core.util;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ObfHelper {
  private static boolean isObfuscated;

  public static void detectObfuscation() {
    isObfuscated = false;
  }

  public static boolean obfuscated() {
    return isObfuscated;
  }

  @SideOnly(Side.CLIENT)
  public static <T extends RenderLivingBase<V>, V extends EntityLivingBase> void invokePreRenderCallback(T rend, Class<RenderLivingBase> clz, V ent, float rendTick) {
  }

  @SideOnly(Side.CLIENT)
  @Nullable
  public static <T extends Render<V>, V extends Entity> ResourceLocation getEntityTexture(T rend, Class<Render> clz, V ent) {
    return null;
  }
}
