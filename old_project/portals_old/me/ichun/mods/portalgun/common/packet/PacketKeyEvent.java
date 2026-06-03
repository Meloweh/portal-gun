/*     */ package me.ichun.mods.portalgun.common.packet;
/*     */ 
/*     */ import io.netty.buffer.ByteBuf;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashSet;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.core.SoundIndex;
/*     */ import me.ichun.mods.portalgun.common.item.ItemPortalGun;
/*     */ import me.ichun.mods.portalgun.common.portal.PortalGunGrabHandler;
/*     */ import me.ichun.mods.portalgun.common.portal.PortalGunHelper;
/*     */ import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class PacketKeyEvent
/*     */   extends AbstractPacket
/*     */ {
/*     */   public int event;
/*     */   
/*     */   public PacketKeyEvent() {}
/*     */   
/*     */   public PacketKeyEvent(int event) {
/*  38 */     this.event = event;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void writeTo(ByteBuf buf) {
/*  44 */     buf.writeInt(this.event);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void readFrom(ByteBuf buf) {
/*  50 */     this.event = buf.readInt();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void execute(Side side, EntityPlayer player) {
/*  56 */     ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)player);
/*  57 */     boolean isHoldingPortalGun = (is.func_77973_b() == PortalGun.itemPortalGun);
/*  58 */     switch (this.event) {
/*     */ 
/*     */       
/*     */       case 0:
/*     */       case 1:
/*     */       case 2:
/*  64 */         if (isHoldingPortalGun) {
/*     */           
/*  66 */           NBTTagCompound tag = is.func_77978_p();
/*  67 */           if (tag == null) {
/*     */             
/*  69 */             ItemPortalGun.setRandomNBTTags(is, player);
/*  70 */             tag = is.func_77978_p();
/*     */           } 
/*  72 */           if (tag != null) {
/*     */             
/*  74 */             HashSet<PortalInfo> infos = (PortalGun.eventHandlerServer.getWorldSaveData(player.field_70170_p.field_73011_w.getDimension())).portalList;
/*  75 */             ArrayList<PortalInfo> infoToRemove = new ArrayList<>();
/*  76 */             for (PortalInfo info : infos) {
/*     */               
/*  78 */               if (info.uuid.equals(tag.func_74779_i("uuid")) && info.channelName.equals(tag.func_74779_i("channelName")) && (this.event == 0 || (this.event == 1 && info.isTypeA) || (this.event == 2 && !info.isTypeA)))
/*     */               {
/*  80 */                 infoToRemove.add(info);
/*     */               }
/*     */             } 
/*  83 */             for (PortalInfo info : infoToRemove) {
/*     */               
/*  85 */               PortalPlacement placement = info.getPortalPlacement(player.field_70170_p);
/*  86 */               if (placement != null)
/*     */               {
/*  88 */                 placement.remove(BlockPos.field_177992_a);
/*     */               }
/*     */             } 
/*  91 */             EntityHelper.playSoundAtEntity((Entity)player, SoundIndex.pg_wpn_portal_fizzler_shimmy, player.func_184176_by(), 0.2F, 1.0F);
/*     */           } 
/*     */         } 
/*     */         break;
/*     */ 
/*     */       
/*     */       case 3:
/*     */       case 4:
/*  99 */         if (isHoldingPortalGun) {
/*     */           
/* 101 */           if (GrabHandler.hasHandlerType((EntityLivingBase)player, Side.SERVER, PortalGunGrabHandler.class)) {
/*     */             
/* 103 */             PortalGunHelper.tryGrab((EntityLivingBase)player);
/*     */             
/*     */             break;
/*     */           } 
/* 107 */           PortalGunHelper.shootPortal((EntityLivingBase)player, is, (this.event == 3));
/*     */         } 
/*     */         break;
/*     */ 
/*     */ 
/*     */       
/*     */       case 5:
/* 114 */         if (!PortalGunHelper.tryGrab((EntityLivingBase)player) && isHoldingPortalGun)
/*     */         {
/* 116 */           EntityHelper.playSoundAtEntity((Entity)player, SoundIndex.pg_object_use_failure, player.func_184176_by(), 0.2F, 1.0F);
/*     */         }
/*     */         break;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public Side receivingSide() {
/* 126 */     return Side.SERVER;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/packet/PacketKeyEvent.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */