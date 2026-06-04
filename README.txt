PortalGun Migration Verification Checklist
=========================================

Use this checklist after each 1.20.1 migration slice and again before calling the migration complete.
Mark a feature as confirmed only after testing it in-game on the migrated branch.

Current migration baseline
--------------------------
[x] Mod launches on 1.20.1 client.
[x] Mod loads in an integrated singleplayer world.
[x] No PortalGun-specific registry, model, texture, recipe, or sound errors in latest.log.
[ ] Existing 1.12.2 behavior is intentionally matched or any changed behavior is documented.

Items and models
----------------
[ ] Portal Gun item exists in the creative inventory.
[ ] Portal Gun item has the correct inventory icon.
[ ] Portal Gun item uses the intended 3D item model.
[ ] Portal Gun item model uses the correct texture, not the vanilla block atlas fallback.
[ ] Portal Gun renders correctly in first person.
[ ] Portal Gun renders correctly in third person.
[ ] Portal Gun offset on the player's arm is correct in third-person/F5 view.
[ ] Portal Gun 3D model texture is correct in all held/rendered contexts.
[ ] Portal Gun light source/glow effect renders correctly.
[ ] Portal Gun small orange LED renders correctly.
[ ] Portal Gun equip, idle, shoot, and grab-fail shake animations work.
[ ] Portal Gun custom player arm holding transform is correct while equipped.
[ ] Portal Gun 3D item slot offset is correct.
[ ] Portal Gun NBT/channel tooltip data is preserved.
[ ] Portal Gun cursor indicator renders and updates correctly while holding the Portal Gun.
[ ] Ender Pearl Dust item model and texture work.
[ ] Miniature Black Hole item model and texture work.
[ ] Crafting recipes work and produce usable item stacks.

Portal shooting and projectiles
-------------------------------
[ ] Portal gun input fires the correct blue/orange shot.
[ ] Temporary right-click/sneak-right-click firing bridge is replaced with the original configurable mouse/key handling.
[ ] Shot projectile or bubble effect is visible.
[ ] Shot projectile has the expected sounds.
[ ] Shot collision works on valid portal surfaces.
[ ] Invalid surfaces reject portal placement and play the invalid sound/effect.
[ ] Portal placement works on floors, ceilings, and all wall directions.
[ ] Portals can be shot through the other portal if that feature is enabled.
[ ] Config options for shot range, glass, liquid, and chunk loading are honored.

Portal blocks and visibility
----------------------------
[ ] Temporary visible portal marker is replaced by the real multi-block portal placement/rendering system.
[ ] Portal blocks are placed at the expected location and orientation.
[ ] Portal outline/open/close textures render correctly.
[ ] Portal visibility works from both sides where applicable.
[ ] Portal visibility does not disappear prematurely at close range.
[ ] Portal rendering works for north/south and east/west portal orientations.
[ ] Portal rendering works for floor and ceiling portals.
[ ] Portal reflection/see-through view works when enabled.
[ ] Portal reflection/see-through view disables cleanly when disabled.
[ ] Portal recursion count is configurable.
[ ] Portal recursion alignment remains correct in first person.
[ ] Portal recursion alignment remains correct in third-person/F5 camera modes.
[ ] Portal recursion remains synchronized when the F5 camera is blocked by walls/floor/ceiling.
[ ] Portal rendering remains performant while moving and while placing portals through portals.

Entity and player portal rendering
----------------------------------
[ ] Player portal cutout renders correctly while partly inside a portal.
[ ] Mob portal cutout renders correctly while partly inside a portal.
[ ] Item/block portal cutout renders correctly where applicable.
[ ] Cutout brightness matches the non-cutout entity brightness closely.
[ ] Player dummies do not duplicate in the same recursion level.
[ ] Mob dummies do not duplicate in the same recursion level.
[ ] Player dummies render in deeper recursion levels according to the configured recursion count.
[ ] Mob dummies render in deeper recursion levels where expected.
[ ] Player/mob dummy rotation matches the portal transform.
[ ] Player/mob dummy position does not lift or drift based on camera pitch.
[ ] Player-held item transforms, including custom Portal Gun arm transforms, render correctly in portal views.

Teleportation and physics
-------------------------
[ ] Player handoff occurs very close to the portal plane without a visible gap.
[ ] Player exits very close to the exit portal plane without a visible gap.
[ ] Player orientation is transformed correctly after teleporting.
[ ] Player velocity is preserved through portal handoff.
[ ] Repeated floor-to-floor falling portal loops preserve expected bounce height.
[ ] Mobs teleport through portals cleanly.
[ ] Mob position after handoff does not introduce a height offset/fall jitter.
[ ] Items teleport through portals where expected.
[ ] Blocks/entities do not get stuck in portal collision volumes.

Grab feature
------------
[ ] Grab key input is registered and configurable.
[ ] Blocks can be grabbed.
[ ] Mobs can be grabbed.
[ ] Grabbed blocks move smoothly without jitter.
[ ] Grabbed mobs follow with low trailing lag.
[ ] Grabbed blocks do not sink down while actively held.
[ ] Releasing a block while standing on it does not trap the player.
[ ] Throwing grabbed mobs preserves throw velocity.
[ ] Throwing grabbed blocks preserves expected throw velocity.
[ ] Grab fail shake animation triggers when there is nothing to grab.
[ ] Grab sounds start, loop, stop, and fail correctly.

Moon portal feature
-------------------
[ ] Moon portal creation is controlled by config.
[ ] Shooting upward under valid sky/night conditions creates the moon endpoint.
[ ] Mobs sucked into the moon portal disappear cleanly.
[ ] Items are sucked into the moon portal.
[ ] Players sucked into the moon portal are teleported to Y -500.
[ ] Moon portal suction range obeys config.
[ ] Moon portal does not leave dead/ghost entities in front of the portal.
[ ] Moon portal particle effects are either disabled or intentionally reimplemented.

Networking, persistence, and multiplayer
----------------------------------------
[ ] Portal channel data is synced from server to client.
[ ] Portal indicators update correctly for both portal colors.
[ ] Portal data persists across world save/reload.
[ ] Multiple players can use separate channels without collision.
[ ] Global Portal Guns behave consistently across players.
[ ] Dedicated server starts without client-only class crashes.
[ ] Client joins a dedicated server with the mod installed.
[ ] Network packets reject invalid state safely.

Config and compatibility
------------------------
[ ] Config file is generated in the expected 1.20.1 location/format.
[ ] Existing key config entries are migrated or replaced intentionally.
[ ] Old dependency checks remain removed for standalone behavior.
[ ] Missing optional dependencies do not prevent launch.
[ ] Logging is useful for portal placement/rendering failures without spamming normal play.

Performance and regression checks
---------------------------------
[ ] Normal play has no steady portal-render lag.
[ ] Looking through recursive portals does not create large lag spikes.
[ ] Shooting a portal through another portal does not create a large lag spike.
[ ] Portal rendering does not leak framebuffer/render resources over time.
[ ] Latest.log remains free of repeated PortalGun warnings/errors during normal use.
