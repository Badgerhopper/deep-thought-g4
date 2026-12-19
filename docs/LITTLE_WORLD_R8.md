# Companion world R8 — 0.19.2

Fourteen new non-aquarium performances, appended to Animation Studio after the existing aquarium previews. Existing row indexes, signing configuration, application ID, `life17` memory, owner enrollment, and thermal budgets are preserved.

## Behavior

- Discovery: retreats to 8% apparent size, inspects something, returns holding one of eight distinct keepsakes. A completion adds at most one discovery per phone-local date; collection uses a bounded eight-bit mask.
- Continuing workbench: a curved, shaded wheeled windmill contraption assembles in six completed sessions on distinct local dates. Wheels, upright, housing, rotor and working light appear progressively. Finished models are counted. Returning-owner presentations show the saved stage.
- Touch games: finger following, dodge-and-catch (a catch requires a hit on an actual drawn eye), and a short staring contest. In the staring contest the robot eventually blinks; the user can concede by tapping. **No human eye-blink detection is implemented or claimed.**
- Collection presentations, freeze and corner-peek tricks, lean/bump/temporary handprint, reflection chasing, amplitude-cadence conducting, returning-owner presentations, and two less frequent performances.
- Existing pretend-sleep/one-eye-peek/laugh remains available and autonomous.

The scheduler checks for idle time, stable owner presence and activity level >0. Nominal opportunities are 4–8 minutes apart, subject to existing scenes and recovery; at most ten completed new automatic performances per local date. Individual types have a 45-minute cooldown and avoid immediate repeats. Rare performances unlock after three observed shared days, then are separated by three observed shared days. Return greetings require over two minutes without recognized owner, three seconds of stable re-recognition, and a 30-minute persisted cooldown; recognition alone cannot prove someone physically left.

Projects only progress on completion, never on canceled scenes or Studio previews. Optional interaction with a completed scene nudges its existing bounded preference score, at most once per performance, and can establish a favorite keepsake. Explicit Encourage/Less of that works for the new IDs too. This is local preference adaptation, not training a general AI model.

Conducting needs sound awareness enabled, several regular amplitude onsets and idle time with owner present. It is a cadence heuristic, not music recognition. Constant noise, stale samples and generated audio during the feedback suppression period are excluded. The Studio conducting entry demonstrates the movement without requiring a microphone.

## Display and controls

Curved native-pixel paths, two reused shaders, independent round hands, and depth scaling avoid the legacy large-Canvas-scaling fish bug and mesh sorting costs. Scene clocks wait for visible focus, pause when hidden, and limit catch-up after a rendering stall. Quiet mode suppresses automatic scenes; Studio previews can still be inspected quietly. Long-press with little movement retains the existing menu gesture, including during a scene. Normal performances have no labels except brief touch-game instructions. Studio previews show their names.

Life Journal reports `Companion world R8`, action frames, workbench stage, finished models, keepsakes and shared moments. No surprise contents are enumerated in the normal Journal.

## Validation and limits

`LittleWorldRegression` covers all Studio mappings, bounded poses, focus/stall timing, completion versus cancellation, project/local-day limits, saves/reloads, touch hit/miss, return gating, daily/rare caps, feedback, cadence expiration and a seeded 21-day simulation. `test_little_world.py` draws every scene at three resolutions and all six project stages, checks finite native coordinates, Canvas state and shader reuse, and verifies Main integration entry points. Existing aquarium, life-engine and geometry suites are retained.

Desktop raster samples were inspected for prop layout; the samples approximate the base eyes and do not validate Android eye rendering. Android compilation and the device test are separate checks. Headless contracts do not establish LG G4 frame rate, visibility in room lighting, or correct GPU output. Existing warm-battery redraw/camera rules are unchanged.
