package hotelhub.command;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.service.BookingService;
public final class CreateBookingCommand implements Command {
    private final BookingService service; private final Guest guest; private final int room; private final DateRange dates;
    private final boolean bed,pickup,late; private final String requests; private Booking booking;
    public CreateBookingCommand(BookingService service,Guest guest,int room,DateRange dates,boolean bed,boolean pickup,boolean late,String requests) { this.service=service;this.guest=guest;this.room=room;this.dates=dates;this.bed=bed;this.pickup=pickup;this.late=late;this.requests=requests; }
    public void execute() { if(booking==null) booking=service.create(guest,room,dates,bed,pickup,late,requests); else service.redoCreate(booking); }
    public void undo() { service.undoCreate(booking); }
    public Booking booking() { return booking; }
}
