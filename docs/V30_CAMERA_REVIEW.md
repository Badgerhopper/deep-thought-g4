# V30 camera responsiveness review (2026-12-30)

Baseline: Freebuff's V30 release commit `0448a05c74e3a29bb89422654cb44eee418fd806` (branch `v26`, Android version 0.30.0). This review is independent of the aquarium and personality work. The existing app id, Android 6 minimum, version code/name, preferences, owner enrollment, saved aquarium and life journal are unchanged.

## Observed source issues and proposed corrections

- The NV21 preview stores V then U, but ShowAndTell read U then V. Its old synthetic test fixture had the same mistake. Fix both, test red/blue/yellow/green/purple and keep the existing thresholds.
- Show-and-tell was gated by the TFLite object-scanning buffer and shared its slow neural worker. Sample the existing preview on the inexpensive tracking worker at the existing 350 ms minimum interval. Keep it owner-recent, thermal/health gated, and require continuous covering rather than accumulating disconnected dark intervals. Reset in-flight observation state across camera session/orientation changes or unavailable input. Do not store or upload images.
- Publish fresh face detections/identity before the optional object scan so CPU-heavy object recognition cannot postpone an already completed face result. Do not accept a result older than 1.8 s.
- Use each fresh neural box only once to seed tracking, rather than repeatedly stamping an old box as a new direct detection. Use the same eye-height target as the software/template tracker. Reuse a trial rectangle and a 144-element patch array in the fallback search rather than allocating a fresh rectangle and float array for all 49 candidate offsets.
- Capture frame orientation at submission time; treat multiple currently visible people as unfamiliar, and do not block autonomous behavior indefinitely after those people leave. Reset the recent-owner window when stopping the camera.

## Verification

Local host tests: new regression (45 assertions and 6 integration checks), existing bond regression (corrected NV21 synthetic fixture), V26 companion checks (6,628), CoreTests (7,513), LifeTests (38,622), and all life-regression workflow steps completed successfully. The local Java compiler module was used via Java 21 with Java 8 source/target settings; the actual Android Gradle toolchain was unavailable. Changed Java files passed syntax parsing. Desktop rendering and policy tests do not establish physical camera accuracy, frame rate, thermal improvement or subjective animation quality.

## Physical acceptance test, before adopting

Install an APK produced using the existing permanent signing key over V30, not by uninstalling. Keep the current APK available. Do not clear app data.

1. Camera diagnostics: check a frontal owner, head turns and movement at the usual desk distance, departure/re-entry, and two people in view; a visitor must not receive owner-only replies.
2. With Object awareness off, hold a clearly colored red/blue/green object or cover and uncover the camera for roughly two seconds while recently recognized. Confirm reaction without enabling TFLite. A short cover should not trigger.
3. With object awareness on, repeat tracking and cup/phone tests. Compare recognition and face update delays with V30's Life Journal.
4. Exercise aquarium and Studio, then run a normal workday and overnight. Compare frame interval, temperature, journal memory and observed reaction cadence. Do not increase the existing temperature or runtime budget.
5. Confirm previous enrollment, fish/family, preferences and life journal survive the update.

If face tracking becomes worse, revert the isolated patch instead of changing owner similarity thresholds blindly. Objective measurements and a side-by-side phone test are required.
