package me.ichun.mods.portalgun.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import me.ichun.mods.portalgun.entity.PortalGunPortal;
import me.ichun.mods.portalgun.server.PortalLinkManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class PortalGunPortalRenderer extends EntityRenderer<PortalGunPortal> {
  private static final float EDGE_INSET = 0.02F;

  public PortalGunPortalRenderer(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public void render(PortalGunPortal portal, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    if (!PortalRenderHooks.isRenderingPortalView()) {
      boolean portalViewQueued = PortalPeekRenderer.renderPortalView(portal, partialTick);
      if (!PortalLinkManager.isPhysicalEndpointPresent(portal.level(), portal.asEndpoint())) {
        renderPortalSurface(portal, portalViewQueued, poseStack, buffer, partialTick);
      }
    }
    super.render(portal, entityYaw, partialTick, poseStack, buffer, packedLight);
  }

  @Override
  public @NotNull ResourceLocation getTextureLocation(PortalGunPortal portal) {
    return PortalBlockEntityRenderer.OUTLINE_TEXTURE;
  }

  private static void renderPortalSurface(PortalGunPortal portal, boolean portalViewQueued, PoseStack poseStack, MultiBufferSource buffer,
      float partialTick) {
    int colour = portal.getColour();
    float red = ((colour >> 16) & 0xFF) / 255.0F;
    float green = ((colour >> 8) & 0xFF) / 255.0F;
    float blue = (colour & 0xFF) / 255.0F;
    int width = portal.getPortalWidth();
    int height = portal.getPortalHeight();
    Direction facing = portal.getFacing();
    Direction extension = portal.getExtension();
    Direction widthDirection = PortalBlockEntityRenderer.portalWidthDirection(facing, extension);

    VertexConsumer open = portalViewQueued ? null : buffer.getBuffer(PortalRenderTypes.portal());
    VertexConsumer outline = buffer.getBuffer(RenderType.entityTranslucentEmissive(PortalBlockEntityRenderer.OUTLINE_TEXTURE));
    List<BlockPos> portalPositions = portal.getPortalPositions();
    double originX = Mth.lerp(partialTick, portal.xOld, portal.getX());
    double originY = Mth.lerp(partialTick, portal.yOld, portal.getY());
    double originZ = Mth.lerp(partialTick, portal.zOld, portal.getZ());
    for (int index = 0; index < portalPositions.size(); index++) {
      BlockPos pos = portalPositions.get(index);
      int widthIndex = index % width;
      int heightIndex = index / width;

      poseStack.pushPose();
      poseStack.translate(
          pos.getX() - originX,
          pos.getY() - originY,
          pos.getZ() - originZ);
      if (open != null) {
        PortalBlockEntityRenderer.drawPlane(open, poseStack.last(), facing, extension, widthDirection, widthIndex, heightIndex, width, height,
            EDGE_INSET, red, green, blue, 0.82F);
      }
      PortalBlockEntityRenderer.drawPlane(outline, poseStack.last(), facing, extension, widthDirection, widthIndex, heightIndex, width, height,
          0.0F, red, green, blue, 1.0F);
      poseStack.popPose();
    }
  }
}
