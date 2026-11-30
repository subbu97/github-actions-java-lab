import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldClock {
    private static final Logger LOGGER = LogManager.getLogger(WorldClock.class);

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z (xxx)", Locale.US);

    static final Map<String, ZoneId> ZONES = new LinkedHashMap<>();

    static {
        ZONES.put("UTC", ZoneId.of("UTC"));
        ZONES.put("EST", ZoneId.of("America/New_York"));
        ZONES.put("IST", ZoneId.of("Asia/Kolkata"));
    }

    static String format(Instant instant, ZoneId zone) {
        return ZonedDateTime.ofInstant(instant, zone).format(FORMAT);
    }

    public static void main(String[] args) {
        Instant now = Instant.now();

        LOGGER.info("Local : {}", format(now, ZoneId.systemDefault()));
        ZONES.forEach((label, zone) ->
                LOGGER.info("{}   : {}", label, format(now, zone)));
    }
}
