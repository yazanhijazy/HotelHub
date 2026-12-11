package hotelhub.pricing;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.Money;
public interface RefundPolicy { Money refund(Booking booking, LocalDate today); }
