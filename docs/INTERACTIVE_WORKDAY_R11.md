# Interactive workday R11 — 0.19.5

This batch adds lightweight two-way responses and spreads newer activities through the workday. Package ID, permanent signing key, owner enrollment, existing appearance/settings, life17 data, project milestones and aquarium feeding/family progress remain in place. Version code increases to 25. No new permissions, neural models, libraries, camera resolution, camera sampling rates or network requirements are added.

## Wave-like motion

Wave awareness is enabled by default under Interaction and sound and is explicitly experimental. WaveMotion samples a reusable 64×48 grayscale grid from the camera pixels already produced by the tracking worker. It only compares frames with one directly detected face and current Owner identity. Template-only tracking, unknown/extra faces, stale frames, changed camera generation/orientation, large face/head movement, global lighting changes and broad room motion reset or exclude a candidate.

The heuristic looks for at least two substantial lateral reversals beside the face, sufficient range and several timely frames. It is not a hand model, skin detector or semantic gesture classifier. A stationary raised hand and one passing sweep are excluded in synthetic tests. A larger turning excursion was added after a test exposed a single-sweep false positive near the edge of the motion region. Detection is debounced for ten seconds; displayed wave replies have a twelve-second debounce.

The UI checks camera generation, orientation, event age, focus and current recognized-owner presence again before accepting a candidate. Quiet mode, menus, enrollment, games, face previews, rhythm play and aquarium visits take priority. When idle he raises and waves an independent hand; while holding a hobby prop, he acknowledges with his eyes instead of canceling the project or adding another pair of hands. Recognition and saved identity profiles are never changed by the gesture heuristic.

Physical test: main face view, owner visibly recognized, face kept in camera view, hand beside the face, slow side-to-side waving for about two seconds. The warm-camera 150 ms sampling budget is unchanged. The synthetic normal/warm cadence checks do not establish real LG G4 detection accuracy.

## Keyboard-like tapping

The existing microphone stream is reused. DeskTaps measures short approximately 5–45 ms impulses in small RMS/peak windows, requires several irregularly spaced taps, and rejects sustained sound and perfectly regular test pulses. Calibration and the app's own playback are excluded before they reach this detector. It cannot know the source is a keyboard, what keys were pressed, or whether someone is working. Speech, machinery or other irregular tapping may still resemble a candidate; this is a heuristic, not an audio classifier.

Sound awareness must be on, and Keyboard-like replies (experimental) must be enabled under Interaction and sound. Reply acceptance requires a recognized owner. A candidate waits briefly for idle and expires after twelve seconds. Default reply spacing is ten minutes, adjusted conservatively by explicit Encourage/Less of that feedback. Replies appear as thought bubbles even if Character speech is off. Speech uses only the existing optional installed offline voice and its existing rate/volume controls. The two Studio reply previews are silent and do not require actual audio or gesture detection.

Twenty-four conditional desk remarks use a persistent shuffled mask, avoid repeats until the set has been used, and avoid an immediate repeat across restarts. An example is “If that's typing, I recommend a snack break.” Raw audio is not saved, transcribed or sent. Only aggregate reply counts, text selection history and the existing diagnostic event note are persisted.

## Small shared-play bids and variety

Short winks, a small depth peek, a shrug and a chuckle are available without waiting days for an unlock. Some are physical-only; the others use a persistent eight-line rotation. They require idle time and recognized owner presence, respect quiet/activity settings, have a minimum quiet gap after other activities, and are capped hourly. Human wave/tapping responses are separate from these spontaneous bids.

The previous ten-completed-new-scenes-per-day limit could exhaust the newer world performances early. LittleWorld now uses a six-per-local-hour allowance instead, so it can keep selecting them later in the day. Existing daily completion statistics are retained for history. Project/discovery daily progression gates, rare-scene observed-day gates, and feeding limits are unchanged.

LifeEngine keeps six recent substantial scene IDs across controllers and restarts and gently downweights them. Small idle eye emotions do not erase that history. Existing feedback weight bounds are retained. The last completed little-world scene is also persisted for immediate-repeat avoidance.

## Controls and diagnostics

- Interaction and sound: Wave awareness (experimental), Keyboard-like replies (experimental), existing master sound and optional character speech controls.
- Animation Studio: appended Wave reply (preview), Keyboard-like reply (preview). Existing Studio indexes are preserved.
- Life Journal: Interactive workday R11, wave sampling status, acknowledged-wave count, tapping status and desk-reply count.

## Verification

WorkInteractionRegression covers left/right wave motion at normal and warm sampling cadence; unknown faces, stationary hands, one sweep, desk-level motion, head movement, lighting, room motion, sparse frames and camera generations; short irregular impulses and raw PCM blocks; steady sound, long syllables, regular pulses and own-output exclusion; reply debounce, stale candidates, owner absence, canceled previews, saved remark bags and feedback; scene recency and hourly availability.

The existing regression suite is retained. Work-response drawing contracts check hand/eye-only variants, thought bubbles, bounded poses/depth, reused shading and Canvas state across three resolutions. Synthetic/contract checks and Android compilation do not prove real camera/microphone accuracy, visual appeal or LG G4 frame rate. Phone testing remains required, especially in the noisy workplace and at warm battery temperatures.
