# TUMS CoDrive — Master Project Handoff

**Current package:** V1.1 Driver UI Preview + Local HTTP Gateway  
**Brand:** TUMS CoDrive  
**Tagline:** Better journeys together.  
**Purpose:** Passenger uses a browser on Android or iPhone to connect to a driver's Android phone and access supported media/navigation controls. The driver retains approval and disconnect authority.

## Hardware and validated environment

- Driver phone: Infinix NOTE 50 Pro+ 5G, Android 16.
- Head unit: Lenovo D2 Pro running ZLINK.
- Wireless Android Auto is in use.
- Passenger device: Android or iPhone browser.
- Development environment: Windows PC, Android Studio, Kotlin, Jetpack Compose.
- Network test already performed by user: both phones used the Lenovo D2 Pro hotspot; passenger opened a local webpage hosted on the Infinix; user confirmed Android Auto stayed connected during the passenger webpage test.

## Approved design

The user explicitly supplied and approved the image `design/Approved_V1_1_Design_Reference.png`. This exact uploaded image is the visual source of truth. The user corrected a prior mistaken design interpretation; do not substitute other mockups. The approved automotive UI:
- Navy / charcoal headers and dark areas.
- White and light blue-grey cards.
- Electric blue primary actions and selected controls.
- Rounded Material-style cards, readable typography and clear spacing.
- Shared TUMS CoDrive branding across driver and passenger.
- Phone-first driver app. Do not build this as an Android Auto car-screen app.

See `design/Approved_V1_1_Design_Reference.png`.

## V1.1 contents in this package

- Native Android app project (Kotlin + Jetpack Compose).
- Driver dashboard matching the approved reference: ready-to-connect status, large QR invitation, Start Session button, passenger permission switches, Android Auto status, and Home / History / Devices bottom navigation.
- Invite Passenger screen with dynamic QR code.
- Passenger management is represented by the planned passenger permission toggles; full live approval is not yet implemented.
- Passenger web endpoint is still a basic connection confirmation page; the full passenger media/navigation/volume UI remains a future deliverable.
- Settings screen with hotspot SSID and password fields (currently UI-only; not persisted).
- Local HTTP gateway on port 8765.
- Dynamic temporary token in pairing URL.
- Passenger browser success page when URL is opened from the same local network.

## One-QR architecture decision and limitations

The intended journey is one QR invitation, then car Wi-Fi join, local portal opening, and driver approval.

Important platform limitation: a standard Wi-Fi QR and a URL QR are different payload formats. Android and iOS camera/scanner behavior is not uniform for a combined Wi-Fi + local URL payload. A webpage cannot silently join a protected Wi-Fi network. Therefore this V1.1 QR currently encodes the local pairing URL only. Passenger must already be connected to the Lenovo D2 Pro hotspot before opening the URL. The app shows the fixed hotspot SSID as a guidance item. Do not claim automatic Wi-Fi joining is implemented.

The Lenovo D2 Pro hotspot credentials are fixed according to the user. Do not write the actual password into source control or public docs. Future work may add a platform-specific QR onboarding helper, but must preserve explicit OS confirmation and test both iOS and Android.

## Implemented vs preview-only

### Implemented in source
- Driver UI navigation and visual screens.
- Local HTTP server start/stop.
- Local IPv4 address selection (best-effort; verify it is the Lenovo hotspot interface).
- Temporary 20-character token.
- QR code generation for local pairing URL.
- Browser success/invalid-token page.
- Copy pairing URL action.

### Preview-only / not implemented
- Real passenger request event and live driver approval.
- WebSocket protocol.
- Foreground service / reliable background server.
- Persisted hotspot settings.
- Wi-Fi join automation.
- Spotify / YouTube Music media-session integration.
- Google Maps / Waze destination intents.
- Android Auto state detection.
- Multi-passenger production session management.
- Production security / TLS / rate limiting.

The permission switches are visual only and do not yet enforce passenger permissions. History and Devices are placeholder screens.

## Build instructions

1. Extract the ZIP.
2. Android Studio → File → Open → choose the folder containing `settings.gradle.kts`.
3. Use JDK 17 (Android Studio bundled JBR normally works).
4. Allow Gradle Sync.
5. Connect the Infinix with USB debugging enabled.
6. Run the app or use Build → Build APK(s).
7. Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Build configuration: AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compile SDK 35, min SDK 26, target SDK 35.

## In-car test procedure

1. Park safely.
2. Confirm wireless Android Auto is connected through ZLINK.
3. Connect the Infinix to the Lenovo D2 Pro hotspot.
4. Connect passenger phone to the same hotspot.
5. Open TUMS CoDrive and start local server.
6. Open Invite tab and scan the QR with passenger phone.
7. Confirm passenger browser displays "Passenger connection successful!".
8. Confirm Android Auto remains connected.
9. Stop server and verify passenger page is no longer reachable.

Keep the app in the foreground for this prototype. Server is not yet a foreground service.

## Next development steps

1. Compile and test this V1.1 package on the user's Android Studio installation.
2. Fix any build errors reported by the user's environment.
3. Verify selected IPv4 belongs to Lenovo hotspot when multiple interfaces exist.
4. Implement WebSocket with authenticated session events.
5. Connect actual passenger request to driver approval UI.
6. Add foreground service and network-change recovery.
7. Add media session controls and navigation intents.
8. Design and test separate platform-aware onboarding for Android and iOS.
9. Build and verify release APK only after tests.

## Continuation prompt for another ChatGPT account

Read this handoff document and the Android Studio source project. Continue TUMS CoDrive from V1.1. Preserve the approved design and architecture. Do not claim preview features work. Do not expose or invent the hotspot password. Keep wireless Android Auto functioning. Provide complete updated source projects and update the handoff documents with each release.
