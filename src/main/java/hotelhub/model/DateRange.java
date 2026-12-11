package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.error.HotelException;
public final class DateRange {
    private final LocalDate start;
    private final LocalDate end;
    public DateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null || !end.isAfter(start)) throw new HotelException("Check-out must be after check-in");
        this.start = start;
        this.end = end;
    }
    public LocalDate start() { return start; }
    public LocalDate end() { return end; }
    @Override public boolean equals(Object other) {
        if (other == null || other.getClass() != getClass()) return false;
        DateRange valueObject = (DateRange) other;
        return Objects.equals(start, valueObject.start) && Objects.equals(end, valueObject.end);
    }
    @Override public int hashCode() { return Objects.hash(start, end); }

    
    public long nights() { return java.time.temporal.ChronoUnit.DAYS.between(start, end); }
    public boolean overlaps(DateRange other) { return start.isBefore(other.end) && other.start.isBefore(end); }
    public long overlapNights(DateRange other) { LocalDate overlapStart = start;
        LocalDate overlapEnd = end;
        if (other.start.isAfter(start)) { overlapStart = other.start; }
        if (other.end.isBefore(end)) { overlapEnd = other.end; }
        if (!overlapStart.isBefore(overlapEnd)) { return 0; }
        return java.time.temporal.ChronoUnit.DAYS.between(overlapStart, overlapEnd); }
}
