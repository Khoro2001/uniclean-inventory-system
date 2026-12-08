package za.uniclean.dao;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * A moment from the database, shown in the store's time zone (APP_TIMEZONE, default Africa/Johannesburg).
 * Pages use ${row.issuedAt} (full), ${row.issuedAt.date} or ${row.issuedAt.short}.
 */
public final class When implements Comparable<When> {
    static final ZoneId ZONE = ZoneId.of(System.getenv().getOrDefault("APP_TIMEZONE", "Africa/Johannesburg"));
    private static final DateTimeFormatter FULL = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd MMM HH:mm", Locale.ENGLISH);

    private final Instant instant;

    public When(Instant instant) {
        this.instant = instant;
    }

    public String getFull() { return FULL.format(instant.atZone(ZONE)); }
    public String getDate() { return DATE.format(instant.atZone(ZONE)); }
    public String getShort() { return SHORT.format(instant.atZone(ZONE)); }
    public Instant getInstant() { return instant; }

    @Override
    public String toString() { return getFull(); }

    @Override
    public int compareTo(When o) { return instant.compareTo(o.instant); }
}
