package hotelhub.state;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.pricing.RefundPolicy;
import hotelhub.payment.PaymentService;
public final class PendingState extends BookingState {
    public BookingStatus status() { return BookingStatus.PENDING; }
    public boolean reservesRoom() { return true; }
    public BookingState pay(Booking b, PaymentService payments) { b.recordPayment(payments.pay(b.total(),"Booking-"+b.id())); return new ConfirmedState(); }
    public BookingState cancel(Booking b,RefundPolicy policy,LocalDate today) { return new CancelledState(); }
public boolean canUndoCreate() { return true; }
}
