# V25 companion foundations

Purpose: simpler, personality-led normal life instead of a rotation of props.
The aquarium and its existing saved fish family, feeding slots, progress and
enrollment remain untouched. Craft activities remain in Studio. Reading and
stargazing are an optional (default-off) interaction setting.

## Device pipeline
- Camera thermal stop remains at 42 C; a heat-latched camera resumes below
  39 C. A stopped non-heat-latched camera may recover while warm. Preview
  stalls and camera errors use bounded backoff, independently of identification.
  A live preview with a delayed worker is distinguished from a failed preview.
  No hot camera restart bypasses the thermal limits.
- Prefer a supported modest preview FPS range, falling back to the original
  configuration if the driver rejects it. Existing recognition cadence and
  camera thermal limits remain in place. Old analysis/vision results are not
  stamped as fresh just because computation finished late.
- Two confirmations for large tracking jumps, softer vertical mapping, short
  holds then release. Normal eyes go through a single final common-center
  solver with acceleration limits, fitted rotated extents and padding. The
  unblinked eye envelope is used to prevent lurches near a boundary on opening.
  Explicit manual scenes and deliberate offscreen surprises keep choreography.

## Behavior
- Default intentions choose companionship, exploration, rest, withdrawal,
  contemplation, play and aquarium care; craft activities no longer pursue
  work urges by default. Scheduled meals bypass casual aquarium cooldowns.
- Satisfying a playful impulse reduces its drive, commits its visible
  choreography, and reserves a multi-minute recovery window. Recent style
  memory discourages the same joke twice in succession. Fake nap/peek,
  retreat/rush and curious lean use shared pose state, not props.
- Slower changing drives and post-goal cooldowns discourage ping-ponging.
  Physical presence is driven by actual available stillness instead of
  continuous new movements. Sound and contact still provoke reactions.
- Cyan/base color returns after brief recognition accents; actual irritation
  and other meaningful events can change it. Recent exact remarks do not
  repeat immediately. Dialogue size remains configurable.

## Verification
Pure Java tests exercise camera start/stall/thermal/recovery policy, rotation
and clipping under extreme geometry, acceleration, uncertain identity, stale
samples, 11/15/30 fps simulated pose timing, daily intent variation and feeding.
Android CI compiles actual integration. Physical G4 camera-driver behavior,
temperature and subjective appearance remain device-test requirements.
