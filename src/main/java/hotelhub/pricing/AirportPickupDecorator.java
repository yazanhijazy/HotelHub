package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.DateRange;
import hotelhub.model.Room;
public final class AirportPickupDecorator extends PriceDecorator {
    public AirportPickupDecorator(PriceCalculator wrapped) { super(wrapped); }
    public BigDecimal calculate(Room room, DateRange dates) { return wrapped.calculate(room,dates).add(new BigDecimal("20")); }
}
