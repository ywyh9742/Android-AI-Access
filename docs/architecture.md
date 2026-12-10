# Architecture

## Android companion

Owns Android-only capabilities: MediaProjection consent, foreground capture, and AccessibilityService gesture dispatch. It must not silently enable permissions or accept unauthenticated remote commands.

## DSH plugin

Owns orchestration: session state, configured model calls, action validation, and communication with the paired companion. DSH itself cannot request Android permissions or directly access the phone display.

## Draft action envelope

```json
{
  "type": "gesture",
  "session_id": "paired-session-id",
  "action": "swipe",
  "start": { "x": 0.5, "y": 0.7 },
  "end": { "x": 0.5, "y": 0.3 },
  "duration_ms": 450,
  "reason": "move_forward"
}
```

This is a design draft, not an implemented remote-control API. The Android side must validate session authentication, coordinate bounds, action duration, rate limits, and user stop state.
