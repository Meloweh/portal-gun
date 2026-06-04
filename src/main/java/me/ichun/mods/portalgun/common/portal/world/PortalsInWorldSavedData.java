package me.ichun.mods.portalgun.common.portal.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import me.ichun.mods.portalgun.common.portal.PortalGunHelper;
import me.ichun.mods.portalgun.common.portal.info.ChannelIndicator;
import me.ichun.mods.portalgun.common.portal.info.ChannelInfo;
import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;

public class PortalsInWorldSavedData
  extends WorldSavedData {
  public static final String DATA_ID = "PortalGunPortalData";
  public HashSet<PortalInfo> portalList;

  public PortalsInWorldSavedData(String id) {
    super(id);

    this.portalList = new HashSet<>();
    this.channelList = new HashMap<>();
  }
  public HashMap<String, ArrayList<ChannelInfo>> channelList; public boolean initialized;

  public void initialize(World world) {
    if (this.initialized) {
      return;
    }

    this.initialized = true;

    HashMap<String, PortalInfo> channelPortalMap = new HashMap<>(); Iterator<PortalInfo> ite;
    for (ite = this.portalList.iterator(); ite.hasNext(); ) {

      PortalInfo info = ite.next();
      if (info.isMoonPortal()) {

        String type = info.uuid + "_" + info.channelName + "_" + (info.isTypeA ? "A" : "B");
        if (channelPortalMap.containsKey(type)) {

          ite.remove();
          continue;
        }

        channelPortalMap.put(type, info);
        continue;
      }
      TilePortalMaster pm = info.getTileEntity(world);
      if (pm == null) {

        ite.remove();
        continue;
      } 
      PortalPlacement placement = pm.getPortalPlacementFromInfo(info);
      if (placement != null && !placement.destroyed) {

        placement.setPortal(info);
      }
      else {

        pm.removePortal(placement);
        ite.remove();
        continue;
      } 
      String type = info.uuid + "_" + info.channelName + "_" + (info.isTypeA ? "A" : "B");
      if (channelPortalMap.containsKey(type)) {

        pm.removePortal(placement);
        ite.remove();

        continue;
      } 

      channelPortalMap.put(type, info);
    } 


    for (ite = this.portalList.iterator(); ite.hasNext(); ) {

      PortalInfo portal = ite.next();
      String opposite = portal.uuid + "_" + portal.channelName + "_" + (!portal.isTypeA ? "A" : "B");
      PortalInfo pair = channelPortalMap.get(opposite);

      if (portal.getPair() != null && pair == null) {

        PortalPlacement p1 = portal.getPortalPlacement(world);
        if (p1 != null)
        {
          p1.remove(BlockPos.ORIGIN);
        }
        ite.remove();

        continue;
      } 
      if (pair != null) {

        if (portal.isMoonPortal() || pair.isMoonPortal()) {

          portal.setPair(pair);
          pair.setPair(portal);
          PortalInfo placedPortal = portal.isMoonPortal() ? pair : portal;
          PortalPlacement placement = placedPortal.getPortalPlacement(world);
          if (placement != null)
          {
            placement.setPortalPair(placedPortal.getPair());
          }
          continue;
        }

        PortalPlacement p1 = portal.getPortalPlacement(world);
        PortalPlacement p2 = pair.getPortalPlacement(world);
        if (p1 != null && p2 != null) {

          if (p1.getWidth() != p2.getWidth() || p1.getHeight() != p2.getHeight()) {

            p1.remove(BlockPos.ORIGIN);
            p2.remove(BlockPos.ORIGIN);

            continue;
          } 
          p1.setPortalPair(pair);
          p2.setPortalPair(portal);

          continue;
        } 

        ite.remove();
      } 
    } 
  }


  public PortalInfo findPair(PortalInfo info) {
    for (PortalInfo info1 : this.portalList) {

      if (info1.isPair(info))
      {
        return info1;
      }
    } 
    return null;
  }


  public void removePortal(World world, PortalInfo info) {
    for (PortalInfo info1 : this.portalList) {

      if (info1.isSameType(info)) {

        PortalPlacement portal = info1.getPortalPlacement(world);
        if (portal != null)
        {
          portal.remove(BlockPos.ORIGIN);
        }
        return;
      } 
    } 
  }


  public void updatePortalInfo(World world, PortalInfo info, boolean removal) {
    if (removal) {

      if (info.getPair() != null) {

        BlockPos pos = info.getPair().getPos();
        PortalPlacement pp = info.getPair().getPortalPlacement(world);
        if (pp != null)
        {
          pp.setPortalPair((PortalInfo)null);
        }
        if (pos.getY() >= 0) {

          IBlockState state = world.getBlockState(pos);
          world.notifyBlockUpdate(pos, state, state, 3);
        }
      } 
      this.portalList.remove(info);

    }
    else {

      PortalInfo pair = null;
      PortalInfo identicalType = null;
      for (PortalInfo info1 : this.portalList) {

        if (info1.isSameType(info) && info1 != info) {

          identicalType = info1;
        }
        else if (info1.isPair(info)) {

          pair = info1;
        } 
        if (identicalType != null && pair != null) {
          break;
        }
      } 

      if (identicalType != null) {


        if (identicalType.isMoonPortal()) {

          this.portalList.remove(identicalType);
        }
        else {

          PortalPlacement portal = identicalType.getPortalPlacement(world);
          if (portal != null)
          {
            portal.remove(BlockPos.ORIGIN);
          }
        }
      } 
      if (pair != null) {

        if (info.isMoonPortal() || pair.isMoonPortal()) {

          info.setPair(pair);
          pair.setPair(info);
          PortalInfo placedPortal = info.isMoonPortal() ? pair : info;
          PortalPlacement placement = placedPortal.getPortalPlacement(world);
          if (placement != null)
          {
            placement.setPortalPair(placedPortal.getPair());
            IBlockState state = world.getBlockState(placedPortal.getPos());
            world.notifyBlockUpdate(placedPortal.getPos(), state, state, 3);
          }
        }
        else {

          PortalPlacement p1 = info.getPortalPlacement(world);
          PortalPlacement p2 = pair.getPortalPlacement(world);
          boolean doPair = false;
          if (p1 != null && p2 != null) {

            doPair = true;
            if (p1.getWidth() != p2.getWidth() || p1.getHeight() != p2.getHeight()) {

              p2.remove(BlockPos.ORIGIN);
              doPair = PortalGunHelper.spawnPortal(world, pair.getPos().offset(p2.getFaceOn(), -1), p2.getFaceOn(), p2.getUpDir(), pair, (int)p1.getWidth(), (int)p1.getHeight(), false);
            } 
          } 
          if (doPair) {

            p1.setPortalPair(pair);
            p2.setPortalPair(info);
            if (pair.getPos().getY() >= 0) {

              IBlockState state = world.getBlockState(pair.getPos());
              world.notifyBlockUpdate(pair.getPos(), state, state, 3);
            } 
          }
        }
      } 
      if (!this.portalList.contains(info))
      {
        this.portalList.add(info);
      }
    } 
    markDirty();
  }


  public void addChannel(String uuid, ChannelInfo info) {
    ArrayList<ChannelInfo> channels = this.channelList.get(uuid);
    if (channels == null) {

      channels = new ArrayList<>();
      this.channelList.put(uuid, channels);
    } 
    if (!channels.contains(info))
    {
      channels.add(info);
    }
  }


  public ChannelInfo getChannel(String uuid, String channelName) {
    ArrayList<ChannelInfo> channels = this.channelList.computeIfAbsent(uuid, k -> new ArrayList());
    ChannelInfo chan = null;
    for (ChannelInfo channel : channels) {

      if (channel.channelName.equals(channelName)) {

        chan = channel;
        break;
      } 
    } 
    if (chan == null) {

      int[] colours = PortalGunHelper.generateChannelColour(uuid, channelName);
      chan = (new ChannelInfo(uuid, channelName)).setColour(colours[0], colours[1]);
      markDirty();
    } 
    return chan;
  }


  public ChannelIndicator getChannelIndicator(String username, String channelName, int dimension, ChannelInfo channelInfo) {
    ChannelIndicator indicator = new ChannelIndicator(channelInfo, dimension);
    for (PortalInfo portal : this.portalList) {

      if (portal.uuid.equals(username) && portal.channelName.equals(channelName)) {

        if (portal.isTypeA) {

          indicator.setPortalAStatus(true);
        }
        else {

          indicator.setPortalBStatus(true);
        } 
        if (indicator.portalAAvailable && indicator.portalBAvailable) {
          break;
        }
      } 
    } 

    return indicator;
  }


  public void readFromNBT(NBTTagCompound tag) {
    int size = tag.getInteger("portalCount");
    for (int i = 0; i < size; i++)
    {
      this.portalList.add((new PortalInfo()).readFromNBT(tag.getCompoundTag("info_" + i)));
    }
    int channelCount = tag.getInteger("channelCount");
    for (int j = 0; j < channelCount; j++) {

      ChannelInfo info = new ChannelInfo("Unknown", "Unknown");
      info.readFromNBT(tag.getCompoundTag("channel_" + j));
      if (!info.uuid.equals("Unknown"))
      {
        addChannel(info.uuid, info);
      }
    } 
  }


  public NBTTagCompound writeToNBT(NBTTagCompound tag) {
    tag.setInteger("portalCount", this.portalList.size());
    int i = 0;
    for (PortalInfo info : this.portalList) {

      tag.setTag("info_" + i, (NBTBase)info.writeToNBT(new NBTTagCompound()));
      i++;
    } 

    int channelCount = 0;
    for (Map.Entry<String, ArrayList<ChannelInfo>> e : this.channelList.entrySet()) {

      ArrayList<ChannelInfo> channels = e.getValue();
      for (ChannelInfo channel : channels) {

        tag.setTag("channel_" + channelCount, (NBTBase)channel.writeToNBT(new NBTTagCompound()));
        channelCount++;
      } 
    } 
    tag.setInteger("channelCount", channelCount);

    return tag;
  }
}
