# Privacy Policy for Unagi

**Effective Date:** December 30, 2026  
**Publisher:** Titor Technologies  
**Contact:** pierce403@gmail.com  
**Application:** Unagi (`tech.titor.unagi`)

Unagi is a local-first Android Bluetooth scanner and situational-awareness utility developed by Titor Technologies. All device observations, alert rules, and sharing keys stay locally on your device. No data leaves your device unless you explicitly export or share it.

## 1. Data Collected or Shared with Third Parties

- **Data collected by Titor Technologies:** None.
- **Data shared with third parties:** None.
- **Third-party analytics, crash reporting, or advertising SDKs:** None.
- **User accounts or cloud sync:** None.

## 2. Data Stored Locally on Your Device

Unagi stores operational data solely in a local database encrypted at rest using SQLCipher and an Android Keystore-protected key:

- Nearby Bluetooth device sightings (timestamps, RSSI signal strength, advertised names, manufacturer/service identifiers, and passive vendor classification hints)
- Derived summary records (first seen, last seen, observation and sighting counts, optional user notes, and starred flags)
- Custom alert rules and local match timestamps
- Opt-in active BLE query results (Device Information Service fields queried only when manually triggered by you)
- Affinity Group keys and observation bundles imported by you

By default, sighting history is pruned automatically after 30 days. You can delete individual items, delete groups, or clear all application data at any time through Android system settings.

## 3. Permissions & Why Unagi Requests Them

- **Bluetooth (`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, and legacy Bluetooth permissions on Android 11 and below):** Required to scan nearby Bluetooth Low Energy (BLE) and Classic Bluetooth advertisements and to perform opt-in manual Device Information Service (GATT) reads.
- **Location (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`):** Required by Android solely so Bluetooth scans can receive unfiltered BLE beacon advertisements (including on Android 11 and below, where Android also requires system Location Services to be enabled for BLE scanning). Unagi **does not** read GPS coordinates, **does not** use Fused Location, **does not** request background location permission, and **does not** record or transmit your geographic location.
- **Notifications (`POST_NOTIFICATIONS`) and Foreground Service (`FOREGROUND_SERVICE_CONNECTED_DEVICE`):** Used to display a persistent, user-visible status notification whenever you enable continuous scanning, and to display local alert notifications when a configured rule matches.
- **USB Host (optional):** Used only if you connect a supported USB Software-Defined Radio (SDR) receiver to observe local 433/315 MHz TPMS telemetry locally on-device.
- **Biometric / Device Credential (local only):** Used solely to confirm your device PIN/pattern/biometric before exporting encrypted Affinity Group bundles or copying a group key. Biometric data is handled exclusively by the Android OS and never accessed by Unagi.
- **Network Access:** Unagi does not request `INTERNET` permission in the Google Play release and makes no outbound internet connections.

## 4. Explicit Exports & Affinity Group Sharing

- **Device JSON export:** Only occurs when you manually tap Copy, Save, or Share on a device details screen.
- **Affinity Groups (`.unagi` bundles):** Allows optional, manual team sharing via encrypted `.unagi` ZIP files. Payloads are encrypted with AES-256-GCM using keys derived via HKDF-SHA256 from an Android Keystore-wrapped group key (and P-256 ECDH where supported). No server or cloud relay is involved; you choose how and with whom to share exported files.

## 5. Children's Privacy

Unagi is a technical Bluetooth diagnostics and situational-awareness tool intended for general/adult audiences and is not directed to children under 13.

## 6. Changes & Contact

Updates to this Privacy Policy will be published at `https://unagi.ninja/privacy`. If you have questions about Unagi or this policy, contact Titor Technologies at **pierce403@gmail.com**.
