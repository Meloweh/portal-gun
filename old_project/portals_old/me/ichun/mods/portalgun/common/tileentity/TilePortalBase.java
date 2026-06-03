/*     */ package me.ichun.mods.portalgun.common.tileentity;
/*     */ 
/*     */ import java.util.EnumMap;
/*     */ import java.util.HashSet;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.network.NetworkManager;
/*     */ import net.minecraft.network.play.server.SPacketUpdateTileEntity;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ 
/*     */ public class TilePortalBase
/*     */   extends TileEntity {
/*  19 */   public EnumMap<EnumFacing, PortalPlacement> portals = new EnumMap<>(EnumFacing.class);
/*  20 */   public HashSet<PortalPlacement> portalsToRemove = new HashSet<>();
/*     */   
/*     */   public boolean iterating;
/*     */   
/*     */   public boolean onBlockRemoval() {
/*  25 */     if (this.field_145850_b.func_175625_s(func_174877_v()) != this)
/*     */     {
/*  27 */       return true;
/*     */     }
/*     */     
/*  30 */     this.iterating = true;
/*  31 */     Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
/*  32 */     while (ite.hasNext()) {
/*     */       
/*  34 */       PortalPlacement placement = (PortalPlacement)((Map.Entry)ite.next()).getValue();
/*  35 */       placement.setWorld(this.field_145850_b);
/*  36 */       placement.remove(func_174877_v());
/*  37 */       ite.remove();
/*     */     } 
/*  39 */     clearPortalsForRemoval();
/*  40 */     this.iterating = false;
/*     */     
/*  42 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void checkValidity() {
/*  48 */     this.iterating = true;
/*  49 */     Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
/*  50 */     while (ite.hasNext()) {
/*     */       
/*  52 */       Map.Entry<EnumFacing, PortalPlacement> e = ite.next();
/*  53 */       ((PortalPlacement)e.getValue()).setWorld(this.field_145850_b);
/*  54 */       ((PortalPlacement)e.getValue()).addCompensationIfRequired(func_174877_v());
/*  55 */       if (!((PortalPlacement)e.getValue()).isValid()) {
/*     */         
/*  57 */         ((PortalPlacement)e.getValue()).remove(func_174877_v());
/*  58 */         ite.remove();
/*     */       } 
/*     */     } 
/*  61 */     clearPortalsForRemoval();
/*  62 */     this.iterating = false;
/*     */     
/*  64 */     if (this.portals.isEmpty())
/*     */     {
/*  66 */       func_145831_w().func_175698_g(func_174877_v());
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void clearPortalsForRemoval() {
/*  72 */     Iterator<Map.Entry<EnumFacing, PortalPlacement>> ite = this.portals.entrySet().iterator();
/*  73 */     while (ite.hasNext()) {
/*     */       
/*  75 */       if (this.portalsToRemove.contains(((Map.Entry)ite.next()).getValue()))
/*     */       {
/*  77 */         ite.remove();
/*     */       }
/*     */     } 
/*  80 */     this.portalsToRemove.clear();
/*     */   }
/*     */ 
/*     */   
/*     */   public void removePortal(PortalPlacement portal) {
/*  85 */     if (portal == null) {
/*     */       return;
/*     */     }
/*     */     
/*  89 */     if (portal.equals(this.portals.get(portal.getFaceOn())))
/*     */     {
/*  91 */       if (this.iterating) {
/*     */         
/*  93 */         this.portalsToRemove.add(portal);
/*     */       }
/*     */       else {
/*     */         
/*  97 */         this.portals.remove(portal.getFaceOn());
/*     */       } 
/*     */     }
/* 100 */     if (this.portals.isEmpty()) {
/*     */       
/* 102 */       func_145831_w().func_175698_g(func_174877_v());
/*     */     }
/*     */     else {
/*     */       
/* 106 */       IBlockState state = this.field_145850_b.func_180495_p(this.field_174879_c);
/* 107 */       this.field_145850_b.func_184138_a(this.field_174879_c, state, state, 3);
/* 108 */       func_70296_d();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean addPortal(PortalPlacement portal) {
/* 114 */     if (portal == null || (this.portals.containsKey(portal.getFaceOn()) && !((PortalPlacement)this.portals.get(portal.getFaceOn())).getPortal().isSameType(portal.getPortal())))
/*     */     {
/* 116 */       return false;
/*     */     }
/* 118 */     this.portals.put(portal.getFaceOn(), portal);
/* 119 */     func_70296_d();
/* 120 */     IBlockState state = this.field_145850_b.func_180495_p(this.field_174879_c);
/* 121 */     this.field_145850_b.func_184138_a(this.field_174879_c, state, state, 3);
/* 122 */     return true;
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalPlacement getPortalPlacementFromInfo(PortalInfo info) {
/* 127 */     for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet()) {
/*     */       
/* 129 */       if (((PortalPlacement)e.getValue()).getPortal().equals(info))
/*     */       {
/* 131 */         return e.getValue();
/*     */       }
/*     */     } 
/* 134 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public NBTTagCompound func_189515_b(NBTTagCompound tag) {
/* 140 */     super.func_189515_b(tag);
/*     */     
/* 142 */     for (Map.Entry<EnumFacing, PortalPlacement> e : this.portals.entrySet())
/*     */     {
/* 144 */       tag.func_74782_a("face_" + ((PortalPlacement)e.getValue()).getFaceOn().func_176745_a(), (NBTBase)((PortalPlacement)e.getValue()).writeToNBT(new NBTTagCompound()));
/*     */     }
/* 146 */     return tag;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public NBTTagCompound func_189517_E_() {
/* 152 */     return func_189515_b(new NBTTagCompound());
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_145839_a(NBTTagCompound tag) {
/* 158 */     super.func_145839_a(tag);
/* 159 */     for (int i = 0; i < 6; i++) {
/*     */       
/* 161 */       if (tag.func_74764_b("face_" + i)) {
/*     */         
/* 163 */         EnumFacing face = EnumFacing.func_82600_a(i);
/* 164 */         PortalPlacement portal = (new PortalPlacement(null)).readFromNBT(tag.func_74775_l("face_" + i), false);
/* 165 */         if (!portal.equals(this.portals.get(portal.getFaceOn())))
/*     */         {
/* 167 */           this.portals.put(face, portal);
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public SPacketUpdateTileEntity func_189518_D_() {
/* 176 */     return new SPacketUpdateTileEntity(func_174877_v(), 0, func_189517_E_());
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
/* 182 */     this.portals.clear();
/* 183 */     func_145839_a(pkt.func_148857_g());
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/tileentity/TilePortalBase.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */