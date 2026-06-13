package github.meloweh.portalgun.item;

import github.meloweh.portalgun.registry.PortalGunRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class LongFallBootsItem extends ArmorItem {
  public LongFallBootsItem(Properties properties) {
    super(PortalGunRegistries.LONG_FALL_ARMOR_MATERIAL, Type.BOOTS, properties);
  }

  @Override
  public boolean isEnchantable(ItemStack stack) {
    return true;
  }

  public static boolean isWearing(LivingEntity entity) {
    ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
    return feet.is(PortalGunRegistries.LONG_FALL_BOOTS.get());
  }
}
