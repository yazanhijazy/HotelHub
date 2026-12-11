package hotelhub.repository;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
public interface BookingRepository { void save(Booking booking); void remove(int id); Booking find(int id); List<Booking> all(); }
