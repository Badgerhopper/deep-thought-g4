# Phone-only interactive world
Built on the verified 7cae9c5 batch. Existing identity, preferences, signing and thermal limits retained.

## User controls
Studio > Visit aquarium: stays open until the upper-right × or stationary hold/release for menu.
Animation studio > Aquarium / Aquarium feeding preview: preview feeding does not change feeding history.
Studio > Interaction and sound: individually enable optional sounds, vibration, offline spoken lines, tilt/handling and automatic aquarium visits. Audio/haptics/speech default off, volume defaults18% and capped50%.
Games > Echo rhythm: tap2–5 beats, wait for his echo, then repeat. A hand taps behind the glass with eye pulses. Hold/release for menu. Unfinished patterns become a saved invitation on next opening.
Slow moving stroke = pet; repeated back/forth = tickle; two fingers = high five; quick eye tap = poke. A stationary hold/release opens menu without recording a poke. Canceled touches do not change mood.

## Aquarium
Six continuously curved, shaded fish change apparent distance/size and draw from far to near. Distant eyes remain behind the fish and loosely follow camera presence. Finger taps attract fish and produce a glass ripple. Reused shaders/paths and six-element depth ordering; no extra camera/model or per-frame bitmap creation.
Automatic visits require owner recognized, idle scheduler and a12–20minute initial delay; each lasts20seconds. Later spacing20–90minutes follows explicit aquarium feedback (nominal35minutes). Manual visits are ambient mode and stay open.
Feeding requires45minutes accumulated foreground companion time, max2/local calendar day, >=3hours between feed starts. Feeding is reserved at start, persisted immediately, and survives interruptions/restart. Background time and gaps>250ms do not count toward foreground time. No missed-feed debt, animal health penalty or offline catch-up.
Feeding gestures sprinkle food from separate dot hands; fish gather near the food. A preview feeds only once and leaves feed/visit history unchanged.

## Interaction and sound
Finger-following dot hands approach the glass. Tilt offsets nearby props more than eyes; motion uses a calibrated gravity baseline with orientation reset, sustained handling and settling debounce. It does not measure position or guarantee that a particular movement was a pickup.
Short synthesized mono PCM motifs are produced on one background worker; no audio assets/model/network. The rhythm hand and optional sounds mark each echoed beat. Basic short vibrations on supported hardware only when enabled. Offline voice selection rejects network-dependent/uninstalled voices and reports availability in Life journal. Speech is short, limited to one line per3minutes; quiet mode/pause stop output.
Own-audio suppression prevents sound-awareness reactions to the companion's motifs/speech. Quiet mode stops automatic visits but allows a manually opened aquarium or game without character audio.
Charging broadcasts initialize silently; subsequent stable connection changes receive a delayed idle reaction with cooldown and expiry.
New memory stays inside life17: aquarium.activeMs/visits/feedDay/feedCount/lastFeed/taps; rhythm.pending/wins; glassTaps; activity109/110 explicit feedback. Sound and interaction switches use separate SharedPreferences. Backup retains life17 state.

## Validation and phone acceptance
InteractiveRegression covers feeding/day cap/restart/cancel/preview, foreground time,36,000 fish poses at warm cadence, gesture classification, motion baseline/debounce, rhythm matching/restoration/timeouts, bounded PCM and feedback IDs.
test_interactive_world.py checks900 aquarium drawing contracts at three resolutions, cached shader count, balanced canvas, finger hands and rhythm hand. These are headless contracts, not screenshots or phone FPS.
Existing life, geometry and preparation-concurrency tests remain required. APK compilation verifies Android integration. Physical test: manual aquarium/feeding preview; tap attraction; eyes behind fish; slow stroke vs menu hold; two fingers; rhythm; toggle sounds/vibration; ensure own audio does not startle; tilt and return; pause/resume; monitor temperature/frame interval.
Unresolved: G4 object model native UnsatisfiedLinkError; this update does not repair it. Warm redraw remains66ms at>=39C and camera pauses at>=42C. No claim of resolving thermal frame cadence.
