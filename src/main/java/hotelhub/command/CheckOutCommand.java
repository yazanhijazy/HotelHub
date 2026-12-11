package hotelhub.command;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.service.BookingService;
import hotelhub.state.BookingState;
public final class CheckOutCommand implements Command {
    private final BookingService service; private final int id; private BookingState previous;
    public CheckOutCommand(BookingService service,int id) { this.service=service;this.id=id; }
    public void execute() { previous=service.get(id).state(); service.checkOut(id); }
    public void undo() { service.undoCheckOut(id,previous); }
}
