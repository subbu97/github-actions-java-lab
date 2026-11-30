import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

class WorldClockTest {

    private static final Instant WINTER_NOON_UTC = Instant.parse("2026-01-15T12:00:00Z");
    private static final Instant SUMMER_NOON_UTC = Instant.parse("2026-07-15T12:00:00Z");

    @Test
    void zonesAreUtcEstIstInOrder() {
        assertEquals(List.of("UTC", "EST", "IST"), List.copyOf(WorldClock.ZONES.keySet()));
    }

    @Test
    void zonesMapToExpectedIds() {
        assertEquals(ZoneId.of("UTC"), WorldClock.ZONES.get("UTC"));
        assertEquals(ZoneId.of("America/New_York"), WorldClock.ZONES.get("EST"));
        assertEquals(ZoneId.of("Asia/Kolkata"), WorldClock.ZONES.get("IST"));
    }

    @Test
    void formatsUtc() {
        assertEquals("2026-01-15 12:00:00 UTC (+00:00)",
                WorldClock.format(WINTER_NOON_UTC, WorldClock.ZONES.get("UTC")));
    }

    @Test
    void formatsEstInWinter() {
        assertEquals("2026-01-15 07:00:00 EST (-05:00)",
                WorldClock.format(WINTER_NOON_UTC, WorldClock.ZONES.get("EST")));
    }

    @Test
    void formatsEdtInSummer() {
        assertEquals("2026-07-15 08:00:00 EDT (-04:00)",
                WorldClock.format(SUMMER_NOON_UTC, WorldClock.ZONES.get("EST")));
    }

    @Test
    void formatsIst() {
        assertEquals("2026-01-15 17:30:00 IST (+05:30)",
                WorldClock.format(WINTER_NOON_UTC, WorldClock.ZONES.get("IST")));
    }

    @Test
    void istRollsOverToNextDay() {
        Instant lateEveningUtc = Instant.parse("2026-01-15T20:00:00Z");
        assertEquals("2026-01-16 01:30:00 IST (+05:30)",
                WorldClock.format(lateEveningUtc, WorldClock.ZONES.get("IST")));
    }

    @Test
    void mainRunsWithoutError() {
        assertDoesNotThrow(() -> WorldClock.main(new String[0]));
    }
}
