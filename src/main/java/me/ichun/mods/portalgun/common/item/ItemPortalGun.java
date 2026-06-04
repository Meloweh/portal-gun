package me.ichun.mods.portalgun.common.item;

import com.mojang.util.UUIDTypeAdapter;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemGroup;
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
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


public class ItemPortalGun
  extends Item
{
  public ItemPortalGun() {
    super((new Item.Properties()).maxStackSize(1).group(ItemGroup.TOOLS).setTEISR(() -> () -> new me.ichun.mods.portalgun.client.render.PortalGunItemStackRenderer()));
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
  public void fillItemGroup(ItemGroup tab, NonNullList<ItemStack> subItems) {
    if (isInGroup(tab)) {

      ItemStack stack = new ItemStack(this, 1);
      NBTTagCompound stackTag = new NBTTagCompound();
      stackTag.setString("uuid", "Global");
      stackTag.setString("username", "Global");
      stackTag.setString("channelName", "Chell");
      stackTag.setInt("width", 1);
      stackTag.setInt("height", 2);
      stackTag.setInt("grabStrength", 4);
      stackTag.setBoolean("lastFired", true);
      stack.setTag(stackTag);
      subItems.add(stack);

      ItemStack stack1 = new ItemStack(this, 1);
      NBTTagCompound stackTag1 = new NBTTagCompound();
      stackTag1.setString("uuid", "Global");
      stackTag1.setString("username", "Global");
      stackTag1.setString("channelName", "Atlas");
      stackTag1.setInt("width", 1);
      stackTag1.setInt("height", 2);
      stackTag1.setInt("grabStrength", 4);
      stackTag1.setBoolean("lastFired", true);
      stack1.setTag(stackTag1);
      subItems.add(stack1);

      ItemStack stack2 = new ItemStack(this, 1);
      NBTTagCompound stackTag2 = new NBTTagCompound();
      stackTag2.setString("uuid", "Global");
      stackTag2.setString("username", "Global");
      stackTag2.setString("channelName", "P-body");
      stackTag2.setInt("width", 1);
      stackTag2.setInt("height", 2);
      stackTag2.setInt("grabStrength", 4);
      stackTag2.setBoolean("lastFired", true);
      stack2.setTag(stackTag2);
      subItems.add(stack2);


      ItemStack is = new ItemStack(this, 1);
      NBTTagCompound tag = new NBTTagCompound();
      tag.setString("uuid", Minecraft.getInstance().getSession().getPlayerID());
      tag.setString("username", Minecraft.getInstance().getSession().getUsername());
      tag.setString("channelName", "Creative Inventory");
      tag.setInt("width", 1);
      tag.setInt("height", 2);
      tag.setInt("grabStrength", 4);
      tag.setBoolean("lastFired", true);
      is.setTag(tag);
      subItems.add(is);

      ItemStack is1 = new ItemStack(this, 1);
      NBTTagCompound tag1 = new NBTTagCompound();
      tag1.setString("uuid", Minecraft.getInstance().getSession().getPlayerID());
      tag1.setString("username", Minecraft.getInstance().getSession().getUsername());
      tag1.setString("channelName", "Creative Inventory Type #2");
      tag1.setInt("width", 1);
      tag1.setInt("height", 2);
      tag1.setInt("grabStrength", 4);
      tag1.setBoolean("lastFired", true);
      is1.setTag(tag1);
      subItems.add(is1);

      ItemStack is2 = new ItemStack(this, 1);
      NBTTagCompound tag2 = new NBTTagCompound();
      tag2.setString("uuid", Minecraft.getInstance().getSession().getPlayerID());
      tag2.setString("username", Minecraft.getInstance().getSession().getUsername());
      tag2.setString("channelName", "Creative Inventory Type #3");
      tag2.setInt("width", 1);
      tag2.setInt("height", 2);
      tag2.setInt("grabStrength", 4);
      tag2.setBoolean("lastFired", true);
      is2.setTag(tag2);
      subItems.add(is2);
    } 
  }


  @SideOnly(Side.CLIENT)
  public void addInformation(ItemStack is, @Nullable World world, List<ITextComponent> list, ITooltipFlag flag) {
    NBTTagCompound tag = is.getTag();
    if (tag != null) {

      String name = tag.getString("username");
      String channel = tag.getString("channelName");
      if (name.equals("Global")) {

        list.add(new TextComponentString(I18n.format("portalgun.info.global")));
      }
      else if (!name.isEmpty()) {

        list.add(new TextComponentString(I18n.format("portalgun.info.owner", name)));
      } 
      list.add(new TextComponentString(I18n.format("portalgun.info.channel", channel)));
      list.add(new TextComponentString(I18n.format("portalgun.info.size", Integer.valueOf(tag.getInt("width")), Integer.valueOf(tag.getInt("height")))));
      list.add(new TextComponentString(I18n.format("portalgun.info.grabStrength" + tag.getInt("grabStrength"))));
    }
    else {

      list.add(new TextComponentString(I18n.format("portalgun.info.newPortalGun")));
    } 
  }


  public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
    return (slotChanged || !oldStack.isItemEqual(newStack) || oldStack.getTag() == null || newStack.getTag() == null || !oldStack.getTag().getString("uuid").equals(newStack.getTag().getString("uuid")) || !oldStack.getTag().getString("channelName").equals(newStack.getTag().getString("channelName")) || oldStack.getTag().getBoolean("lastFired") != newStack.getTag().getBoolean("lastFired"));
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
    tag.setString("username", player.getName().getString());
    tag.setString("channelName", "Random Channel #" + is.hashCode());
    tag.setInt("width", 1);
    tag.setInt("height", 2);
    tag.setInt("grabStrength", 4);
    tag.setBoolean("lastFired", true);
    is.setTag(tag);
  }
}
