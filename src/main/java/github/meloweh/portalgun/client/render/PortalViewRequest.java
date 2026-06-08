package github.meloweh.portalgun.client.render;

import github.meloweh.portalgun.server.PortalLinkManager.PortalEndpoint;
import net.minecraft.world.phys.Vec3;

record PortalViewRequest(int recursionDepth, String portalKey, PortalEndpoint source, PortalEndpoint destination, Vec3 sourceCameraPosition,
                         Vec3 destinationCameraPosition, Vec3 sourceLook, Vec3 destinationLook, Vec3 sourceUp,
                         Vec3 destinationUp, float partialTick, int maxRecursions, double sourceOpenScale) {
}
