# V31 life refinement

Based on Freebuff's V31 polish commit `210c11f88f437c574399378d6837a3a752c7a6e3`. No changes to package identity, Android 6 support, update signing, owner enrollment or existing preferences. This is an isolated candidate, not a merge into the Freebuff branch.

## Character
* Short natural observations instead of explicit affect names and daily status reports. Mood expressions briefly appear on the mouth; lasting moods live in the eye posture and the existing drive system. The longer reflection only uses recent actual activities or tank visits, and is limited to one per local day.
* Friendly interaction reduces morning grumpiness gradually, with a 45-second limit on the additional mood lift. Recognition must remain stable for 900 ms to acknowledge a return; brief tracking losses cannot replay the greeting. Real new contact after a 30-second absence is eligible.
* Mood-dependent blink intervals and lengths are chosen once per blink, not once per draw. Two short camera covers must be a deliberate pair; unrelated darkness and too-short flicker are not peekaboo.

## Aquarium
* One earned family progress day requires 20 minutes of active foreground app time, at most one credit per local day. Stalled frames, paused time, and offline gaps do not count.
* Progress day 7: pair; 15: leaf; 25: eggs; 28: hatch; 33: free-swimming young; 50: juveniles; 75: family of four, with gradual growth until 90. These are earned days, not calendar promises. Both prior timelines are mapped once to equivalent developmental stages without taking the visible family backwards. A previously credited local day cannot be credited again on upgrade. One parent stays close to the free-swimming young while the other patrols and can approach food.
* Art and family dialogue consume the same stage. The real meal timestamp survives restarts and tank visits; feeding is followed by species-specific rest for up to 15 minutes. An automated feeding visit stays open 36 seconds, regular visits stay 20 seconds; preview meals do not change the feeding records. The existing two workday feeding windows remain unchanged.
* The cached fish art only starts building in a cool, healthy, foreground idle period or on cool tank entry. Until the cache is ready the vector path is retained. No additional neural model or always-running aquarium worker is added.

## Verification and limits
Host checks cover all old V31 family stages and save migration, 90 daily credits, 36,000 bounded fish poses, feeding/rest persistence, the workday simulation, recognition flicker, short expression timing, and camera cover exclusions. The existing broader CI suite remains enabled. Desktop drawing contracts are not visual or frame-rate measurements on the LG G4. An in-place install and an overnight warm-device check are still required; do not uninstall to update. Rolling back to either prior timeline after conversion can reinterpret progress days, so avoid rollback without a compatible save backup.
