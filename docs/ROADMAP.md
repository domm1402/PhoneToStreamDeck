# Roadmap

## Milestone 1 — control pad MVP
- Android app with a 12-tile control surface and editable PC host address.
- Windows companion accepts authenticated-by-LAN-scope WebSocket messages and displays connected phones.
- Named, allow-listed actions launch common applications. No arbitrary shell-command execution.
- USB networking can be added using Android Debug Bridge port forwarding; Wi-Fi is the initial transport.

## Milestone 2 — customization
- Edit tile names, icons, colors, and action mappings.
- Save multiple profiles and export/import profile JSON.
- Add keyboard shortcuts, media controls, mouse/trackpad, and reconnect support.

## Milestone 3 — display extension
- Investigate a signed Windows virtual display driver and a low-latency video transport.
- Android decodes and displays the incoming stream.
- This is a separate engineering milestone; the initial control-pad build does not claim to be a second monitor.

## Build outputs
GitHub Actions builds the Android debug APK and publishes a self-contained Windows x64 folder containing the EXE. The Windows host is a WinForms app targeting .NET 8.
