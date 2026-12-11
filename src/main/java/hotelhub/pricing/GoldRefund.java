package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.Money;
public final class GoldRefund implements RefundPolicy {
    public Money refund(Booking booking, LocalDate today) { return booking.total(); }
}
