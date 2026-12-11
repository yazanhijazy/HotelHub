package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
public abstract class PriceDecorator implements PriceCalculator {
    protected final PriceCalculator wrapped;
    protected PriceDecorator(PriceCalculator wrapped) { this.wrapped=Objects.requireNonNull(wrapped); }
}
