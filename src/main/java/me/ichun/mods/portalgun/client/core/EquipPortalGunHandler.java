package me.ichun.mods.portalgun.client.core;

import me.ichun.mods.ichunutil.client.render.item.ItemRenderingHelper;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.core.SoundIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemStack;

public class EquipPortalGunHandler
  implements ItemRenderingHelper.SwingProofHandler.IItemEquippedHandler
{
  public void handleEquip(EntityPlayerSP player, ItemStack stack) {
    if (PortalGun.config.equipItemSound == 1)
    {
      Minecraft.getInstance().getSoundHandler().play((ISound)new SimpleSound(SoundIndex.pg_wpn_portalgun_activation, player.getSoundCategory(), 0.2F, 1.0F, (float)player.posX, (float)player.posY + player.getEyeHeight(), (float)player.posZ));
    }
  }


  public boolean hideName() {
    return true;
  }
}
