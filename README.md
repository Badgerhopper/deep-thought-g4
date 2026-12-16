# Deep Thought G4 0.6 — development candidate
Based on V0.4, with the V0.5 OpenCV neural backend integrated into a single build. No companion-only flavor.

## Windows installation
1. Extract this ZIP. In PowerShell in the inner DeepThoughtG4 directory run:
   powershell -ExecutionPolicy Bypass -File .\tools\Prepare-Neural.ps1
2. The script downloads and checks both trained model files. Internet is needed on the PC, not the phone. Do not bypass checksum failures.
3. Open this directory in Android Studio, sync Gradle, generate debug APK. Copy app/build/outputs/apk/debug/app-debug.apk to the phone Download folder and install. If signatures differ, uninstall the old app first (loses local data).
4. Hold face, Settings, Owner enrollment. Re-enroll: old grayscale profiles are incompatible. Diagnostics shows model state and similarity.

## QA and limitations
- Host CoreTests passed 7513 assertions (including inherited game logic not all wired into this app). This does not test Android or camera inference.
- Android SDK unavailable in development environment; no APK compiled, no physical test. Model download unavailable here (DNS failure). Models must be fetched on Windows before build; Gradle refuses missing or mismatched models.
- V0.4 camera loop retained, neural detection and SFace embeddings added at intervals. Template tracking timeout shortened. Recognition uses inherited temporal confidence logic; thresholds and head-turn tolerance unvalidated. Enrollment collects timed samples, not verified pose diversity. Not security-grade authentication.
- Tabbed menu, eye dimensions, layered depth effect, two simple face target games, saved quiet preference. Existing animations and utilities retained. Advanced animation overhaul, audio, full game expansion, and Bluetooth not implemented. Face games share target tapping mechanics.
- Physical checks: build/install, camera preview, enrollment 12 samples, owner and unfamiliar person, head turn, departure/re-entry, temperature, menu and games. Stop if phone becomes unusually hot.
