package github.meloweh.portalgun.item;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import github.meloweh.portalgun.client.render.PortalGunClientItemExtensions;
import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class PortalGunItem extends Item {
  private static final String TAG_UUID = "uuid";
  private static final String TAG_USERNAME = "username";
  private static final String TAG_CHANNEL_NAME = "channelName";
  private static final String TAG_WIDTH = "width";
  private static final String TAG_HEIGHT = "height";
  private static final String TAG_GRAB_STRENGTH = "grabStrength";
  private static final String TAG_LAST_FIRED = "lastFired";
  private static final String GLOBAL_OWNER = "Global";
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
  public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
    return false;
  }

  @Override
  public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
    return true;
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BOW;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity entity) {
    return 72000;
  }

  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    CompoundTag tag = getPortalGunTag(stack);
    if (tag == null) {
      tooltip.add(Component.translatable("portalgun.info.newPortalGun").withStyle(ChatFormatting.GRAY));
      return;
    }

    String ownerName = tag.getString(TAG_USERNAME);
    if (GLOBAL_OWNER.equals(ownerName)) {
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

    CompoundTag oldTag = getPortalGunTag(oldStack);
    CompoundTag newTag = getPortalGunTag(newStack);
    if (oldTag == null || newTag == null) {
      return oldTag != newTag;
    }

    return !oldTag.getString(TAG_UUID).equals(newTag.getString(TAG_UUID))
        || !oldTag.getString(TAG_CHANNEL_NAME).equals(newTag.getString(TAG_CHANNEL_NAME));
  }

  public static ItemStack createGlobalStack(Item item, String channelName) {
    ItemStack stack = new ItemStack(item);
    setPortalGunTag(stack, createBaseTag(GLOBAL_OWNER, GLOBAL_OWNER, channelName));
    return stack;
  }

  public static boolean isPortalGun(ItemStack stack) {
    return !stack.isEmpty() && stack.getItem() == PortalGunRegistries.PORTAL_GUN.get();
  }

  public static void setRandomTags(ItemStack stack, Player player) {
    UUID uuid = player.getGameProfile().getId();
    String uuidString = uuid == null ? "Unknown" : uuid.toString().replace("-", "");
    setPortalGunTag(stack, createBaseTag(uuidString, player.getName().getString(), "Random Channel #" + stack.hashCode()));
  }

  public static CompoundTag ensureTags(ItemStack stack, Player player) {
    CompoundTag tag = getPortalGunTag(stack);
    if (tag == null) {
      setRandomTags(stack, player);
      tag = getPortalGunTag(stack);
    }
    else if (GLOBAL_OWNER.equals(tag.getString(TAG_UUID))) {
      setOwnerTags(tag, player);
      setPortalGunTag(stack, tag);
    }
    return tag;
  }

  public static int getPortalWidth(ItemStack stack) {
    CompoundTag tag = getPortalGunTag(stack);
    return tag == null ? 1 : Math.max(1, tag.getInt(TAG_WIDTH));
  }

  public static int getPortalHeight(ItemStack stack) {
    CompoundTag tag = getPortalGunTag(stack);
    return tag == null ? 2 : Math.max(2, tag.getInt(TAG_HEIGHT));
  }

  public static int getGrabStrength(ItemStack stack) {
    CompoundTag tag = getPortalGunTag(stack);
    return tag == null ? 4 : Math.max(1, Math.min(4, tag.getInt(TAG_GRAB_STRENGTH)));
  }

  public static int getPortalColour(ItemStack stack, boolean typeA) {
    CompoundTag tag = getPortalGunTag(stack);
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
    CompoundTag tag = getPortalGunTag(stack);
    if (tag == null) {
      return "unknown:" + (typeA ? "a" : "b");
    }
    return tag.getString(TAG_UUID) + ":" + tag.getString(TAG_CHANNEL_NAME) + ":" + (typeA ? "a" : "b");
  }

  public static void setLastFired(ItemStack stack, boolean typeA) {
    CompoundTag tag = getOrCreatePortalGunTag(stack);
    tag.putBoolean(TAG_LAST_FIRED, typeA);
    setPortalGunTag(stack, tag);
  }

  public static boolean lastFiredBlue(ItemStack stack) {
    CompoundTag tag = getPortalGunTag(stack);
    return tag == null || tag.getBoolean(TAG_LAST_FIRED);
  }

  @Nullable
  private static CompoundTag getPortalGunTag(ItemStack stack) {
    CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
    return customData == null || customData.isEmpty() ? null : customData.copyTag();
  }

  private static CompoundTag getOrCreatePortalGunTag(ItemStack stack) {
    CompoundTag tag = getPortalGunTag(stack);
    return tag == null ? new CompoundTag() : tag;
  }

  private static void setPortalGunTag(ItemStack stack, CompoundTag tag) {
    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
  }

  private static void setOwnerTags(CompoundTag tag, Player player) {
    UUID uuid = player.getGameProfile().getId();
    tag.putString(TAG_UUID, uuid == null ? "Unknown" : uuid.toString().replace("-", ""));
    tag.putString(TAG_USERNAME, player.getName().getString());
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
}
