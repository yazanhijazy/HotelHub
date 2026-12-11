package hotelhub.payment;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Money;
public interface PaymentGateway {
    String charge(Money amount, String reference);
    void refund(String transactionId, Money amount);
}
