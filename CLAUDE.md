# Fixed technical rules from Kharcha Roadmap v2, section 2

- Use Kotlin, Jetpack Compose and Room. Minimum API 26. Application ID `com.kharcha.app`.
- No INTERNET permission, analytics, Firebase or AI SDK. Check the merged manifest.
- Represent money as whole paise using Long. Never use Float or Double for money.
- The accessibility service is read-only. Never tap, type or perform actions through it.
- Verify package names on a real phone with `adb shell pm list packages`. Never guess them.
- Keep raw screen text in debug builds only, in memory, for at most the last 50 screens. Mask names, numbers, addresses and balances before sharing anything with an AI tool.
