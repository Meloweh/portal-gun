/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.common.core;
/*     */ import java.util.EnumMap;
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraftforge.event.entity.living.LivingAttackEvent;
/*     */ import net.minecraftforge.event.world.GetCollisionBoxesEvent;
/*     */ import net.minecraftforge.event.world.WorldEvent;
/*     */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ public class EventHandlerWorldPortal {
/*  17 */   public EnumMap<Side, HashMap<Entity, HashSet<WorldPortal>>> monitoredEntities = new EnumMap<Side, HashMap<Entity, HashSet<WorldPortal>>>(Side.class)
/*     */     {
/*     */     
/*     */     };
/*     */ 
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onLivingAttack(LivingAttackEvent event) {
/*  26 */     if (event.getSource() == DamageSource.field_76368_d)
/*     */     {
/*  28 */       if (isInPortal(event.getEntity()))
/*     */       {
/*  30 */         event.setCanceled(true);
/*     */       }
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onWorldUnload(WorldEvent.Unload event) {
/*  38 */     Iterator<Map.Entry<Entity, HashSet<WorldPortal>>> monitored = ((HashMap<Entity, HashSet<WorldPortal>>)this.monitoredEntities.get((event.getWorld()).field_72995_K ? Side.CLIENT : Side.SERVER)).entrySet().iterator();
/*  39 */     while (monitored.hasNext()) {
/*     */       
/*  41 */       Map.Entry<Entity, HashSet<WorldPortal>> e = monitored.next();
/*  42 */       if (((Entity)e.getKey()).func_130014_f_() == event.getWorld())
/*     */       {
/*  44 */         monitored.remove();
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SubscribeEvent
/*     */   public void onGetCollisionBoxesEvent(GetCollisionBoxesEvent event) {
/*  53 */     if (event.getEntity() == null) {
/*     */       return;
/*     */     }
/*     */     
/*  57 */     HashMap<Entity, HashSet<WorldPortal>> sideMap = this.monitoredEntities.get((event.getEntity().func_130014_f_()).field_72995_K ? Side.CLIENT : Side.SERVER);
/*  58 */     if (sideMap.containsKey(event.getEntity())) {
/*     */       
/*  60 */       HashSet<WorldPortal> portals = sideMap.get(event.getEntity());
/*  61 */       HashSet<WorldPortal> invalid = new HashSet<>();
/*  62 */       for (WorldPortal portal : portals) {
/*     */         
/*  64 */         if (!portal.isValid()) {
/*     */           
/*  66 */           invalid.add(portal);
/*     */           continue;
/*     */         } 
/*  69 */         AxisAlignedBB check = portal.getCollisionRemovalAabbForEntity(event.getEntity());
/*  70 */         if (check.func_72326_a(event.getAabb())) {
/*     */           
/*  72 */           if (event.getAabb().equals(event.getEntity().func_174813_aQ())) {
/*     */             
/*  74 */             event.getCollisionBoxesList().clear();
/*     */             
/*     */             continue;
/*     */           } 
/*     */           
/*  79 */           for (int i = event.getCollisionBoxesList().size() - 1; i >= 0; i--) {
/*     */             
/*  81 */             AxisAlignedBB aabb = event.getCollisionBoxesList().get(i);
/*  82 */             boolean flag = false;
/*  83 */             for (AxisAlignedBB portalBorder : portal.getCollisionBoundaries()) {
/*     */               
/*  85 */               if (portalBorder.equals(aabb)) {
/*     */                 
/*  87 */                 flag = true;
/*     */                 break;
/*     */               } 
/*     */             } 
/*  91 */             if (!flag && aabb.func_72326_a(check))
/*     */             {
/*  93 */               event.getCollisionBoxesList().remove(i);
/*     */             }
/*     */           } 
/*     */         } 
/*     */       } 
/*     */       
/*  99 */       portals.removeAll(invalid);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void addMonitoredEntity(Entity ent, WorldPortal portal) {
/* 105 */     HashMap<Entity, HashSet<WorldPortal>> sideMap = this.monitoredEntities.get((ent.func_130014_f_()).field_72995_K ? Side.CLIENT : Side.SERVER);
/* 106 */     HashSet<WorldPortal> portals = sideMap.computeIfAbsent(ent, k -> new HashSet());
/* 107 */     portals.add(portal);
/*     */   }
/*     */ 
/*     */   
/*     */   public void removeMonitoredEntity(Entity ent, WorldPortal portal) {
/* 112 */     HashMap<Entity, HashSet<WorldPortal>> sideMap = this.monitoredEntities.get((ent.func_130014_f_()).field_72995_K ? Side.CLIENT : Side.SERVER);
/* 113 */     HashSet<WorldPortal> portals = sideMap.get(ent);
/* 114 */     if (portals != null) {
/*     */       
/* 116 */       portals.remove(portal);
/* 117 */       if (portals.isEmpty())
/*     */       {
/* 119 */         sideMap.remove(ent);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isInPortal(Entity ent) {
/* 126 */     HashMap<Entity, HashSet<WorldPortal>> sideMap = this.monitoredEntities.get((ent.func_130014_f_()).field_72995_K ? Side.CLIENT : Side.SERVER);
/* 127 */     if (sideMap.containsKey(ent)) {
/*     */       
/* 129 */       HashSet<WorldPortal> portals = sideMap.get(ent);
/* 130 */       for (WorldPortal portal : portals) {
/*     */         
/* 132 */         if (!portal.isValid()) {
/*     */           continue;
/*     */         }
/*     */         
/* 136 */         AxisAlignedBB check = portal.getCollisionRemovalAabbForEntity(ent);
/* 137 */         if (check.func_72326_a(ent.func_174813_aQ()))
/*     */         {
/* 139 */           return true;
/*     */         }
/*     */       } 
/*     */     } 
/* 143 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/common/core/EventHandlerWorldPortal.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */