# Aquarium Studio preview visibility
User reports all Studio aquarium actions showing ordinary fish-watching, not hand actions. A single root cause was not confirmed on the phone.
Changes target timing, visibility and diagnostics together:
- Studio's actual labels route through AquariumPreview.studioKind for feeding, curious fish, tap-back and glass wipe.
- Requests wait until the companion has window focus and the menu is closed, plus450ms settling. The action clock starts then.
- Preview clocks do not consume long hidden/stalled intervals. At most200ms advances per visible frame; ordinary autonomous behavior and meal clocks remain unchanged.
- Pending/running previews ignore stray glass-reply touch events, so the selected action cannot be silently replaced. × and the existing menu/pause exit still cancel.
- Feeding preview starts explicitly and does not require owner recognition, work hours or a scheduled meal. It does not change actual feeding history.
- Curious/tap-back run8seconds; wiping10seconds. Hands, cloth and food jar are larger. Hand ovals are drawn at native pixel size with a gradient matrix, retaining Android6 compatibility.
- Preview-only caption reports the selected action and phase, then Complete. Normal aquarium visits remain unlabelled.
- Life journal identifies R7 and stores the last requested/running/completed/interrupted preview plus action-frame calls. This records drawing requests, not proof that a particular device GPU displayed them correctly.
- App versionCode21/versionName0.19.1 distinguishes this update from the many previous versionCode20 APKs; applicationId/signing/preferences/enrollment stay unchanged.
Validation adds a queued Studio/controller/rendering integration harness that compiles the actual MainActivity queue method, checks all4 menu mappings, simulates19seconds under a menu and a long render stall, then requires action drawings for each preview even without owner recognition and after hours. This is not a full Android UI/GPU test.
Physical G4 acceptance: choose Aquarium: glass wipe, wait for its preview caption, watch the cloth sweep visibly across the glass, then Complete. Repeat tap-back and feeding. If still missing, inspect Life journal's last preview/action-frame count and obtain a photo/video.
