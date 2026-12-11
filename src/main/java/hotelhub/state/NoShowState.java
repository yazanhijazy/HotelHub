package hotelhub.state;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.BookingStatus;
public final class NoShowState extends BookingState {
    public BookingStatus status() { return BookingStatus.NO_SHOW; }
    
}
