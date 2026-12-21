# Interactive workday R12 / v0.19.6

Wave response requires four useful motion samples and two substantial reversals over at least 300ms, rather than six samples over 650ms. The required total range now matches the retained turning threshold; a single passing sweep remains excluded. Camera capture rates and thermal limits are unchanged. Fast motion can still alias between warm-camera frames; this is a motion heuristic, not a hand classifier.

Keyboard-like detection estimates its floor from 5ms acoustic windows rather than relying on a whole-buffer sound baseline inflated by key clicks. Lower absolute floors admit quieter clicks while keeping short-duration, irregular-cadence, own-playback and calibration checks. Detected pattern time and count persist in microphone-session diagnostics. Reply queue lasts 30 seconds rather than 12; comment cooldowns remain unchanged. WorkPlay reports queued, cooldown and expired states. No audio stored or transmitted. Real phone testing remains necessary.

Regression covers 450/600/750ms wave cycles at both normal and warm capture intervals with four phase offsets, single passing sweeps and other original exclusions, plus quiet tapping with an elevated broad baseline.
