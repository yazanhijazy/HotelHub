package hotelhub.notification;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
public final class BookingEvent {
    private final Booking booking;
    private final BookingAction action;
    private final BookingStatus previous;
    private final BookingStatus current;
    private final LocalDate date;
    public BookingEvent(Booking booking,BookingAction action,BookingStatus previous,BookingStatus current,LocalDate date) {
        
        this.booking = booking;
        this.action = action;
        this.previous = previous;
        this.current = current;
        this.date = date;
    }
    public Booking booking() { return booking; }
    public BookingAction action() { return action; }
    public BookingStatus previous() { return previous; }
    public BookingStatus current() { return current; }
    public LocalDate date() { return date; }
}
