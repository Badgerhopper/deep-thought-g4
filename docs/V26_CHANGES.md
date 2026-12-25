# Deep Thought G4 V26

Source base: V25.0, commit `1dba1d8b562d727dd6a9edc804018da7f13f8a4d`.
This branch: `v26`.

## V26.1 — Inner voice and continuity

- `ArtificialLife` now has a quiet inner voice. When the owner is near and no action is running, he sometimes says what is actually on his mind. The line comes from his current need: company, rest, investigating, a project, play, the fish, space or quiet thought.
- The current need also sets his tone. `ArtificialLife.publish` writes the need tone into shared memory. `Personality` uses that tone for the daily mood while it is fresh. When the tone is stale, the old daily clock applies again. In living mode this replaces the random mood layer.
- `CharacterBeat` now waits while the foreground mind is speaking or performing (play, care, rest). Pantomime bits no longer run as a parallel playlist.
- Continuity: completed projects, feeding and tank visits are remembered. After a long absence he can mention what he actually did. An interrupted project becomes an unfinished thought that he shares later. Wording does not repeat inside the recent-said history, and that history survives a restart.
- No new permissions, models, network, or storage. All new keys live in the existing `LifeEngine` memory.
- Tests: `V26CompanionRegression` now checks quiet-voice cadence, wording length, restart memory, unfinished thoughts, return memory, tone handoff, and `CharacterBeat` gating. The existing `ArtificialLifeRegression`, `CompanionFoundationRegression`, `CharacterBeatRegression`, `PersonalityRegression` and `ContinuousLifeRegression` checks still pass.

## What changed in this pass

### Contextual dialogue instead of a shuffle bag
- New `DialogueComposer` class (inside `Personality.java`) builds short remarks from real context only: time of day, workday window, daily mood, owner familiarity, play drive and recent wording.
- Workday rhythm windows match the owner schedule: morning start 7:00, coffee 8:30, break 9:00, lunch 12:00, break 15:00, end of workday 16:00. Windows open only sometimes, varied by day, so the same remark does not happen every day.
- Each remark category has a persisted cooldown. The last 8 wordings are kept in `LifeEngine` memory, so wording does not repeat after a restart.
- `Personality.choose` now asks the composer first. The old pools stay as a fallback and are still used for naps, noise and waking.
- Remarks are one line and at most 72 characters. They stay inside the existing `DialogueLayout` 3-line reading window.
- No network. No microphone or camera data leaves the phone.

### Version and workflow
- App version is 0.26.0 (versionCode 36). Application ID, minSdk 23, targetSdk 28, models, permissions and signing method are unchanged.
- The APK workflow now reads `versionName` from `app/build.gradle` instead of a second hardcoded copy.
- New workflow `v26-regression.yml` runs the V26 checks on push.

## Audit findings
- V25 already contains the thermal guard (stop at 42 C, resume below 39 C), preview stale-frame restart, motivation cooldowns, play-style rotation and normal eye bounds. This pass did not bypass or replace them; V26 checks lock those limits.
- `OfficeLife` still holds an older shuffled thought bag and timed events. It is left in place for now because the Studio and caption layout still reference its text. Moving its callers to the contextual composer is the next dialogue step.
- Free remarks previously came only from fixed pools in `Personality`; that path is now contextual. Noise, wake and nap replies still use the short pools.
- The large `MainActivity` camera, overlay and attention wiring was not edited in this pass. It needs a full review with a working local toolchain and phone logs.

## V26 regression checks (`tests/com/deepthought/g4/V26CompanionRegression.java`)
- Composer output is short and single-line across moods and times.
- Coffee and lunch windows can be noticed, and routine remarks do not happen every workday.
- No immediate repeat and no repeat inside the 8-line history; history survives a restart.
- V25 keys survive migration and the daily remark path works on migrated state.
- Camera thermal stop/hold/resume hysteresis is preserved.
- Eye center stays on screen, scale is bounded, fast-move acceleration is limited, and a normal 12-degree tilt loop does not hit limits.
- Brief owner-identity uncertainty keeps the owner colour latch; a long absence clears it.

## Not proved by automated checks
The tests do not prove the phone experience feels natural. Check on the LG G4:
1. Install over V25 without uninstalling. Confirm enrollment, settings, aquarium progress and memory are kept.
2. Leave the screen on for a workday. Watch eye motion, remarks, camera tracking and heat.
3. Check remarks at 8:30, 9:00, 12:00 and 15:00. They should be occasional and fit the time.
4. Speak or play loud noise. Confirm V25 annoyance escalation still works.
5. Block the camera or overheat the phone. Confirm recovery and the 42 C stop still work.
6. Watch the aquarium and feeding at 9:00 and 13:00.
7. Sit near the phone for 10 minutes without touching it. Look for a few quiet remarks that match what he is doing, with gaps of about 1.5 to 2.5 minutes and no immediate repeats.
8. Start a project or let him play, then check that a character bit waits instead of starting at the same time. Leave for several minutes and return; he may mention what he finished while you were away.
