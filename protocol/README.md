# Local protocol

The MVP uses WebSocket at `ws://<windows-host-ip>:8765/`.

Android sends JSON messages such as:

```json
{"type":"press","actionId":"notepad"}
```

The Windows host accepts only known action IDs. Unknown messages are ignored. Keep the host on a trusted private network; the first MVP does not implement pairing or encryption.
