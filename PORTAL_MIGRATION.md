# Portal 1.21.1 Migration Notes

The `temp/working_portals` reference is Immersive Portals for NeoForge 1.21.1. It is not a small rendering utility; its portal correctness comes from several coupled systems. The PortalGun port should migrate those ideas in controlled standalone slices instead of adding Immersive Portals as a dependency.

## Already Applied

- Project build updated to NeoForge 1.21.1 and Java 21.
- Existing 1.20.1 portal peek renderer disabled as a stub so broken black/offset rendering is not treated as the target implementation.
- Portal teleport math started moving toward Immersive Portals' model:
  - portal-local coordinates;
  - local ray crossing from front side to back side;
  - shared point, velocity, and look-vector transform helper.

## Standalone Rules

- Do not add cloth-config or AutoConfig. Replace Immersive Portals config classes with PortalGun config defaults or small internal constants.
- Do not import Sodium, Iris, Flywheel, Pehkui, Cardinal Components, or peripheral features as hard dependencies.
- Keep PortalGun portals created by the portal gun. Do not import Immersive Portals commands, custom portal generation, nether portal generation, debug screens, or unrelated block manipulation features.
- Prefer extracting small concepts/classes over copying whole packages unless their dependencies are audited first.

## Immersive Portals Systems To Port

- Portal state and geometry:
  - `PortalState`
  - rectangular portal shape ray tracing
  - point/vector transforms
- Teleportation and collision:
  - crossing detection from local coordinates;
  - destination-side velocity/rotation transform;
  - cross-portal collision clipping for blocks adjacent to the portal plane.
- Rendering:
  - stencil or framebuffer portal area renderer;
  - recursive render-state stack;
  - camera/world render context switch;
  - clipping plane for terrain/entities behind the destination portal;
  - cross-portal entity rendering for partial cutouts.
- Chunk/world visibility:
  - ensure destination chunks are visible/renderable before portal recursion renders terrain;
  - avoid optional Sodium/Iris code paths.

## Next Slice

Port a minimal vanilla renderer stack:

1. Create a PortalGun portal render state object equivalent to a small subset of Immersive Portals' `PortalState`.
2. Add renderer hooks around `GameRenderer.renderLevel` and `LevelRenderer.renderLevel` for prepare/render/finish.
3. Render the portal rectangle into stencil, clear depth only inside the stencil, render destination world with transformed camera, restore depth, and clamp stencil.
4. Keep recursion configurable through the existing PortalGun config.
