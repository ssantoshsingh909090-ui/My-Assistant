# My Assistant — Android Studio starter

## Included in Phase 1
- Kotlin + Jetpack Compose starter app
- Blue futuristic home screen
- Hindi speech input using Android's speech recognition activity
- Basic local commands: time, open YouTube, open dialer, greeting
- User-configurable confirmation preference
- OpenAI + Gemini provider-neutral backend contract (not connected yet)

## Open in Android Studio
1. Extract `MyAssistant.zip`.
2. Open the extracted `MyAssistant` folder in Android Studio.
3. Install Android SDK Platform 35 and JDK 17 if prompted.
4. Let Gradle sync complete.
5. Run on an Android 10+ device or emulator with a speech recognition provider installed.

## Important limitations
- Phase 1 uses tap-to-speak. Always-on wake word is not implemented yet.
- Offline speech recognition depends on whether the device has an offline Hindi speech model.
- The Dialer command opens the dialer; it does not place a call automatically.
- SMS, call answer/disconnect, screen lock and wake-word background service are not implemented in Phase 1.
- Confirmation settings are a UI foundation. Sensitive actions will be connected to real action previews in later phases.
- AI cloud providers are not connected yet. Keep all provider keys on a secured backend.

## Build
Use Android Studio's Build > Make Project. The project targets API 35 and Java 17.
