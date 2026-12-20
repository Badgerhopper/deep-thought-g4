# Expressive face R10 — 0.19.4

A tiny intermittent virtual mouth and contextual eye-color transitions. Both are enabled initially and have independent persistent switches under Studio → Face expression. Neutral color remains the existing base-eye-color preference. No owner enrollment, app ID, signing configuration, personality memories or hobby progress are reset. Version code increases to 24.

## Display cues

| Context | Eye color | Brief mouth cue |
| --- | --- | --- |
| Stable recognized owner | Mint green | Small greeting smile |
| Annoyance / repeated poking | Soft coral red | Small flat line |
| Curiosity | Sky blue | Tiny O, then an aha smile |
| Pride | Gold | Smile |
| Affection | Rose | Soft smile |
| Bashfulness / mischief | Lavender | Crooked smirk |
| Happiness / chuckling | Light mint | Small smile or open chuckle curve |
| Startle | Amber | Tiny O |
| Disappointment | Muted blue | Small flat line, then curiosity for retry |
| Unfamiliar visitor | Muted amber | Eyes remain the main expression |

Actual expression cues take priority over the idle owner color. Colors are decorative mood cues; they never change identity decisions or access rules. The visual owner latch waits for 900 ms of stable recognition and tolerates brief tracking gaps. Greeting smiles have a 15-second retrigger limit. One ordinary eye poke produces a brief startled cue; red annoyance requires repeated irritation or an explicit annoyed expression, with recovery hysteresis. A sudden noise is not automatically classified as annoyance.

The mouth fades out after a short expression instead of staying on screen. Stable owner presence only gets the short greeting smile, not a continuous smile. It is hidden during resting/pretend-sleep/freeze phases, enrollment and games; it is also hidden behind the older hobby props where it would intersect them. Quiet mode suppresses automatic face cues. A manual Studio face preview can still demonstrate both options silently without changing their stored settings.

The mouth uses native-pixel curves, follows the same face position, head angle, scale and depth, darkens with distance and disappears when too small to resolve. Placement accounts for custom eye height and expression opening. It is drawn before aquarium glass and foreground fish, with reduced intensity and a little water movement. No teeth, lips, separate physical LED hardware or speech-phoneme tracking are added.

## Renderer and preview

When mood colors are enabled, EyeSurface builds one neutral texture and changes a multiply tint rather than generating a bitmap for every intermediate hue. Texture highlights remain separate. Filter state is cleared before highlights and later draws. Disabling mood colors restores the original base-color texture route. Texture construction now resets its paint alpha/filter/style first, including when switching back to a base-color texture.

Animation Studio appends “Face: tiny mouth and mood colors” after the existing 57 entries. The 20-second preview demonstrates eight face combinations with a caption. It waits for the menu to close, pauses while hidden, limits catch-up after a drawing stall, and blocks competing autonomous scenes. Touch, another activity, a menu or app pause cancels it. Preview does not alter owner enrollment or personality state.

## Verification

FaceExpressionRegression covers recognition stability and flicker, absence, emotion priorities, annoyance recovery, short mouth envelopes, settings, rest, smooth colors and preview focus/stall/completion/cancellation. The desktop rendering adapter compiles the actual EyeSurface and VirtualMouth implementations, stresses 2,000 color frames without extra texture/shader creation, draws all six mouth types at multiple depths and underwater intensity, checks custom-eye clearance and original-color fallback, and renders readable owner/red samples. The desktop montage was inspected for layout and size.

All existing life, aquarium, optics, geometry, hobby-concurrency and polish tests remain in CI. Desktop raster/contract checks do not establish Android GPU appearance or LG G4 frame rate. Android compilation and a normal physical-phone check remain separate. Existing thermal camera/redraw limits, offline operation and permissions are unchanged.
