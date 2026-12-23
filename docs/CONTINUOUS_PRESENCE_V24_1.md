# V24.1 — continuous presence

V24 separated motivation from scene selection, but it also tied tracking strength to
motivation and could let high play drive lose indefinitely to company/reflecting.
This revision intentionally keeps the intention engine while introducing a small,
independent render-time presence layer:

- Fresh camera observations receive the same tracking gain regardless of goal or
  identity certainty (explicit strangers receive a softer response). Short gaps
  hold and fade the last aim; old samples never become new detections.
- Free attention and physical posture respond immediately. Work props preserve
  their local pose with bounded gaze/lid acknowledgement; telescope, feeding,
  active play and manual controls retain protected alignment.
- Free physical stillness builds pressure for a small posture adjustment, not a
  new scene. Attention, interest, energy, irritation and social availability shape
  the movement. Wave and noise events have visible asymmetric replies.
- High unmet play drive accumulates urgency while a familiar person is nearby.
  Visible retreat/rush completes before play is consumed; feeding and high
  irritation retain urgency. Actual scenes remain committed. A brief recent owner
  confirmation allows a social response during an uncertain identity frame without
  claiming recognition or weakening enrollment.
- Real frustration now reaches the color/mouth renderer; comments require actual
  sound/typing or other observations and remain rate limited.
- Life Journal shows observation age, last preview age, target/applied gaze, body
  adjustments, acknowledgement counts, current need/phase and reason for waiting.

No new sensing or inference work, no increase to camera duty cycle or redraw
rates, and no change to thermal guards. The same app identifier, signing workflow,
preference keys and aquarium accounting are retained.

Regression adds real render-step simulations at 33, 66 and 93 ms intervals,
including tracking reversals, transient detector gaps, stale-sample release,
uncertain identity, saturated play, and 15-minute free/occupied presence.
The LG G4 itself still needs to verify perceptual quality and native camera latency.
