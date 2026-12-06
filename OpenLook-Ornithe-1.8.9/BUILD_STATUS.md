# OpenLook build status

- Mod id, display name, package namespace, config filename, and archive name changed to `openlook` / `OpenLook`.
- Added a native OneConfig v1 `oneconfig:config` entrypoint.
- Added the OpenLook settings card: enabled, activation mode, perspective, tap threshold, sensitivity, and pitch limit.
- OneConfig v1 1.8.9 Ornithe dependency set to 1.9.5, following current Polyfrost project dependency coordinates and module layout.
- Activation key remains in `config/openlook.properties`; OneConfig keybind integration is not yet connected to the SMART/HOLD gesture engine.
- Properties fallback remains available if OneConfig is absent.
- Standalone Java gesture/config tests pass and both metadata JSON files validate.
- Full Gradle dependency resolution, OneConfig API compilation, Loom/Ploceus remapping, and OneClient in-game smoke test remain unverified because external Maven access is unavailable here.
- No build JAR is included or claimed.
