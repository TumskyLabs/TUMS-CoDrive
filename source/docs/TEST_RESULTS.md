# TUMS CoDrive Test Results

## V1.0 — user-confirmed
- [x] Passenger browser reached local webpage hosted by Infinix.
- [x] Wireless Android Auto stayed connected during that test.
- [x] User reported connection works in the car.

## V1.1 — pending on user's PC / Infinix
- [ ] Gradle Sync succeeds.
- [ ] APK builds.
- [ ] Approved driver home screen visually matches reference on Infinix.
- [ ] Home / History / Devices / Settings tabs open.
- [ ] Start Session starts local HTTP server and generates QR.
- [ ] Passenger opens URL and sees connection confirmation.
- [ ] Android Auto remains connected.
- [ ] End Session stops local server.

## Known limitations
- QR currently contains local URL only. Passenger must already be connected to Lenovo D2 Pro hotspot. Standard Wi-Fi QR and URL QR formats are not universally combined by Android/iOS camera apps.
- Permission switches are visual only and do not yet enforce permissions.
- Android Auto status is a manual status indicator, not a detected state.
- History and Devices are placeholders.
- Passenger browser controls are not yet implemented.
- HTTP server is foreground-only; keep app open.
- IPv4 selection is best-effort and should be checked on the Lenovo hotspot.
- Source project has not been compiled or tested in this environment.
