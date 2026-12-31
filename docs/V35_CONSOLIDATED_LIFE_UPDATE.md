# Deep Thought G4 — V35 Consolidated Life Update

Foundation: `build/v31-life-refinement` (commit `7677139`) with Freebuff's V32–V34 work from `build/v31-polish` (commit `df9ddd5`) integrated selectively. The original branches are unchanged.

## Changelog

### Personality and mood
- Persistent moods from time of day, fatigue, familiarity, noise, frustration and gentle interaction (refinement base).
- Unpredictable mornings: tired, dry/grumpy or pleasant; morning grumpiness eases gradually with waves and touch (no instant reset).
- Dry British humour, wit, snark and quiet presence kept; expanded context, hobby, milestone and mood voice pools with anti-repetition memory.
- Quiet company moments and calm memories only after a real quiet moment is recorded.

### Animation and body language
- Three yawn styles (small, medium, largest) with different lengths and head/eye poses.
- Yawn mouth now opens and closes physically: the mouth oval and stroke grow and shrink with the yawn envelope instead of fading a fixed shape.
- Fixed negative eye height in the largest yawn: eye shut amount is clamped to 0.90 so eye height never inverts (shared `ArtificialLife.yawnEyeShut` used by the renderer and tests).
- Competing face/head gestures no longer overlap: yawn has priority; calm, nap, wake stretch, greeting, goodbye, daily rhythm, touch and idle gestures are gated so only one plays at a time; idle gestures never repeat twice in a row and have longer unpredictable gaps; daily rhythm timing is less clockwork.
- Sleepy eyes, blink timing (chosen once per blink in the refinement base), wake stretch, sighs, smirks and subtle idle moves retained; expressions transition through existing smoothing and short envelopes.

### Recognition and awareness
- Owner enrollment and recognition data preserved.
- Stable recognition before greeting (900 ms), tracking flicker does not replay the greeting, genuine absence is distinguished from a brief look-away, smooth eye tracking retained.
- Sound, touch, object, waving and environment reactions retained; strangers stay anonymous with shy/awkward reactions.

### Aquarium
- Refinement timeline kept: day 7 pairing, 15 leaf, 25 eggs, 28 hatching, 33 free-swimming, 50 juveniles, 75–90 maturity; one credit per local day after 20 minutes foreground; single authoritative timeline; protective parenting, fish habits, 9 AM/1 PM workday feeds and migration from earlier timelines retained.
- No fabricated aquarium memories or observations.

### Performance and compatibility
- Temperature-aware aquarium prewarm, blink timing per blink, reusable graphics and no new workers retained.
- No new per-frame allocations in the changed yawn/gesture code.
- appId `com.deepthought.g4`, minSdk 23, targetSdk 28, permanent signing key, enrollment, preferences, memories and aquarium saves preserved.

### Tests added
- `tests/com/deepthought/g4/V35UpdateRegression.java`: yawn styles and durations, eye-height clamp, mouth open/close envelope, naps (start, gentle wake, wake stretch and yawn), gradual morning mood, idle gesture variety/anti-repeat, grounded calm memory, aquarium migration from both earlier timelines at every milestone and midpoint, and a 2-day bounded simulation with memory growth check.
- Face rendering contract checks for yawn mouth scaling, eye-height clamp and gesture conflict gating.

## Known limitations
- All checks run on desktop/CI compilers and raster stubs; they do not prove appearance or timing on the LG G4 VS986. Physical phone testing is still needed.
- Mood, yawn and gesture changes are intentionally subtle; exact musicality of timing on the phone is untested.
