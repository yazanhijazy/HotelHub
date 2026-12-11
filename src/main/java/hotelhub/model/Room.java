package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.error.HotelException;
import hotelhub.error.RoomNotAvailableException;
public abstract class Room {
    private final int number;
    private RoomStatus status;
    protected Room(int number, RoomStatus status) { if (number <= 0) throw new HotelException("Invalid room number"); this.number=number; this.status=Objects.requireNonNull(status); }
    public int number() { return number; }
    public RoomStatus status() { return status; }
    public boolean bookable() { return status != RoomStatus.MAINTENANCE; }
    public void occupy() { if (status != RoomStatus.AVAILABLE) throw new RoomNotAvailableException("Room " + number + " is " + status); status=RoomStatus.OCCUPIED; }
    public void vacate() { if (status != RoomStatus.OCCUPIED) throw new HotelException("Room is not occupied"); status=RoomStatus.DIRTY; }
    public void clean() { if (status != RoomStatus.DIRTY) throw new HotelException("Room is not dirty"); status=RoomStatus.AVAILABLE; }
    public void undoOccupy() { if (status != RoomStatus.OCCUPIED) throw new HotelException("Room has changed"); status=RoomStatus.AVAILABLE; }
    public void undoVacate() { if (status != RoomStatus.DIRTY) throw new HotelException("Room has changed or been cleaned"); status=RoomStatus.OCCUPIED; }
    public abstract BigDecimal charges(long nights);
    public abstract String type();
    public String toString() { return number + " " + type() + " " + status; }
}
