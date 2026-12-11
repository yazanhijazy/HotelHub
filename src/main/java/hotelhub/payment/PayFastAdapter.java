package hotelhub.payment;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Money;
import hotelhub.error.PaymentException;
import com.thirdparty.PayFastClient;
public final class PayFastAdapter implements PaymentGateway {
    private final PayFastClient client; private final String key;
    public PayFastAdapter(PayFastClient client,String key) { this.client=client; this.key=key; }
    public String charge(Money amount,String reference) {
        int result=client.makeTxn(key,amount.amount().movePointRight(2).longValueExact(),"USD");
        if(result!=0) throw new PaymentException(result==451 ? "Payment declined: over PayFast limit" : "Payment declined: invalid amount");
        return "PF-"+reference+"-"+UUID.randomUUID();
    }
    public void refund(String transactionId,Money amount) {
        if(client.reverseTxn(key,amount.amount().movePointRight(2).longValueExact())!=0) throw new PaymentException("PayFast refund declined");
    }
}
