# PhoneToStreamDeck

Turn an Android phone into a customizable PC control pad.

## MVP scaffold
- Android companion with a 12-button grid and a field for the Windows PC's LAN IP.
- Windows companion shows phone connection events and accepts named actions over WebSocket.
- The Windows host maps a small allow-list of action IDs to common built-in apps.
- GitHub Actions builds an Android debug APK and a self-contained Windows x64 app.

## Run/build
1. Build and launch the Windows host on a trusted private network.
2. Allow PhoneToStreamDeck through Windows Firewall on private networks if prompted.
3. Find the PC's local IPv4 address and enter it in the Android app, then tap **Connect**.
4. Build locally with Android Gradle tooling and .NET 8, or download the two artifacts from the repository's **Actions** tab after a successful workflow run.

The current transport is Wi-Fi. USB/ADB forwarding, real tile editing/profiles, Bluetooth control, and second-monitor streaming are roadmap items, not features claimed by this MVP.

## Security note
This prototype is intended for a trusted private LAN only. It does not yet implement pairing, encryption, or authorization. Do not expose port 8765 to the public internet.

See `docs/ROADMAP.md` for planned milestones.
