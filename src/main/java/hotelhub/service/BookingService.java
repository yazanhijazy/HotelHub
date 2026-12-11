package hotelhub.service;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Membership;
import hotelhub.model.Room;
import hotelhub.pricing.PricingService;
import hotelhub.pricing.RefundPolicy;
import hotelhub.payment.PaymentService;
import hotelhub.notification.EventPublisher;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.state.BookingState;
import hotelhub.error.HotelException;
import hotelhub.error.RoomNotAvailableException;
public final class BookingService {
    private final BookingRepository bookings; private final RoomRepository rooms; private final PricingService pricing; private final PaymentService payments;
    private final Map<Membership,RefundPolicy> refunds; private final EventPublisher publisher; private final Clock clock; private int nextId=1;
    public BookingService(BookingRepository bookings,RoomRepository rooms,PricingService pricing,PaymentService payments,Map<Membership,RefundPolicy> refunds,EventPublisher publisher,Clock clock) {
        this.bookings=bookings; this.rooms=rooms; this.pricing=pricing; this.payments=payments; this.refunds=Map.copyOf(refunds); this.publisher=publisher; this.clock=clock;
    }
    public LocalDate today() { return LocalDate.now(clock); }
    public Booking get(int id) { Booking booking = bookings.find(id); if (booking == null) throw new HotelException("Booking not found: " + id); return booking; }
    public Room room(int number) { Room result = rooms.find(number); if (result == null) throw new HotelException("Room not found: " + number); return result; }
    public List<Booking> all() { return bookings.all(); } public List<Room> rooms() { return rooms.all(); }
    private void available(Room room,DateRange dates,int ignoreId) {
        if(!room.bookable()) throw new RoomNotAvailableException("Room "+room.number()+" under maintenance");
        for(Booking existing:bookings.all()) if(existing.id()!=ignoreId && existing.room().number()==room.number() && existing.reservesRoom() && existing.dates().overlaps(dates)) throw new RoomNotAvailableException("Room "+room.number()+" not available for these dates");
    }
    public Booking create(Guest guest,int roomNumber,DateRange dates,boolean bed,boolean pickup,boolean late,String requests) {
        if(guest==null || dates==null) throw new HotelException("Guest and dates are required");
        Room room=room(roomNumber); available(room,dates,0);
        Booking b=new Booking.Builder(nextId++,publisher).guest(guest).room(room).dates(dates).extraBed(bed).airportPickup(pickup).lateCheckout(late).specialRequests(requests).build(pricing);
        bookings.save(b); b.created(today()); return b;
    }
    public void undoCreate(Booking b) { if(b.paid() || !b.state().canUndoCreate()) throw new HotelException("Only unpaid pending creation can be undone"); get(b.id()); bookings.remove(b.id()); b.removed(today()); }
    public void redoCreate(Booking b) { available(b.room(),b.dates(),b.id()); if(bookings.find(b.id()) != null) throw new HotelException("Booking already exists"); bookings.save(b); b.created(today()); }
    public void pay(int id) { get(id).pay(payments,today()); }
    public void checkIn(int id) { get(id).checkIn(today()); }
    public void checkOut(int id) { get(id).checkOut(today()); }
    public void cancel(int id) { Booking b=get(id); b.cancel(refunds.get(b.guest().membership()),today()); }
    public void noShow(int id) { get(id).noShow(today()); }
    public void undoCheckIn(int id,BookingState previous) { get(id).undoCheckIn(previous,today()); }
    public void undoCheckOut(int id,BookingState previous) { get(id).undoCheckOut(previous,today()); }
    public void undoCancel(int id,BookingState previous) { Booking b=get(id); if(b.refund().amount().signum()>0) throw new HotelException("A refunded cancellation cannot be undone"); available(b.room(),b.dates(),b.id()); b.undoCancel(previous,today()); }
}
