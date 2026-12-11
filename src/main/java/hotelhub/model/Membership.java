package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
public enum Membership {
    REGULAR("1.00", false), SILVER("0.95", false), GOLD("0.90", true);
    private final BigDecimal factor; private final boolean fullRefund;
    Membership(String factor, boolean fullRefund) { this.factor = new BigDecimal(factor); this.fullRefund = fullRefund; }
    public BigDecimal factor() { return factor; }
    public boolean fullRefund() { return fullRefund; }
}
