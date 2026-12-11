package hotelhub.repository;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
public final class InMemoryBookingRepository implements BookingRepository {
    private final Map<Integer,Booking> bookings=new LinkedHashMap<>();
    public void save(Booking booking) { bookings.put(booking.id(),booking); }
    public void remove(int id) { bookings.remove(id); }
    public Booking find(int id) { return bookings.get(id); }
    public List<Booking> all() { return List.copyOf(bookings.values()); }
}
