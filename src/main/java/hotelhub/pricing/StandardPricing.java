package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
public final class StandardPricing implements PricingPolicy {
    public BigDecimal adjust(BigDecimal subtotal, Guest guest, DateRange dates) {
        int month=dates.start().getMonthValue();
        if(month==7 || month==8) subtotal=subtotal.multiply(new BigDecimal("1.20"));
        if(dates.nights()>=7) subtotal=subtotal.multiply(new BigDecimal("0.90"));
        return subtotal.multiply(guest.membership().factor());
    }
}
