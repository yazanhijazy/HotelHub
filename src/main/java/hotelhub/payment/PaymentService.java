package hotelhub.payment;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Money;
public final class PaymentService {
    private PaymentGateway gateway;
    public PaymentService(PaymentGateway gateway) { setGateway(gateway); }
    public void setGateway(PaymentGateway gateway) { this.gateway=Objects.requireNonNull(gateway); }
    public PaymentReceipt pay(Money total,String reference) { return new PaymentReceipt(gateway,gateway.charge(total,reference)); }
}
