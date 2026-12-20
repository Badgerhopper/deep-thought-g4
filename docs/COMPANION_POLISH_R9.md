# Companion polish R9 — 0.19.3

This update retains package com.deepthought.g4, the permanent signing key, owner enrollment preferences and life17 memory. Version code increases from 22 to 23. All changes are additive to saved state.

## Interaction and movement

- Follow, catch and staring games now wave a raised independent hand, look expectantly at the owner and hold their scene clock for up to 2.5 seconds for a response. Touch accepts the invitation immediately. Unanswered games still finish within a short bounded performance.
- Two brief nearby taps on empty glass request one of six short performances. The two releases must be 65–360 ms apart and within 0.16 screen-heights. A 30-second invitation cooldown prevents repeated requests. The first tap waits briefly so it does not start an emotion before the second arrives.
- The caller only arms the gesture while idle. Eye pokes, petting, swiping, high-fives, long-press menus, canceled touches, existing games and aquarium contact retain their own routes. A Home menu button offers the same request. Quiet mode suppresses the glass gesture; explicit menu requests can be previewed silently.
- New little-world scenes blend their eyes to neutral during the last 1.8 seconds. Carried props lower out of view, highlights fade, and hands release or lower. These changes target the fourteen little-world scenes; they do not replace every older hobby renderer.
- Welcome-backs use an approach from greater depth, then show the actual saved project, an existing keepsake, or a simple friendly wave if neither exists. They no longer invent a first project stage for a new companion.
- Native-pixel curved paths and reusable shaders remain. Zero-size hand gradients are skipped, shader transforms remain invertible, and scene names use one static array.

## Feeding visibility

Life Journal now reports both daily meal-slot records, whether feeding is currently happening, whether a due meal is waiting for quiet mode, foreground operation, spacing or an idle opportunity, and the next eligible phone-local feeding time. Weekends show unscheduled slots rather than missed meals. A closed Studio preview is not reported as active.

The status calculation is read-only and respects weekday/work-hour configuration, existing slot masks, the two-meal daily cap and two-hour minimum actual spacing. Real meals are recorded at the start of the feeding, as in the existing implementation; the Journal states this explicitly. Preview meals do not consume slots. No catch-up debt is added.

Aquarium eligibility is checked before selecting a new little-world performance, so a due meal receives the next idle opportunity. Existing Monday–Friday work hours and 9 AM / 1 PM defaults are retained.

## Delivery and checks

Builds require the permanent signing key. The normal Actions artifact has two-day retention and is optional for delivery. A separate unpublished draft APK attachment provides the direct download route that worked for 0.19.2, even if Actions artifact upload is still quota-blocked. Draft tags include version and commit prefix; an existing published release or different build is never overwritten.

PolishRegression exercises gesture timing, distance and cooldown; preserved menu/pet classification; safe requested-scene selection; invitation waiting/acceptance and eventual timeout; neutral eye recovery; saved welcome presentation; Sunday-to-Monday feeding; weekday due/quiet/background status; actual daily records; spacing and work-hour limits; preview closure; read-only status and save/reload compatibility. Existing life, aquarium, geometry and hobby concurrency suites remain in CI. Drawing contracts cover the new fades and balanced Canvas state.

These are policy, compilation and drawing-contract checks, not proof of LG G4 pixel appearance or frame rate. The enclosed phone still needs a normal workday test. Thermal redraw and camera limits are unchanged.
