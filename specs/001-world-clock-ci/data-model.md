# Data Model: 001-world-clock-ci

No persistent storage. In-memory structures only.

## Zone map — `WorldClock.ZONES`
`static final Map<String, ZoneId>` (`LinkedHashMap`, insertion-ordered)

| Order | Label | ZoneId | Offsets |
|---|---|---|---|
| 1 | `UTC` | `UTC` | +00:00 |
| 2 | `EST` | `America/New_York` | -05:00 (EST) / -04:00 (EDT) |
| 3 | `IST` | `Asia/Kolkata` | +05:30 |

Validation: every value must resolve via `ZoneId.of`; order is asserted by `zonesAreUtcEstIstInOrder`.

## Formatted time — `WorldClock.format(Instant, ZoneId) → String`
- Pattern: `yyyy-MM-dd HH:mm:ss z (xxx)`, `Locale.US`
- Example: `2026-01-15 17:30:00 IST (+05:30)`
- Pure function: same inputs → same output (no clock access).

## Greeting — `HelloWorld.getMessage() → String`
- Constant `Hello, World Subbu!`
