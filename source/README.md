# TUMS CoDrive V1.2

TUMS CoDrive pairs the Android driver app with an iPhone or Android passenger browser over the Lenovo D2 Pro hotspot.

`design/Approved_V1_1_Design_Reference.webp` is the approved two-phone driver and passenger design. The PNG in `design/` documents an earlier layout.

Start a session on Driver Home. With the passenger phone already on the car Wi-Fi, scan the QR or open the copied invitation link. The Android app serves the bundled mobile passenger interface. Ending the session closes the local listener.

This interface integration previews Music, Navigation, and Volume. Actual vehicle commands, driver approval, enforced permissions, and saved favorites are still pending. Android Auto status is verified in ZLINK.

Open the folder containing `settings.gradle.kts` in Android Studio. Build with JDK 17, Gradle 8.9, and Android SDK 35. See `docs/V1_2_IMPLEMENTATION_STATUS.md` for current release status and verification. The other handoff documents describe the earlier V1.1 package.
