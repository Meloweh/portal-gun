# Deferred Issue: Iris Shaderpack Portal Frame Rendering

## Status

Unresolved. Multiple approaches were attempted for the portal frame shader with Iris shaderpacks, but none produced a complete fix.

## Observed Behavior

- With Iris shaderpacks, portal frame shaders are visible on the first portal frame but not reliably visible in recursive portal views.
- Earlier attempts to force the frame overlay into later render stages did not fix recursive frame visibility.
- One attempted fix made portal frame shaders disappear in general.
- Another attempted fix made frames visible through solids.
- A late Iris final-pass replay approach caused bad behavior:
  - recursive frame visibility still did not improve,
  - debug logging spammed `PortalIrisFrameDebug`,
  - after deleting portals and placing a new one, the entire view went black.
- Skipping `PortalGunPortal` in Immersive Portals' Iris renderer avoided that renderer path but also removed the portal reflection/view entirely, so that approach is invalid.

## Current State

- The broad skip of `PortalGunPortal` in `PortalRenderer` was reverted.
- The invasive Iris final-pass replay code was removed.
- Portal reflections should be restored through Immersive Portals' normal renderer path.
- The only retained render-adjacent fix from this round is using the active Minecraft camera in `PortalGunPortalRenderer` and treating the custom portal stencil renderer as a portal-view context for overlay occlusion.

## Useful Log Clues

The black-screen test log showed the problematic path inside Immersive Portals' Iris renderer:

- `IrisPortalRenderer.onBeforeHandRendering`
- `IrisPortalRenderer.renderPortals`
- `IrisPortalRenderer.doRenderPortal`
- `PortalRenderer.renderPortalContent`
- `MyGameRenderer.renderWorldNew`
- `LevelRenderer.renderLevel`

The same log also showed Iris shaderpack uniform warnings, including unresolved `BIOME_PALE_GARDEN` and `centerDepthSmooth`, and Euphoria Patcher expecting a newer Complementary shaderpack than was installed.

## Failed Approaches

1. Drawing the portal frame after normal portal render stages.
   - Did not make recursive frames visible under the tested Iris shaderpack.

2. Relaxing the occlusion/depth behavior for water and partial obstruction.
   - Caused either over-culling or frame visibility through solids.

3. Deferring frame overlays into Iris' final pass and replaying them with direct OpenGL shader setup.
   - Did not fix recursion.
   - Added noisy debug logging.
   - Was correlated with a black-screen regression.

4. Filtering `PortalGunPortal` out of Immersive Portals' Iris renderer.
   - Prevented the portal reflection/view from rendering at all.

## Next Things To Try Later

- Investigate whether Immersive Portals' Iris renderer exposes a per-recursion callback where the frame can be drawn before compositing each recursion layer.
- Avoid direct final-pass replay unless the exact framebuffer, depth, stencil, and projection state are proven for each recursion layer.
- Test against a clean Iris shaderpack setup without Euphoria Patcher/version mismatch first, then retest with the problematic pack.
- Consider a dedicated compatibility mode for portal-gun portals under Iris that keeps Immersive Portals' content render but draws frame geometry inside each `PortalRendering.pushPortalLayer` scope.
