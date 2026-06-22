package github.meloweh.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Consumer;
import github.meloweh.portalgun.item.PortalGunItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public final class PortalGunClientItemExtensions {
  private PortalGunClientItemExtensions() {}

  public static void initializePortalGun(Consumer<IClientItemExtensions> consumer) {
    consumer.accept(new IClientItemExtensions() {
      private final PortalGunItemRenderer renderer = new PortalGunItemRenderer();

      @Override
      public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return this.renderer;
      }

      @Override
      public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
        return PortalGunItem.isPortalGun(itemStack) ? HumanoidModel.ArmPose.BOW_AND_ARROW : null;
      }

      @Override
      public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
        if (!PortalGunItem.isPortalGun(itemInHand)) {
          return false;
        }

        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

        float raise = 1.0F - Mth.clamp(equipProcess, 0.0F, 1.0F);
        float easedRaise = Mth.sin(raise * Mth.PI / 2.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-4.0F * easedRaise));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 3.0F * easedRaise));
        poseStack.translate(side * -0.03F * easedRaise, 0.03F * easedRaise, 0.02F * easedRaise);
        return true;
      }
    });
  }

  public static void initializeMiniatureBlackHole(Consumer<IClientItemExtensions> consumer) {
    consumer.accept(new IClientItemExtensions() {
      private final MiniatureBlackHoleItemRenderer renderer = new MiniatureBlackHoleItemRenderer();

      @Override
      public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return this.renderer;
      }
    });
  }
}
