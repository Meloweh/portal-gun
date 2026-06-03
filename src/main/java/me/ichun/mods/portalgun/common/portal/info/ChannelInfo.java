package me.ichun.mods.portalgun.common.portal.info;

import net.minecraft.nbt.NBTTagCompound;


public class ChannelInfo
{
  public String uuid;
  public String channelName;
  public int colourA;
  public int colourB;

  public ChannelInfo(String uuid, String channelName) {
    this.uuid = uuid;
    this.channelName = channelName;
    this.colourA = -1;
    this.colourB = -1;
  }


  public ChannelInfo setColour(int a, int b) {
    this.colourA = a;
    this.colourB = b;
    return this;
  }


  public boolean equals(Object o) {
    return (o instanceof ChannelInfo && ((ChannelInfo)o).uuid.equals(this.uuid) && ((ChannelInfo)o).channelName.equals(this.channelName));
  }


  public ChannelInfo readFromNBT(NBTTagCompound tag) {
    this.uuid = tag.getString("uuid");
    this.channelName = tag.getString("channelName");
    this.colourA = tag.getInteger("colourA");
    this.colourB = tag.getInteger("colourB");
    return this;
  }


  public NBTTagCompound writeToNBT(NBTTagCompound tag) {
    tag.setString("uuid", this.uuid);
    tag.setString("channelName", this.channelName);
    tag.setInteger("colourA", this.colourA);
    tag.setInteger("colourB", this.colourB);

    return tag;
  }
}
