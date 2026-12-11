package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.Money;
public final class StandardRefund implements RefundPolicy {
    public Money refund(Booking booking, LocalDate today) {
        long days=java.time.temporal.ChronoUnit.DAYS.between(today, booking.dates().start());
        String factor = "0.00";
        if (days >= 7) { factor = "1.00"; }
        else if (days >= 2) { factor = "0.50"; }
        return new Money(booking.total().amount().multiply(new BigDecimal(factor)));
    }
}
