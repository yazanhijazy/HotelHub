package hotelhub.state;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
public final class CheckedInState extends BookingState {
    public BookingStatus status() { return BookingStatus.CHECKED_IN; }
    public boolean reservesRoom() { return true; }
    public boolean earnsRevenue() { return true; }
    public BookingState checkOut(Booking b,LocalDate today) { b.room().vacate(); return new CheckedOutState(); }
public void undoCheckIn(Booking booking) { booking.room().undoOccupy(); }
}
