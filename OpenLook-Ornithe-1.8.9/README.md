# OpenLook for Ornithe 1.8.9

OpenLook is a client-side freelook mod for Minecraft 1.8.9 on Ornithe, intended for OneClient. It keeps camera rotation separate from the player's real rotation and registers a native OneConfig v1 settings card.

## OneConfig card

The card is named **OpenLook** and exposes:

- **Enable OpenLook**: master switch
- **Activation Mode**: SMART, HOLD, TOGGLE
- **Perspective**: BACK, FRONT, KEEP
- **Tap Threshold**: 50–1000 ms
- **Camera Sensitivity**: 0.1–4.0×
- **Pitch Limit**: 15–90 degrees

The card is registered through OneConfig's `oneconfig:config` entrypoint and uses the current OneConfig v1 config-tree API. The entrypoint is only loaded by OneConfig, so OpenLook can still run without OneConfig installed. OneConfig 1.9.5 for Minecraft 1.8.9 Ornithe is the compile target.

The activation key remains configurable in `config/openlook.properties` (`keyCode`, default 56 / Left Alt). It is kept out of the card for now; the OneConfig v1 keybind API uses its own keybind event path and is not wired into the existing SMART/HOLD gesture recognizer.

## Features

- SMART activation: tap to latch freelook; tap again to disable. Holding beyond the threshold is momentary and ends on release.
- HOLD activation: active only while the key is held.
- TOGGLE activation: each press toggles freelook.
- Camera yaw and pitch are separated from the player's actual rotation.
- BACK, FRONT, or KEEP perspective, restored when freelook stops.
- Adjustable sensitivity and pitch limit.
- Cancellation on focus loss, opening a screen, disconnect, player/world changes, camera entity changes, or sleeping.
- Keyboard or mouse-button activation via the `keyCode` property.

## Fallback settings

Without OneConfig, settings are loaded from:

`config/openlook.properties`

| Property | Default | Valid values |
|---|---:|---|
| `enabled` | `true` | `true` / `false` |
| `activationMode` | `SMART` | `SMART`, `HOLD`, `TOGGLE` |
| `tapThresholdMs` | `250` | 50–1000 milliseconds |
| `perspective` | `BACK` | `BACK`, `FRONT`, `KEEP` |
| `sensitivityMultiplier` | `1.0` | 0.1–4.0 |
| `pitchLimit` | `90` | 15–90 degrees |
| `keyCode` | `56` | LWJGL keyboard code; `-100` is mouse button 0, `-99` is mouse button 1, `-98` is mouse button 2, etc. |

## Build

Requires JDK 21 or 25, Gradle 9.1+ (Gradle 9.9.1 recommended for JDK 25), and network access to the Gradle Plugin Portal, Fabric/Ornithe Maven, and Polyfrost Maven.

```sh
gradle --no-daemon clean build
```

The remapped JAR should be generated in `build/libs/`. The sources JAR is also generated.

## Verification status

The OneConfig integration follows the current v1 API: `ConfigEntrypoint`, `Config`, `Tree`, and the `TreeBuilders` option builders. OneConfig 1.9.5's published compatibility includes Minecraft 1.8.9 on Ornithe. The source project was not dependency-built or launched in OneClient in this environment, so the OneConfig API linkage, Loom/Ploceus remap, and in-game card rendering still require a real build and smoke test. No verified JAR is included.
