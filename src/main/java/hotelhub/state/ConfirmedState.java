package hotelhub.state;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.pricing.RefundPolicy;
import hotelhub.error.InvalidStateTransitionException;
public final class ConfirmedState extends BookingState {
    public BookingStatus status() { return BookingStatus.CONFIRMED; }
    public boolean reservesRoom() { return true; }
    public boolean earnsRevenue() { return true; }
    public BookingState checkIn(Booking b,LocalDate today) {
        if(!today.equals(b.dates().start())) throw new InvalidStateTransitionException("Check-in allowed only on arrival date");
        b.room().occupy(); return new CheckedInState();
    }
    public BookingState cancel(Booking b,RefundPolicy policy,LocalDate today) { b.recordRefund(policy.refund(b,today),today); return new CancelledState(); }
    public BookingState noShow(Booking b,LocalDate today) {
        if(today.isBefore(b.dates().start())) throw new InvalidStateTransitionException("No-show cannot be marked before check-in date");
        return new NoShowState();
    }
}
