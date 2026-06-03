/*    */ package me.ichun.mods.portalgun.client.core;
/*    */ 
/*    */ import me.ichun.mods.ichunutil.client.render.item.ItemRenderingHelper;
/*    */ import me.ichun.mods.portalgun.common.PortalGun;
/*    */ import me.ichun.mods.portalgun.common.core.SoundIndex;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.client.audio.ISound;
/*    */ import net.minecraft.client.audio.PositionedSoundRecord;
/*    */ import net.minecraft.client.entity.EntityPlayerSP;
/*    */ import net.minecraft.item.ItemStack;
/*    */ 
/*    */ public class EquipPortalGunHandler
/*    */   implements ItemRenderingHelper.SwingProofHandler.IItemEquippedHandler
/*    */ {
/*    */   public void handleEquip(EntityPlayerSP player, ItemStack stack) {
/* 16 */     if (PortalGun.config.equipItemSound == 1)
/*    */     {
/* 18 */       Minecraft.func_71410_x().func_147118_V().func_147682_a((ISound)new PositionedSoundRecord(SoundIndex.pg_wpn_portalgun_activation, player.func_184176_by(), 0.2F, 1.0F, (float)player.field_70165_t, (float)player.field_70163_u + player.func_70047_e(), (float)player.field_70161_v));
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public boolean hideName() {
/* 25 */     return true;
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/client/core/EquipPortalGunHandler.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */