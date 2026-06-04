package me.ichun.mods.portalgun.item;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import me.ichun.mods.portalgun.client.render.PortalGunClientItemExtensions;
import me.ichun.mods.portalgun.entity.PortalProjectile;
import me.ichun.mods.portalgun.registry.PortalGunRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class PortalGunItem extends Item {
  private static final String TAG_UUID = "uuid";
  private static final String TAG_USERNAME = "username";
  private static final String TAG_CHANNEL_NAME = "channelName";
  private static final String TAG_WIDTH = "width";
  private static final String TAG_HEIGHT = "height";
  private static final String TAG_GRAB_STRENGTH = "grabStrength";
  private static final String TAG_LAST_FIRED = "lastFired";
  private static final int DEFAULT_BLUE = 0x37A6FF;
  private static final int DEFAULT_ORANGE = 0xFF9C24;

  public PortalGunItem(Properties properties) {
    super(properties);
  }

  @Override
  public void initializeClient(Consumer<IClientItemExtensions> consumer) {
    PortalGunClientItemExtensions.initializePortalGun(consumer);
  }

  @Override
  public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, Player player) {
    return true;
  }

  @Override
  public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
    return true;
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    fire(context.getLevel(), context.getPlayer(), context.getItemInHand());
    return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    fire(level, player, stack);
    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BOW;
  }

  @Override
  public int getUseDuration(ItemStack stack) {
    return 72000;
  }

  @Override
  public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
    CompoundTag tag = stack.getTag();
    if (tag == null) {
      tooltip.add(Component.translatable("portalgun.info.newPortalGun").withStyle(ChatFormatting.GRAY));
      return;
    }

    String ownerName = tag.getString(TAG_USERNAME);
    if ("Global".equals(ownerName)) {
      tooltip.add(Component.translatable("portalgun.info.global").withStyle(ChatFormatting.GRAY));
    }
    else if (!ownerName.isEmpty()) {
      tooltip.add(Component.translatable("portalgun.info.owner", ownerName).withStyle(ChatFormatting.GRAY));
    }

    tooltip.add(Component.translatable("portalgun.info.channel", tag.getString(TAG_CHANNEL_NAME)).withStyle(ChatFormatting.GRAY));
    tooltip.add(Component.translatable("portalgun.info.size", tag.getInt(TAG_WIDTH), tag.getInt(TAG_HEIGHT)).withStyle(ChatFormatting.GRAY));
    tooltip.add(Component.translatable("portalgun.info.grabStrength" + tag.getInt(TAG_GRAB_STRENGTH)).withStyle(ChatFormatting.GRAY));
  }

  @Override
  public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
    if (slotChanged || !ItemStack.isSameItem(oldStack, newStack)) {
      return true;
    }

    CompoundTag oldTag = oldStack.getTag();
    CompoundTag newTag = newStack.getTag();
    if (oldTag == null || newTag == null) {
      return oldTag != newTag;
    }

    return !oldTag.getString(TAG_UUID).equals(newTag.getString(TAG_UUID))
        || !oldTag.getString(TAG_CHANNEL_NAME).equals(newTag.getString(TAG_CHANNEL_NAME))
        || oldTag.getBoolean(TAG_LAST_FIRED) != newTag.getBoolean(TAG_LAST_FIRED);
  }

  public static ItemStack createGlobalStack(Item item, String channelName) {
    ItemStack stack = new ItemStack(item);
    CompoundTag tag = createBaseTag("Global", "Global", channelName);
    stack.setTag(tag);
    return stack;
  }

  public static void setRandomTags(ItemStack stack, Player player) {
    UUID uuid = player.getGameProfile().getId();
    String uuidString = uuid == null ? "Unknown" : uuid.toString().replace("-", "");
    stack.setTag(createBaseTag(uuidString, player.getName().getString(), "Random Channel #" + stack.hashCode()));
  }

  public static CompoundTag ensureTags(ItemStack stack, Player player) {
    CompoundTag tag = stack.getTag();
    if (tag == null) {
      setRandomTags(stack, player);
      tag = stack.getOrCreateTag();
    }
    return tag;
  }

  public static int getPortalWidth(ItemStack stack) {
    CompoundTag tag = stack.getTag();
    return tag == null ? 1 : Math.max(1, tag.getInt(TAG_WIDTH));
  }

  public static int getPortalHeight(ItemStack stack) {
    CompoundTag tag = stack.getTag();
    return tag == null ? 2 : Math.max(2, tag.getInt(TAG_HEIGHT));
  }

  public static int getPortalColour(ItemStack stack, boolean typeA) {
    CompoundTag tag = stack.getTag();
    String channel = tag == null ? "" : tag.getString(TAG_CHANNEL_NAME);
    if ("Atlas".equals(channel)) {
      return typeA ? 0x53A710 : 0x3E05D1;
    }
    if ("P-body".equals(channel)) {
      return typeA ? 0xF9D420 : 0x801234;
    }
    return typeA ? DEFAULT_BLUE : DEFAULT_ORANGE;
  }

  public static String getPortalKey(ItemStack stack, boolean typeA) {
    CompoundTag tag = stack.getTag();
    if (tag == null) {
      return "unknown:" + (typeA ? "a" : "b");
    }
    return tag.getString(TAG_UUID) + ":" + tag.getString(TAG_CHANNEL_NAME) + ":" + (typeA ? "a" : "b");
  }

  public static void setLastFired(ItemStack stack, boolean typeA) {
    stack.getOrCreateTag().putBoolean(TAG_LAST_FIRED, typeA);
  }

  private static CompoundTag createBaseTag(String uuid, String username, String channelName) {
    CompoundTag tag = new CompoundTag();
    tag.putString(TAG_UUID, uuid);
    tag.putString(TAG_USERNAME, username);
    tag.putString(TAG_CHANNEL_NAME, channelName);
    tag.putInt(TAG_WIDTH, 1);
    tag.putInt(TAG_HEIGHT, 2);
    tag.putInt(TAG_GRAB_STRENGTH, 4);
    tag.putBoolean(TAG_LAST_FIRED, true);
    return tag;
  }

  private void fire(Level level, Player player, ItemStack stack) {
    if (player == null || player.getCooldowns().isOnCooldown(this)) {
      return;
    }

    boolean typeA = !player.isShiftKeyDown();
    if (!level.isClientSide()) {
      ensureTags(stack, player);
      PortalProjectile.shoot(level, player, stack, typeA);
      setLastFired(stack, typeA);
      player.getCooldowns().addCooldown(this, 4);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), typeA ? PortalGunRegistries.PORTAL_GUN_FIRE_BLUE.get() : PortalGunRegistries.PORTAL_GUN_FIRE_RED.get(),
          SoundSource.PLAYERS, 0.2F, 1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.1F);
    }
  }
}
