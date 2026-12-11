package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
public final class RamadanPricing implements PricingPolicy {
    public BigDecimal adjust(BigDecimal subtotal, Guest guest, DateRange dates) { return subtotal.multiply(new BigDecimal("0.85")); }
}
