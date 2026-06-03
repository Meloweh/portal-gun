package me.ichun.mods.portalgun.common.item;

import com.mojang.util.UUIDTypeAdapter;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


public class ItemPortalGun
  extends Item
{
  public ItemPortalGun() {
    this.maxStackSize = 1;
    setMaxDamage(0);
    setHasSubtypes(true);
  }


  public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, EntityPlayer player) {
    return true;
  }


  public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
    return true;
  }


  public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, EnumHand hand) {
    return EnumActionResult.SUCCESS;
  }


  @SideOnly(Side.CLIENT)
  public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> subItems) {
    if (isInCreativeTab(tab)) {

      ItemStack stack = new ItemStack(this, 1, 0);
      NBTTagCompound stackTag = new NBTTagCompound();
      stackTag.setString("uuid", "Global");
      stackTag.setString("username", "Global");
      stackTag.setString("channelName", "Chell");
      stackTag.setInteger("width", 1);
      stackTag.setInteger("height", 2);
      stackTag.setInteger("grabStrength", 4);
      stackTag.setBoolean("lastFired", true);
      stack.setTagCompound(stackTag);
      subItems.add(stack);

      ItemStack stack1 = new ItemStack(this, 1, 0);
      NBTTagCompound stackTag1 = new NBTTagCompound();
      stackTag1.setString("uuid", "Global");
      stackTag1.setString("username", "Global");
      stackTag1.setString("channelName", "Atlas");
      stackTag1.setInteger("width", 1);
      stackTag1.setInteger("height", 2);
      stackTag1.setInteger("grabStrength", 4);
      stackTag1.setBoolean("lastFired", true);
      stack1.setTagCompound(stackTag1);
      subItems.add(stack1);

      ItemStack stack2 = new ItemStack(this, 1, 0);
      NBTTagCompound stackTag2 = new NBTTagCompound();
      stackTag2.setString("uuid", "Global");
      stackTag2.setString("username", "Global");
      stackTag2.setString("channelName", "P-body");
      stackTag2.setInteger("width", 1);
      stackTag2.setInteger("height", 2);
      stackTag2.setInteger("grabStrength", 4);
      stackTag2.setBoolean("lastFired", true);
      stack2.setTagCompound(stackTag2);
      subItems.add(stack2);


      ItemStack is = new ItemStack(this, 1, 0);
      NBTTagCompound tag = new NBTTagCompound();
      tag.setString("uuid", Minecraft.getMinecraft().getSession().getPlayerID());
      tag.setString("username", Minecraft.getMinecraft().getSession().getUsername());
      tag.setString("channelName", "Creative Inventory");
      tag.setInteger("width", 1);
      tag.setInteger("height", 2);
      tag.setInteger("grabStrength", 4);
      tag.setBoolean("lastFired", true);
      is.setTagCompound(tag);
      subItems.add(is);

      ItemStack is1 = new ItemStack(this, 1, 0);
      NBTTagCompound tag1 = new NBTTagCompound();
      tag1.setString("uuid", Minecraft.getMinecraft().getSession().getPlayerID());
      tag1.setString("username", Minecraft.getMinecraft().getSession().getUsername());
      tag1.setString("channelName", "Creative Inventory Type #2");
      tag1.setInteger("width", 1);
      tag1.setInteger("height", 2);
      tag1.setInteger("grabStrength", 4);
      tag1.setBoolean("lastFired", true);
      is1.setTagCompound(tag1);
      subItems.add(is1);

      ItemStack is2 = new ItemStack(this, 1, 0);
      NBTTagCompound tag2 = new NBTTagCompound();
      tag2.setString("uuid", Minecraft.getMinecraft().getSession().getPlayerID());
      tag2.setString("username", Minecraft.getMinecraft().getSession().getUsername());
      tag2.setString("channelName", "Creative Inventory Type #3");
      tag2.setInteger("width", 1);
      tag2.setInteger("height", 2);
      tag2.setInteger("grabStrength", 4);
      tag2.setBoolean("lastFired", true);
      is2.setTagCompound(tag2);
      subItems.add(is2);
    } 
  }


  @SideOnly(Side.CLIENT)
  public void addInformation(ItemStack is, @Nullable World world, List<String> list, ITooltipFlag flag) {
    NBTTagCompound tag = is.getTagCompound();
    if (tag != null) {

      String name = tag.getString("username");
      String channel = tag.getString("channelName");
      if (name.equals("Global")) {

        list.add(I18n.translateToLocal("portalgun.info.global"));
      }
      else if (!name.isEmpty()) {

        list.add(I18n.translateToLocalFormatted("portalgun.info.owner", new Object[] { name }));
      } 
      list.add(I18n.translateToLocalFormatted("portalgun.info.channel", new Object[] { channel }));
      list.add(I18n.translateToLocalFormatted("portalgun.info.size", new Object[] { Integer.valueOf(tag.getInteger("width")), Integer.valueOf(tag.getInteger("height")) }));
      list.add(I18n.translateToLocal("portalgun.info.grabStrength" + tag.getInteger("grabStrength")));
    }
    else {

      list.add(I18n.translateToLocal("portalgun.info.newPortalGun"));
    } 
  }


  public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
    return (slotChanged || !oldStack.isItemEqual(newStack) || oldStack.getTagCompound() == null || newStack.getTagCompound() == null || !oldStack.getTagCompound().getString("uuid").equals(newStack.getTagCompound().getString("uuid")) || !oldStack.getTagCompound().getString("channelName").equals(newStack.getTagCompound().getString("channelName")) || oldStack.getTagCompound().getBoolean("lastFired") != newStack.getTagCompound().getBoolean("lastFired"));
  }


  public EnumAction getItemUseAction(ItemStack par1ItemStack) {
    return EnumAction.BOW;
  }


  public int getMaxItemUseDuration(ItemStack stack) {
    return Integer.MAX_VALUE;
  }


  public static void setRandomNBTTags(ItemStack is, EntityPlayer player) {
    NBTTagCompound tag = new NBTTagCompound();
    tag.setString("uuid", UUIDTypeAdapter.fromUUID(player.getGameProfile().getId()));
    tag.setString("username", player.getName());
    tag.setString("channelName", "Random Channel #" + is.hashCode());
    tag.setInteger("width", 1);
    tag.setInteger("height", 2);
    tag.setInteger("grabStrength", 4);
    tag.setBoolean("lastFired", true);
    is.setTagCompound(tag);
  }
}
