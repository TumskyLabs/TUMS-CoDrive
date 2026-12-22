# TUMS CoDrive V1.2 interface handoff

The approved design is `design/Approved_V1_1_Design_Reference.webp`. It shows Driver Home with an inline QR and Music, Navigation, and Volume switches. It shows the passenger controls in a phone layout with light cards, a navy header, and a blue selection state.

## Driver

The native Android app starts or ends the existing local session from Home. A running session displays the QR and a copy action. The header gear opens Settings. The Android Auto card prompts the driver to verify ZLINK. History and Devices remain placeholders.

## Passenger

Join Lenovo D2 Pro Wi-Fi first. Scan the driver QR or open the copied URL. The token-gated Android HTTP listener serves the responsive passenger page directly on port 8765. Music, Navigation, Volume, Control, Favorites, and Settings can be opened. The vehicle controls are displayed disabled while integration is pending. The page has no external asset or script dependencies.

## Scope and verification

The source handoff preserves the local hotspot pairing flow the owner reported working in an earlier APK. That report does not verify this revision on the Infinix, the Lenovo head unit, iOS Safari, or an Android browser. The V1.2 passenger tab and page transitions were checked with a JavaScript DOM test. See the package-level verification record for the Android build result.

Live passenger approval, server-enforced access permissions, media and navigation commands, Android Auto state detection, and background hosting remain pending. The package is an interface integration build for the local connection prototype.
