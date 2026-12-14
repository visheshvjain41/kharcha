# Phase 0 phone test

1. Use a physical Android 8.0 or newer phone with the core apps installed. Enable Developer options and USB debugging. Connect via USB, approve the computer on the phone, and confirm exactly one physical device appears as "device" in `adb devices -l`. Install Android SDK Platform-Tools and put its directory on PATH if adb is unavailable.
2. From this project directory, run `.\Select-Packages.ps1` in PowerShell. Open each requested app and confirm its foreground package. Type skip for missing apps. Repeat setup and rebuild for each phone if packages differ.
3. Open the project in Android Studio with SDK Platform 35, Build Tools 34.0.0 and JDK 17. Select the phone and the app debug variant and press Run. Alternatively, with JAVA_HOME and ANDROID_HOME set, run `.\gradlew.bat :app:installDebug`.
4. Open Kharcha, review the selected packages, tap **Set up reader**, then **Accept**, and enable Kharcha under Accessibility. If Android blocks sideloaded accessibility access, open Kharcha's App info and use the overflow menu's Allow restricted settings option if available. For Xiaomi, Oppo or Vivo phones, the roadmap calls for unrestricted battery use.
5. Open a selected core app, view a screen with a known amount, then switch back to Kharcha. Compare the visible amount with the newest capture for that package. If available, assign the system accessibility shortcut to Kharcha and use its floating button while the target screen is visible. Record missing text, clipped amounts, blocked screens and payment flow failures separately. Use only app name, phone model, screen type and outcome in the table.
6. Visit an unlisted app and confirm it adds no capture. Tap **Stop reading and delete all data** and confirm the list clears and stays empty during another visit. Disable the service in system settings after the test. Force-stopping the app also clears its in-memory history.

| Core app | Phone 1 | Phone 2 | Phone 3 |
|---|---|---|---|
| Zomato | Untested | Untested | Untested |
| Swiggy | Untested | Untested | Untested |
| Blinkit | Untested | Untested | Untested |
| Uber | Untested | Untested | Untested |
| Rapido | Untested | Untested | Untested |
| FamPay | Untested | Untested | Untested |
| Kotak | Untested | Untested | Untested |

The roadmap reports earlier successful text reads for FamPay and Kotak. The table tracks fresh observations with this build. Keep raw text on the device. Phase 0 ends after checking the core apps and documenting failures.
