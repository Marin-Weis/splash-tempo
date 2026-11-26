# SplashTempo — Swim & Lifesaving Interval Coach (Android)

[![Android CI](https://github.com/Marin-Weis/splash-tempo/actions/workflows/ci.yml/badge.svg)](https://github.com/Marin-Weis/splash-tempo/actions/workflows/ci.yml)

Minimalist, poolside-readable **Android** interval timer and pace coach built with **Kotlin**, **Jetpack Compose**, **Room**, **Coroutines/Flow**, and audio/haptic cues — inspired by competitive lifesaving and swim interval training.

![SplashTempo Android Screens](docs/splashtempo-screens.png)

## Features

- **Send-Off Interval Timer (`WorkoutTimerScreen`)**:
  - Built-in swim & lifesaving presets (`8 × 50m Aerobic`, `4 × 100m Manikin Tow`, `10 × 25m Max Sprint`, `5 × 200m CSS Pace`) plus custom set creation.
  - High-contrast tabular stopwatch (`tnum`), clear phase badges (`GET READY`, `SWIMMING`, `RESTING AT WALL`, `SET COMPLETE`), and one-tap **Wall Touch** split logging.
  - Poolside **audio beeps** (`ToneGenerator`) and **haptic pulses** (`Vibrator`) on countdown (`3-2-1`) and rep start.
- **Critical Swim Speed & Training Zones (`PaceCalculatorScreen`)**:
  - Computes **CSS** (`(400m - 200m) / (T400 - T200)`) and 5 training zones (`Recovery`, `Aerobic EN1`, `CSS Threshold`, `VO2 Max EN3`, `Sprint / Rescue`) with target `/100m` and `50m` splits.
- **Offline Session History (`HistoryScreen`)**:
  - Completed sets are automatically saved to **Room** (`SQLite`) with total volume, best split, average split, and `/100m` pace.

## Architecture

```
app/src/main/java/dev/marinweis/splashtempo/
├── domain/
│   ├── IntervalTimerEngine.kt   # Pure deterministic state machine (unit-tested)
│   ├── SwimPaceCalculator.kt    # CSS formula, zones, and time formatters
│   └── WorkoutModels.kt
├── data/
│   ├── SplashTempoDatabase.kt   # Room database
│   ├── WorkoutDao.kt            # Flow queries
│   ├── WorkoutRepository.kt     # Presets & persistence
│   └── WorkoutSessionEntity.kt
├── feedback/
│   └── AudioHapticCue.kt        # ToneGenerator + Vibrator cues
└── ui/
    ├── SplashTempoViewModel.kt  # Coroutine ticker & StateFlow
    ├── WorkoutTimerScreen.kt
    ├── PaceCalculatorScreen.kt
    ├── HistoryScreen.kt
    └── SplashTempoTheme.kt      # Clean light poolside theme
```

## Build & Test

```bash
./gradlew testDebugUnitTest   # Run domain unit tests (IntervalTimerEngine & SwimPaceCalculator)
./gradlew assembleDebug       # Build debug APK
```

## License
MIT
