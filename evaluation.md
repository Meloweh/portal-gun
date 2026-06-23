# Portal Collision Performance Evaluation

This document summarizes which performance improvements can be made without changing intended mod behavior, and which shortcuts would risk breaking core portal features.

## Doable Improvements

| Improvement | Behavior Impact | Feature Integrity |
| --- | --- | --- |
| Remove `refreshPortalBlockEntities()` from the collision hot path | Normal movement stops scanning blocks during every collision check. | Safe if portal registration is reliable. |
| Keep portal registration event-driven | Portals are known from placement, removal, chunk load, and server restore. | Safe and matches the expected design. |
| Add a conservative collision cache | Collision checks first ask whether the tested block is near a portal passage. | Safe if exact geometry still decides the final result. |
| Keep exact collision-passage math unchanged | Players, mobs, and blocks still pass through the same portal area as before. | Very safe. |
| Keep teleport and crossing logic unchanged | Seamless transition, movement transform, and destination handling stay the same. | Very safe. |
| Remove `refreshPortalEntities()` from collision checks too | Entity-backed portals are not rediscovered during entity movement. | Safe if entity portals register when created or ticked. |
| Add cache invalidation on endpoint add, remove, and clear | Prevents stale portal collision data. | Safe and necessary. |
| Add debug validation or logging around cache misses | Helps catch missing registration without changing gameplay. | Safe. |

## Doable But Needs Care

| Improvement | Behavior Impact | Feature Integrity |
| --- | --- | --- |
| Remove per-player portal refresh from server tick | Less background self-healing if registration fails. | Safe only after cache lifecycle is proven. |
| Throttle per-player refresh instead of removing it | Keeps fallback recovery but reduces cost. | Low risk. |
| Use a block-position-to-endpoint cache instead of only a set | Faster when many portals exist. | Safe if conservative. |
| Cache wider than strictly needed around portal openings | Slightly more endpoint checks than ideal, but avoids false negatives. | Safe and preferred. |
| Cache tightly around the portal opening | Faster, but can accidentally reject large or fast entities. | Risky unless tested well. |

## Breaking Improvements

| Improvement | Behavior Impact | Feature Integrity |
| --- | --- | --- |
| Skip portal collision for non-player entities | Mobs, falling blocks, grabbed blocks, and some objects may stop traversing portals correctly. | Breaks core behavior. |
| Cache only literal portal block positions | Entities may collide with the wall around the portal instead of passing through. | Breaks seamless traversal. |
| Let the cache decide collision without exact geometry | May remove collision from wrong blocks or fail near valid portals. | Breaks correctness. |
| Remove endpoint refresh without reliable registration lifecycle | Existing portals may become invisible to traversal and collision systems. | Breaks portals in edge cases. |
| Change `findFirstPortalCrossing` or teleport transform math | Portal reflection, aiming through portals, grabbed-block handoff, and seamless transition may change. | High risk. |
| Restrict collision suppression to players | Improves performance but removes mob and block traversal behavior. | Intentional feature loss. |

## Recommended Path

1. Remove collision-time block and entity refresh.
2. Keep current teleport, crossing, and exact collision math unchanged.
3. Add a conservative cache as a prefilter only.
4. Keep non-player traversal intact.
5. Test players, mobs, falling blocks, grabbed blocks, old saved portals, and chunk-loaded portals.
