/*     */ package me.ichun.mods.portalgun.common.tileentity;
/*     */ 
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
/*     */ import me.ichun.mods.portalgun.common.PortalGun;
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.network.NetworkManager;
/*     */ import net.minecraft.network.play.server.SPacketUpdateTileEntity;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.ITickable;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ public class TilePortalMaster
/*     */   extends TilePortalBase
/*     */   implements ITickable
/*     */ {
/*     */   public void func_73660_a() {
/*  23 */     this.iterating = true;
/*  24 */     Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
/*  25 */     while (ite.hasNext()) {
/*     */       
/*  27 */       Map.Entry<EnumFacing, PortalPlacement> e = ite.next();
/*  28 */       ((PortalPlacement)e.getValue()).setWorld(this.field_145850_b);
/*  29 */       if (!((PortalPlacement)e.getValue()).tick()) {
/*     */         
/*  31 */         ((PortalPlacement)e.getValue()).remove(func_174877_v());
/*  32 */         ite.remove();
/*     */       } 
/*     */     } 
/*  35 */     clearPortalsForRemoval();
/*  36 */     this.iterating = false;
/*     */     
/*  38 */     if (this.portals.isEmpty()) {
/*     */       
/*  40 */       func_145831_w().func_175698_g(func_174877_v());
/*     */       return;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onLoad() {
/*  48 */     if (!this.field_145850_b.field_72995_K) {
/*     */       
/*  50 */       this.iterating = true;
/*  51 */       Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
/*  52 */       while (ite.hasNext()) {
/*     */         
/*  54 */         Map.Entry<EnumFacing, PortalPlacement> e = ite.next();
/*  55 */         ((PortalPlacement)e.getValue()).setWorld(this.field_145850_b);
/*  56 */         if (!((PortalPlacement)e.getValue()).onLoad()) {
/*     */           
/*  58 */           ((PortalPlacement)e.getValue()).remove(func_174877_v());
/*  59 */           ite.remove();
/*     */         } 
/*     */       } 
/*  62 */       clearPortalsForRemoval();
/*  63 */       this.iterating = false;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
/*  70 */     if (this.field_145850_b != null && this.field_145850_b.field_72995_K)
/*     */     {
/*  72 */       for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
/*     */       {
/*  74 */         WorldPortals.eventHandlerClient.renderGlobalProxy.releaseViewFrustum((WorldPortal)e.getValue());
/*     */       }
/*     */     }
/*  77 */     this.portals.clear();
/*  78 */     func_145839_a(pkt.func_148857_g());
/*  79 */     triggerFirstUpdate();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_145829_t() {
/*  85 */     super.func_145829_t();
/*  86 */     triggerFirstUpdate();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_145843_s() {
/*  92 */     super.func_145843_s();
/*  93 */     if (this.field_145850_b.field_72995_K)
/*     */     {
/*  95 */       for (Map.Entry<EnumFacing, PortalPlacement> enumFacingPortalPlacementEntry : this.portals.entrySet()) {
/*     */         
/*  97 */         PortalPlacement placement = enumFacingPortalPlacementEntry.getValue();
/*  98 */         placement.setWorld(this.field_145850_b);
/*  99 */         WorldPortals.eventHandlerClient.renderGlobalProxy.releaseViewFrustum((WorldPortal)placement);
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void triggerFirstUpdate() {
/* 106 */     for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
/*     */     {
/* 108 */       ((PortalPlacement)e.getValue()).forceFirstUpdate();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public AxisAlignedBB getRenderBoundingBox() {
/* 115 */     AxisAlignedBB aabb = null;
/*     */     
/* 117 */     for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet()) {
/*     */       
/* 119 */       if (aabb == null) {
/*     */         
/* 121 */         aabb = ((PortalPlacement)e.getValue()).getPlane();
/*     */         
/*     */         continue;
/*     */       } 
/* 125 */       aabb = aabb.func_111270_a(((PortalPlacement)e.getValue()).getPlane());
/*     */     } 
/*     */ 
/*     */     
/* 129 */     if (aabb == null)
/*     */     {
/* 131 */       aabb = new AxisAlignedBB(func_174877_v().func_177958_n() + 0.5D, func_174877_v().func_177956_o() + 0.5D, func_174877_v().func_177952_p() + 0.5D, func_174877_v().func_177958_n() + 0.5D, func_174877_v().func_177956_o() + 0.5D, func_174877_v().func_177952_p() + 0.5D);
/*     */     }
/*     */     
/* 134 */     return aabb;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onChunkUnload() {
/* 140 */     if (this.field_145850_b.field_72995_K)
/*     */     {
/* 142 */       for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
/*     */       {
/* 144 */         WorldPortals.eventHandlerClient.renderGlobalProxy.releaseViewFrustum((WorldPortal)e.getValue());
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public boolean shouldRenderInPass(int pass) {
/* 153 */     return (((Minecraft.func_71410_x()).field_71474_y.field_74347_j && PortalGun.config.fancyPortals == 1 && pass == 1) || pass == 0);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/tileentity/TilePortalMaster.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */