package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
public final class Money {
    private final BigDecimal amount;
    public Money(BigDecimal amount) {
        amount = Objects.requireNonNull(amount).setScale(2, RoundingMode.HALF_UP);
        this.amount = amount;
    }
    public BigDecimal amount() { return amount; }
    @Override public boolean equals(Object other) {
        if (other == null || other.getClass() != getClass()) return false;
        Money valueObject = (Money) other;
        return Objects.equals(amount, valueObject.amount);
    }
    @Override public int hashCode() { return Objects.hash(amount); }

    
    public static Money of(String value) { return new Money(new BigDecimal(value)); }
    public String toString() { return amount.toPlainString(); }
}
