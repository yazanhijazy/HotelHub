package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.DateRange;
import hotelhub.model.Room;
public interface PriceCalculator { BigDecimal calculate(Room room, DateRange dates); }
