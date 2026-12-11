package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
public final class HousekeepingTask {
    private final int bookingId;
    private final int roomNumber;
    private final boolean completed;
    public HousekeepingTask(int bookingId,int roomNumber,boolean completed) {
        
        this.bookingId = bookingId;
        this.roomNumber = roomNumber;
        this.completed = completed;
    }
    public int bookingId() { return bookingId; }
    public int roomNumber() { return roomNumber; }
    public boolean completed() { return completed; }
    @Override public String toString() { return "Booking " + bookingId + ", room " + roomNumber + ", completed: " + completed; }
}
