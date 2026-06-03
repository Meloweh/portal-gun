/*     */ package me.ichun.mods.portalgun.common.packet;
/*     */ 
/*     */ import io.netty.buffer.ByteBuf;
/*     */ import java.util.ArrayList;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.grab.GrabHandler;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.item.ItemHandler;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.portal.PortalGunGrabHandler;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraftforge.fml.common.network.ByteBufUtils;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ public class PacketGrabEvent
/*     */   extends AbstractPacket
/*     */ {
/*     */   public String ident;
/*     */   public int grabberId;
/*     */   public int grabbedId;
/*     */   public float dist;
/*     */   public boolean grabbed;
/*     */   
/*     */   public PacketGrabEvent() {}
/*     */   
/*     */   public PacketGrabEvent(String identifier, int grabberId, int grabbedId, float grabDistance, boolean grabbing) {
/*  31 */     this.ident = identifier;
/*  32 */     this.grabberId = grabberId;
/*  33 */     this.grabbedId = grabbedId;
/*  34 */     this.dist = grabDistance;
/*  35 */     this.grabbed = grabbing;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void writeTo(ByteBuf buffer) {
/*  41 */     ByteBufUtils.writeUTF8String(buffer, this.ident);
/*  42 */     buffer.writeInt(this.grabberId);
/*  43 */     buffer.writeInt(this.grabbedId);
/*  44 */     buffer.writeFloat(this.dist);
/*  45 */     buffer.writeBoolean(this.grabbed);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void readFrom(ByteBuf buffer) {
/*  51 */     this.ident = ByteBufUtils.readUTF8String(buffer);
/*  52 */     this.grabberId = buffer.readInt();
/*  53 */     this.grabbedId = buffer.readInt();
/*  54 */     this.dist = buffer.readFloat();
/*  55 */     this.grabbed = buffer.readBoolean();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void execute(Side side, EntityPlayer player) {
/*  61 */     handleClient();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public Side receivingSide() {
/*  67 */     return Side.CLIENT;
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void handleClient() {
/*  73 */     ArrayList<GrabHandler> grabbedEntities = (ArrayList<GrabHandler>)GrabHandler.grabbedEntities.get(Side.CLIENT);
/*  74 */     ArrayList<PortalGunGrabHandler> handlers = new ArrayList<>();
/*  75 */     for (GrabHandler handler : GrabHandler.grabbedEntities.get(Side.CLIENT)) {
/*     */       
/*  77 */       if (handler instanceof PortalGunGrabHandler)
/*     */       {
/*  79 */         handlers.add((PortalGunGrabHandler)handler);
/*     */       }
/*     */     } 
/*     */     
/*  83 */     if (this.grabbed) {
/*     */       
/*  85 */       boolean has = false;
/*  86 */       for (PortalGunGrabHandler handler : handlers) {
/*     */         
/*  88 */         if (handler.identifier.equals(this.ident)) {
/*     */           
/*  90 */           has = true;
/*  91 */           if (handler.grabberId != this.grabberId || handler.grabbedId != this.grabbedId) {
/*     */             
/*  93 */             handler.grabber = null;
/*  94 */             handler.grabbed = null;
/*  95 */             handler.grabberId = this.grabberId;
/*  96 */             handler.grabbedId = this.grabbedId;
/*  97 */             handler.getIDs();
/*     */           } 
/*  99 */           handler.grabDistance = this.dist;
/*     */           break;
/*     */         } 
/*     */       } 
/* 103 */       if (!has)
/*     */       {
/* 105 */         PortalGunGrabHandler handler = new PortalGunGrabHandler(this.ident, this.grabberId, this.grabbedId, this.dist);
/* 106 */         grabbedEntities.add(handler);
/* 107 */         handler.getIDs();
/* 108 */         ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)(Minecraft.func_71410_x()).field_71439_g);
/* 109 */         if (this.grabberId == (Minecraft.func_71410_x()).field_71439_g.func_145782_y() && is.func_77973_b() == PortalGun.itemPortalGun)
/*     */         {
/* 111 */           iChunUtil.proxy.nudgeHand(15.0F);
/*     */         }
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 117 */       for (PortalGunGrabHandler handler : handlers) {
/*     */         
/* 119 */         if (handler.identifier.equals(this.ident)) {
/*     */           
/* 121 */           grabbedEntities.remove(handler);
/* 122 */           handler.terminate();
/* 123 */           ItemStack is = ItemHandler.getUsableDualHandedItem((EntityLivingBase)(Minecraft.func_71410_x()).field_71439_g);
/* 124 */           if (this.grabberId == (Minecraft.func_71410_x()).field_71439_g.func_145782_y() && is.func_77973_b() == PortalGun.itemPortalGun)
/*     */           {
/* 126 */             iChunUtil.proxy.nudgeHand(15.0F);
/*     */           }
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/packet/PacketGrabEvent.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */