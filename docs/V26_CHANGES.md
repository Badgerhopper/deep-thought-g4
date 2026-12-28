# Deep Thought G4 V26
## V26.6 - Living mind follow-ups, haptics and speech bubbles

- Sound setup: first start asks once to turn on sound awareness (local only, never saved or sent). Studio > Settings > Sound awareness has a live mic level test and a Test reply button.
- Owner arrivals and departures: he notices when you stay and leave, and says a line from new pools.
- Action memory: waves, pokes and loud noises are remembered per day with time of day; later he recalls them.
- Immediate sound reply: a fresh loud sound gets a fast readable answer.
- Physical daily fixation: once in a while he makes a small physical glance or squint toward today's fixation.
- Two-part sayings: he sometimes sets up a thought and pays it off later.
- Sound games: three knocks get a knock reply; clapped rhythms make him blink along.
- Mood in the body and context: temper and irritation change posture; late nights, Mondays and habits add lines.
- Project mutters, fish distraction and unfinished-project callbacks join his quiet voice.
- Haptics: Tiny vibrations now starts on. Taps inside the glass, eye pokes, pets, high fives, aquarium taps, rhythm taps and game hits vibrate. Repeated pokes or high frustration give a small annoyed buzz. This works with sounds and spoken lines off.
- Captions: sayings appear in a speech bubble with a small tail and word-cloud style key words instead of a plain text line at the bottom.
- Sound, spoken lines and haptics each stay optional in Interaction and sound; haptics starts on, while sound and spoken lines stay off.
- Version 0.26.6 (versionCode 42). Same app ID, minSdk 23, targetSdk 28, signing, permissions, models and ABIs.

## V26.5 - Clearer real-world reactions, more snark and odd little habits

- Sounds: faster calibration, short sharp sounds and three quick knocks are noticed, and reactions come back after 12 s instead of 45 s. Each short clap is measured in 50 ms slices so it is not lost in a 200 ms average. A fresh loud sound, wave or poke gets an immediate on-screen reply instead of waiting for the slow remark clock.
- Waving: detection reaches wider beside the face, tolerates dimmer contrast and accepts a recently confirmed owner. The wave reply is longer and bouncy (two-beat wink and nod) and comes with a caption from a new wave pool.
- Snark and quirks: most quiet thoughts now come from dry, sour or warm snark, the daily fixation, new weird-thought and self-praise pools. Generic filler is rarer. Scheduled odd tics (double blink, side glance, ceiling stare, suspicious squint) and a glance toward his fixation when he speaks add visible oddity.
- Sound awareness stays off by default. Turn it on in Studio > Settings > Sound awareness and allow microphone access.
- V26CompanionRegression now checks immediate wave, noise and poke replies, line limits, the higher quirk rate, bounded tics and the more sensitive sound detector.


## V26.4 - Temper, snark, daily fixations and real-world reactions

This pass gives the living mind a changing mood and a stranger inner life, so the same needs do not produce the same lines every day.

- Temper: a slow mood moves with warmth, play, noise and irritation. It colours the spoken tone, the face mood and body posture. A sour temper shows as WARY, a sunny one as CONTENT.
- Snark: dry, sour and warm snark lines join his quiet voice. Pokes get a retort, and light, cup, phone and noise events get varied replies instead of one fixed line.
- Daily fixation: each calendar day he picks one odd preoccupation (lamp watch, spoon suspicion, secret door hunt and more). It appears in quiet thoughts, nudges his posture, and changes at day rollover. It survives a restart on the same day.
- Real-world reactions: sudden loud sounds trigger a startled remark. A visitor (stranger) gets a wary look and a line. Camera light, cup and phone events are noticed. Recent sounds and sights come back later as callbacks in his inner voice.
- Existing protections stay: optional hobbies off by default, camera limits, quiet and idle rules, recall and reboot safety.

## V26.3 — Life journal version label

The Life journal now shows the live version label (V26) instead of the stale V25 text. It reads the label from the build version, so later versions change it without an edit.

Source base: V25.0, commit `1dba1d8b562d727dd6a9edc804018da7f13f8a4d`.
This branch: `v26`.

## V26.2 — Living clock, recall and reboot safety

This pass reviewed V26 with fresh eyes before the first phone test.

- The default living mind now notices real workday timing. `DialogueComposer.timed` feeds coffee, break, lunch, end-of-day, fish and occasional weekend notes into the living voice through `ArtificialLife.clock`. It uses the same cooldowns and wording history as the legacy composer, so lines do not repeat across modes.
- Finished work now comes back as a thought even when the owner never leaves. After a meal, tank visit, project or bit of mischief he can say "Earlier I fed the fish." or "I fed the fish earlier." once. Returning to the app after a screen-off break can mention the same activity. Told activities are marked so they are not repeated. Freshness uses the wall clock, so a phone reboot cannot bring old work back as a recent thought.
- Old unfinished thoughts expire after 25 minutes instead of sitting in memory forever.
- Stage holds are safe across phone reboots. `alive26.holdUntil` and `alive26.beatUntil` use phone uptime; a hold saved before a reboot could block character moments for hours. Holds are now cleared on start and ignored when they are far past their short window.
- Director and character moments claim the stage both ways: `CharacterBeat` writes `alive26.beatUntil`, and the director stays quiet while it is active. Character moments also wait while director speech or a performance hold is live.
- The recent-wording ring grew from 5 to 8 lines and each need pool has two more lines, so quiet thoughts repeat less in a long day.
- `pause` keeps the last owner time. Returning to the app after 12 seconds or more is treated as a real return and can surface remembered activity, instead of starting blind. Overnight rest still starts fresh.

- Version 0.26.2 (versionCode 38). Same app ID, minSdk 23, targetSdk 28, signing, permissions, models and ABIs.

### Checks added to V26CompanionRegression
- Living clock: coffee and lunch remarks reach the living mind in the right windows, cooldowns hold, fish and weekend notes appear only when due, and a 150-second living run at 8:31 speaks the coffee line once and then returns to normal thoughts.
- Reboot safety: stale stage holds and stale unfinished thoughts from an earlier boot are cleared or ignored; a live hold still blocks; director and character moments take turns.
- Recall: a completed activity is spoken once in natural wording, marked as told, remembered across restart, and not repeated; returning to the app after a break surfaces it; expired unfinished thoughts are dropped.
- Two-day simulation: 2 x 8 hours at 2-second steps with the default living mind, both fish meals per day, two absences, camera dropouts, noise and daily mood refresh. It checks calm cadence (150–280 remarks/day), varied wording (30+ per day), 3+ real scenes per day, both meals completed, feeding recalled, no back-to-back repeats, no dead silence over 15 minutes, 3+ need tones in the mood, and workday rituals appearing.
- Existing suites still pass locally: ArtificialLifeRegression (64,822 checks), PresenceRegression (50,621), CompanionFoundationRegression (40,108), CharacterBeatRegression (112,445), PersonalityRegression (8,805), ContinuousLifeRegression (1,525).

### Note found during review
In the default living mode, `MainActivity` runs only the intention controller (`ArtificialLife`) as an autonomous selector. Character beats, stories, habitat and other legacy selectors run only when "Artificial life engine" is turned off, or in Studio previews. Stage coordination is still kept so switching modes or previews cannot stack a character bit over the director.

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
9. In default living mode, sit near the phone at 8:20–8:50 on a workday. He may mention coffee once, then go back to need-based thoughts. Check lunch around 11:45–12:25.
10. Feed the fish, or finish a reading or stargazing session if that option is on. Wait 1–2 minutes. He may say "Earlier I fed the fish." or similar, once.
11. Close the app for a few minutes, or restart the phone, then reopen it. Confirm the welcome or remembered line appears and quiet thoughts are not blocked.
