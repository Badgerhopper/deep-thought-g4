# Aquarium shared play
Builds on the angelfish family and approved Mon–Fri9AM/1PM routine. No new sensors, camera models, network or permissions.
Three short performances:
- Curious fish: the existing round community fish approaches the eyes, which follow it, briefly squint and chuckle. Parents and brood-guarding remain untouched.
- Glass reply: a user tap attracts fish; the companion turns toward it, reaches with a dot hand and gives two small visual taps. Touch debounce700ms. Engaging an automatic visit keeps the aquarium open, with the existing × and hold/release menu exit.
- Glass wipe: a small localized spot is wiped with a cloth and independently adjusting dot hand. Native pixel coordinates retain the Android6 path-scaling fix.
Each lasts5–7seconds. Automatic first moment waits4.5–6seconds into a visit, needs owner recognized and quiet off; manual tanks wait60–90seconds between automatic moments. Only one fits an ordinary20second visit. No other hobby starts while the aquarium is active.
Feeding cancels ordinary moments and blocks new ones for16seconds from feed start, without consuming another meal or moving the9AM/1PM slots. Menu/pause/tank closure cancel without recording completion.
Animation studio adds Aquarium: curious fish / answer a tap / glass wipe. A preview plays once. Its brief demonstration defers real feeding until the preview completes, then restores normal feeding immediately. It does not accelerate the family story.
Pure model AquariumPlay owns timing, fish targeting and bounded eye offsets. No Android graphics dependency. Canvas artwork reuses WorldArt paths, paints and hand/ripple primitives; fish shading and angelfish family drawings remain separate.
Ephemeral play state is not restored halfway through a performance. life17 preserves only aquarium.play.completed along with the existing family/feeding keys. Existing applicationId, signing and owner enrollment remain unchanged.
Validation: autonomous/owner gating; cooldowns; warm-cadence poses and recovery for all3 acts; tap debounce; feeding preemption; closure; preview handoff; drawing-contract coverage for each act, cached shaders and balanced Canvas. Physical G4 appearance and gesture feel still require testing.
