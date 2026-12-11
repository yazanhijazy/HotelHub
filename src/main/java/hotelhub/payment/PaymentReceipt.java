package hotelhub.payment;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Money;
public final class PaymentReceipt {
    private final PaymentGateway gateway;
    private final String transactionId;
    public PaymentReceipt(PaymentGateway gateway,String transactionId) {
        
        this.gateway = gateway;
        this.transactionId = transactionId;
    }
    public PaymentGateway gateway() { return gateway; }
    public String transactionId() { return transactionId; }

    public void refund(Money amount) { gateway.refund(transactionId,amount); }
}
