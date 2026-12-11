package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Money;
import hotelhub.model.Room;
public final class PricingService {
    private PricingPolicy policy;
    public PricingService(PricingPolicy policy) { setPolicy(policy); }
    public void setPolicy(PricingPolicy policy) { this.policy=Objects.requireNonNull(policy); }
    public Money total(Room room, Guest guest, DateRange dates, PriceCalculator calculator) {
        BigDecimal subtotal = calculator.calculate(room, dates);
        BigDecimal adjusted = policy.adjust(subtotal, guest, dates);
        BigDecimal total = adjusted.multiply(new BigDecimal("1.16"));
        return new Money(total);
    }
}
