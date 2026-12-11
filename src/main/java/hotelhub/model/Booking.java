package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.pricing.AirportPickupDecorator;
import hotelhub.pricing.BasePriceCalculator;
import hotelhub.pricing.ExtraBedDecorator;
import hotelhub.pricing.LateCheckoutDecorator;
import hotelhub.pricing.PriceCalculator;
import hotelhub.pricing.PricingService;
import hotelhub.pricing.RefundPolicy;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentService;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingAction;
import hotelhub.notification.EventPublisher;
import hotelhub.state.BookingState;
import hotelhub.state.PendingState;
import hotelhub.error.HotelException;
public final class Booking {
    private final int id; private final Guest guest; private final Room room; private final DateRange dates;
    private final boolean extraBed, airportPickup, lateCheckout; private final String specialRequests; private final Money total;
    private BookingState state=new PendingState(); private PaymentReceipt receipt; private Money refund=Money.of("0"); private LocalDate refundDate;
    private final EventPublisher publisher;
    private Booking(Builder b,Money total) { id=b.id; guest=b.guest; room=b.room; dates=b.dates; extraBed=b.extraBed; airportPickup=b.airportPickup; lateCheckout=b.lateCheckout; specialRequests=b.specialRequests; publisher=b.publisher; this.total=total; }
    public int id() { return id; } public Guest guest() { return guest; } public Room room() { return room; } public DateRange dates() { return dates; }
    public Money total() { return total; } public Money refund() { return refund; } public LocalDate refundDate() { return refundDate; }
    public BookingStatus status() { return state.status(); } public boolean reservesRoom() { return state.reservesRoom(); } public boolean earnsRevenue() { return state.earnsRevenue(); }
    public boolean extraBed() { return extraBed; } public boolean airportPickup() { return airportPickup; } public boolean lateCheckout() { return lateCheckout; } public String specialRequests() { return specialRequests; }
    public BookingState state() { return state; }
    public boolean paid() { return receipt!=null; }
    public void recordPayment(PaymentReceipt receipt) { if(this.receipt!=null) throw new HotelException("Already paid"); this.receipt=Objects.requireNonNull(receipt); }
    public void recordRefund(Money amount, LocalDate today) { if(receipt==null) throw new HotelException("No payment to refund"); if(amount.amount().signum()>0) { receipt.refund(amount); refund=amount; refundDate=today; } }
    private void transition(BookingState next,BookingAction action,LocalDate today) { BookingStatus previous=state.status(); state=next; publisher.publish(new BookingEvent(this,action,previous,state.status(),today)); }
    public void created(LocalDate today) { publisher.publish(new BookingEvent(this,BookingAction.CREATE,null,status(),today)); }
    public void removed(LocalDate today) { publisher.publish(new BookingEvent(this,BookingAction.UNDO_CREATE,status(),null,today)); }
    public void pay(PaymentService payments,LocalDate today) { transition(state.pay(this,payments),BookingAction.PAY,today); }
    public void checkIn(LocalDate today) { transition(state.checkIn(this,today),BookingAction.CHECK_IN,today); }
    public void checkOut(LocalDate today) { transition(state.checkOut(this,today),BookingAction.CHECK_OUT,today); }
    public void cancel(RefundPolicy policy,LocalDate today) { transition(state.cancel(this,policy,today),BookingAction.CANCEL,today); }
    public void noShow(LocalDate today) { transition(state.noShow(this,today),BookingAction.NO_SHOW,today); }
    public void undoCheckIn(BookingState previous, LocalDate today) { state.undoCheckIn(this); transition(previous,BookingAction.UNDO_CHECK_IN,today); }
    public void undoCheckOut(BookingState previous,LocalDate today) { state.undoCheckOut(this); transition(previous,BookingAction.UNDO_CHECK_OUT,today); }
    public void undoCancel(BookingState previous,LocalDate today) { state.undoCancel(); if(refund.amount().signum()>0) throw new HotelException("A refunded cancellation cannot be undone"); transition(previous,BookingAction.UNDO_CANCEL,today); }
    public String toString() { return "#"+id+" "+guest.name()+" room "+room.number()+" "+dates.start()+" to "+dates.end()+" "+status()+" total "+total; }
    public static final class Builder {
        private final int id; private final EventPublisher publisher;
        private Guest guest; private Room room; private DateRange dates;
        private boolean extraBed,airportPickup,lateCheckout; private String specialRequests="";
        public Builder(int id,EventPublisher publisher) { this.id=id; this.publisher=Objects.requireNonNull(publisher); }
        public Builder guest(Guest guest) { this.guest=guest; return this; }
        public Builder room(Room room) { this.room=room; return this; }
        public Builder dates(DateRange dates) { this.dates=dates; return this; }
        public Builder extraBed(boolean value) { extraBed=value; return this; }
        public Builder airportPickup(boolean value) { airportPickup=value; return this; }
        public Builder lateCheckout(boolean value) { lateCheckout=value; return this; }
        public Builder specialRequests(String value) { specialRequests=value==null?"":value; return this; }
        public Booking build(PricingService pricing) {
            if(id<=0 || guest==null || room==null || dates==null) throw new HotelException("Booking id, guest, room and dates are required");
            PriceCalculator calculator=new BasePriceCalculator();
            if(extraBed) calculator=new ExtraBedDecorator(calculator);
            if(airportPickup) calculator=new AirportPickupDecorator(calculator);
            if(lateCheckout) calculator=new LateCheckoutDecorator(calculator);
            return new Booking(this,pricing.total(room,guest,dates,calculator));
        }
    }
}
