# v0.21.1 — Living habitat with a performance pass

Includes all v0.21.0 habitat features. Install v0.21.1 directly over v0.20.x or another installed version; v0.21.0 is not a prerequisite. Application ID and permanent signing remain unchanged.

## Findings and changes

The previous View requested another redraw with a 25ms or 66ms delay at the end of onDraw. That delay could be compounded by drawing time and the wait for a display refresh. The user's earlier 89–93ms frame intervals with roughly 2.6ms UI drawing are consistent with pacing overhead, but do not establish that it was the only bottleneck.

A single Choreographer callback now owns recurring rendering. FramePacer anchors deadlines to display frame timestamps at a 30fps normal target and a 15fps warm target (39C and above). It skips duplicate callbacks, tolerates sub-millisecond timestamp jitter, does not catch up in bursts after stalls, and waits at the warm interval when the target changes. No fixed delay is appended after drawing. The callback is removed on focus loss/pause and restarted on return. The targets are not a promise of measured phone FPS.

Software camera analysis previously recreated the 320-wide pixel array, RGB565 bitmap, FaceDetector, result array and midpoint on each scan. CameraScratch now reuses them on the serial camera worker. Diagnostic/enrollment preview images are separate immutable copies, limited to four copies a second, so the UI never reads the bitmap being mutated for detection. Native recognition continues to receive its own existing immutable camera-data copy. Worker and recognition threads use background CPU priority so they compete less with UI work. Camera and recognition intervals, native thread count, model resolution and thermal pause rules are unchanged.

Eye shadows use one normalized radial gradient and local matrix, and eyelids reuse a Path. Missing LifeEngine values return their default before attempting parsing; they no longer construct exceptions for a normal missing-key lookup. Unsuccessful routine-message checks run at most once a minute after the presence gate, and the aquarium family reuses the local-day result within a wall-clock minute. Midnight and clock rollback invalidate that cache; this does not alter feeding slot logic or observed-day progression thresholds.

Life Journal R15 retains actual UI draw and frame interval readings, and adds the selected frame target, scheduled/late callback counts, and camera scratch rebuild count. Hidden/menu time is excluded from the next frame-interval sample when the recurring callback stops. UI draw time and callback lateness do not measure GPU presentation time.

## Validation

Policy tests cover 60/90/120Hz callbacks, normal/warm targets, jitter, warming transitions, stalls, duplicates, lifecycle resets, saved-value fallbacks and local-day boundaries. The actual production Face callback methods are exercised with focus/menu/pause fixtures. Camera scratch tests verify stable storage and detector identity across 1000 scans, independent UI preview memory, dimension changes and cleanup. Eye shadow tests cover 6000 draw/lid frames without new paths/shaders and desktop comparisons against reference gradient falloff. Existing habitat, scene, recognition-budget, aquarium and long-term state tests remain required.

These are code, ownership, pacing and desktop-rendering checks. They cannot prove G4 GPU frame rate, native face accuracy or battery temperature under the user's work conditions. The requested physical check is Life Journal frame interval, UI draw time and battery temperature during a moving story or hobby after several minutes.

Android guidance consulted:
- https://developer.android.com/reference/android/view/Choreographer
- https://developer.android.com/develop/ui/views/layout/custom-views/optimizing-view
- https://developer.android.com/topic/performance/hardware-accel

The design follows the existing API-23-compatible FrameCallback path and avoids allocations in recurring drawing. It does not require modern VsyncCallback APIs or weaken the phone's established temperature limits.
