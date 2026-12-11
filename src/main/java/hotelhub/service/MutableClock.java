package hotelhub.service;

import java.math.*;
import java.time.*;
import java.util.*;
public final class MutableClock extends Clock {
    private Instant instant; private final ZoneId zone;
    public MutableClock(LocalDate date,ZoneId zone) { this.zone=zone; setDate(date); }
    public void setDate(LocalDate date) { instant=date.atStartOfDay(zone).toInstant(); }
    public Instant instant() { return instant; } public ZoneId getZone() { return zone; }
    public Clock withZone(ZoneId zone) { return Clock.fixed(instant,zone); }
}
