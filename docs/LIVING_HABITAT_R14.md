# v0.21.0 — Living habitat

The user found the persistent objects in v0.20.0 looked like stuck graphics rather than a world. This update removes every parked foreground prop and changes the default presentation from independent prop shows to a character occupying a consistent dark habitat.

## Research and design interpretation

Primary references reviewed:
- LivingAI EMO: https://living.ai/emo/ — exploration and sensor-linked expressions are prominent parts of the manufacturer's presentation.
- Energize Lab Eilik: https://www.energizelab.com/eilik/ — the manufacturer emphasizes readable emotion, touch response and character-driven plot content.
- Weyrdlets, developer Steam page: https://store.steampowered.com/app/2366060/Weyrdlets/ — wandering, quiet companionship and a home with continuing activities are central to its stated design.
- Michael Mateas, CMU Oz project: https://www.cs.cmu.edu/~oz/papers/CMU-CS-97-156.html — personality, emotion, self-motivation, change and relationships are requirements for believable characters; visual realism alone is insufficient.

The implementation is an original, limited interpretation of these ideas. No competitor assets or code are copied, and marketing claims about competitor learning or intelligence are not taken as validated capabilities. Deep Thought remains an offline authored character with bounded saved state, not a general AI or a genuine animal.

## A consistent place and purposeful motion

WorldStage shares perspective between eyes, hands, objects, actor shadow and floor. Stories now include four seconds of approach/retrieval and four seconds of carrying work back into a storage nook. The floor is dark and converges at the same horizon as the shrinking character; a curved storage door is revealed when he approaches it. Stored work remains in life17 memory, never as tiny permanent footer icons. Home stays dark and open, rather than a brightly decorated room.

Paper planes follow continuous 3D paths and are drawn before or after the eyes according to relative depth. A missed flight drops and is retrieved along a connected path. The block tower is replaced by the existing shaded, rounded kinetic contraption geometry. Native-size paths and existing reusable shading are used without adding framebuffers, shader creation, polygon sorting, extra camera frames or microphone capture. Matching actor depth is applied directly during authored movement to avoid a separate eye-smoothing lag against the hands.

## Quiet life and motivations

BuddyWorld has bounded, persisted curiosity, rest and company drives. Observed foreground time slowly changes them, and quiet moments satisfy them. Unfinished construction raises the weight of checking work. The choice is goal-weighted with bounded variation, and excludes the immediately previous quiet intention. It supports exploration to the far depth, rest with a possible peek, checking the glass, tending the nook and quiet companionship. A tap, acknowledged wave, recognized owner return, or detected sudden sound can prompt an attention response during the current intention without instantly bringing him to the foreground. These signals are not gaze, intent or semantic sound understanding.

Home moments require recent owner presence, honor activity-off and quiet settings, have an hourly cap, pause with hidden/stalled display time and do not invent offline progress. Previews do not count moments or train needs. Existing feedback supports behavior IDs 134–138. Stage progression continues at the visible action checkpoint, now after the retrieval sequence, and completion is counted once after put-away. Stories last 24–32 seconds; quiet moments last 12–25 seconds.

The living habitat setting defaults on. In that mode automatic legacy prop/hobby selection is suppressed, while older animations remain in Studio. Existing non-prop glass games, hidden pranks, sound replies and scheduled aquarium feeding remain available. This intentionally changes the default mix rather than adding more simultaneous animation sources. Old hobby and aquarium data are retained; no package, signing key or owner enrollment changes occur. Turning the habitat setting off restores the legacy scheduler alongside the newer stories.

Studio adds five Habitat previews. Life Journal shows the current intention, drive levels and quiet-moment count. Existing Story previews now use the shared spatial staging and put-away sequence.

## Validation and limits

Java policy tests cover driven selection, needs bounds, previews, attention during rest, interruptions, return to home and staged transport. Strict drawing tests cover three display sizes, finite poses, balanced Canvas/Paint state, continuous plane paths, shared projection and absence of parked props while idle. Existing story tests are updated to assert progress after visible action, not during retrieval. Native rendering is also reviewed through a desktop Canvas adapter.

Desktop simulation is not physical-G4 GPU/performance validation. The room is a lightweight perspective illusion rather than a general-purpose 3D engine. Real camera recognition, experimental wave/audio heuristics and their existing limits remain unchanged. No new claims are made about exact gaze, room temperature or general self-learning.
