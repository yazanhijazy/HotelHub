package hotelhub.state;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.pricing.RefundPolicy;
import hotelhub.payment.PaymentService;
import hotelhub.error.InvalidStateTransitionException;
public abstract class BookingState {
    public abstract BookingStatus status();
    public boolean canUndoCreate() { return false; }
    public void undoCheckIn(Booking booking) { throw invalid("undo check in"); }
    public void undoCheckOut(Booking booking) { throw invalid("undo check out"); }
    public void undoCancel() { throw invalid("undo cancel"); }
    public boolean reservesRoom() { return false; }
    public boolean earnsRevenue() { return false; }
    protected InvalidStateTransitionException invalid(String action) { return new InvalidStateTransitionException("Cannot "+action+" booking in state "+status()); }
    public BookingState pay(Booking b, PaymentService payments) { throw invalid("pay"); }
    public BookingState checkIn(Booking b, LocalDate today) { throw invalid("check in"); }
    public BookingState checkOut(Booking b, LocalDate today) { throw invalid("check out"); }
    public BookingState cancel(Booking b, RefundPolicy policy, LocalDate today) { throw invalid("cancel"); }
    public BookingState noShow(Booking b, LocalDate today) { throw invalid("mark no-show"); }
}
