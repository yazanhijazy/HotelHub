package hotelhub.state;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.BookingStatus;
public final class CancelledState extends BookingState {
    public BookingStatus status() { return BookingStatus.CANCELLED; }
    
public void undoCancel() { }
}
