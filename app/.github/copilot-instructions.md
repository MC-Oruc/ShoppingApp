# Copilot instructions (ShoppingApp)

## Principles
- Loose Coupling / High Cohesion: Keep UI, persistence, and models separate; move forward with focused, cohesive pieces.
- KISS: Follow the existing simple patterns; don’t add extra frameworks/layers.
- YAGNI: If the need isn’t clear, don’t add abstractions/DI/navigation libraries/databases, etc.

## Required step (after every code change)
After every code change, run this script:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -Command "cd (git rev-parse --show-toplevel); .\scripts\check-assembleDebug.ps1"
```

## Project overview
- `app/`: Android app (Kotlin + Jetpack Compose + Material3). Compose is used instead of XML/Fragments.
- `ui/`: screens and reusable components.
- `data/`: persisted state and settings (DataStore Preferences).
- `model/`: domain models and fixed IDs.
- `localization/`: in-app language system (not Android `strings.xml`).

## Architecture and data flow (general)
- Navigation is handled with a “manual” approach (screen transitions via state).
- Screens receive state from above; changes are reported upward via callbacks; persistence is handled via `data/`.
- Persisted data is stored as JSON; when adding/removing fields in models, keep backward compatibility (migration logic).

## Localization
- Text comes through a contract under `localization/`; when adding new text, update the contract and the base language.
