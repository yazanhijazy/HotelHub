package hotelhub.state;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.BookingStatus;
import hotelhub.model.Booking;
public final class CheckedOutState extends BookingState {
    public BookingStatus status() { return BookingStatus.CHECKED_OUT; }
    public boolean reservesRoom() { return true; }
    public boolean earnsRevenue() { return true; }
public void undoCheckOut(Booking booking) { booking.room().undoVacate(); }
}
