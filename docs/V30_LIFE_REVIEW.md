# V30.0 companion-life and aquarium review candidate
Base: Freebuff V30 (0448a05), including the V30 camera-responsiveness review (e679d6a). This candidate is isolated from Freebuff's working branches. Keep the package ID, Android 6 compatibility, signing key, version code 53, models, settings and all existing life/enrollment data. Same version code permits reinstalling the original V30 as an update, without erasing data.

## Companion
- Affect is independent of the active goal and recognition: even, dry, contented, inquisitive, mischievous, irritable and weary. Slow hysteresis, fatigue, real pressure, and morning inertia give moods time to linger and change. A recognized owner no longer forces the owner-smile expression in living mode.
- Goal transitions resist unnecessary switching, but meals, unpleasant noise and real play impulses retain priority. The daily fixation contributes brief posture, rather than a permanent offset.
- Existing persistent traits and memories survive. More understated dry lines; 36 recent captions remembered; repeated identical input cannot spam conversational responses. Physical acknowledgment continues. Silence is allowed. Real family milestones are commented on once.
- No autonomous prop scenes with optional hobbies switched off; scheduled meals and casual tank visits still run. Studio/manual scenes remain available.
- This is an offline stateful motivational simulation, not a conversational language model or a claim of consciousness.

## Aquarium
- The old live renderer used generic small ovals and never drew offspring. Now two distinct angelfish, tetras, a corydoras and the additional schooling swimmer use the species art. Two young appear at the free-swimming stage. Individual positions, visible growth and feeding remain procedural.
- 20 minutes of valid foreground use earns at most one family day. Existing saved progress is retained. Pair at 20 days; leaf at 45; eggs at 60; hatch at 63; free-swimming young at 68; juvenile at 90; growing family at 120. Growth continues gradually to 150 observed days. No offline catch-up. These are intentionally slow simulated milestones, not real-world fish care instructions.
- A bounded shared atlas (108 sprites, approximately 6.1 MB of bitmap pixels) is prepared once in a low-priority worker. A species-vector fallback remains available if memory allocation fails. Per frame: draw six cached fish (eight after fry), no fish bitmap creation, no shader rebuilds; one reused 65%-resolution backdrop rather than a live backdrop on every fade frame.
- Full-screen aquarium restores the earlier desired behind-the-glass composition. Eye placement, tint, water light and glass layer are lightweight. Tank touches now use full-screen coordinates. The layer is intentionally not a full-screen live blur or expensive distortion mesh on the G4.
- Family time is batched in one-second increments, flushed at pause, save, or day change. Only valid frame intervals count.

## Acceptance
Automated regressions cover timing, identity continuity, 33/66/93 ms frame movement, 9-hour autonomy, two meals, mood persistence, no default props, caption repetition, months of family progression, eight-fish rendering, sprite reuse, previews and touch routing. No test can measure actual G4 thermals, recognition or perceived personality without the physical phone. Measure at least an hour on the phone, including the aquarium, then an overnight run. Check Life Journal frame interval, draw time, battery temperature and camera errors before comparing versions. Do not uninstall or clear data.
