package hotelhub.payment;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Money;
import hotelhub.error.PaymentException;
import com.thirdparty.GlobalPayGateway;
public final class GlobalPayAdapter implements PaymentGateway {
    private final GlobalPayGateway client; private final String token;
    public GlobalPayAdapter(GlobalPayGateway client,String token) { this.client=client; this.token=token; }
    public String charge(Money amount,String reference) {
        try { return client.charge(token,amount.amount(),"USD",reference); }
        catch(GlobalPayGateway.GlobalPayException e) { throw new PaymentException("GlobalPay payment declined: "+e.getMessage().replace("DECLINED: ","")); }
    }
    public void refund(String transactionId,Money amount) {
        try { client.refund(token,transactionId,amount.amount()); }
        catch(GlobalPayGateway.GlobalPayException e) { throw new PaymentException("GlobalPay refund declined"); }
    }
}
