package me.ichun.mods.ichunutil.common.module.worldportals.common.core;
import net.minecraft.util.DamageSource;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.world.GetCollisionBoxesEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

public class EventHandlerWorldPortal {
  public EnumMap<Side, HashMap<Entity, HashSet<WorldPortal>>> monitoredEntities = new EnumMap<Side, HashMap<Entity, HashSet<WorldPortal>>>(Side.class)
    {

    };

  public EventHandlerWorldPortal() {
    this.monitoredEntities.put(Side.CLIENT, new HashMap<Entity, HashSet<WorldPortal>>());
    this.monitoredEntities.put(Side.SERVER, new HashMap<Entity, HashSet<WorldPortal>>());
  }


  @SubscribeEvent
  public void onLivingAttack(LivingAttackEvent event) {
    if (event.getSource() == DamageSource.IN_WALL)
    {
      if (isInPortal(event.getEntity()))
      {
        event.setCanceled(true);
      }
    }
  }


  @SubscribeEvent
  public void onWorldUnload(WorldEvent.Unload event) {
    Iterator<Map.Entry<Entity, HashSet<WorldPortal>>> monitored = ((HashMap<Entity, HashSet<WorldPortal>>)this.monitoredEntities.get((event.getWorld()).isRemote ? Side.CLIENT : Side.SERVER)).entrySet().iterator();
    while (monitored.hasNext()) {

      Map.Entry<Entity, HashSet<WorldPortal>> e = monitored.next();
      if (((Entity)e.getKey()).getEntityWorld() == event.getWorld())
      {
        monitored.remove();
      }
    } 
  }


  @SubscribeEvent
  public void onGetCollisionBoxesEvent(GetCollisionBoxesEvent event) {
    if (event.getEntity() == null) {
      return;
    }

    HashMap<Entity, HashSet<WorldPortal>> sideMap = this.monitoredEntities.get((event.getEntity().getEntityWorld()).isRemote ? Side.CLIENT : Side.SERVER);
    if (sideMap.containsKey(event.getEntity())) {

      HashSet<WorldPortal> portals = sideMap.get(event.getEntity());
      HashSet<WorldPortal> invalid = new HashSet<>();
      for (WorldPortal portal : portals) {

        if (!portal.isValid()) {

          invalid.add(portal);
          continue;
        } 
        AxisAlignedBB check = portal.getCollisionRemovalAabbForEntity(event.getEntity());
        if (check.intersects(event.getAabb())) {

          if (event.getAabb().equals(event.getEntity().getEntityBoundingBox())) {

            event.getCollisionBoxesList().clear();

            continue;
          } 

          for (int i = event.getCollisionBoxesList().size() - 1; i >= 0; i--) {

            AxisAlignedBB aabb = event.getCollisionBoxesList().get(i);
            boolean flag = false;
            for (AxisAlignedBB portalBorder : portal.getCollisionBoundaries()) {

              if (portalBorder.equals(aabb)) {

                flag = true;
                break;
              } 
            } 
            if (!flag && aabb.intersects(check))
            {
              event.getCollisionBoxesList().remove(i);
            }
          } 
        } 
      } 

      portals.removeAll(invalid);
    } 
  }


  public void addMonitoredEntity(Entity ent, WorldPortal portal) {
    HashMap<Entity, HashSet<WorldPortal>> sideMap = this.monitoredEntities.get((ent.getEntityWorld()).isRemote ? Side.CLIENT : Side.SERVER);
    HashSet<WorldPortal> portals = sideMap.computeIfAbsent(ent, k -> new HashSet());
    portals.add(portal);
  }


  public void removeMonitoredEntity(Entity ent, WorldPortal portal) {
    HashMap<Entity, HashSet<WorldPortal>> sideMap = this.monitoredEntities.get((ent.getEntityWorld()).isRemote ? Side.CLIENT : Side.SERVER);
    HashSet<WorldPortal> portals = sideMap.get(ent);
    if (portals != null) {

      portals.remove(portal);
      if (portals.isEmpty())
      {
        sideMap.remove(ent);
      }
    } 
  }


  public boolean isInPortal(Entity ent) {
    HashMap<Entity, HashSet<WorldPortal>> sideMap = this.monitoredEntities.get((ent.getEntityWorld()).isRemote ? Side.CLIENT : Side.SERVER);
    if (sideMap.containsKey(ent)) {

      HashSet<WorldPortal> portals = sideMap.get(ent);
      for (WorldPortal portal : portals) {

        if (!portal.isValid()) {
          continue;
        }

        AxisAlignedBB check = portal.getCollisionRemovalAabbForEntity(ent);
        if (check.intersects(ent.getEntityBoundingBox()))
        {
          return true;
        }
      } 
    } 
    return false;
  }
}
