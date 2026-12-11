package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.DateRange;
import hotelhub.model.Room;
public final class BasePriceCalculator implements PriceCalculator {
    public BigDecimal calculate(Room room, DateRange dates) { return room.charges(dates.nights()); }
}
